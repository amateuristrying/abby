package com.abby.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abby.app.domain.model.AppearanceSettings
import com.abby.app.domain.repository.OnboardingRepository
import com.abby.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Where the app opens. Decided once per launch; the splash screen waits for it. */
sealed interface AppStart {
    data object Loading : AppStart
    data object Onboarding : AppStart
    data object Main : AppStart
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val onboarding: OnboardingRepository,
    settings: SettingsRepository,
) : ViewModel() {

    private val _start = MutableStateFlow<AppStart>(AppStart.Loading)
    val start: StateFlow<AppStart> = _start.asStateFlow()

    /** Theme and motion choices, applied app-wide. Null until read, so the splash can wait for it. */
    val appearance: StateFlow<AppearanceSettings?> = settings.appearance
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch {
            _start.value = if (onboarding.isComplete.first()) AppStart.Main else AppStart.Onboarding
        }
    }

    fun onOnboardingFinished() {
        viewModelScope.launch { onboarding.setComplete(true) }
    }

    /** Settings → "Replay welcome". */
    fun onReplayOnboarding() {
        viewModelScope.launch { onboarding.setComplete(false) }
    }
}
