package com.abby.app.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.feature.home.HomeScreen
import com.abby.app.feature.onboarding.intro.IntroScreen
import com.abby.app.feature.onboarding.login.LoginScreen

private enum class Stage { Login, Intro, Home }

/**
 * App root. Temporary stage switcher — replaced by Navigation Compose in M1.2.
 */
@Composable
fun AbbyApp() {
    var stage by rememberSaveable { mutableStateOf(Stage.Login) }
    Box(Modifier.fillMaxSize().background(AbbyTheme.colors.background)) {
        Crossfade(
            targetState = stage,
            animationSpec = tween(1100, easing = FastOutSlowInEasing),
            label = "stage",
        ) { s ->
            when (s) {
                // Sign-in isn't connected yet (Phase 3); both buttons continue.
                Stage.Login -> LoginScreen(
                    onContinueWithGoogle = { stage = Stage.Intro },
                    onContinueWithEmail = { stage = Stage.Intro },
                )
                Stage.Intro -> IntroScreen(onFinished = { stage = Stage.Home })
                Stage.Home -> HomeScreen()
            }
        }
    }
}
