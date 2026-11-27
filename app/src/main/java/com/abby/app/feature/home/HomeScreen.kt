package com.abby.app.feature.home

import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.runtime.State
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abby.app.R
import com.abby.app.core.design.motion.enter
import com.abby.app.core.design.motion.seg
import com.abby.app.core.design.theme.AbbyColors
import com.abby.app.core.design.component.WarmBackdrop
import kotlin.math.sin

private val Serif = FontFamily.Serif

private data class Action(@DrawableRes val icon: Int, @StringRes val title: Int, @StringRes val subtitle: Int)

private val Actions = listOf(
    Action(R.drawable.ic_bulb, R.string.home_action_brainstorm, R.string.home_action_brainstorm_sub),
    Action(R.drawable.ic_pen, R.string.home_action_write, R.string.home_action_write_sub),
    Action(R.drawable.ic_list, R.string.home_action_list, R.string.home_action_list_sub),
    Action(R.drawable.ic_calendar, R.string.home_action_plan, R.string.home_action_plan_sub),
)

private data class Tab(@DrawableRes val icon: Int, @StringRes val label: Int)

private val Tabs = listOf(
    Tab(R.drawable.ic_home_fill, R.string.nav_home),
    Tab(R.drawable.ic_chat, R.string.nav_conversations),
    Tab(R.drawable.ic_brain, R.string.nav_memory),
    Tab(R.drawable.ic_activity, R.string.nav_activity),
)

/** Abby's home. Every block eases in on its own beat after the intro. */
@Composable
fun HomeScreen() {
    val clock = remember { Animatable(0f) }
    LaunchedEffect(Unit) { clock.animateTo(1f, tween(2800, easing = LinearEasing)) }
    val c: () -> Float = { clock.value }

    val ambient = rememberInfiniteTransition(label = "home")
    val float = ambient.animateFloat(
        0f, 1f, infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float",
    )

    Box(Modifier.fillMaxSize()) {
        WarmBackdrop(Modifier.fillMaxSize())

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(14.dp))
            Header(Modifier.graphicsLayer { enter(seg(c(), 0f, 0.3f), riseDp = 10f) })
            Spacer(Modifier.weight(0.5f))
            Orb(
                float = float,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .graphicsLayer {
                        val t = seg(c(), 0.06f, 0.46f)
                        enter(t, riseDp = 20f, blurDp = 18f)
                        val s = 0.82f + 0.18f * com.abby.app.core.design.motion.EaseOutBack.transform(t)
                        scaleX = s; scaleY = s
                    },
            )
            Spacer(Modifier.height(16.dp))
            Greeting(c)
            Spacer(Modifier.weight(0.7f))
            ActionGrid(c)
            Spacer(Modifier.weight(1f))
            AskBar(Modifier.graphicsLayer { enter(seg(c(), 0.6f, 0.9f), riseDp = 24f) })
            Spacer(Modifier.height(14.dp))
            BottomNav(Modifier.graphicsLayer { enter(seg(c(), 0.68f, 1f), riseDp = 24f) })
            Spacer(Modifier.height(10.dp))
        }
    }
}

// ── Header ──────────────────────────────────────────────────────────────────

@Composable
private fun Header(modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.home_brand),
            style = TextStyle(fontFamily = Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, letterSpacing = (-1).sp, color = AbbyColors.Ink),
        )
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(44.dp).clip(CircleShape).clickable { }, contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_bell), contentDescription = stringResource(R.string.cd_notifications), tint = AbbyColors.Ink, modifier = Modifier.size(26.dp))
            Box(Modifier.align(Alignment.TopEnd).offset(x = (-9).dp, y = 9.dp).size(8.dp).background(AbbyColors.Notify, CircleShape))
        }
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier
                .size(48.dp)
                .shadow(6.dp, CircleShape, ambientColor = AbbyColors.Glow, spotColor = AbbyColors.Glow)
                .background(Brush.linearGradient(listOf(AbbyColors.YellowPale, AbbyColors.Yellow)), CircleShape)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_person), contentDescription = stringResource(R.string.cd_profile), tint = AbbyColors.Ink, modifier = Modifier.size(24.dp))
        }
    }
}

// ── Glass orb with orbit ring ───────────────────────────────────────────────

