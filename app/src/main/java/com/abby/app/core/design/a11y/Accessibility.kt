package com.abby.app.core.design.a11y

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.abby.app.core.design.theme.AbbyTheme

/** True while TalkBack (or another touch-exploration service) is on. Updates live. */
@Composable
fun rememberTouchExplorationEnabled(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager }
    var enabled by remember { mutableStateOf(manager.isTouchExplorationEnabled) }
    DisposableEffect(manager) {
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { enabled = it }
        manager.addTouchExplorationStateChangeListener(listener)
        enabled = manager.isTouchExplorationEnabled
        onDispose { manager.removeTouchExplorationStateChangeListener(listener) }
    }
    return enabled
}

/**
 * Use the calm, user-paced version of a sequence: no press-and-hold, no
 * timers, no movement. On when motion is reduced (Android or Abby's
 * setting) or when TalkBack is running.
 */
@Composable
fun rememberCalmMode(): Boolean {
    val touchExploration = rememberTouchExplorationEnabled()
    return AbbyTheme.motion.reduced || touchExploration
}
