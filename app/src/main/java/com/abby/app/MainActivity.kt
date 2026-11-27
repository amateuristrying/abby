package com.abby.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abby.app.core.design.motion.rememberSystemReducedMotion
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.domain.model.AppearanceSettings
import com.abby.app.domain.model.ThemeMode
import com.abby.app.navigation.AbbyApp
import com.abby.app.navigation.AppStart
import com.abby.app.navigation.AppViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Native splash; held until we know where to start and how the app should look.
        installSplashScreen().setKeepOnScreenCondition {
            appViewModel.start.value == AppStart.Loading || appViewModel.appearance.value == null
        }
        super.onCreate(savedInstanceState)
        setContent {
            val appearance by appViewModel.appearance.collectAsStateWithLifecycle()
            val settings = appearance ?: AppearanceSettings()
            val dark = when (settings.theme) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            // Transparent bars whose icons follow the app's theme (which may differ from the system's).
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            AbbyTheme(darkTheme = dark, reducedMotion = rememberSystemReducedMotion() || settings.reduceMotion) {
                AbbyApp(appViewModel)
            }
        }
    }
}
