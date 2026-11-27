package com.abby.app.feature.onboarding.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.abby.app.core.design.theme.AbbyPalette

// Drawing for the glass lens and the yellow orb it collapses into.

internal class LensFrame(
    val cx: Float,
    val cy: Float,
    val diameter: Float,
    /** Eased hold progress, 0 → 1. */
    val progress: Float,
    val presence: Float,
    /** 0 = glass lens, 1 = yellow orb (can overshoot while springing). */
    val collapse: Float,
)

/** @param dark draws smoky glass instead of milky glass, so it doesn't glare on a dark background. */
internal fun DrawScope.drawLensBody(f: LensFrame, dark: Boolean = false) {
    val r = size.minDimension / 2f
    val orb = f.collapse.coerceIn(0f, 1f)

    // Warm halo once it's an orb.
    if (orb > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                0f to AbbyPalette.Yellow400.copy(alpha = 0.45f * orb),
                1f to Color.Transparent,
                center = center,
                radius = r * 2.4f,
            ),
            radius = r * 2.4f,
        )
    }
    // Soft contact shadow around the glass.
    val shadowCenter = center + Offset(0f, r * 0.05f)
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color.Transparent,
            0.86f to Color.Transparent,
            0.93f to Color.Black.copy(alpha = 0.07f * (1f - orb)),
            1f to Color.Transparent,
            center = shadowCenter,
            radius = r * 1.1f,
        ),
        radius = r * 1.1f,
        center = shadowCenter,
    )
    // Glass.
    drawCircle(
        brush = Brush.radialGradient(
            if (dark) listOf(Color(0xFF3A342A), Color(0xFF2A2620), Color(0xFF221E19))
            else listOf(Color.White, Color(0xFFFFFCF0), Color(0xFFFFF7DD)),
            center = center - Offset(r * 0.3f, r * 0.35f),
            radius = r * 1.5f,
        ),
        radius = r,
    )
    // Orb.
    if (orb > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF8D6), AbbyPalette.Yellow300, AbbyPalette.Yellow700),
                center = center - Offset(r * 0.35f, r * 0.45f),
                radius = r * 1.7f,
            ),
            radius = r,
            alpha = orb,
        )
    }
}

internal fun DrawScope.drawGlow() {
    val r = size.minDimension / 2f
    val inset = r * 0.14f
    drawArc(
        brush = Brush.sweepGradient(
            listOf(
                AbbyPalette.Yellow100,
                AbbyPalette.Yellow400,
                Color(0xFFFFA000),
                AbbyPalette.Yellow400,
                AbbyPalette.Yellow100,
            ),
            center = center,
        ),
        startAngle = 12f,
        sweepAngle = 156f,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2, size.height - inset * 2),
        style = Stroke(width = r * 0.2f),
    )
}

internal fun DrawScope.drawLensRim(f: LensFrame) {
    val r = size.minDimension / 2f
    val orb = f.collapse.coerceIn(0f, 1f)
    val px = 1.dp.toPx()

    // Thin outline that defines the glass on a white background.
    drawCircle(
        color = Color.Black.copy(alpha = 0.07f * (1f - orb)),
        radius = r - px / 2f,
        style = Stroke(width = px),
    )
    // Sharp coloured rim at the bottom (the crisp part of the glow).
    val inset = px * 2
    drawArc(
        brush = Brush.sweepGradient(
            listOf(AbbyPalette.Yellow400, Color(0xFFFFB000), AbbyPalette.Yellow400),
            center = center,
        ),
        startAngle = 25f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2, size.height - inset * 2),
        style = Stroke(width = 2.5f * px),
        alpha = f.presence.coerceIn(0f, 1f) * (1f - orb) * (0.4f + 0.6f * f.progress),
    )
    // Specular highlight, top-left.
    val hi = r * 0.86f
    drawArc(
        color = Color.White.copy(alpha = 0.95f),
        startAngle = 200f,
        sweepAngle = 60f,
        useCenter = false,
        topLeft = center - Offset(hi, hi),
        size = Size(hi * 2, hi * 2),
        style = Stroke(width = r * 0.05f),
    )
    // Glossy dot on the orb.
    if (orb > 0f) {
        drawOval(
            color = Color.White.copy(alpha = 0.75f * orb),
            topLeft = center + Offset(-r * 0.55f, -r * 0.72f),
            size = Size(r * 0.62f, r * 0.36f),
        )
    }
}
