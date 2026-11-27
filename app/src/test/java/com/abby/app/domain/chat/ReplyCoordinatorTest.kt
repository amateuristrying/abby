package com.abby.app.domain.chat

import com.abby.app.data.conversation.InMemoryConversationRepository
import com.abby.app.domain.model.Author
import com.abby.app.domain.model.MessageStatus
import com.abby.app.domain.model.SessionMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReplyCoordinatorTest {

    /** Emits each piece 100 ms apart; throws after [failAfter] pieces if set. */
    private class ScriptedEngine(private val pieces: List<String>, private val failAfter: Int? = null) : ChatEngine {
        override val isPreview = true
        var requests = mutableListOf<ChatRequest>()
        override fun reply(request: ChatRequest): Flow<String> = flow {
            requests += request
            pieces.forEachIndexed { i, piece ->
                if (i == failAfter) error("boom")
                delay(100)
                emit(piece)
            }
        }
    }

    private val repo = InMemoryConversationRepository()

    private suspend fun TestScope.setUp(engine: ChatEngine): Pair<ReplyCoordinator, String> {
        val id = repo.create(SessionMode.Brainstorm, "Ideas please")
        // The test's own scope, so advanceUntilIdle runs the replies (it skips backgroundScope).
        return ReplyCoordinator(repo, engine, this) to id
    }

    private suspend fun abby(id: String) = repo.get(id)!!.messages.last().also { assertEquals(Author.Abby, it.author) }

    @Test fun `a finished reply is complete, labelled and trimmed`() = runTest {
        val engine = ScriptedEngine(listOf("Hello ", "there\n\n"))
        val (replies, id) = setUp(engine)
        replies.reply(id)
        advanceUntilIdle()
        val message = abby(id)
        assertEquals("Hello there", message.text)
        assertEquals(MessageStatus.Complete, message.status)
        assertTrue(message.preview)
        assertEquals(SessionMode.Brainstorm, engine.requests.single().mode)
        assertEquals("Ideas please", engine.requests.single().history.last().text)
    }

    @Test fun `text streams in while running`() = runTest {
        val (replies, id) = setUp(ScriptedEngine(listOf("One ", "two ", "three")))
        replies.reply(id)
        advanceTimeBy(250)
        val partial = abby(id)
        assertEquals("One two ", partial.text)
        assertEquals(MessageStatus.Streaming, partial.status)
        assertTrue(repo.get(id)!!.isReplying)
    }

    @Test fun `stop keeps what arrived and marks it stopped`() = runTest {
        val (replies, id) = setUp(ScriptedEngine(listOf("One ", "two ", "three")))
        replies.reply(id)
        advanceTimeBy(150)
        replies.stop(id)
        advanceUntilIdle()
        val message = abby(id)
        assertEquals("One", message.text)
        assertEquals(MessageStatus.Stopped, message.status)
        assertFalse(repo.get(id)!!.isReplying)
    }

    @Test fun `an engine error is recorded as failed, never complete`() = runTest {
        val (replies, id) = setUp(ScriptedEngine(listOf("One ", "two ", "three"), failAfter = 2))
        replies.reply(id)
        advanceUntilIdle()
        val message = abby(id)
        assertEquals("One two", message.text)
        assertEquals(MessageStatus.Failed, message.status)
    }

    @Test fun `retry rewrites the same message`() = runTest {
        val (replies, id) = setUp(ScriptedEngine(listOf("Again")))
        replies.reply(id)
        advanceUntilIdle()
        val first = abby(id)
        replies.retry(id, first.id)
        advanceUntilIdle()
        val messages = repo.get(id)!!.messages
        assertEquals(2, messages.size)
        assertEquals(first.id, messages.last().id)
        assertEquals("Again", messages.last().text)
        assertEquals(MessageStatus.Complete, messages.last().status)
    }

    @Test fun `a second reply while one runs is ignored`() = runTest {
        val engine = ScriptedEngine(listOf("Only once"))
        val (replies, id) = setUp(engine)
        replies.reply(id)
        replies.reply(id)
        advanceUntilIdle()
        assertEquals(1, engine.requests.size)
        assertEquals(2, repo.get(id)!!.messages.size)
    }
}
