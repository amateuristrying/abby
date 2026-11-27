package com.abby.app.feature.conversation

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import com.abby.app.data.conversation.InMemoryConversationRepository
import com.abby.app.domain.chat.ChatEngine
import com.abby.app.domain.chat.ChatRequest
import com.abby.app.domain.chat.ReplyCoordinator
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.MainScope
import com.abby.app.domain.model.Author
import com.abby.app.domain.model.MessageStatus
import com.abby.app.domain.model.SessionMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConversationViewModelTest {

    @Before fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        replies = ReplyCoordinator(repo, engine, MainScope())
    }
    @After fun tearDown() = Dispatchers.resetMain()

    private val repo = InMemoryConversationRepository()
    private val engine = object : ChatEngine {
        override val isPreview = true
        override fun reply(request: ChatRequest) = flowOf("Reply")
    }
    private lateinit var replies: ReplyCoordinator

    private fun vmFor(id: String) = ConversationViewModel(repo, replies, SavedStateHandle(mapOf("id" to id)))

    @Test fun `an unknown id says the chat is gone`() = runTest {
        val state = vmFor("lost").state.first { it != ConversationUiState.Loading }
        assertEquals(ConversationUiState.Missing, state)
    }

    @Test fun `send appends the message and clears the composer`() = runTest {
        val id = repo.create(SessionMode.Brainstorm)
        val vm = vmFor(id)
        vm.addAttachments(listOf("content://p/1"))
        vm.draft.setTextAndPlaceCursorAtEnd("Birthday dinner ideas")
        vm.send()

        val ready = vm.state.first { it is ConversationUiState.Ready && it.conversation.messages.size == 2 }
            as ConversationUiState.Ready
        val (message, answer) = ready.conversation.messages
        assertEquals("Birthday dinner ideas", message.text)
        assertEquals(listOf("content://p/1"), message.attachments)
        assertEquals(Author.Abby, answer.author)
        assertEquals(MessageStatus.Complete, answer.status)
        assertEquals(answer.id, ready.lastAbbyMessageId)
        assertTrue(ready.attachments.isEmpty())
        assertEquals("", vm.draft.text.toString())
    }

    @Test fun `send with nothing does nothing`() = runTest {
        val id = repo.create(SessionMode.Chat)
        val vm = vmFor(id)
        vm.send()
        assertTrue(repo.observe(id).first()!!.messages.isEmpty())
    }
}
