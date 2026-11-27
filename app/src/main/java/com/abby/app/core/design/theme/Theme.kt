package com.abby.app.core.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Abby's palette: warm white + sunny yellow. */
object AbbyColors {
    val Background = Color(0xFFFFFEFA)
    val Yellow = Color(0xFFFFC93C)
    val YellowDeep = Color(0xFFF5A800)
    val YellowBright = Color(0xFFFFD84D)
    val YellowPale = Color(0xFFFFF3C4)
    val Ink = Color(0xFF1C1C1E)
    val Muted = Color(0xFF8E8E93)
    val Subtle = Color(0xFFB4B4BA)
    val Hairline = Color(0xFFE9E6DC)

    // Home screen
    val Cream = Color(0xFFFBF5EA)
    val Glow = Color(0xFFFFD45E)
    val Card = Color(0xFFFFFCF6)
    val IconWell = Color(0xFFFFE7A3)
    val SoftWell = Color(0xFFF5EEE2)
    val Greige = Color(0xFF8C857C)
    val Notify = Color(0xFFFF3B30)

    /** Gradient used for every "Meet Abby" wordmark. */
    val AbbyText = Brush.linearGradient(listOf(YellowDeep, YellowBright, Color(0xFFFFB300)))
}

@Composable
fun AbbyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AbbyColors.Yellow,
            onPrimary = AbbyColors.Ink,
            background = AbbyColors.Background,
            onBackground = AbbyColors.Ink,
            surface = AbbyColors.Background,
            onSurface = AbbyColors.Ink,
        ),
        content = content,
    )
}
