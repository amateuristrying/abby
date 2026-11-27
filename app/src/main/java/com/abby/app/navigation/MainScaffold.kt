package com.abby.app.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScaffold(onOpenSettings: () -> Unit, onOpenConversation: (String) -> Unit) {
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

    // The bar keeps its space (so the composer doesn't jump) but fades while
    // the keyboard covers it.
    val imeVisible = WindowInsets.isImeVisible
    val keyboard = animateFloatAsState(if (imeVisible) 1f else 0f, tween(if (motion.reduced) 0 else motion.short), label = "ime")

    val navItems = MainTab.entries.map { PillNavItem(it.icon, stringResource(it.label)) }
    val navLayer = Modifier.graphicsLayer {
        enter(navIn.value, riseDp = 24f, reduced = motion.reduced)
        alpha *= 1f - keyboard.value
    }
    val tabHost: @Composable (PaddingValues) -> Unit = { inner ->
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
                    onOpenConversation = onOpenConversation,
                )
            }
            composable<ConversationsTab> { ConversationsScreen(contentPadding = inner, onOpenConversation = onOpenConversation) }
            composable<MemoryTab> { MemoryScreen(contentPadding = inner) }
            composable<ActivityTab> { ActivityScreen(contentPadding = inner) }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        WarmBackdrop(Modifier.fillMaxSize())
        // Short and wide (a phone in landscape): the pill stands up as a side rail.
        val rail = maxHeight < 480.dp && maxWidth > maxHeight
        if (rail) {
            Row(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            ) {
                FloatingPillNav(
                    items = navItems,
                    selectedIndex = selected,
                    onSelect = { tabs.navigateToTab(MainTab.entries[it]) },
                    vertical = true,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Vertical))
                        .padding(start = AbbyTheme.spacing.sm, top = AbbyTheme.spacing.xs, bottom = AbbyTheme.spacing.xs)
                        .then(navLayer),
                )
                Box(Modifier.weight(1f)) { tabHost(WindowInsets.navigationBars.asPaddingValues()) }
            }
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0),
                bottomBar = {
                    FloatingPillNav(
                        items = navItems,
                        selectedIndex = selected,
                        onSelect = { tabs.navigateToTab(MainTab.entries[it]) },
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = AbbyTheme.spacing.screen)
                            .padding(bottom = AbbyTheme.spacing.sm)
                            .then(navLayer),
                    )
                },
            ) { inner -> tabHost(inner) }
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
