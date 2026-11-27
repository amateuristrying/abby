package com.abby.app.feature.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abby.app.R
import com.abby.app.core.design.component.AbbyAvatar
import com.abby.app.core.design.component.AbbyCard
import com.abby.app.core.design.component.AbbyIconButton
import com.abby.app.core.design.component.AbbyIconButtonStyle
import com.abby.app.core.design.component.AbbyOrb
import com.abby.app.core.design.component.AbbySurface
import com.abby.app.core.design.component.AbbyTopBar
import com.abby.app.core.design.component.FloatingPillNav
import com.abby.app.core.design.component.PillNavItem
import com.abby.app.core.design.component.WarmBackdrop
import com.abby.app.core.design.motion.EaseOutBack
import com.abby.app.core.design.motion.enter
import com.abby.app.core.design.motion.seg
import com.abby.app.core.design.theme.AbbyElevation
import com.abby.app.core.design.theme.AbbyTheme

private data class QuickAction(
    @DrawableRes val icon: Int,
    @StringRes val title: Int,
    @StringRes val subtitle: Int,
)

private val QuickActions = listOf(
    QuickAction(R.drawable.ic_bulb, R.string.home_action_brainstorm, R.string.home_action_brainstorm_sub),
    QuickAction(R.drawable.ic_pen, R.string.home_action_write, R.string.home_action_write_sub),
    QuickAction(R.drawable.ic_list, R.string.home_action_list, R.string.home_action_list_sub),
    QuickAction(R.drawable.ic_calendar, R.string.home_action_plan, R.string.home_action_plan_sub),
)

/** Abby's home. Every block eases in on its own beat (instantly under reduced motion). */
@Composable
fun HomeScreen() {
    val motion = AbbyTheme.motion
    val spacing = AbbyTheme.spacing
    val clock = remember { Animatable(if (motion.reduced) 1f else 0f) }
    LaunchedEffect(Unit) { clock.animateTo(1f, tween(2800, easing = LinearEasing)) }
    val c: () -> Float = { clock.value }
    val reduced = motion.reduced

    Box(Modifier.fillMaxSize()) {
        WarmBackdrop(Modifier.fillMaxSize())

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = spacing.screen),
        ) {
            Spacer(Modifier.height(spacing.sm))
            AbbyTopBar(
                title = stringResource(R.string.home_brand),
                modifier = Modifier.graphicsLayer { enter(seg(c(), 0f, 0.3f), riseDp = 10f, reduced = reduced) },
            ) {
                AbbyIconButton(
                    icon = painterResource(R.drawable.ic_bell),
                    contentDescription = stringResource(R.string.cd_notifications),
                    onClick = { /* M1.3: opens Activity */ },
                    iconSize = 26.dp,
                    showBadge = true,
                )
                AbbyAvatar(
                    contentDescription = stringResource(R.string.cd_profile),
                    onClick = { /* M1.3: opens Settings */ },
                )
            }
            Spacer(Modifier.weight(0.5f))
            AbbyOrb(
                size = 88.dp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .graphicsLayer {
                        val t = seg(c(), 0.06f, 0.46f)
                        enter(t, riseDp = 20f, blurDp = 18f, reduced = reduced)
                        if (!reduced) {
                            val s = 0.82f + 0.18f * EaseOutBack.transform(t)
                            scaleX = s; scaleY = s
                        }
                    },
            )
            Spacer(Modifier.height(spacing.sm))
            Greeting(c, reduced)
            Spacer(Modifier.height(spacing.sm))
            Spacer(Modifier.weight(0.7f))
            QuickActionGrid(c, reduced)
            Spacer(Modifier.height(spacing.sm))
            Spacer(Modifier.weight(1f))
            HomeComposer(Modifier.graphicsLayer { enter(seg(c(), 0.6f, 0.9f), riseDp = 24f, reduced = reduced) })
            Spacer(Modifier.height(spacing.sm))
            HomeNav(Modifier.graphicsLayer { enter(seg(c(), 0.68f, 1f), riseDp = 24f, reduced = reduced) })
            Spacer(Modifier.height(spacing.sm))
        }
    }
}

