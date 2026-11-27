package com.abby.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.feature.conversation.ConversationScreen
import com.abby.app.feature.onboarding.intro.IntroScreen
import com.abby.app.feature.onboarding.login.LoginScreen
import com.abby.app.feature.settings.LicencesScreen
import com.abby.app.feature.settings.SettingsScreen

/**
 * Root navigation.
 *
 * OnboardingGraph (Login → Intro) ──▶ Main (tabs) ──▶ Settings
 *                                              └──▶ Conversation(id)
 *
 * The splash screen stays up while [AppViewModel] reads whether onboarding
 * is done, so the right first screen appears with no flash.
 */
@Composable
fun AbbyApp(appViewModel: AppViewModel) {
    val start by appViewModel.start.collectAsStateWithLifecycle()
    val background = AbbyTheme.colors.background
    if (start == AppStart.Loading) {
        Box(Modifier.fillMaxSize().background(background))
        return
    }

    val nav = rememberNavController()
    val motion = AbbyTheme.motion
    val scene = if (motion.reduced) 0 else motion.scene
    val push = if (motion.reduced) 0 else motion.long

    NavHost(
        navController = nav,
        startDestination = if (start == AppStart.Main) MainRoute else OnboardingGraph,
        modifier = Modifier.fillMaxSize().background(background),
        enterTransition = { fadeIn(tween(scene, easing = FastOutSlowInEasing)) },
        exitTransition = { fadeOut(tween(scene, easing = FastOutSlowInEasing)) },
        popEnterTransition = { fadeIn(tween(push)) },
        popExitTransition = { fadeOut(tween(push)) },
    ) {
        navigation<OnboardingGraph>(startDestination = LoginRoute) {
            composable<LoginRoute> {
                LoginScreen(
                    // Sign-in isn't connected yet (Phase 3); both buttons continue.
                    onContinueWithGoogle = { nav.navigate(IntroRoute) },
                    onContinueWithEmail = { nav.navigate(IntroRoute) },
                )
            }
            composable<IntroRoute> {
                IntroScreen(
                    onFinished = {
                        appViewModel.onOnboardingFinished()
                        nav.navigate(MainRoute) {
                            popUpTo(OnboardingGraph) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        composable<MainRoute> {
            MainScaffold(
                onOpenSettings = { nav.navigate(SettingsRoute) { launchSingleTop = true } },
                onOpenConversation = { id -> nav.navigate(ConversationRoute(id)) { launchSingleTop = true } },
            )
        }

        composable<ConversationRoute>(
            enterTransition = { pushIn(push) },
            exitTransition = { fadeOut(tween(push)) },
            popExitTransition = { pushOut(push) },
        ) {
            ConversationScreen(onBack = { nav.popBackStack() })
        }

        composable<SettingsRoute>(
            enterTransition = { pushIn(push) },
            exitTransition = { fadeOut(tween(push)) },
            popExitTransition = { pushOut(push) },
        ) {
            SettingsScreen(
                onBack = { nav.popBackStack() },
                onOpenLicences = { nav.navigate(LicencesRoute) { launchSingleTop = true } },
                onReplayWelcome = {
                    appViewModel.onReplayOnboarding()
                    nav.navigate(OnboardingGraph) {
                        popUpTo(nav.graph.id) { inclusive = true }
                    }
                },
            )
        }

        composable<LicencesRoute>(
            enterTransition = { pushIn(push) },
            exitTransition = { fadeOut(tween(push)) },
            popExitTransition = { pushOut(push) },
        ) {
            LicencesScreen(onBack = { nav.popBackStack() })
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.pushIn(ms: Int): EnterTransition =
    if (ms == 0) EnterTransition.None
    else slideInHorizontally(tween(ms, easing = FastOutSlowInEasing)) { it / 4 } + fadeIn(tween(ms))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.pushOut(ms: Int): ExitTransition =
    if (ms == 0) ExitTransition.None
    else slideOutHorizontally(tween(ms, easing = FastOutSlowInEasing)) { it / 4 } + fadeOut(tween(ms))
