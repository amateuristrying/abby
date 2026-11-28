package com.abby.app.feature.onboarding.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.abby.app.R
import com.abby.app.core.design.component.CenteredScroll
import com.abby.app.core.design.a11y.rememberCalmMode
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import com.abby.app.core.design.motion.enter
import com.abby.app.core.design.motion.seg
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.core.design.component.WarmBackdrop
import com.abby.app.core.design.component.AbbyButton
import com.abby.app.core.design.component.AbbyButtonStyle
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Things people ask Abby — shown one after another, stopping at the fourth. */
private val Prompts = listOf(
    R.string.intro_prompt_1,
    R.string.intro_prompt_2,
    R.string.intro_prompt_3,
    R.string.intro_prompt_4,
)

/** Stand-in for the name, so it can be styled separately. */
private const val NAME_SLOT = "\u0000"

// Timeline (ms). Everything is driven by one clock so it stays perfectly in sync.
private const val HI_IN = 0f
private const val HI_IN_END = 1200f
private const val HI_OUT = 2900f
private const val HI_OUT_END = 3800f
private const val LIST_START = 4100f
private const val LINE_IN = 900f        // each line's fade-in
private const val LINE_STAGGER = 750f   // gap between line starts
private const val LIST_HOLD = 2600f     // all four on screen together
private const val LIST_OUT = 1000f
private val LIST_OUT_START = LIST_START + LINE_STAGGER * (Prompts.size - 1) + LINE_IN + LIST_HOLD
private val TOTAL = LIST_OUT_START + LIST_OUT + 200f

/**
 * "Hi, I'm Abby." → fades out → four example requests fade in one by one →
 * they hold → everything fades → [onFinished] (the home screen fades in).
 */
@Composable
fun IntroScreen(onFinished: () -> Unit) {
    // Reduced motion or TalkBack: one still, user-paced screen instead of a timed sequence.
    if (rememberCalmMode()) {
        CalmIntro(onFinished)
        return
    }
    TimedIntro(onFinished)
}

@Composable
private fun TimedIntro(onFinished: () -> Unit) {
    val colors = AbbyTheme.colors
    // The timeline position survives rotation, so turning the phone doesn't restart it.
    val position = rememberSaveable { mutableFloatStateOf(0f) }
    val clock = remember { Animatable(position.floatValue) }
    // Finish exactly once, whether the timeline ends or the user skips.
    var finished by remember { mutableStateOf(false) }
    val finish = {
        if (!finished) {
            finished = true
            onFinished()
        }
    }
    LaunchedEffect(Unit) {
        val remaining = (TOTAL - clock.value).toInt().coerceAtLeast(0)
        clock.animateTo(TOTAL, tween(remaining, easing = LinearEasing)) { position.floatValue = value }
        finish()
    }

    Box(Modifier.fillMaxSize()) {
        // The home screen's warm glow creeps in during the list, so the
        // hand-off to home feels like one continuous scene.
        WarmBackdrop(Modifier.fillMaxSize().graphicsLayer { alpha = seg(clock.value, 0f, TOTAL) })

        AbbyButton(
            text = stringResource(R.string.intro_skip),
            onClick = finish,
            style = AbbyButtonStyle.Quiet,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = AbbyTheme.spacing.xs, top = AbbyTheme.spacing.xs),
        )

        // ── "Hi, I'm Abby." ─────────────────────────────────────────────
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = helloText(),
                modifier = Modifier.graphicsLayer {
                    val t = clock.value
                    if (t < HI_OUT) {
                        enter(seg(t, HI_IN, HI_IN_END), riseDp = 18f, blurDp = 14f)
                    } else {
                        // exit: drift up, blur, fade
                        enter(1f - seg(t, HI_OUT, HI_OUT_END), riseDp = -14f, blurDp = 14f)
                    }
                },
                style = AbbyTheme.type.display,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
        }

        // ── The four requests ───────────────────────────────────────────
        Column(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    val out = seg(clock.value, LIST_OUT_START, LIST_OUT_START + LIST_OUT)
                    if (out > 0f) enter(1f - out, riseDp = -12f, blurDp = 10f)
                },
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Prompts.forEachIndexed { i, prompt ->
                val start = LIST_START + i * LINE_STAGGER
                PromptLine(
                    text = stringResource(prompt),
                    lead = stringResource(R.string.intro_prompt_lead),
                    modifier = Modifier.graphicsLayer {
                        enter(seg(clock.value, start, start + LINE_IN), riseDp = 14f, blurDp = 10f)
                    },
                )
            }
        }
    }
}

/** "Hi, I'm Abby." with the name in the yellow wordmark, wherever the translation puts it. */
@Composable
private fun helloText(): AnnotatedString {
    val name = stringResource(R.string.intro_name)
    val hello = stringResource(R.string.intro_hello, NAME_SLOT)
    val brush = AbbyTheme.colors.wordmark
    return buildAnnotatedString {
        val (before, after) = hello.split(NAME_SLOT, limit = 2).let { it[0] to it.getOrElse(1) { "" } }
        append(before)
        withStyle(SpanStyle(brush = brush)) { append(name) }
        append(after)
    }
}

/** Everything at once, nothing moving, and the user decides when to go on. */
@Composable
private fun CalmIntro(onFinished: () -> Unit) {
    val colors = AbbyTheme.colors
    val spacing = AbbyTheme.spacing
    var finished by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        WarmBackdrop(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            CenteredScroll(Modifier.weight(1f).padding(horizontal = 32.dp)) {
                Text(
                    text = helloText(),
                    style = AbbyTheme.type.display,
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(spacing.xl))
                Text(stringResource(R.string.intro_calm_lead), style = AbbyTheme.type.body, color = colors.textSecondary)
                Spacer(Modifier.height(spacing.md))
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Prompts.forEach { prompt ->
                        PromptLine(stringResource(prompt), stringResource(R.string.intro_prompt_lead))
                    }
                }
            }
            AbbyButton(
                text = stringResource(R.string.intro_continue),
                onClick = {
                    if (!finished) {
                        finished = true
                        onFinished()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.xl)
                    .padding(bottom = spacing.lg, top = spacing.sm),
            )
        }
    }
}

@Composable
private fun PromptLine(text: String, lead: String, modifier: Modifier = Modifier) {
    val colors = AbbyTheme.colors
    Row(modifier, verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .padding(top = 11.dp)
                .size(7.dp)
                .background(colors.accent, CircleShape),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = buildAnnotatedString {
                // Highlight "Hey Abby," when the prompt opens with it.
                if (text.startsWith(lead)) {
                    withStyle(SpanStyle(color = colors.accentText)) {
                        append(lead)
                    }
                    append(text.substring(lead.length))
                } else {
                    append(text)
                }
            },
            style = AbbyTheme.type.subhead,
            color = colors.textPrimary.copy(alpha = 0.82f),
        )
    }
}
