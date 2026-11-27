package com.abby.app.feature.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abby.app.BuildConfig
import com.abby.app.R
import com.abby.app.core.design.component.AbbyConfirmDialog
import com.abby.app.core.design.component.AbbyIconButton
import com.abby.app.core.design.component.AbbySurface
import com.abby.app.core.design.component.AbbyTopBar
import com.abby.app.core.design.motion.rememberSystemReducedMotion
import com.abby.app.core.design.theme.AbbyElevation
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.domain.model.ThemeMode

/** Settings: real controls only. Features that don't exist yet are listed, not faked. */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onReplayWelcome: () -> Unit,
    onOpenLicences: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = AbbyTheme.spacing
    val systemReducesMotion = rememberSystemReducedMotion()
    var confirmDeleteAll by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(AbbyTheme.colors.canvas)
            .statusBarsPadding(),
    ) {
        AbbyTopBar(
            title = stringResource(R.string.settings_title),
            modifier = Modifier.padding(horizontal = spacing.xs).padding(top = spacing.sm),
            navigationIcon = {
                AbbyIconButton(painterResource(R.drawable.ic_back), stringResource(R.string.cd_back), onClick = onBack)
            },
        )
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = spacing.screen)
                .padding(bottom = spacing.xxl),
        ) {
            Section(stringResource(R.string.settings_section_appearance)) {
                Column(Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text(stringResource(R.string.settings_theme), style = AbbyTheme.type.label, color = AbbyTheme.colors.textPrimary)
                    ThemePicker(state.appearance.theme, viewModel::setTheme)
                }
                Divider()
                SwitchRow(
                    title = stringResource(R.string.settings_reduce_motion),
                    body = stringResource(
                        if (systemReducesMotion) R.string.settings_reduce_motion_system else R.string.settings_reduce_motion_body,
                    ),
                    checked = systemReducesMotion || state.appearance.reduceMotion,
                    enabled = !systemReducesMotion,
                    onCheckedChange = viewModel::setReduceMotion,
                )
            }
            Section(stringResource(R.string.settings_section_chats)) {
                ActionRow(
                    title = stringResource(R.string.settings_delete_all),
                    body = if (state.chatCount == 0) stringResource(R.string.settings_delete_all_none)
                    else pluralStringResource(R.plurals.settings_delete_all_body, state.chatCount, state.chatCount),
                    destructive = true,
                    enabled = state.chatCount > 0,
                    onClick = { confirmDeleteAll = true },
                )
                Divider()
                ActionRow(
                    title = stringResource(R.string.settings_replay_welcome),
                    body = stringResource(R.string.settings_replay_welcome_body),
                    onClick = onReplayWelcome,
                )
            }
            Section(stringResource(R.string.settings_section_later)) {
                Text(
                    stringResource(R.string.settings_later_body),
                    style = AbbyTheme.type.bodySmall,
                    color = AbbyTheme.colors.textSecondary,
                    modifier = Modifier.padding(start = spacing.md, end = spacing.md, top = spacing.md),
                )
                listOf(
                    R.string.settings_later_account,
                    R.string.settings_later_ai,
                    R.string.settings_later_memory,
                    R.string.settings_later_notifications,
                    R.string.settings_later_privacy,
                ).forEach { InfoRow(stringResource(it)) }
                Spacer(Modifier.height(spacing.xs))
            }
            Section(stringResource(R.string.settings_section_about)) {
                ValueRow(stringResource(R.string.settings_version), stringResource(R.string.settings_version_value, BuildConfig.VERSION_NAME))
                Divider()
                ActionRow(title = stringResource(R.string.settings_licences), onClick = onOpenLicences)
            }
        }
    }

    if (confirmDeleteAll) {
        AbbyConfirmDialog(
            title = stringResource(R.string.conversations_delete_all_title),
            body = stringResource(R.string.conversations_delete_all_body),
            confirmLabel = stringResource(R.string.action_delete),
            cancelLabel = stringResource(R.string.action_cancel),
            onConfirm = {
                viewModel.deleteAllChats()
                confirmDeleteAll = false
            },
            onDismiss = { confirmDeleteAll = false },
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(
        title,
        style = AbbyTheme.type.label,
        color = AbbyTheme.colors.textSecondary,
        modifier = Modifier
            .padding(start = AbbyTheme.spacing.xs, top = AbbyTheme.spacing.xl, bottom = AbbyTheme.spacing.xs)
            .semantics { heading() },
    )
    AbbySurface(modifier = Modifier.fillMaxWidth(), elevation = AbbyElevation.Low, role = null) {
        Column(content = content)
    }
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = AbbyTheme.spacing.md)
            .height(1.dp)
            .background(AbbyTheme.colors.border),
    )
}