@Composable
private fun ColumnScope.Greeting(c: () -> Float, reduced: Boolean) {
    val colors = AbbyTheme.colors
    Text(
        stringResource(R.string.home_greeting),
        style = AbbyTheme.type.display,
        color = colors.textPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .semantics { heading() }
            .graphicsLayer { enter(seg(c(), 0.2f, 0.52f), riseDp = 18f, reduced = reduced) },
    )
    Text(
        stringResource(R.string.home_greeting_question),
        style = AbbyTheme.type.subhead,
        color = colors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .graphicsLayer { enter(seg(c(), 0.28f, 0.6f), riseDp = 14f, reduced = reduced) },
    )
    // Hand-drawn swoosh that draws itself in.
    Canvas(
        Modifier
            .align(Alignment.CenterHorizontally)
            .offset(x = (-24).dp)
            .padding(top = AbbyTheme.spacing.xs)
            .size(width = 120.dp, height = 10.dp),
    ) {
        val t = seg(c(), 0.5f, 0.78f)
        if (t <= 0f) return@Canvas
        val path = Path().apply {
            moveTo(0f, size.height * 0.95f)
            quadraticTo(size.width * 0.45f, -size.height * 0.2f, size.width, size.height * 0.3f)
        }
        val measure = PathMeasure().apply { setPath(path, false) }
        val part = Path()
        measure.getSegment(0f, measure.length * FastOutSlowInEasing.transform(t), part, true)
        drawPath(part, colors.accent, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun QuickActionGrid(c: () -> Float, reduced: Boolean) {
    val gap = AbbyTheme.spacing.sm + 2.dp
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        QuickActions.chunked(2).forEachIndexed { row, pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                pair.forEachIndexed { col, action ->
                    val start = 0.36f + (row * 2 + col) * 0.06f
                    QuickActionCard(
                        action = action,
                        onClick = { /* M1.3: opens a Conversation in this mode */ },
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { enter(seg(c(), start, start + 0.3f), riseDp = 22f, reduced = reduced) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(action: QuickAction, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AbbyTheme.colors
    val title = stringResource(action.title)
    AbbyCard(modifier = modifier, onClick = onClick, onClickLabel = title) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).background(colors.accentSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(action.icon), contentDescription = null, tint = colors.iconPrimary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(30.dp).background(colors.surfaceSunken, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = colors.iconPrimary, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(AbbyTheme.spacing.sm))
        Text(title, style = AbbyTheme.type.title, color = colors.textPrimary, maxLines = 2)
        Spacer(Modifier.height(2.dp))
        Text(stringResource(action.subtitle), style = AbbyTheme.type.bodySmall, color = colors.textSecondary, maxLines = 2)
    }
}

@Composable
private fun HomeComposer(modifier: Modifier = Modifier) {
    val colors = AbbyTheme.colors
    val type = AbbyTheme.type
    // One canonical text state — every future composer style renders this same state.
    val input = rememberTextFieldState()
    val hasText = input.text.isNotBlank()
    val sendScale by animateFloatAsState(if (hasText && !AbbyTheme.motion.reduced) 1.06f else 1f, spring(0.45f, 400f), label = "send")

    AbbySurface(
        modifier = modifier.fillMaxWidth(),
        shape = AbbyTheme.shapes.extraLarge,
        elevation = AbbyElevation.High,
    ) {
        Column(Modifier.padding(horizontal = AbbyTheme.spacing.md, vertical = AbbyTheme.spacing.sm + 2.dp)) {
            BasicTextField(
                state = input,
                modifier = Modifier.fillMaxWidth().padding(horizontal = AbbyTheme.spacing.xxs, vertical = AbbyTheme.spacing.xxs),
                textStyle = type.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accentText),
                decorator = { inner ->
                    Box {
                        if (input.text.isEmpty()) {
                            Text(stringResource(R.string.home_composer_placeholder), style = type.bodyLarge, color = colors.textSecondary)
                        }
                        inner()
                    }
                },
            )
            Spacer(Modifier.height(AbbyTheme.spacing.xs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AbbyIconButton(
                    painterResource(R.drawable.ic_plus), stringResource(R.string.cd_add),
                    onClick = { /* M1.3 */ }, style = AbbyIconButtonStyle.Soft,
                )
                Spacer(Modifier.width(AbbyTheme.spacing.xxs))
                AbbyIconButton(
                    painterResource(R.drawable.ic_clip), stringResource(R.string.cd_attach),
                    onClick = { /* M1.3: Photo Picker */ }, style = AbbyIconButtonStyle.Soft,
                )
                Spacer(Modifier.weight(1f))
                AbbyIconButton(
                    painterResource(R.drawable.ic_mic), stringResource(R.string.cd_voice),
                    onClick = { /* M1.3: speech recognition */ }, style = AbbyIconButtonStyle.Soft,
                )
                Spacer(Modifier.width(AbbyTheme.spacing.xs))
                AbbyIconButton(
                    painterResource(R.drawable.ic_arrow_up), stringResource(R.string.cd_send),
                    onClick = { input.clearText() },
                    style = AbbyIconButtonStyle.Accent,
                    size = 52.dp, iconSize = 26.dp,
                    modifier = Modifier.graphicsLayer { scaleX = sendScale; scaleY = sendScale },
                )
            }
        }
    }
}

@Composable
private fun HomeNav(modifier: Modifier = Modifier) {
    // Selection is local until Navigation Compose owns destinations (M1.2).
    var selected by remember { mutableIntStateOf(0) }
    val items = listOf(
        PillNavItem(R.drawable.ic_home_fill, stringResource(R.string.nav_home)),
        PillNavItem(R.drawable.ic_chat, stringResource(R.string.nav_conversations)),
        PillNavItem(R.drawable.ic_brain, stringResource(R.string.nav_memory)),
        PillNavItem(R.drawable.ic_activity, stringResource(R.string.nav_activity)),
    )
    FloatingPillNav(items = items, selectedIndex = selected, onSelect = { selected = it }, modifier = modifier)
}
