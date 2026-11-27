package com.abby.app.domain.model

enum class ThemeMode { System, Light, Dark }

data class AppearanceSettings(
    val theme: ThemeMode = ThemeMode.System,
    /** Reduce motion even when Android's "Remove animations" is off. */
    val reduceMotion: Boolean = false,
)
