package com.abby.app.core.design.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 4 dp grid. */
@Immutable
data class AbbySpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp,
    /** Horizontal margin of full-width screen content. */
    val screen: Dp = 20.dp,
)

@Immutable
data class AbbyShapes(
    val small: Shape = RoundedCornerShape(12.dp),
    val medium: Shape = RoundedCornerShape(18.dp),
    val large: Shape = RoundedCornerShape(26.dp),
    val extraLarge: Shape = RoundedCornerShape(30.dp),
    val pill: Shape = RoundedCornerShape(percent = 50),
    val circle: Shape = CircleShape,
)

/**
 * Soft, warm shadows. Each level is a blur radius; the tint comes from
 * [AbbyColorScheme.shadow] so light mode glows yellow and dark mode stays neutral.
 */
enum class AbbyElevation(val blur: Dp, val alpha: Float) {
    None(0.dp, 0f),
    Low(6.dp, 0.35f),
    Medium(14.dp, 0.4f),
    High(20.dp, 0.45f),
}
