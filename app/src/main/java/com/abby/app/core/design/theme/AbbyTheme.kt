package com.abby.app.core.design.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.abby.app.core.design.motion.AbbyMotion
import com.abby.app.core.design.motion.rememberSystemReducedMotion

private val LocalColors = staticCompositionLocalOf { LightAbbyColors }
private val LocalTypography = staticCompositionLocalOf { AbbyTypography() }
private val LocalSpacing = staticCompositionLocalOf { AbbySpacing() }
private val LocalShapes = staticCompositionLocalOf { AbbyShapes() }
private val LocalMotion = staticCompositionLocalOf { AbbyMotion() }

/** Entry point to Abby's design tokens: `AbbyTheme.colors.accent`, `AbbyTheme.type.display`… */
object AbbyTheme {
    val colors: AbbyColorScheme
        @Composable @ReadOnlyComposable get() = LocalColors.current
    val type: AbbyTypography
        @Composable @ReadOnlyComposable get() = LocalTypography.current
    val spacing: AbbySpacing
        @Composable @ReadOnlyComposable get() = LocalSpacing.current
    val shapes: AbbyShapes
        @Composable @ReadOnlyComposable get() = LocalShapes.current
    val motion: AbbyMotion
        @Composable @ReadOnlyComposable get() = LocalMotion.current
}

@Composable
fun AbbyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reducedMotion: Boolean = rememberSystemReducedMotion(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkAbbyColors else LightAbbyColors
    val type = remember { AbbyTypography() }
    val motion = remember(reducedMotion) { AbbyMotion(reduced = reducedMotion) }

    // Material components (ripples, text selection handles, dialogs) pick up
    // Abby's roles so nothing falls back to stock purple.
    val material = if (darkTheme) {
        darkColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent,
            background = colors.background, onBackground = colors.textPrimary,
            surface = colors.surface, onSurface = colors.textPrimary,
            surfaceVariant = colors.surfaceSunken, onSurfaceVariant = colors.textSecondary,
            outline = colors.border, error = colors.notify,
        )
    } else {
        lightColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent,
            background = colors.background, onBackground = colors.textPrimary,
            surface = colors.surface, onSurface = colors.textPrimary,
            surfaceVariant = colors.surfaceSunken, onSurfaceVariant = colors.textSecondary,
            outline = colors.border, error = colors.notify,
        )
    }
    val materialType = remember(type) {
        Typography(
            displayLarge = type.display, headlineMedium = type.headline,
            titleLarge = type.title, bodyLarge = type.bodyLarge, bodyMedium = type.body,
            bodySmall = type.bodySmall, labelLarge = type.label, labelSmall = type.labelSmall,
        )
    }
    val selection = remember(colors) {
        TextSelectionColors(handleColor = colors.accent, backgroundColor = colors.accent.copy(alpha = 0.35f))
    }

    CompositionLocalProvider(
        LocalColors provides colors,
        LocalTypography provides type,
        LocalSpacing provides AbbySpacing(),
        LocalShapes provides AbbyShapes(),
        LocalMotion provides motion,
        LocalTextSelectionColors provides selection,
    ) {
        MaterialTheme(colorScheme = material, typography = materialType, content = content)
    }
}
