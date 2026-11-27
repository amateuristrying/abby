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
import androidx.compose.runtime.remember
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
import com.abby.app.core.design.motion.enter
import com.abby.app.core.design.motion.seg
import com.abby.app.core.design.theme.AbbyColors
import com.abby.app.core.design.component.WarmBackdrop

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
    val clock = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        clock.animateTo(TOTAL, tween(TOTAL.toInt(), easing = LinearEasing))
        onFinished()
    }

    Box(Modifier.fillMaxSize()) {
        // The home screen's warm glow creeps in during the list, so the
        // hand-off to home feels like one continuous scene.
        WarmBackdrop(Modifier.fillMaxSize().graphicsLayer { alpha = seg(clock.value, 0f, TOTAL) })

        // ── "Hi, I'm Abby." ─────────────────────────────────────────────
        val name = stringResource(R.string.intro_name)
        val hello = stringResource(R.string.intro_hello, NAME_SLOT)
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = buildAnnotatedString {
                    // Style the name wherever the translation puts it.
                    val (before, after) = hello.split(NAME_SLOT, limit = 2).let { it[0] to it.getOrElse(1) { "" } }
                    append(before)
                    withStyle(SpanStyle(brush = AbbyColors.AbbyText)) { append(name) }
                    append(after)
                },
                modifier = Modifier.graphicsLayer {
                    val t = clock.value
                    if (t < HI_OUT) {
                        enter(seg(t, HI_IN, HI_IN_END), riseDp = 18f, blurDp = 14f)
                    } else {
                        // exit: drift up, blur, fade
                        enter(1f - seg(t, HI_OUT, HI_OUT_END), riseDp = -14f, blurDp = 14f)
                    }
                },
                style = TextStyle(
                    fontFamily = FontFamily.Serif,
                    fontSize = 46.sp,
                    letterSpacing = (-1).sp,
                    color = AbbyColors.Ink,
                    textAlign = TextAlign.Center,
                ),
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

@Composable
private fun PromptLine(text: String, lead: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .padding(top = 11.dp)
                .size(7.dp)
                .background(AbbyColors.Yellow, CircleShape),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = buildAnnotatedString {
                // Highlight "Hey Abby," when the prompt opens with it.
                if (text.startsWith(lead)) {
                    withStyle(SpanStyle(color = AbbyColors.YellowDeep, fontWeight = FontWeight.Medium)) {
                        append(lead)
                    }
                    append(text.substring(lead.length))
                } else {
                    append(text)
                }
            },
            style = TextStyle(
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                lineHeight = 29.sp,
                letterSpacing = (-0.3).sp,
                color = AbbyColors.Ink.copy(alpha = 0.78f),
            ),
        )
    }
}
