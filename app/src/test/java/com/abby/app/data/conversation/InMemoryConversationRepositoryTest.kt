package com.abby.app.data.conversation

import com.abby.app.domain.model.Author
import com.abby.app.domain.model.SessionMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryConversationRepositoryTest {

    private val repo = InMemoryConversationRepository()

    @Test fun `a card starts an empty conversation in its mode`() = runTest {
        val id = repo.create(SessionMode.Brainstorm)
        val conversation = repo.observe(id).first()!!
        assertEquals(SessionMode.Brainstorm, conversation.mode)
        assertTrue(conversation.messages.isEmpty())
        assertNull(conversation.title)
    }

    @Test fun `the first message becomes the title and is trimmed`() = runTest {
        val id = repo.create(SessionMode.Chat, "  Ideas for dinner\nand more ", listOf("content://p/1"))
        val conversation = repo.observe(id).first()!!
        val message = conversation.messages.single()
        assertEquals(Author.User, message.author)
        assertEquals("Ideas for dinner\nand more", message.text)
        assertEquals(listOf("content://p/1"), message.attachments)
        assertEquals("Ideas for dinner", conversation.title)
    }

    @Test fun `messages append and unknown ids are ignored`() = runTest {
        val id = repo.create(SessionMode.List)
        repo.addUserMessage(id, "Milk")
        repo.addUserMessage(id, "Eggs")
        repo.addUserMessage("nope", "lost")
        assertEquals(listOf("Milk", "Eggs"), repo.observe(id).first()!!.messages.map { it.text })
        assertNull(repo.observe("nope").first())
        assertEquals(1, repo.conversations.first().size)
    }
}