@Composable
private fun Orb(float: State<Float>, modifier: Modifier = Modifier) {
    Box(modifier.size(width = 240.dp, height = 140.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { translationY = (float.value - 0.5f) * 8.dp.toPx() }) {
            val r = 52.dp.toPx()
            val c = center
            // Orbit ring behind.
            rotate(-14f, c) {
                drawOval(
                    color = AbbyColors.Yellow.copy(alpha = 0.55f),
                    topLeft = Offset(c.x - 100.dp.toPx(), c.y - 34.dp.toPx()),
                    size = Size(200.dp.toPx(), 68.dp.toPx()),
                    style = Stroke(1.3.dp.toPx()),
                )
            }
            // Glow.
            drawCircle(
                Brush.radialGradient(0f to AbbyColors.Glow.copy(alpha = 0.55f), 1f to Color.Transparent, center = c, radius = r * 1.9f),
                radius = r * 1.9f, center = c,
            )
            // Glass sphere: sunny core, pale rim.
            drawCircle(
                Brush.radialGradient(
                    0f to AbbyColors.Yellow,
                    0.45f to AbbyColors.YellowBright.copy(alpha = 0.9f),
                    0.82f to Color(0xFFFFF4D6),
                    1f to Color.White,
                    center = c + Offset(0f, r * 0.08f), radius = r,
                ),
                radius = r, center = c,
            )
            drawCircle(Color.White, radius = r - 1.dp.toPx(), center = c, style = Stroke(2.dp.toPx()), alpha = 0.95f)
            // Highlights.
            val hi = r * 0.84f
            drawArc(Color.White.copy(alpha = 0.95f), 195f, 70f, false, topLeft = c - Offset(hi, hi), size = Size(hi * 2, hi * 2), style = Stroke(r * 0.07f, cap = StrokeCap.Round))
            drawArc(Color.White.copy(alpha = 0.5f), 20f, 50f, false, topLeft = c - Offset(hi, hi), size = Size(hi * 2, hi * 2), style = Stroke(r * 0.05f, cap = StrokeCap.Round))
        }
        Icon(
            painterResource(R.drawable.ic_sparkle),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(46.dp).graphicsLayer {
                translationY = (float.value - 0.5f) * 8.dp.toPx()
                val s = 0.92f + 0.12f * float.value
                scaleX = s; scaleY = s
                rotationZ = (float.value - 0.5f) * 10f
            },
        )
    }
}

// ── Greeting ────────────────────────────────────────────────────────────────

@Composable
private fun ColumnScope.Greeting(c: () -> Float) {
    Text(
        stringResource(R.string.home_greeting),
        modifier = Modifier.align(Alignment.CenterHorizontally).graphicsLayer { enter(seg(c(), 0.2f, 0.52f), riseDp = 18f) },
        style = TextStyle(fontFamily = Serif, fontSize = 46.sp, letterSpacing = (-1.6).sp, color = AbbyColors.Ink, textAlign = TextAlign.Center),
    )
    Text(
        stringResource(R.string.home_greeting_question),
        modifier = Modifier.align(Alignment.CenterHorizontally).graphicsLayer { enter(seg(c(), 0.28f, 0.6f), riseDp = 14f) },
        style = TextStyle(fontFamily = Serif, fontSize = 23.sp, letterSpacing = (-0.6).sp, color = AbbyColors.Greige, textAlign = TextAlign.Center),
    )
    // Hand-drawn swoosh that draws itself in.
    Canvas(Modifier.align(Alignment.CenterHorizontally).offset(x = (-24).dp).padding(top = 8.dp).size(width = 120.dp, height = 10.dp)) {
        val t = seg(c(), 0.5f, 0.78f)
        if (t <= 0f) return@Canvas
        val path = Path().apply {
            moveTo(0f, size.height * 0.95f)
            quadraticTo(size.width * 0.45f, -size.height * 0.2f, size.width, size.height * 0.3f)
        }
        val measure = PathMeasure().apply { setPath(path, false) }
        val part = Path()
        measure.getSegment(0f, measure.length * FastOutSlowInEasing.transform(t), part, true)
        drawPath(part, AbbyColors.Yellow, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
    }
}

// ── Action cards ────────────────────────────────────────────────────────────

@Composable
private fun ActionGrid(c: () -> Float) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Actions.chunked(2).forEachIndexed { row, pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                pair.forEachIndexed { col, action ->
                    val i = row * 2 + col
                    val start = 0.36f + i * 0.06f
                    ActionCard(action, Modifier.graphicsLayer { enter(seg(c(), start, start + 0.3f), riseDp = 22f) })
                }
            }
        }
    }
}

@Composable
private fun RowScope.ActionCard(action: Action, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.97f else 1f, spring(0.6f, 700f), label = "card")
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier
            .weight(1f)
            .graphicsLayer { scaleX = press; scaleY = press }
            .shadow(14.dp, shape, ambientColor = AbbyColors.Glow.copy(alpha = 0.5f), spotColor = AbbyColors.Glow.copy(alpha = 0.35f))
            .clip(shape)
            .background(AbbyColors.Card.copy(alpha = 0.86f))
            .border(1.dp, Color.White.copy(alpha = 0.9f), shape)
            .clickable(interaction, ripple(color = AbbyColors.Yellow)) { }
            .padding(start = 16.dp, end = 14.dp, top = 16.dp, bottom = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(AbbyColors.IconWell, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(action.icon), contentDescription = null, tint = AbbyColors.Ink, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(30.dp).background(AbbyColors.SoftWell, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = AbbyColors.Ink, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            stringResource(action.title),
            maxLines = 1,
            softWrap = false,
            style = TextStyle(fontFamily = Serif, fontSize = 18.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.5).sp, color = AbbyColors.Ink),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            stringResource(action.subtitle),
            maxLines = 1,
            softWrap = false,
            style = TextStyle(fontSize = 13.sp, letterSpacing = (-0.1).sp, color = AbbyColors.Greige),
        )
    }
}

