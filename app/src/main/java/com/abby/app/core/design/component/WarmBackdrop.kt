package com.abby.app.core.design.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.abby.app.core.design.theme.AbbyColors
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Cream canvas with soft sunlit yellow glows that drift very slowly. */
@Composable
fun WarmBackdrop(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "backdrop").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing)),
        label = "drift",
    )
    Canvas(modifier) {
        drawRect(AbbyColors.Cream)
        val w = size.width
        val h = size.height
        val a = t.value
        fun blob(x: Float, y: Float, r: Float, alpha: Float, phase: Float, color: Color = AbbyColors.Glow) {
            val c = Offset(
                x * w + sin(a + phase) * w * 0.03f,
                y * h + cos(a * 0.8f + phase) * h * 0.015f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    0f to color.copy(alpha = alpha),
                    0.55f to color.copy(alpha = alpha * 0.45f),
                    1f to Color.Transparent,
                    center = c,
                    radius = r * w,
                ),
                radius = r * w,
                center = c,
            )
        }
        blob(0.80f, 0.04f, 0.62f, 0.55f, 0f)
        blob(-0.08f, 0.33f, 0.45f, 0.60f, 1.7f, AbbyColors.Yellow)
        blob(1.06f, 0.27f, 0.28f, 0.50f, 3.1f)
        blob(0.02f, 0.76f, 0.32f, 0.40f, 4.2f)
        blob(1.02f, 0.80f, 0.38f, 0.48f, 5.3f)
    }
}
