package com.abby.app.core.design.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abby.app.R
import com.abby.app.core.design.motion.ambientFloat
import com.abby.app.core.design.theme.AbbyPalette
import com.abby.app.core.design.theme.AbbyTheme

/**
 * Abby's presence: a glass sphere with a sunny core, an orbit ring and a
 * twinkling sparkle. It floats gently (still under reduced motion).
 * Decorative, so it's hidden from TalkBack.
 *
 * @param size diameter of the sphere; the orbit extends beyond it.
 */
@Composable
fun AbbyOrb(
    modifier: Modifier = Modifier,
    size: Dp = 104.dp,
    showOrbit: Boolean = true,
) {
    val colors = AbbyTheme.colors
    val reduced = AbbyTheme.motion.reduced
    val float = rememberInfiniteTransition(label = "orb").ambientFloat(
        from = 0f, to = 1f,
        spec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        reduced = reduced, restValue = 0.5f, label = "float",
    )
    val w = if (showOrbit) size * 2.3f else size * 1.6f
    Box(
        modifier.size(width = w, height = size * 1.35f).clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { translationY = (float.value - 0.5f) * 8.dp.toPx() }) {
            val r = size.toPx() / 2f
            val c = center
            if (showOrbit) {
                rotate(-14f, c) {
                    drawOval(
                        color = AbbyPalette.Yellow400.copy(alpha = 0.55f),
                        topLeft = Offset(c.x - r * 1.92f, c.y - r * 0.65f),
                        size = Size(r * 3.84f, r * 1.3f),
                        style = Stroke(1.3.dp.toPx()),
                    )
                }
            }
            drawCircle(
                Brush.radialGradient(
                    0f to colors.canvasGlow.copy(alpha = 0.55f * (if (colors.isDark) 0.6f else 1f)),
                    1f to Color.Transparent,
                    center = c, radius = r * 1.9f,
                ),
                radius = r * 1.9f, center = c,
            )
            drawCircle(
                Brush.radialGradient(
                    0f to AbbyPalette.Yellow400,
                    0.45f to AbbyPalette.Yellow300.copy(alpha = 0.9f),
                    0.82f to Color(0xFFFFF4D6),
                    1f to Color.White,
                    center = c + Offset(0f, r * 0.08f), radius = r,
                ),
                radius = r, center = c,
            )
            drawCircle(Color.White, radius = r - 1.dp.toPx(), center = c, style = Stroke(2.dp.toPx()), alpha = 0.95f)
            val hi = r * 0.84f
            drawArc(Color.White.copy(alpha = 0.95f), 195f, 70f, false, topLeft = c - Offset(hi, hi), size = Size(hi * 2, hi * 2), style = Stroke(r * 0.07f, cap = StrokeCap.Round))
            drawArc(Color.White.copy(alpha = 0.5f), 20f, 50f, false, topLeft = c - Offset(hi, hi), size = Size(hi * 2, hi * 2), style = Stroke(r * 0.05f, cap = StrokeCap.Round))
        }
        Icon(
            painterResource(R.drawable.ic_sparkle),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.44f).graphicsLayer {
                translationY = (float.value - 0.5f) * 8.dp.toPx()
                val s = 0.92f + 0.12f * float.value
                scaleX = s; scaleY = s
                rotationZ = (float.value - 0.5f) * 10f
            },
        )
    }
}
