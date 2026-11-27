package com.abby.app.domain.repository

import com.abby.app.domain.model.AppearanceSettings
import com.abby.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val appearance: Flow<AppearanceSettings>
    suspend fun setTheme(theme: ThemeMode)
    suspend fun setReduceMotion(reduce: Boolean)
}
