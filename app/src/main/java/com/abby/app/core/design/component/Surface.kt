package com.abby.app.core.design.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.abby.app.core.design.theme.AbbyElevation
import com.abby.app.core.design.theme.AbbyTheme

/** Warm, tinted soft shadow for [elevation]. */
fun Modifier.abbyShadow(elevation: AbbyElevation, shape: Shape, tint: Color): Modifier =
    if (elevation == AbbyElevation.None) this
    else shadow(
        elevation = elevation.blur,
        shape = shape,
        ambientColor = tint.copy(alpha = elevation.alpha),
        spotColor = tint.copy(alpha = elevation.alpha * 0.7f),
    )

/** Gentle shrink while pressed. Returns 1f under reduced motion. */
@Composable
internal fun pressScale(interaction: MutableInteractionSource, pressed: Float = 0.97f): Float {
    val isPressed by interaction.collectIsPressedAsState()
    val reduced = AbbyTheme.motion.reduced
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduced) pressed else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 700f),
        label = "press",
    )
    return scale
}

/**
 * Base container for every raised element: cards, composer, navigation.
 * In light mode it's slightly translucent so the warm backdrop glows through.
 */
@Composable
fun AbbySurface(
    modifier: Modifier = Modifier,
    shape: Shape = AbbyTheme.shapes.large,
    color: Color = AbbyTheme.colors.surface.copy(alpha = if (AbbyTheme.colors.isDark) 1f else 0.9f),
    elevation: AbbyElevation = AbbyElevation.Medium,
    bordered: Boolean = true,
    borderColor: Color = AbbyTheme.colors.borderHighlight,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = Role.Button,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = AbbyTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val scale = if (onClick != null) pressScale(interaction) else 1f
    Box(
        modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .abbyShadow(elevation, shape, colors.shadow)
            .clip(shape)
            .background(color)
            .then(if (bordered) Modifier.border(1.dp, borderColor, shape) else Modifier)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = ripple(color = colors.accent),
                        onClickLabel = onClickLabel,
                        role = role,
                        onClick = onClick,
                    )
                } else Modifier,
            ),
        content = content,
    )
}
