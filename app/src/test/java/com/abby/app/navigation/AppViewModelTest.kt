package com.abby.app.navigation

import com.abby.app.domain.repository.OnboardingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private class FakeOnboarding(initial: Boolean) : OnboardingRepository {
        val state = MutableStateFlow(initial)
        override val isComplete = state
        override suspend fun setComplete(complete: Boolean) { state.value = complete }
    }

    @Test
    fun `starts loading, then onboarding for a new user`() = runTest(dispatcher) {
        val vm = AppViewModel(FakeOnboarding(initial = false))
        assertEquals(AppStart.Loading, vm.start.value)
        advanceUntilIdle()
        assertEquals(AppStart.Onboarding, vm.start.value)
    }

    @Test
    fun `returning user goes straight to main`() = runTest(dispatcher) {
        val vm = AppViewModel(FakeOnboarding(initial = true))
        advanceUntilIdle()
        assertEquals(AppStart.Main, vm.start.value)
    }

    @Test
    fun `finishing onboarding persists, replay clears it`() = runTest(dispatcher) {
        val repo = FakeOnboarding(initial = false)
        val vm = AppViewModel(repo)
        vm.onOnboardingFinished(); advanceUntilIdle()
        assertEquals(true, repo.isComplete.first())
        vm.onReplayOnboarding(); advanceUntilIdle()
        assertEquals(false, repo.isComplete.first())
    }
}
