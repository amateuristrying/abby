package com.abby.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import com.abby.app.ui.home.HomeScreen
import com.abby.app.ui.intro.IntroScreen
import com.abby.app.ui.login.LoginScreen
import com.abby.app.ui.theme.AbbyColors
import com.abby.app.ui.theme.AbbyTheme

private enum class Stage { Login, Intro, Home }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            AbbyTheme {
                var stage by rememberSaveable { mutableStateOf(Stage.Login) }
                Box(Modifier.fillMaxSize().background(AbbyColors.Background)) {
                    Crossfade(
                        targetState = stage,
                        animationSpec = tween(1100, easing = FastOutSlowInEasing),
                        label = "stage",
                    ) { s ->
                        when (s) {
                            // Real sign-in plugs in here later; for now both buttons continue.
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
        }
    }
}
