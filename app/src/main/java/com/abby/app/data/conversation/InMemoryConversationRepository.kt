package com.abby.app.data.conversation

import com.abby.app.domain.model.Author
import com.abby.app.domain.model.Conversation
import com.abby.app.domain.model.Message
import com.abby.app.domain.model.MessageStatus
import com.abby.app.domain.model.SessionMode
import com.abby.app.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps conversations in memory only: they're gone when the process dies.
 * The UI says so. Room replaces this in Phase 4 without touching callers.
 * (While this is the store, [com.abby.app.AbbyApplication] releases photo
 * grants left over from an earlier process, since nothing refers to them.)
 */
@Singleton
class InMemoryConversationRepository @Inject constructor() : ConversationRepository {

    private val store = MutableStateFlow<Map<String, Conversation>>(emptyMap())
    private val now: () -> Long = System::currentTimeMillis

    override val conversations: Flow<List<Conversation>> =
        store.map { all -> all.values.sortedByDescending { it.updatedAt } }

    override fun observe(id: String): Flow<Conversation?> = store.map { it[id] }.distinctUntilChanged()

    override suspend fun create(mode: SessionMode, firstMessage: String?, attachments: List<String>): String {
        val id = UUID.randomUUID().toString()
        val created = now()
        val messages = if (firstMessage.isNullOrBlank() && attachments.isEmpty()) emptyList()
        else listOf(userMessage(firstMessage.orEmpty(), attachments, created))
        store.update { it + (id to Conversation(id, mode, messages, created)) }
        return id
    }

    override suspend fun get(id: String): Conversation? = store.value[id]

    override suspend fun addUserMessage(id: String, text: String, attachments: List<String>) {
        store.update { all ->
            val conversation = all[id] ?: return@update all
            all + (id to conversation.copy(messages = conversation.messages + userMessage(text, attachments, now())))
        }
    }

    override suspend fun startAbbyMessage(id: String, preview: Boolean): String? {
        val messageId = UUID.randomUUID().toString()
        var added = false
        store.update { all ->
            val conversation = all[id] ?: return@update all
            added = true
            val message = Message(messageId, Author.Abby, "", createdAt = now(), status = MessageStatus.Streaming, preview = preview)
            all + (id to conversation.copy(messages = conversation.messages + message))
        }
        return messageId.takeIf { added }
    }

    override suspend fun delete(id: String) {
        store.update { it - id }
    }

    override suspend fun deleteAll() {
        store.value = emptyMap()
    }

    override suspend fun updateMessage(id: String, messageId: String, transform: (Message) -> Message) {
        store.update { all ->
            val conversation = all[id] ?: return@update all
            if (conversation.messages.none { it.id == messageId }) return@update all
            all + (id to conversation.copy(messages = conversation.messages.map { if (it.id == messageId) transform(it) else it }))
        }
    }

    private fun userMessage(text: String, attachments: List<String>, at: Long) =
        Message(UUID.randomUUID().toString(), Author.User, text.trim(), attachments, at)
}