/** System / Light / Dark as one row of radio buttons. */
@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val colors = AbbyTheme.colors
    val labels = mapOf(
        ThemeMode.System to stringResource(R.string.settings_theme_system),
        ThemeMode.Light to stringResource(R.string.settings_theme_light),
        ThemeMode.Dark to stringResource(R.string.settings_theme_dark),
    )
    val minLabel = with(LocalDensity.current) { 11.dp.toSp() }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(AbbyTheme.shapes.pill)
            .background(colors.surfaceSunken)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ThemeMode.entries.forEach { mode ->
            val isSelected = mode == selected
            val background by animateColorAsState(if (isSelected) colors.accent else colors.surfaceSunken, label = "theme")
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(AbbyTheme.shapes.pill)
                    .background(background)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(mode) }),
                contentAlignment = Alignment.Center,
            ) {
                // One line, shrinking at large font sizes rather than breaking the word.
                val style = AbbyTheme.type.label
                val textColor = if (isSelected) colors.onAccent else colors.textPrimary
                BasicText(
                    labels.getValue(mode),
                    style = style,
                    color = { textColor },
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = minLabel, maxFontSize = style.fontSize),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun RowText(title: String, body: String?, titleColor: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = AbbyTheme.type.label, color = titleColor)
        if (body != null) Text(body, style = AbbyTheme.type.bodySmall, color = AbbyTheme.colors.textSecondary)
    }
}

@Composable
private fun SwitchRow(title: String, body: String, checked: Boolean, enabled: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = AbbyTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = AbbyTheme.spacing.md, vertical = AbbyTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowText(title, body, if (enabled) colors.textPrimary else colors.textSecondary, Modifier.weight(1f))
        Spacer(Modifier.size(AbbyTheme.spacing.sm))
        Switch(
            checked = checked,
            onCheckedChange = null, // the whole row toggles
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = colors.accent,
                checkedThumbColor = colors.onAccent,
                uncheckedTrackColor = colors.surfaceSunken,
                uncheckedBorderColor = colors.border,
                uncheckedThumbColor = colors.iconSecondary,
                disabledCheckedTrackColor = colors.accent.copy(alpha = 0.45f),
                disabledCheckedThumbColor = colors.onAccent.copy(alpha = 0.6f),
            ),
        )
    }
}

@Composable
private fun ActionRow(
    title: String,
    onClick: () -> Unit,
    body: String? = null,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = AbbyTheme.colors
    val titleColor = when {
        !enabled -> colors.textTertiary
        destructive -> colors.notify
        else -> colors.textPrimary
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = AbbyTheme.spacing.md, vertical = AbbyTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowText(title, body, titleColor, Modifier.weight(1f))
        if (!destructive && enabled) {
            Icon(painterResource(R.drawable.ic_chevron), null, tint = colors.iconSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

/** A feature that isn't available yet. Deliberately not clickable. */
@Composable
private fun InfoRow(title: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(horizontal = AbbyTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(AbbyTheme.colors.textTertiary, AbbyTheme.shapes.circle))
        Text(
            title,
            style = AbbyTheme.type.body,
            color = AbbyTheme.colors.textSecondary,
            modifier = Modifier.padding(start = AbbyTheme.spacing.sm),
        )
    }
}

@Composable
private fun ValueRow(title: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = AbbyTheme.spacing.md, vertical = AbbyTheme.spacing.sm)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = AbbyTheme.type.label, color = AbbyTheme.colors.textPrimary, modifier = Modifier.weight(1f))
        Text(value, style = AbbyTheme.type.body, color = AbbyTheme.colors.textSecondary)
    }
}
