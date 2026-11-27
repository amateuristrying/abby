package com.abby.app.feature.composer

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.abby.app.R
import com.abby.app.core.design.component.AbbyIconButton
import com.abby.app.core.design.component.AbbyIconButtonStyle
import com.abby.app.core.design.component.AbbySurface
import com.abby.app.core.design.component.ImageThumbnail
import com.abby.app.core.design.theme.AbbyElevation
import com.abby.app.core.design.theme.AbbyTheme

/** The selected mode shown as a removable chip above the text. */
data class ComposerMode(@DrawableRes val icon: Int, val label: String, val onClear: () -> Unit)

/**
 * Abby's composer. Stateless: it renders one canonical [TextFieldState] owned
 * by the screen's ViewModel, so later composer styles (Phase 2) can swap the
 * look without touching text, cursor, selection or IME composition.
 *
 * Send is disabled until there's text or a photo. [onChooseMode] adds the
 * `+` button; leave it null where the mode is fixed.
 */
@Composable
fun AbbyComposer(
    state: TextFieldState,
    placeholder: String,
    attachments: List<String>,
    onRemoveAttachment: (String) -> Unit,
    onAttach: () -> Unit,
    onVoice: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
    mode: ComposerMode? = null,
    onChooseMode: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    /** While Abby is replying, Send becomes Stop. */
    replying: Boolean = false,
    onStop: () -> Unit = {},
) {
    val colors = AbbyTheme.colors
    val type = AbbyTheme.type
    val spacing = AbbyTheme.spacing
    val canSend = state.text.isNotBlank() || attachments.isNotEmpty()
    val sendScale by animateFloatAsState(
        if (canSend && !AbbyTheme.motion.reduced) 1.06f else 1f, spring(0.45f, 400f), label = "send",
    )

    AbbySurface(
        modifier = modifier.fillMaxWidth(),
        shape = AbbyTheme.shapes.extraLarge,
        elevation = AbbyElevation.High,
    ) {
        Column(Modifier.padding(horizontal = spacing.md, vertical = spacing.sm + 2.dp)) {
            AnimatedVisibility(mode != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                if (mode != null) ModeChip(mode, Modifier.padding(bottom = spacing.xs))
            }
            AnimatedVisibility(
                attachments.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                AttachmentRow(attachments, onRemoveAttachment, Modifier.padding(bottom = spacing.xs))
            }
            BasicTextField(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.xxs, vertical = spacing.xxs)
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                textStyle = type.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accentText),
                lineLimits = TextFieldLineLimits.MultiLine(maxHeightInLines = 5),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                decorator = { inner ->
                    Box {
                        if (state.text.isEmpty()) {
                            Text(placeholder, style = type.bodyLarge, color = colors.textSecondary)
                        }
                        inner()
                    }
                },
            )
            Spacer(Modifier.height(spacing.xs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onChooseMode != null) {
                    AbbyIconButton(
                        painterResource(R.drawable.ic_plus), stringResource(R.string.cd_choose_mode),
                        onClick = onChooseMode, style = AbbyIconButtonStyle.Soft,
                    )
                    Spacer(Modifier.width(spacing.xxs))
                }
                AbbyIconButton(
                    painterResource(R.drawable.ic_clip), stringResource(R.string.cd_attach),
                    onClick = onAttach, style = AbbyIconButtonStyle.Soft,
                    enabled = attachments.size < MaxAttachments,
                )
                Spacer(Modifier.weight(1f))
                AbbyIconButton(
                    painterResource(R.drawable.ic_mic), stringResource(R.string.cd_voice),
                    onClick = onVoice, style = AbbyIconButtonStyle.Soft,
                )
                Spacer(Modifier.width(spacing.xs))
                if (replying) {
                    AbbyIconButton(
                        painterResource(R.drawable.ic_stop), stringResource(R.string.cd_stop),
                        onClick = onStop,
                        style = AbbyIconButtonStyle.Accent,
                        size = 52.dp, iconSize = 22.dp,
                    )
                } else {
                    AbbyIconButton(
                        painterResource(R.drawable.ic_arrow_up), stringResource(R.string.cd_send),
                        onClick = onSend,
                        style = AbbyIconButtonStyle.Accent,
                        size = 52.dp, iconSize = 26.dp,
                        enabled = canSend,
                        modifier = Modifier.graphicsLayer { scaleX = sendScale; scaleY = sendScale },
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeChip(mode: ComposerMode, modifier: Modifier = Modifier) {
    val colors = AbbyTheme.colors
    Row(
        modifier
            .heightIn(min = 36.dp)
            .background(colors.accentSoft, AbbyTheme.shapes.pill)
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.cd_clear_mode, mode.label),
                onClick = mode.onClear,
            )
            .padding(start = 10.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(painterResource(mode.icon), null, tint = colors.iconPrimary, modifier = Modifier.size(16.dp))
        Text(mode.label, style = AbbyTheme.type.labelSmall, color = colors.textPrimary)
        Icon(painterResource(R.drawable.ic_close), null, tint = colors.iconSecondary, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun AttachmentRow(attachments: List<String>, onRemove: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.horizontalScroll(rememberScrollState()),
    ) {
        attachments.forEach { uri ->
            Box {
                ImageThumbnail(
                    uri = uri,
                    contentDescription = stringResource(R.string.conversation_photo),
                    size = 64.dp,
                    // Room for the remove button's full 48 dp target inside the row.
                    modifier = Modifier.padding(top = 12.dp, end = 20.dp),
                )
                AbbyIconButton(
                    painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.cd_remove_photo),
                    onClick = { onRemove(uri) },
                    style = AbbyIconButtonStyle.Soft,
                    size = 22.dp, iconSize = 12.dp,
                    modifier = Modifier.align(Alignment.TopEnd),
                )
            }
        }
    }
}
