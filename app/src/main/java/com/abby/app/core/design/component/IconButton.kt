package com.abby.app.core.design.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abby.app.R
import com.abby.app.core.design.theme.AbbyElevation
import com.abby.app.core.design.theme.AbbyPalette
import com.abby.app.core.design.theme.AbbyTheme

enum class AbbyIconButtonStyle {
    /** Icon only. */
    Plain,
    /** Icon in a soft sunken circle. */
    Soft,
    /** White icon on a yellow circle — the primary action (send). */
    Accent,
}

/** Minimum touch target, whatever the visual size. */
private val MinTouch = 48.dp

/**
 * Circular icon button. The visual circle can be smaller than 48 dp, but the
 * touch target never is.
 */
@Composable
fun AbbyIconButton(
    icon: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AbbyIconButtonStyle = AbbyIconButtonStyle.Plain,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    showBadge: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = AbbyTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val scale = pressScale(interaction, pressed = 0.92f)
    Box(
        modifier
            .sizeIn(minWidth = MinTouch, minHeight = MinTouch)
            .clickable(
                interactionSource = interaction,
                indication = ripple(bounded = false, radius = size / 2, color = colors.accent),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val circle = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale; alpha = if (enabled) 1f else 0.4f }
            .size(size)
        val visual = when (style) {
            AbbyIconButtonStyle.Plain -> circle
            AbbyIconButtonStyle.Soft -> circle
                .background(colors.surfaceSunken.copy(alpha = if (colors.isDark) 1f else 0.7f), CircleShape)
                .border(1.dp, colors.borderHighlight, CircleShape)
            AbbyIconButtonStyle.Accent -> circle
                .abbyShadow(AbbyElevation.Low, CircleShape, colors.accent)
                .background(AbbyPalette.Yellow500, CircleShape)
        }
        Box(visual, contentAlignment = Alignment.Center) {
            Icon(
                painter = icon,
                contentDescription = contentDescription,
                tint = when (style) {
                    AbbyIconButtonStyle.Accent -> Color.White
                    AbbyIconButtonStyle.Soft -> colors.iconPrimary.copy(alpha = 0.85f)
                    AbbyIconButtonStyle.Plain -> colors.iconPrimary
                },
                modifier = Modifier.size(iconSize),
            )
            if (showBadge) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-size * 0.2f), y = size * 0.2f)
                        .size(8.dp)
                        .background(colors.notify, CircleShape),
                )
            }
        }
    }
}

/** Profile avatar. Placeholder art until accounts exist (Phase 3). */
@Composable
fun AbbyAvatar(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    val colors = AbbyTheme.colors
    Box(
        modifier
            .sizeIn(minWidth = MinTouch, minHeight = MinTouch)
            .size(size)
            .abbyShadow(AbbyElevation.Low, CircleShape, colors.shadow)
            .background(Brush.linearGradient(listOf(AbbyPalette.Yellow100, AbbyPalette.Yellow400)), CircleShape)
            .border(2.dp, if (colors.isDark) colors.border else Color.White, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(R.drawable.ic_person),
            contentDescription = contentDescription,
            tint = AbbyPalette.Ink,
            modifier = Modifier.size(size / 2),
        )
    }
}
