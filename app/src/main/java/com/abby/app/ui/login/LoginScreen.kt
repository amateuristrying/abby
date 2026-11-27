package com.abby.app.ui.login

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abby.app.R
import com.abby.app.ui.EaseOutBack
import com.abby.app.ui.EaseOutCubic
import com.abby.app.ui.enter
import com.abby.app.ui.mix
import com.abby.app.ui.seg
import com.abby.app.ui.theme.AbbyColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** How long the finger has to stay down for the lens to reach the top. */
private const val HOLD_MILLIS = 1900

/** Length of the "lens collapses → bubbles burst → buttons rise" sequence. */
private const val REVEAL_MILLIS = 2200

private const val SPLASH_TEXT = "A new era of\ncoliving amongst\nartificial intelligence."
private const val HEADLINE = "Meet Abby."
private const val SUBTITLE = "Coliving, reimagined\nwith artificial intelligence."

/**
 * The Abby welcome / login screen.
 *
 * 1. Idle: splash line + a glass lens resting just below the screen.
 * 2. Press & hold: the lens rises, refracting a hidden yellow "Meet Abby".
 *    Let go early and it springs back down.
 * 3. Top reached: the lens collapses into a yellow orb, bubbles burst out,
 *    the headline lands and the sign-in buttons slide up.
 */
