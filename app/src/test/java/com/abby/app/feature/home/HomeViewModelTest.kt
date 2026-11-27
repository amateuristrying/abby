package com.abby.app.feature.home

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import com.abby.app.data.conversation.InMemoryConversationRepository
import com.abby.app.domain.chat.ChatEngine
import com.abby.app.domain.chat.ChatRequest
import com.abby.app.domain.chat.ReplyCoordinator
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.MainScope
import com.abby.app.domain.model.Author
import com.abby.app.domain.model.SessionMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val repo = InMemoryConversationRepository()
    private val engine = object : ChatEngine {
        override val isPreview = true
        override fun reply(request: ChatRequest) = flowOf("Reply")
    }
    private lateinit var replies: ReplyCoordinator
    private lateinit var vm: HomeViewModel

    @Before fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        replies = ReplyCoordinator(repo, engine, MainScope())
        vm = HomeViewModel(repo, replies, SavedStateHandle())
    }

    @After fun tearDown() = Dispatchers.resetMain()

    /** `state` is shared while subscribed, as the screen would be. */
    private fun TestScope.subscribe(viewModel: HomeViewModel = vm) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
    }

    @Test fun `send does nothing without text or photos`() = runTest {
        subscribe()
        vm.draft.setTextAndPlaceCursorAtEnd("   ")
        vm.send()
        assertNull(vm.state.value.openConversation)
        assertTrue(repo.conversations.first().isEmpty())
    }

    @Test fun `send opens a conversation with the draft, mode and photos, then clears them`() = runTest {
        subscribe()
        vm.selectMode(SessionMode.Plan)
        vm.addAttachments(listOf("content://p/1"))
        vm.draft.setTextAndPlaceCursorAtEnd(" Dentist next Tuesday ")
        vm.send()

        val id = vm.state.value.openConversation
        assertNotNull(id)
        val conversation = repo.observe(id!!).first()!!
        assertEquals(SessionMode.Plan, conversation.mode)
        val (asked, answer) = conversation.messages
        assertEquals("Dentist next Tuesday", asked.text)
        assertEquals(listOf("content://p/1"), asked.attachments)
        // Sending from Home also asks Abby to reply.
        assertEquals(Author.Abby, answer.author)
        assertEquals("Reply", answer.text)

        assertEquals("", vm.draft.text.toString())
        assertNull(vm.state.value.mode)
        assertTrue(vm.state.value.attachments.isEmpty())

        vm.onConversationOpened()
        assertNull(vm.state.value.openConversation)
    }

    @Test fun `a card opens one empty conversation even if tapped twice`() = runTest {
        subscribe()
        vm.startConversation(SessionMode.Brainstorm)
        vm.startConversation(SessionMode.Brainstorm)
        val all = repo.conversations.first()
        assertEquals(1, all.size)
        assertEquals(SessionMode.Brainstorm, all.single().mode)
        // Nothing asked yet, so no reply.
        assertTrue(all.single().messages.isEmpty())
        assertEquals(all.single().id, vm.state.value.openConversation)
    }

    @Test fun `photos are capped at four and the limit is reported once`() = runTest {
        subscribe()
        vm.addAttachments(listOf("a", "b", "c"))
        vm.addAttachments(listOf("c", "d", "e"))
        assertEquals(listOf("a", "b", "c", "d"), vm.state.value.attachments)
        assertTrue(vm.state.value.photoLimitReached)
        vm.onNoticeShown()
        assertFalse(vm.state.value.photoLimitReached)
        vm.removeAttachment("b")
        assertEquals(listOf("a", "c", "d"), vm.state.value.attachments)
    }

    @Test fun `choosing just chat clears the mode`() = runTest {
        subscribe()
        vm.selectMode(SessionMode.Write)
        assertEquals(SessionMode.Write, vm.state.value.mode)
        vm.selectMode(SessionMode.Chat)
        assertNull(vm.state.value.mode)
    }

    @Test fun `mode and photos come back from saved state`() = runTest {
        val saved = SavedStateHandle()
        HomeViewModel(repo, replies, saved).apply {
            selectMode(SessionMode.List)
            addAttachments(listOf("content://p/9"))
        }
        val restored = HomeViewModel(repo, replies, saved)
        val state = restored.state.first { it.mode != null }
        assertEquals(SessionMode.List, state.mode)
        assertEquals(listOf("content://p/9"), state.attachments)
    }
}
