package com.abby.app.core.design.component

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.abby.app.core.design.theme.AbbyTheme

/** Short, plain-language notices ("Voice typing isn't available…"). */
@Composable
fun AbbySnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    val colors = AbbyTheme.colors
    SnackbarHost(state, modifier) { data ->
        Snackbar(
            snackbarData = data,
            shape = AbbyTheme.shapes.medium,
            containerColor = colors.textPrimary,
            contentColor = colors.background,
            actionColor = colors.accent,
        )
    }
}
