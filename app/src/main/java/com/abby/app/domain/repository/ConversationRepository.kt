package com.abby.app.domain.repository

import com.abby.app.domain.model.Conversation
import com.abby.app.domain.model.Message
import com.abby.app.domain.model.SessionMode
import kotlinx.coroutines.flow.Flow

interface ConversationRepository {
    /** All conversations, most recently updated first. */
    val conversations: Flow<List<Conversation>>

    /** Emits null if the conversation doesn't exist (or no longer exists). */
    fun observe(id: String): Flow<Conversation?>

    suspend fun get(id: String): Conversation?

    /** Creates a conversation, optionally with the user's first message. Returns its id. */
    suspend fun create(mode: SessionMode, firstMessage: String? = null, attachments: List<String> = emptyList()): String

    suspend fun addUserMessage(id: String, text: String, attachments: List<String> = emptyList())

    /** Adds an empty Abby message in [com.abby.app.domain.model.MessageStatus.Streaming]. Returns its id, or null if the conversation is gone. */
    suspend fun startAbbyMessage(id: String, preview: Boolean): String?

    suspend fun delete(id: String)

    suspend fun deleteAll()

    /** Replaces one message. Does nothing if the conversation or message is gone. */
    suspend fun updateMessage(id: String, messageId: String, transform: (Message) -> Message)
}
