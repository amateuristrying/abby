package com.abby.app.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abby.app.core.design.component.FloatingPillNav
import com.abby.app.core.design.component.PillNavItem
import com.abby.app.core.design.component.WarmBackdrop
import com.abby.app.core.design.motion.enter
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.feature.activity.ActivityScreen
import com.abby.app.feature.conversations.ConversationsScreen
import com.abby.app.feature.home.HomeScreen
import com.abby.app.feature.memory.MemoryScreen

/**
 * The four main tabs under one floating pill nav, sharing a warm backdrop.
 * Back from any tab returns to Home; back from Home leaves the app.
 */
@Composable
fun MainScaffold(onOpenSettings: () -> Unit) {
    val tabs = rememberNavController()
    val entry by tabs.currentBackStackEntryAsState()
    val selected = MainTab.entries.indexOfFirst { tab ->
        entry?.destination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    }.coerceAtLeast(0)

    val motion = AbbyTheme.motion
    val fade = if (motion.reduced) 0 else motion.medium

    // The bar rises in once, after Home has started its own entrance.
    var navShown by rememberSaveable { mutableStateOf(motion.reduced) }
    val navIn = remember { Animatable(if (navShown) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!navShown) {
            navIn.animateTo(1f, tween(900, delayMillis = 1900))
            navShown = true
        }
    }

    Box(Modifier.fillMaxSize()) {
        WarmBackdrop(Modifier.fillMaxSize())
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                FloatingPillNav(
                    items = MainTab.entries.map { PillNavItem(it.icon, stringResource(it.label)) },
                    selectedIndex = selected,
                    onSelect = { tabs.navigateToTab(MainTab.entries[it]) },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = AbbyTheme.spacing.screen)
                        .padding(bottom = AbbyTheme.spacing.sm)
                        .graphicsLayer { enter(navIn.value, riseDp = 24f, reduced = motion.reduced) },
                )
            },
        ) { inner ->
            NavHost(
                navController = tabs,
                startDestination = HomeTab,
                modifier = Modifier.fillMaxSize(),
                enterTransition = { fadeIn(tween(fade)) },
                exitTransition = { fadeOut(tween(fade)) },
            ) {
                composable<HomeTab> {
                    HomeScreen(
                        contentPadding = inner,
                        onOpenNotifications = { tabs.navigateToTab(MainTab.Activity) },
                        onOpenProfile = onOpenSettings,
                    )
                }
                composable<ConversationsTab> { ConversationsScreen(contentPadding = inner) }
                composable<MemoryTab> { MemoryScreen(contentPadding = inner) }
                composable<ActivityTab> { ActivityScreen(contentPadding = inner) }
            }
        }
    }
}

/** Standard bottom-nav behaviour: one copy of each tab, state kept per tab. */
private fun NavController.navigateToTab(tab: MainTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
