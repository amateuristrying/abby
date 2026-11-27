package com.abby.app.data.chat

import com.abby.app.domain.chat.ChatRequest
import com.abby.app.domain.model.Author
import com.abby.app.domain.model.Message
import com.abby.app.domain.model.SessionMode
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class PreviewChatEngineTest {

    private val copy = PreviewCopy(
        lead = "PREVIEW.",
        byMode = SessionMode.entries.associateWith { "${it.name}: %1\$s" },
        photos = "No photos.",
        photosOnlyQuote = "your photos",
    )

    private fun ask(text: String, attachments: List<String> = emptyList(), mode: SessionMode = SessionMode.List) =
        ChatRequest(mode, listOf(Message("1", Author.User, text, attachments, createdAt = 0)))

    @Test fun `always opens by saying it is a preview, then follows the mode`() = runTest {
        val reply = PreviewChatEngine(copy, allowFailTag = false).reply(ask("Milk and eggs")).toList().joinToString("")
        assertTrue(reply.startsWith("PREVIEW."))
        assertTrue(reply.contains("List: Milk and eggs"))
        assertFalse(reply.contains("No photos."))
    }

    @Test fun `mentions photos, and quotes them when there is no text`() = runTest {
        val reply = PreviewChatEngine(copy, allowFailTag = false).reply(ask("", listOf("content://p/1"))).toList().joinToString("")
        assertTrue(reply.contains("List: your photos"))
        assertTrue(reply.contains("No photos."))
    }

    @Test fun `streams in several pieces that add up to the whole`() = runTest {
        val pieces = PreviewChatEngine(copy, allowFailTag = false).reply(ask("Hi")).toList()
        assertTrue(pieces.size >= 3)
        assertEquals("PREVIEW.\n\nList: Hi", pieces.joinToString(""))
    }

    @Test fun `long messages are quoted short`() {
        assertEquals("one two three four five six seven eight…", PreviewChatEngine.shorten("one two three four five six seven eight nine ten"))
        assertEquals("first line", PreviewChatEngine.shorten("first line\nsecond"))
    }

    @Test fun `the fail tag only works when allowed`() = runTest {
        PreviewChatEngine(copy, allowFailTag = false).reply(ask("x #fail")).toList()
        try {
            PreviewChatEngine(copy, allowFailTag = true).reply(ask("x #fail")).toList()
            fail("expected a simulated failure")
        } catch (e: IllegalStateException) {
            // expected
        }
    }
}
