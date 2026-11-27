package com.abby.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abby.app.domain.chat.ReplyCoordinator
import com.abby.app.domain.model.AppearanceSettings
import com.abby.app.domain.model.ThemeMode
import com.abby.app.domain.repository.ConversationRepository
import com.abby.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val appearance: AppearanceSettings = AppearanceSettings(),
    val chatCount: Int = 0,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val conversations: ConversationRepository,
    private val replies: ReplyCoordinator,
) : ViewModel() {

    val state: StateFlow<SettingsUiState> = combine(settings.appearance, conversations.conversations) { appearance, all ->
        SettingsUiState(appearance, all.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setTheme(theme: ThemeMode) {
        viewModelScope.launch { settings.setTheme(theme) }
    }

    fun setReduceMotion(reduce: Boolean) {
        viewModelScope.launch { settings.setReduceMotion(reduce) }
    }

    /** Call only after the user confirmed. Stops any reply first so nothing writes into a deleted chat. */
    fun deleteAllChats() {
        replies.stopAll()
        viewModelScope.launch { conversations.deleteAll() }
    }
}
