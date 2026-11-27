package com.abby.app.domain.model

enum class Author { User, Abby }

data class Message(
    val id: String,
    val author: Author,
    val text: String,
    /** Content URIs of attached images (from the system Photo Picker). */
    val attachments: List<String> = emptyList(),
    val createdAt: Long,
)

data class Conversation(
    val id: String,
    val mode: SessionMode,
    val messages: List<Message>,
    val createdAt: Long,
) {
    /** First line of the first thing the user said, or null for a fresh session. */
    val title: String?
        get() = messages.firstOrNull { it.author == Author.User && it.text.isNotBlank() }
            ?.text?.lineSequence()?.first()?.take(80)

    val updatedAt: Long get() = messages.lastOrNull()?.createdAt ?: createdAt
}
