package com.abby.app.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Raw brand palette. Screens use [AbbyColorScheme] roles instead; the palette
 * is for brand-fixed artwork (the orb, the lens, bubbles) that looks the same
 * in light and dark.
 */
object AbbyPalette {
    val Yellow50 = Color(0xFFFFF8DE)
    val Yellow100 = Color(0xFFFFF1C2)
    val Yellow200 = Color(0xFFFFE7A3)
    val Yellow300 = Color(0xFFFFD84D)
    val Yellow400 = Color(0xFFFFC93C)
    val Yellow500 = Color(0xFFFFC21A)
    val Yellow600 = Color(0xFFFFB300)
    val Yellow700 = Color(0xFFF5A800)
    val Amber = Color(0xFFFFA000)

    val Paper = Color(0xFFFFFEFA)
    val Cream = Color(0xFFFBF5EA)
    val CreamDeep = Color(0xFFF5EEE2)
    val Card = Color(0xFFFFFCF6)
    val White = Color(0xFFFFFFFF)

    val Ink = Color(0xFF1C1C1E)
    val Charcoal = Color(0xFF55504A)
    val Greige = Color(0xFF8C857C)
    val Stone = Color(0xFFB4B0A8)
    val Hairline = Color(0xFFE9E6DC)

    val Night = Color(0xFF141210)
    val NightSurface = Color(0xFF1E1B17)
    val NightRaised = Color(0xFF29251F)
    val NightLine = Color(0xFF39332A)
    val Moon = Color(0xFFF5F1E8)
    val MoonMuted = Color(0xFFADA59A)

    val Red = Color(0xFFFF3B30)
}

/** Semantic colour roles. Every screen reads these, never hex values. */
@Immutable
data class AbbyColorScheme(
    val isDark: Boolean,
    /** Plain screen background (onboarding). */
    val background: Color,
    /** Warm canvas behind the main app (home, lists). */
    val canvas: Color,
    /** Soft glow blobs painted on the canvas. */
    val canvasGlow: Color,
    val canvasGlowStrength: Float,
    val surface: Color,
    /** Sunken wells: icon chips, secondary circles. */
    val surfaceSunken: Color,
    val border: Color,
    /** Hairline highlight on the top edge of raised surfaces. */
    val borderHighlight: Color,
    val accent: Color,
    /** Deeper yellow for accent *text* on light backgrounds (contrast). */
    val accentText: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val iconPrimary: Color,
    val iconSecondary: Color,
    val notify: Color,
    val shadow: Color,
) {
    /** Gradient for the "Abby" wordmark and other hero yellow text. */
    val wordmark: Brush = Brush.linearGradient(
        listOf(AbbyPalette.Yellow700, AbbyPalette.Yellow300, AbbyPalette.Yellow600),
    )
}

val LightAbbyColors = AbbyColorScheme(
    isDark = false,
    background = AbbyPalette.Paper,
    canvas = AbbyPalette.Cream,
    canvasGlow = Color(0xFFFFD45E),
    canvasGlowStrength = 1f,
    surface = AbbyPalette.Card,
    surfaceSunken = AbbyPalette.CreamDeep,
    border = AbbyPalette.Hairline,
    borderHighlight = AbbyPalette.White,
    accent = AbbyPalette.Yellow400,
    accentText = AbbyPalette.Yellow700,
    accentSoft = AbbyPalette.Yellow200,
    onAccent = AbbyPalette.Ink,
    textPrimary = AbbyPalette.Ink,
    textSecondary = AbbyPalette.Greige,
    textTertiary = AbbyPalette.Stone,
    iconPrimary = AbbyPalette.Ink,
    iconSecondary = AbbyPalette.Charcoal,
    notify = AbbyPalette.Red,
    shadow = Color(0xFFFFD45E),
)

val DarkAbbyColors = AbbyColorScheme(
    isDark = true,
    background = AbbyPalette.Night,
    canvas = AbbyPalette.Night,
    canvasGlow = AbbyPalette.Yellow600,
    canvasGlowStrength = 0.28f,
    surface = AbbyPalette.NightSurface,
    surfaceSunken = AbbyPalette.NightRaised,
    border = AbbyPalette.NightLine,
    borderHighlight = Color(0xFF2E2922),
    accent = AbbyPalette.Yellow400,
    accentText = AbbyPalette.Yellow300,
    accentSoft = Color(0xFF3D321C),
    onAccent = AbbyPalette.Ink,
    textPrimary = AbbyPalette.Moon,
    textSecondary = AbbyPalette.MoonMuted,
    textTertiary = Color(0xFF7A7369),
    iconPrimary = AbbyPalette.Moon,
    iconSecondary = AbbyPalette.MoonMuted,
    notify = Color(0xFFFF5147),
    shadow = Color.Black,
)
