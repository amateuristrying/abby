package com.abby.app.feature.onboarding.login

import androidx.compose.ui.res.stringResource
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abby.app.R
import com.abby.app.core.design.motion.ambientFloat
import com.abby.app.core.design.a11y.rememberCalmMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.foundation.layout.statusBarsPadding
import com.abby.app.core.design.motion.EaseOutBack
import com.abby.app.core.design.motion.EaseOutCubic
import com.abby.app.core.design.motion.enter
import com.abby.app.core.design.motion.mix
import com.abby.app.core.design.motion.seg
import com.abby.app.core.design.component.AbbyButton
import com.abby.app.core.design.component.AbbyButtonStyle
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.core.design.theme.Inter
import androidx.compose.ui.res.painterResource
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** How long the finger has to stay down for the lens to reach the top. */
private const val HOLD_MILLIS = 1900

/** Length of the "lens collapses → bubbles burst → buttons rise" sequence. */
private const val REVEAL_MILLIS = 2200


/**
 * The Abby welcome / login screen.
 *
 * 1. Idle: splash line + a glass lens resting just below the screen.
 * 2. Press & hold: the lens rises, refracting a hidden yellow "Meet Abby".
 *    Let go early and it springs back down.
 * 3. Top reached: the lens collapses into a yellow orb, bubbles burst out,
 *    the headline lands and the sign-in buttons slide up.
 *
 * Skip (top right) and an accessibility action do the same as holding.
 * In calm mode (reduced motion or TalkBack) there's no hold at all: a
 * Continue button reveals the welcome, with nothing moving.
 *
 * Sign-in isn't connected yet (Phase 3); a line under the buttons says so.
 */