@Composable
fun LoginScreen(
    onContinueWithGoogle: () -> Unit,
    onContinueWithEmail: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val density = LocalDensity.current

    val intro = remember { Animatable(0f) }    // first fade-in of the splash
    val presence = remember { Animatable(0f) } // lens lifted off its resting spot
    val hold = remember { Animatable(0f) }     // 0 → 1 press-and-hold progress
    val reveal = remember { Animatable(0f) }   // 0 → 1 final sequence
    var completed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { intro.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }

    // Small haptic ticks while climbing, like a dial clicking into place.
    LaunchedEffect(Unit) {
        var last = 0
        snapshotFlow { (hold.value * 6).toInt() }.distinctUntilChanged().collect { step ->
            if (step > last && step in 1..5 && !completed) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
            last = step
        }
    }

    val ambient = rememberInfiniteTransition(label = "ambient")
    val breathe = ambient.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe",
    )
    val drift = ambient.animateFloat(
        initialValue = 0f, targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "drift",
    )

    val lensShader = remember { if (Build.VERSION.SDK_INT >= 33) LensShader() else null }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(AbbyColors.Background)
            .pointerInput(completed) {
                if (completed) return@pointerInput
                detectTapGestures(onPress = {
                    val climb = scope.launch {
                        launch { presence.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 180f)) }
                        val remaining = ((1f - hold.value) * HOLD_MILLIS).roundToInt().coerceAtLeast(1)
                        hold.animateTo(1f, tween(remaining, easing = LinearEasing))
                        // Reached the top.
                        completed = true
                        view.performHapticFeedback(
                            if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM
                            else HapticFeedbackConstants.LONG_PRESS,
                        )
                        reveal.animateTo(1f, tween(REVEAL_MILLIS, easing = LinearEasing))
                    }
                    tryAwaitRelease()
                    if (!completed) {
                        climb.cancel()
                        scope.launch {
                            launch { hold.animateTo(0f, spring(dampingRatio = 0.82f, stiffness = 260f)) }
                            presence.animateTo(0f, spring(dampingRatio = 0.9f, stiffness = 160f))
                        }
                    }
                })
            },
    ) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val lensBasePx = w * 0.62f
        val lensBaseDp = with(density) { lensBasePx.toDp() }
        val orbPx = with(density) { 76.dp.toPx() }
        val orbY = h * 0.36f

        /** Where the lens is and how big, for the current animation values. */
        fun lensFrame(): LensFrame {
            val p = FastOutSlowInEasing.transform(hold.value)
            val pres = presence.value
            val collapse = EaseOutBack.transform(seg(reveal.value, 0f, 0.36f))
            val restY = h + w * 0.16f
            val holdY = mix(h * 0.86f, h * 0.48f, p)
            val holdD = mix(w * 0.86f, w * 0.62f, p)
            val y = mix(mix(restY, holdY, pres), orbY, collapse)
            val d = mix(holdD, orbPx, collapse)
            val settle = seg(reveal.value, 0.4f, 0.6f)
            val pulse = 1f + 0.035f * breathe.value * settle
            return LensFrame(w / 2f, y, d * pulse, p, pres, collapse)
        }

        // ── 1. Splash line ────────────────────────────────────────────────
        Text(
            text = SPLASH_TEXT,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-24).dp)
                .graphicsLayer {
                    val p = hold.value
                    val fade = 1f - seg(p, 0f, 0.45f)
                    val i = intro.value
                    alpha = fade * i
                    translationY = (1f - i) * 16.dp.toPx() - p * 40.dp.toPx()
                    val s = 1f - 0.05f * p
                    scaleX = s; scaleY = s
                    val blur = p * 18.dp.toPx() + (1f - i) * 8.dp.toPx()
                    renderEffect = if (blur > 0.5f) BlurEffect(blur, blur) else null
                },
            style = TextStyle(
                fontSize = 23.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.3).sp,
                color = AbbyColors.Muted,
                textAlign = TextAlign.Center,
            ),
        )

        // ── 2. "Press and hold" hint ──────────────────────────────────────
        Text(
            text = "Press and hold",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 36.dp)
                .graphicsLayer {
                    alpha = intro.value * (1f - presence.value).coerceIn(0f, 1f) *
                        (0.45f + 0.4f * breathe.value)
                },
            style = TextStyle(fontSize = 13.sp, letterSpacing = 0.4.sp, color = AbbyColors.Subtle),
        )

        // ── 3. Bubbles bursting from the orb ──────────────────────────────
        Bubbles(
            reveal = { reveal.value },
            drift = drift,
            origin = Offset(w / 2f, orbY),
            spread = w,
        )

        // ── 4. The lens / orb ─────────────────────────────────────────────
        Box(
            Modifier
                .size(lensBaseDp)
                .graphicsLayer {
                    val f = lensFrame()
                    translationX = f.cx - lensBasePx / 2f
                    translationY = f.cy - lensBasePx / 2f
                    val s = f.diameter / lensBasePx
                    scaleX = s; scaleY = s
                    alpha = intro.value
                },
        ) {
            // Glass body, drop shadow, and the orb colour it turns into.
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind { drawLensBody(lensFrame()) },
            )
            // Hidden "Meet Abby" seen through the lens, refracted.
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val f = lensFrame()
                        clip = true
                        shape = CircleShape
                        alpha = 1f - seg(f.collapse, 0f, 0.35f)
                        if (lensShader != null && Build.VERSION.SDK_INT >= 33) {
                            renderEffect = lensShader.effect(
                                width = size.width,
                                height = size.height,
                                strength = mix(0.62f, 0.2f, f.progress),
                                aberration = mix(4f, 1f, f.progress) * density.density,
                            )
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Meet Abby",
                    modifier = Modifier.graphicsLayer {
                        val p = lensFrame().progress
                        translationY = (1f - p) * lensBasePx * 0.3f
                        val s = mix(0.78f, 1.04f, p)
                        scaleX = s; scaleY = s
                    },
                    style = TextStyle(
                        brush = AbbyColors.AbbyText,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.2).sp,
                    ),
                )
            }
            // Coloured glow pooling at the bottom edge of the glass.
            Canvas(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val f = lensFrame()
                        alpha = f.presence.coerceIn(0f, 1f) * (1f - 0.6f * f.progress) *
                            (1f - f.collapse.coerceIn(0f, 1f))
                    }
                    .blur(14.dp, BlurredEdgeTreatment.Unbounded),
            ) { drawGlow() }
            // Crisp rim + specular highlights.
            Canvas(Modifier.fillMaxSize()) { drawLensRim(lensFrame()) }
        }

        // ── 5. Headline ───────────────────────────────────────────────────
        Column(
            Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, (orbY + orbPx / 2f + 34.dp.toPx()).roundToInt()) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = HEADLINE,
                modifier = Modifier.graphicsLayer { enter(seg(reveal.value, 0.28f, 0.62f), 26f) },
                style = TextStyle(
                    brush = AbbyColors.AbbyText,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.4).sp,
                ),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = SUBTITLE,
                modifier = Modifier.graphicsLayer { enter(seg(reveal.value, 0.4f, 0.76f), 20f) },
                style = TextStyle(
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.3).sp,
                    color = AbbyColors.Muted,
                    textAlign = TextAlign.Center,
                ),
            )
        }

        // ── 6. Sign-in buttons (only exist once revealed, so they never
        //       swallow the press-and-hold) ───────────────────────────────
        if (completed) {
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AbbyButton(
                    label = "Continue with Google",
                    icon = R.drawable.ic_google,
                    container = Color.White,
                    border = AbbyColors.Hairline,
                    progress = { seg(reveal.value, 0.52f, 0.86f) },
                    onClick = onContinueWithGoogle,
                )
                AbbyButton(
                    label = "Continue with email",
                    icon = R.drawable.ic_mail,
                    container = AbbyColors.Yellow,
                    border = null,
                    progress = { seg(reveal.value, 0.6f, 0.96f) },
                    onClick = onContinueWithEmail,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Lens drawing
// ─────────────────────────────────────────────────────────────────────────────

private class LensFrame(
    val cx: Float,
    val cy: Float,
    val diameter: Float,
    /** Eased hold progress, 0 → 1. */
    val progress: Float,
    val presence: Float,
    /** 0 = glass lens, 1 = yellow orb (can overshoot while springing). */
    val collapse: Float,
)

private fun DrawScope.drawLensBody(f: LensFrame) {
    val r = size.minDimension / 2f
    val orb = f.collapse.coerceIn(0f, 1f)

    // Warm halo once it's an orb.
    if (orb > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                0f to AbbyColors.Yellow.copy(alpha = 0.45f * orb),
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
            listOf(Color.White, Color(0xFFFFFCF0), Color(0xFFFFF7DD)),
            center = center - Offset(r * 0.3f, r * 0.35f),
            radius = r * 1.5f,
        ),
        radius = r,
    )
    // Orb.
    if (orb > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF8D6), AbbyColors.YellowBright, AbbyColors.YellowDeep),
                center = center - Offset(r * 0.35f, r * 0.45f),
                radius = r * 1.7f,
            ),
            radius = r,
            alpha = orb,
        )
    }
}

