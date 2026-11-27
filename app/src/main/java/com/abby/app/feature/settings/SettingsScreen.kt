package com.abby.app.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abby.app.R
import com.abby.app.core.design.component.AbbyButton
import com.abby.app.core.design.component.AbbyButtonStyle
import com.abby.app.core.design.component.AbbyIconButton
import com.abby.app.core.design.component.AbbyTopBar
import com.abby.app.core.design.component.EmptyState
import com.abby.app.core.design.theme.AbbyTheme

/** Settings. Full controls arrive in M1.5; "Replay welcome" works now. */
@Composable
fun SettingsScreen(onBack: () -> Unit, onReplayWelcome: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(AbbyTheme.colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = AbbyTheme.spacing.screen),
    ) {
        Spacer(Modifier.height(AbbyTheme.spacing.sm))
        AbbyTopBar(
            title = stringResource(R.string.settings_title),
            navigationIcon = {
                AbbyIconButton(
                    icon = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.cd_back),
                    onClick = onBack,
                )
            },
        )
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            EmptyState(
                title = stringResource(R.string.settings_empty_title),
                body = stringResource(R.string.settings_empty_body),
            )
        }
        AbbyButton(
            text = stringResource(R.string.settings_replay_welcome),
            onClick = onReplayWelcome,
            style = AbbyButtonStyle.Secondary,
            modifier = Modifier.fillMaxWidth().padding(bottom = AbbyTheme.spacing.lg),
        )
    }
}
