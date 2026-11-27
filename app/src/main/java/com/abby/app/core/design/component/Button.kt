package com.abby.app.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abby.app.core.design.theme.AbbyElevation
import com.abby.app.core.design.theme.AbbyTheme

enum class AbbyButtonStyle { Primary, Secondary, Quiet }

/**
 * Full pill button. Grows taller rather than clipping when the system font
 * is large.
 *
 * @param iconTint `Color.Unspecified` keeps a multi-colour icon (e.g. Google's G) as drawn.
 */
@Composable
fun AbbyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AbbyButtonStyle = AbbyButtonStyle.Primary,
    leadingIcon: Painter? = null,
    iconTint: Color? = null,
    enabled: Boolean = true,
) {
    val colors = AbbyTheme.colors
    val (container, content) = when (style) {
        AbbyButtonStyle.Primary -> colors.accent to colors.onAccent
        AbbyButtonStyle.Secondary ->
            (if (colors.isDark) colors.surface else Color.White) to colors.textPrimary
        AbbyButtonStyle.Quiet -> Color.Transparent to colors.textPrimary
    }
    AbbySurface(
        modifier = modifier
            .heightIn(min = 56.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f },
        shape = AbbyTheme.shapes.pill,
        color = container,
        elevation = if (style == AbbyButtonStyle.Quiet) AbbyElevation.None else AbbyElevation.Low,
        bordered = style == AbbyButtonStyle.Secondary,
        borderColor = colors.border,
        onClick = if (enabled) onClick else null,
    ) {
        Row(
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = AbbyTheme.spacing.xl, vertical = AbbyTheme.spacing.sm),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    painter = leadingIcon,
                    contentDescription = null,
                    tint = iconTint ?: content,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(text, style = AbbyTheme.type.label, color = content, textAlign = TextAlign.Center)
        }
    }
}