// ── Ask bar ─────────────────────────────────────────────────────────────────

@Composable
private fun AskBar(modifier: Modifier = Modifier) {
    // One canonical text state — future composer styles render this same state.
    val input = rememberTextFieldState()
    val hasText = input.text.isNotBlank()
    val shape = RoundedCornerShape(30.dp)
    val sendScale by animateFloatAsState(if (hasText) 1.06f else 1f, spring(0.45f, 400f), label = "send")
    Column(
        modifier
            .fillMaxWidth()
            .shadow(16.dp, shape, ambientColor = AbbyColors.Glow.copy(alpha = 0.5f), spotColor = AbbyColors.Glow.copy(alpha = 0.35f))
            .clip(shape)
            .background(AbbyColors.Card.copy(alpha = 0.92f))
            .border(1.dp, Color.White, shape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        BasicTextField(
            state = input,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            textStyle = TextStyle(fontSize = 17.sp, color = AbbyColors.Ink),
            cursorBrush = SolidColor(AbbyColors.YellowDeep),
            decorator = { inner ->
                Box {
                    if (input.text.isEmpty()) {
                        Text(stringResource(R.string.home_composer_placeholder), style = TextStyle(fontSize = 17.sp, color = AbbyColors.Greige))
                    }
                    inner()
                }
            },
        )
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(R.drawable.ic_plus, stringResource(R.string.cd_add))
            Spacer(Modifier.width(10.dp))
            RoundIcon(R.drawable.ic_clip, stringResource(R.string.cd_attach))
            Spacer(Modifier.weight(1f))
            RoundIcon(R.drawable.ic_mic, stringResource(R.string.cd_voice))
            Spacer(Modifier.width(12.dp))
            Box(
                Modifier
                    .graphicsLayer { scaleX = sendScale; scaleY = sendScale }
                    .size(52.dp)
                    .shadow(8.dp, CircleShape, ambientColor = AbbyColors.Yellow, spotColor = AbbyColors.Yellow)
                    .background(Color(0xFFFFC21A), CircleShape)
                    .clip(CircleShape)
                    .clickable { input.clearText() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_arrow_up), contentDescription = stringResource(R.string.cd_send), tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun RoundIcon(@DrawableRes icon: Int, label: String) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(AbbyColors.SoftWell.copy(alpha = 0.7f))
            .border(1.dp, Color.White, CircleShape)
            .clickable { },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = label, tint = AbbyColors.Ink.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
    }
}

// ── Bottom navigation ───────────────────────────────────────────────────────

@Composable
private fun BottomNav(modifier: Modifier = Modifier) {
    var selected by remember { mutableIntStateOf(0) }
    val shape = RoundedCornerShape(30.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(76.dp)
            .shadow(14.dp, shape, ambientColor = AbbyColors.Glow.copy(alpha = 0.4f), spotColor = AbbyColors.Glow.copy(alpha = 0.3f))
            .clip(shape)
            .background(AbbyColors.Card.copy(alpha = 0.9f))
            .border(1.dp, Color.White, shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tabs.forEachIndexed { i, tab ->
            if (i > 0) Box(Modifier.width(1.dp).height(30.dp).background(AbbyColors.Hairline))
            NavItem(tab, selected == i) { selected = i }
        }
    }
}

@Composable
private fun RowScope.NavItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val on by animateFloatAsState(if (selected) 1f else 0f, tween(350), label = "tab")
    val tint by animateColorAsState(if (selected) Color(0xFFFFB800) else Color(0xFF55504A), tween(350), label = "tint")
    Box(
        Modifier
            .weight(1f)
            .height(76.dp)
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // indicator line on top
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .graphicsLayer { alpha = on; scaleX = 0.4f + 0.6f * on }
                .width(42.dp)
                .height(2.5.dp)
                .background(Color(0xFFFFC21A), RoundedCornerShape(2.dp)),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painterResource(tab.icon),
                contentDescription = null, // the label below already says it
                tint = tint,
                modifier = Modifier.size(26.dp).graphicsLayer {
                    val s = 1f + 0.06f * on
                    scaleX = s; scaleY = s
                },
            )
            Spacer(Modifier.height(4.dp))
            Text(stringResource(tab.label), maxLines = 1, softWrap = false, style = TextStyle(fontSize = 12.sp, color = tint))
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier
                    .graphicsLayer { alpha = on; scaleX = 0.4f + 0.6f * on }
                    .width(46.dp)
                    .height(2.dp)
                    .background(Color(0xFFFFC21A), RoundedCornerShape(1.dp)),
            )
        }
    }
}
