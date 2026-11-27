package com.abby.app.feature.settings

import com.abby.app.data.conversation.InMemoryConversationRepository
import com.abby.app.domain.chat.ChatEngine
import com.abby.app.domain.chat.ChatRequest
import com.abby.app.domain.chat.ReplyCoordinator
import com.abby.app.domain.model.MessageStatus
import com.abby.app.domain.model.SessionMode
import com.abby.app.domain.model.ThemeMode
import com.abby.app.testing.FakeSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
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
class SettingsViewModelTest {

    private val settings = FakeSettingsRepository()
    private val repo = InMemoryConversationRepository()
    /** Never finishes on its own, so a reply is "running" until stopped. */
    private val endless = object : ChatEngine {
        override val isPreview = true
        override fun reply(request: ChatRequest) = flow<String> { emit("Partly"); awaitCancellation() }
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `theme and motion choices are saved`() = runTest {
        val vm = SettingsViewModel(settings, repo, ReplyCoordinator(repo, endless, CoroutineScope(Dispatchers.Main)))
        vm.setTheme(ThemeMode.Light)
        vm.setReduceMotion(true)
        assertEquals(ThemeMode.Light, settings.state.value.theme)
        assertTrue(settings.state.value.reduceMotion)
    }

    @Test fun `delete all stops running replies and removes every chat`() = runTest {
        val replies = ReplyCoordinator(repo, endless, CoroutineScope(Dispatchers.Main))
        val vm = SettingsViewModel(settings, repo, replies)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        val streaming = repo.create(SessionMode.Chat, "Hi")
        replies.reply(streaming)
        repo.create(SessionMode.List, "Milk")
        assertEquals(2, vm.state.value.chatCount)
        assertEquals(MessageStatus.Streaming, repo.get(streaming)!!.messages.last().status)

        vm.deleteAllChats()
        assertTrue(repo.conversations.first().isEmpty())
        assertEquals(0, vm.state.value.chatCount)
        // The stopped reply didn't bring its chat back.
        assertEquals(null, repo.get(streaming))
    }
}
