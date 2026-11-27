package com.abby.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.abby.app.core.design.theme.AbbyTheme
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.abby.app.navigation.AbbyApp
import com.abby.app.navigation.AppStart
import com.abby.app.navigation.AppViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Native splash; held until we know whether to show onboarding or home.
        installSplashScreen().setKeepOnScreenCondition { appViewModel.start.value == AppStart.Loading }
        // Transparent bars; icons flip between dark and light with the system theme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            AbbyTheme {
                AbbyApp(appViewModel)
            }
        }
    }
}
