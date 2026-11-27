package com.abby.app.domain.chat

import com.abby.app.domain.model.Author
import com.abby.app.domain.model.MessageStatus
import com.abby.app.domain.repository.ConversationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Runs Abby's replies. Lives as long as the app (not a screen), so a reply
 * keeps streaming if the user leaves the conversation, and Stop works from
 * anywhere. One reply per conversation at a time.
 *
 * The outcome written to the message is what actually happened: Complete
 * only if the engine finished, Stopped if cancelled, Failed if it threw.
 */
class ReplyCoordinator(
    private val conversations: ConversationRepository,
    private val engine: ChatEngine,
    private val scope: CoroutineScope,
) {
    private val running = ConcurrentHashMap<String, Job>()

    /** Answers the latest user message. Ignored while a reply is already running. */
    fun reply(conversationId: String) {
        if (running[conversationId]?.isActive == true) return
        val job = scope.launch(start = CoroutineStart.LAZY) {
            val messageId = conversations.startAbbyMessage(conversationId, engine.isPreview) ?: return@launch
            generate(conversationId, messageId)
        }
        start(conversationId, job)
    }

    /** Regenerates an existing Abby message (after a stop, a failure, or to try again). */
    fun retry(conversationId: String, messageId: String) {
        if (running[conversationId]?.isActive == true) return
        val job = scope.launch(start = CoroutineStart.LAZY) {
            conversations.updateMessage(conversationId, messageId) {
                it.copy(text = "", status = MessageStatus.Streaming, preview = engine.isPreview)
            }
            generate(conversationId, messageId)
        }
        start(conversationId, job)
    }

    fun stop(conversationId: String) {
        running[conversationId]?.cancel()
    }

    fun stopAll() {
        running.values.forEach { it.cancel() }
    }

    private fun start(conversationId: String, job: Job) {
        running[conversationId] = job
        job.invokeOnCompletion { running.remove(conversationId, job) }
        job.start()
    }

    private suspend fun generate(conversationId: String, messageId: String) {
        val conversation = conversations.get(conversationId) ?: return
        // Everything up to (not including) the message being written.
        val history = conversation.messages.takeWhile { it.id != messageId }
        if (history.lastOrNull()?.author != Author.User) {
            finish(conversationId, messageId, MessageStatus.Failed)
            return
        }
        try {
            engine.reply(ChatRequest(conversation.mode, history)).collect { piece ->
                conversations.updateMessage(conversationId, messageId) { it.copy(text = it.text + piece) }
            }
            finish(conversationId, messageId, MessageStatus.Complete)
        } catch (e: CancellationException) {
            withContext(NonCancellable) { finish(conversationId, messageId, MessageStatus.Stopped) }
            throw e
        } catch (e: Exception) {
            finish(conversationId, messageId, MessageStatus.Failed)
        }
    }

    private suspend fun finish(conversationId: String, messageId: String, status: MessageStatus) {
        conversations.updateMessage(conversationId, messageId) { it.copy(text = it.text.trimEnd(), status = status) }
    }
}