private fun DrawScope.drawGlow() {
    val r = size.minDimension / 2f
    val inset = r * 0.14f
    drawArc(
        brush = Brush.sweepGradient(
            listOf(
                AbbyColors.YellowPale,
                AbbyColors.Yellow,
                Color(0xFFFFA000),
                AbbyColors.Yellow,
                AbbyColors.YellowPale,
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

private fun DrawScope.drawLensRim(f: LensFrame) {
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
            listOf(AbbyColors.Yellow, Color(0xFFFFB000), AbbyColors.Yellow),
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

// ─────────────────────────────────────────────────────────────────────────────
// Bubbles
// ─────────────────────────────────────────────────────────────────────────────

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
private fun Bubbles(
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

// ─────────────────────────────────────────────────────────────────────────────
// Buttons
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AbbyButton(
    label: String,
    @DrawableRes icon: Int,
    container: Color,
    border: Color?,
    progress: () -> Float,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 700f),
        label = "press",
    )
    val shape = RoundedCornerShape(50)
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer {
                val e = EaseOutCubic.transform(progress())
                alpha = e
                translationY = (1f - e) * 70.dp.toPx()
                scaleX = pressScale; scaleY = pressScale
            }
            .clip(shape)
            .background(container)
            .then(if (border != null) Modifier.border(1.dp, border, shape) else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = AbbyColors.Ink),
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.1).sp,
                color = AbbyColors.Ink,
            ),
        )
    }
}
