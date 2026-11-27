package com.abby.app.testing

import com.abby.app.domain.model.AppearanceSettings
import com.abby.app.domain.model.ThemeMode
import com.abby.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeSettingsRepository(initial: AppearanceSettings = AppearanceSettings()) : SettingsRepository {
    val state = MutableStateFlow(initial)
    override val appearance = state
    override suspend fun setTheme(theme: ThemeMode) = state.update { it.copy(theme = theme) }
    override suspend fun setReduceMotion(reduce: Boolean) = state.update { it.copy(reduceMotion = reduce) }
}
