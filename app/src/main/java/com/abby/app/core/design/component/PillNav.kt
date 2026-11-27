package com.abby.app.core.design.component

import android.view.HapticFeedbackConstants
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.abby.app.core.design.theme.AbbyTheme

@Immutable
data class PillNavItem(
    @DrawableRes val icon: Int,
    val label: String,
    @DrawableRes val selectedIcon: Int = icon,
)

/**
 * Floating pill-shaped navigation, inset from the screen edges. Horizontal at
 * the bottom by default; [vertical] makes it a side rail for short, wide
 * windows (phones in landscape). Exposed to TalkBack as a group of tabs.
 */
@Composable
fun FloatingPillNav(
    items: List<PillNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
) {
    val view = LocalView.current
    val select = { i: Int ->
        if (i != selectedIndex) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        onSelect(i)
    }
    AbbySurface(
        modifier = if (vertical) modifier.width(88.dp) else modifier.fillMaxWidth(),
        shape = AbbyTheme.shapes.extraLarge,
        elevation = com.abby.app.core.design.theme.AbbyElevation.Medium,
    ) {
        if (vertical) {
            // Scrolls only if large fonts make the rail taller than the window.
            Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup(), horizontalAlignment = Alignment.CenterHorizontally) {
                items.forEachIndexed { i, item ->
                    if (i > 0) Box(Modifier.height(1.dp).width(28.dp).background(AbbyTheme.colors.border))
                    NavTab(item, selected = i == selectedIndex, Modifier.fillMaxWidth()) { select(i) }
                }
            }
        } else {
            Row(
                Modifier.heightIn(min = 72.dp).selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { i, item ->
                    if (i > 0) Box(Modifier.width(1.dp).height(28.dp).background(AbbyTheme.colors.border))
                    NavTab(item, selected = i == selectedIndex, Modifier.weight(1f)) { select(i) }
                }
            }
        }
    }
}

@Composable
private fun NavTab(item: PillNavItem, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = AbbyTheme.colors
    val motion = AbbyTheme.motion
    val duration = if (motion.reduced) 0 else motion.medium
    val on by animateFloatAsState(if (selected) 1f else 0f, tween(duration), label = "tab")
    val tint by animateColorAsState(
        if (selected) colors.accentText else colors.iconSecondary, tween(duration), label = "tint",
    )
    Box(
        modifier
            .heightIn(min = 72.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Indicator(on, Modifier.align(Alignment.TopCenter), width = 40)
        Column(
            Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                painterResource(if (selected) item.selectedIcon else item.icon),
                contentDescription = null, // the label is read instead
                tint = tint,
                modifier = Modifier.size(26.dp).graphicsLayer {
                    val s = 1f + 0.06f * on
                    scaleX = s; scaleY = s
                },
            )
            Spacer(Modifier.height(4.dp))
            // Shrinks to fit at large font sizes instead of cutting the word off.
            val labelStyle = AbbyTheme.type.labelSmall
            // A floor in dp, not sp, so it doesn't grow with the font scale.
            val minLabel = with(LocalDensity.current) { 9.dp.toSp() }
            BasicText(
                item.label,
                style = labelStyle,
                color = { tint },
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = minLabel, maxFontSize = labelStyle.fontSize),
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
            Spacer(Modifier.height(4.dp))
            Indicator(on, Modifier, width = 44)
        }
    }
}

@Composable
private fun Indicator(on: Float, modifier: Modifier, width: Int) {
    Box(
        modifier
            .graphicsLayer { alpha = on; scaleX = 0.4f + 0.6f * on }
            .width(width.dp)
            .height(2.5.dp)
            .background(AbbyTheme.colors.accent, RoundedCornerShape(2.dp)),
    )
}
