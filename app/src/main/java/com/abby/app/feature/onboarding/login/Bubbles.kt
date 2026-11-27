package com.abby.app.feature.onboarding.login

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abby.app.core.design.motion.EaseOutBack
import com.abby.app.core.design.motion.EaseOutCubic
import com.abby.app.core.design.motion.seg
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Bubbles that burst out of the orb once "Meet Abby" is revealed.

private class Bubble(
    val dirX: Float,
    val dirY: Float,
    /** Travel distance as a fraction of screen width. */
    val distance: Float,
    val sizeDp: Float,
    val delay: Float,
    val tint: Color,
    val phase: Float,
    val emoji: String?,
)

private val BubbleTints = listOf(
    Color(0xFFFFC93C), Color(0xFFFFD84D), Color(0xFFFFB300),
    Color(0xFFFFE699), Color(0xFFFFA726), Color(0xFFFFF0B3),
)

/** Little bits of shared home life, floating in the bigger bubbles. */
private val BubbleEmoji = listOf("🏡", "🤖", "☕", "🪴", "🎧", "🍳", "🛋️", "✨", "🧺", "🐈")

private fun makeBubbles(): List<Bubble> {
    val rnd = Random(11)
    var emojiIndex = 0
    return List(34) { i ->
        val angle = Math.toRadians(-90.0 + (rnd.nextDouble() * 2 - 1) * 82.0)
        val big = i % 3 == 0
        val size = if (big) 30f + rnd.nextFloat() * 14f else 6f + rnd.nextFloat() * 16f
        Bubble(
            dirX = cos(angle).toFloat(),
            dirY = sin(angle).toFloat(),
            distance = 0.14f + rnd.nextFloat() * 0.34f,
            sizeDp = size,
            delay = rnd.nextFloat() * 0.18f,
            tint = BubbleTints[rnd.nextInt(BubbleTints.size)],
            phase = rnd.nextFloat() * 6.28f,
            emoji = if (big) BubbleEmoji[emojiIndex++ % BubbleEmoji.size] else null,
        )
    }
}

@Composable
internal fun Bubbles(
    reveal: () -> Float,
    drift: State<Float>,
    origin: Offset,
    spread: Float,
) {
    val bubbles = remember { makeBubbles() }
    val measurer = rememberTextMeasurer()
    val emojiLayouts: List<TextLayoutResult?> = remember(measurer) {
        bubbles.map { b -> b.emoji?.let { measurer.measure(it, TextStyle(fontSize = (b.sizeDp * 0.5f).sp)) } }
    }

    Canvas(Modifier.fillMaxSize()) {
        val r = reveal()
        if (r <= 0.2f) return@Canvas
        val settle = seg(r, 0.7f, 1f)
        val t0 = drift.value
        bubbles.forEachIndexed { i, b ->
            val raw = seg(r, 0.22f + b.delay, 0.78f + b.delay * 0.5f)
            if (raw <= 0f) return@forEachIndexed
            val travel = EaseOutCubic.transform(raw)
            val pop = EaseOutBack.transform(seg(raw, 0f, 0.6f))
            val floatAmp = (4f + b.sizeDp * 0.25f).dp.toPx() * settle
            val pos = origin + Offset(
                b.dirX * b.distance * spread * travel + sin(t0 + b.phase) * floatAmp,
                b.dirY * b.distance * spread * travel + cos(t0 * 0.8f + b.phase) * floatAmp,
            )
            val radius = b.sizeDp.dp.toPx() / 2f
            val alpha = seg(raw, 0f, 0.25f)

            scale(pop, pivot = pos) {
                // glow
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to b.tint.copy(alpha = 0.35f * alpha),
                        1f to Color.Transparent,
                        center = pos,
                        radius = radius * 1.9f,
                    ),
                    radius = radius * 1.9f,
                    center = pos,
                )
                val layout = emojiLayouts[i]
                if (layout != null) {
                    // white "avatar" bubble with a yellow ring
                    drawCircle(Color.White, radius, pos, alpha = alpha)
                    drawCircle(b.tint, radius, pos, alpha = alpha, style = Stroke(radius * 0.14f))
                    drawText(
                        layout,
                        topLeft = pos - Offset(layout.size.width / 2f, layout.size.height / 2f),
                        alpha = alpha,
                    )
                } else {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White, b.tint),
                            center = pos - Offset(radius * 0.35f, radius * 0.4f),
                            radius = radius * 1.4f,
                        ),
                        radius = radius,
                        center = pos,
                        alpha = alpha,
                    )
                }
            }
        }
    }
}
