package com.abby.app.feature.conversations

import com.abby.app.data.conversation.InMemoryConversationRepository
import com.abby.app.domain.chat.ChatEngine
import com.abby.app.domain.chat.ChatRequest
import com.abby.app.domain.chat.ReplyCoordinator
import com.abby.app.domain.model.SessionMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConversationsViewModelTest {

    private val repo = InMemoryConversationRepository()
    private val endless = object : ChatEngine {
        override val isPreview = true
        override fun reply(request: ChatRequest) = flow<String> { emit("Partly"); awaitCancellation() }
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `lists newest first and deletes only the chosen chat`() = runTest {
        val replies = ReplyCoordinator(repo, endless, CoroutineScope(Dispatchers.Main))
        val vm = ConversationsViewModel(repo, replies)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.conversations.collect {} }

        val first = repo.create(SessionMode.Chat, "First")
        Thread.sleep(2) // distinct timestamps
        val second = repo.create(SessionMode.Plan, "Second")
        replies.reply(second)
        assertEquals(listOf(second, first), vm.conversations.value!!.map { it.id })

        vm.delete(second)
        assertEquals(listOf(first), vm.conversations.value!!.map { it.id })
        assertNull(repo.get(second))
    }
}
