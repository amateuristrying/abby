package com.abby.app.core.design.motion

import androidx.compose.animation.core.Easing
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.dp
import kotlin.math.pow

/**
 * Fade + rise + un-blur, driven by [t] 0 → 1. Use inside `Modifier.graphicsLayer { }`.
 * With [reduced] it's a plain fade: no movement, no blur.
 */
internal fun GraphicsLayerScope.enter(t: Float, riseDp: Float = 16f, blurDp: Float = 12f, reduced: Boolean = false) {
    val e = EaseOutCubic.transform(t.coerceIn(0f, 1f))
    alpha = e
    if (reduced) return
    translationY = (1f - e) * riseDp.dp.toPx()
    val s = 0.96f + 0.04f * e
    scaleX = s; scaleY = s
    transformOrigin = TransformOrigin.Center
    val blur = (1f - e) * blurDp.dp.toPx()
    renderEffect = if (blur > 0.5f) BlurEffect(blur, blur) else null
}

/** Maps [v] from the range [a, b] onto 0 → 1, clamped. */
internal fun seg(v: Float, a: Float, b: Float) = ((v - a) / (b - a)).coerceIn(0f, 1f)

internal fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t

internal val EaseOutCubic = Easing { t -> 1f - (1f - t).pow(3) }

internal val EaseInOutSine = Easing { t -> -(kotlin.math.cos(Math.PI * t).toFloat() - 1f) / 2f }

internal val EaseOutBack = Easing { t ->
    val c1 = 1.70158f
    val c3 = c1 + 1f
    1f + c3 * (t - 1f).pow(3) + c1 * (t - 1f).pow(2)
}