@Composable
fun LoginScreen(
    onContinueWithGoogle: () -> Unit,
    onContinueWithEmail: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val calm = rememberCalmMode()
    val reduced = AbbyTheme.motion.reduced
    val density = LocalDensity.current
    val colors = AbbyTheme.colors
    val type = AbbyTheme.type

    // Survives rotation: once revealed, the screen comes back revealed.
    var completed by rememberSaveable { mutableStateOf(false) }
    val done = if (completed) 1f else 0f
    val intro = remember { Animatable(done) }    // first fade-in of the splash
    val presence = remember { Animatable(done) } // lens lifted off its resting spot
    val hold = remember { Animatable(done) }     // 0 → 1 press-and-hold progress
    val reveal = remember { Animatable(done) }   // 0 → 1 final sequence

    LaunchedEffect(Unit) {
        if (reduced) intro.snapTo(1f) else intro.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
    }

    /** Skip, Continue and the accessibility action: reveal without holding. */
    val revealNow: () -> Unit = {
        if (!completed) {
            completed = true
            scope.launch {
                if (reduced) {
                    presence.snapTo(1f); hold.snapTo(1f); reveal.snapTo(1f)
                } else {
                    launch { presence.animateTo(1f, tween(350)) }
                    hold.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
                    reveal.animateTo(1f, tween(REVEAL_MILLIS, easing = LinearEasing))
                }
            }
        }
    }
    val continueLabel = stringResource(R.string.login_continue)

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
    // Ambient breathing and bubble drift freeze under reduced motion.
    val breathe = ambient.ambientFloat(
        from = 0f, to = 1f,
        spec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        reduced = reduced, restValue = 0.5f, label = "breathe",
    )
    val drift = ambient.ambientFloat(
        from = 0f, to = (2 * PI).toFloat(),
        spec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        reduced = reduced, label = "drift",
    )

    val lensShader = remember { if (Build.VERSION.SDK_INT >= 33) LensShader() else null }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .semantics {
                if (!completed) customActions = listOf(CustomAccessibilityAction(continueLabel) { revealNow(); true })
            }
            .pointerInput(completed, calm) {
                if (completed || calm) return@pointerInput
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
        // Landscape: the lens plays on a portrait-proportioned stage, then the
        // orb + headline settle on the left and the buttons sit on the right.
        val landscape = w > h
        val stage = if (landscape) min(w, h * 0.62f) else w
        val lensBasePx = stage * 0.62f
        val lensBaseDp = with(density) { lensBasePx.toDp() }
        val orbPx = with(density) { 76.dp.toPx() }
        val orbX = if (landscape) w * 0.3f else w / 2f
        val orbY = if (landscape) h * 0.34f else h * 0.36f

        /** Where the lens is and how big, for the current animation values. */
        fun lensFrame(): LensFrame {
            val p = FastOutSlowInEasing.transform(hold.value)
            val pres = presence.value
            val collapse = EaseOutBack.transform(seg(reveal.value, 0f, 0.36f))
            val restY = h + stage * 0.16f
            val holdY = mix(h * 0.86f, h * 0.48f, p)
            val holdD = mix(stage * 0.86f, stage * 0.62f, p)
            val x = mix(w / 2f, orbX, collapse)
            val y = mix(mix(restY, holdY, pres), orbY, collapse)
            val d = mix(holdD, orbPx, collapse)
            val settle = seg(reveal.value, 0.4f, 0.6f)
            val pulse = 1f + 0.035f * breathe.value * settle
            return LensFrame(x, y, d * pulse, p, pres, collapse)
        }

        // ── 1. Splash line ────────────────────────────────────────────────
        Text(
            text = stringResource(R.string.login_splash),
            modifier = Modifier
                // Faded out once revealed: hide it from TalkBack too.
                .then(if (completed) Modifier.clearAndSetSemantics {} else Modifier)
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
            style = type.subhead,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )

        // ── 2. How to go on: hold (with Skip), or Continue in calm mode ───
        if (!completed) {
            if (calm) {
                AbbyButton(
                    text = continueLabel,
                    onClick = revealNow,
                    style = AbbyButtonStyle.Primary,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = AbbyTheme.spacing.xl)
                        .padding(bottom = AbbyTheme.spacing.lg)
                        .graphicsLayer { alpha = intro.value },
                )
            } else {
                Text(
                    text = stringResource(R.string.login_press_and_hold),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 36.dp)
                        .graphicsLayer {
                            alpha = intro.value * (1f - presence.value).coerceIn(0f, 1f) *
                                (0.45f + 0.4f * breathe.value)
                        },
                    style = type.labelSmall.copy(letterSpacing = 0.4.sp),
                    color = colors.textTertiary,
                )
                AbbyButton(
                    text = stringResource(R.string.intro_skip),
                    onClick = revealNow,
                    style = AbbyButtonStyle.Quiet,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(end = AbbyTheme.spacing.xs, top = AbbyTheme.spacing.xs)
                        .graphicsLayer { alpha = intro.value * (1f - presence.value).coerceIn(0f, 1f) },
                )
            }
        }

        // ── 3. Bubbles bursting from the orb ──────────────────────────────
        Bubbles(
            reveal = { reveal.value },
            drift = drift,
            origin = Offset(orbX, orbY),
            spread = stage,
        )

        // ── 4. The lens / orb ─────────────────────────────────────────────
        Box(
            Modifier
                .size(lensBaseDp)
                // Decorative: the headline below is what TalkBack reads.
                .clearAndSetSemantics {}
                .graphicsLayer {
                    val f = lensFrame()
                    translationX = f.cx - lensBasePx / 2f
                    translationY = f.cy - lensBasePx / 2f
                    val s = f.diameter / lensBasePx
                    scaleX = s; scaleY = s
                    // Calm mode has no hold, so no resting lens to lift: it appears as the orb.
                    alpha = if (calm && !completed) 0f else intro.value
                },
        ) {
            // Glass body, drop shadow, and the orb colour it turns into.
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind { drawLensBody(lensFrame(), dark = colors.isDark) },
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
                    text = stringResource(R.string.login_lens_text),
                    modifier = Modifier.graphicsLayer {
                        val p = lensFrame().progress
                        translationY = (1f - p) * lensBasePx * 0.3f
                        val s = mix(0.78f, 1.04f, p)
                        scaleX = s; scaleY = s
                    },
                    style = TextStyle(
                        fontFamily = Inter,
                        brush = colors.wordmark,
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
                // Centred under the orb: full width in portrait, the left 60% in landscape.
                .width(with(density) { (orbX * 2f).toDp() })
                // Invisible until revealed, so not readable until then either.
                .then(if (completed) Modifier else Modifier.clearAndSetSemantics {})
                .offset { IntOffset(0, (orbY + orbPx / 2f + 34.dp.toPx()).roundToInt()) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.login_headline),
                modifier = Modifier.semantics { heading() }.graphicsLayer { enter(seg(reveal.value, 0.28f, 0.62f), 26f) },
                style = type.display.copy(brush = colors.wordmark),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.login_subtitle),
                modifier = Modifier.graphicsLayer { enter(seg(reveal.value, 0.4f, 0.76f), 20f) },
                style = type.subhead,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }

        // ── 6. Sign-in buttons (only exist once revealed, so they never
        //       swallow the press-and-hold) ───────────────────────────────
        if (completed) {
            Column(
                if (landscape) {
                    Modifier
                        .align(Alignment.CenterEnd)
                        .width(with(density) { (w * 0.4f).toDp() })
                        .navigationBarsPadding()
                        .padding(end = AbbyTheme.spacing.xl)
                } else {
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = AbbyTheme.spacing.xl)
                        .padding(bottom = AbbyTheme.spacing.lg)
                },
                verticalArrangement = Arrangement.spacedBy(AbbyTheme.spacing.sm),
            ) {
                AbbyButton(
                    text = stringResource(R.string.login_continue_google),
                    onClick = onContinueWithGoogle,
                    style = AbbyButtonStyle.Secondary,
                    leadingIcon = painterResource(R.drawable.ic_google),
                    iconTint = Color.Unspecified,
                    modifier = Modifier.fillMaxWidth().riseIn { seg(reveal.value, 0.52f, 0.86f) },
                )
                AbbyButton(
                    text = stringResource(R.string.login_continue_email),
                    onClick = onContinueWithEmail,
                    style = AbbyButtonStyle.Primary,
                    leadingIcon = painterResource(R.drawable.ic_mail),
                    modifier = Modifier.fillMaxWidth().riseIn { seg(reveal.value, 0.6f, 0.96f) },
                )
                // Honest about the preview: neither button signs you in yet.
                Text(
                    text = stringResource(R.string.login_not_connected),
                    style = type.bodySmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().riseIn { seg(reveal.value, 0.68f, 1f) },
                )
            }
        }
    }
}

/** Slide up from below and fade in, driven by [progress] 0 → 1. */
private fun Modifier.riseIn(progress: () -> Float) = graphicsLayer {
    val e = EaseOutCubic.transform(progress())
    alpha = e
    translationY = (1f - e) * 70.dp.toPx()
}
