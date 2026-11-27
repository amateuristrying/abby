package com.abby.app.feature.conversation

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import com.abby.app.data.conversation.InMemoryConversationRepository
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

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private val repo = InMemoryConversationRepository()

    private fun vmFor(id: String) = ConversationViewModel(repo, SavedStateHandle(mapOf("id" to id)))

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

        val ready = vm.state.first { it is ConversationUiState.Ready && it.conversation.messages.isNotEmpty() }
            as ConversationUiState.Ready
        val message = ready.conversation.messages.single()
        assertEquals("Birthday dinner ideas", message.text)
        assertEquals(listOf("content://p/1"), message.attachments)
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
