package com.abby.app.feature.conversation

import android.content.ClipData
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import com.abby.app.domain.model.MessageStatus
import kotlin.math.abs
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abby.app.R
import com.abby.app.core.design.component.AbbyButton
import com.abby.app.core.design.component.AbbyButtonStyle
import com.abby.app.core.design.component.AbbyIconButton
import com.abby.app.core.design.component.AbbySnackbarHost
import com.abby.app.core.design.component.AbbyTopBar
import com.abby.app.core.design.component.EmptyState
import com.abby.app.core.design.component.ImageThumbnail
import com.abby.app.core.design.component.WarmBackdrop
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.domain.model.Author
import com.abby.app.domain.model.Message
import com.abby.app.domain.model.SessionMode
import com.abby.app.feature.composer.AbbyComposer
import com.abby.app.feature.composer.MaxAttachments
import com.abby.app.feature.composer.rememberComposerInputs
import kotlinx.coroutines.launch

/**
 * One conversation. Replies stream in from the [com.abby.app.domain.chat.ChatEngine]
 * (the labelled preview engine for now); Send turns into Stop while one is running.
 */
@Composable
fun ConversationScreen(onBack: () -> Unit, viewModel: ConversationViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = AbbyTheme.spacing
    val title = when (val s = state) {
        is ConversationUiState.Ready -> stringResource(s.conversation.mode.label)
        else -> ""
    }

    Box(Modifier.fillMaxSize()) {
        WarmBackdrop(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            AbbyTopBar(
                title = title,
                modifier = Modifier.padding(horizontal = spacing.xs),
                navigationIcon = {
                    AbbyIconButton(painterResource(R.drawable.ic_back), stringResource(R.string.cd_back), onClick = onBack)
                },
            )
            when (val s = state) {
                ConversationUiState.Loading -> Box(Modifier.weight(1f))
                ConversationUiState.Missing -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = stringResource(R.string.conversation_missing_title),
                        body = stringResource(R.string.conversation_missing_body),
                        action = {
                            AbbyButton(stringResource(R.string.cd_back), onClick = onBack, style = AbbyButtonStyle.Secondary)
                        },
                    )
                }
                is ConversationUiState.Ready -> ReadyContent(s, viewModel, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ReadyContent(state: ConversationUiState.Ready, viewModel: ConversationViewModel, modifier: Modifier) {
    val spacing = AbbyTheme.spacing
    val messages = state.conversation.messages
    val list = rememberLazyListState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current
    val voiceUnavailable = stringResource(R.string.composer_voice_unavailable)
    val photoLimit = pluralStringResource(R.plurals.composer_photo_limit, MaxAttachments, MaxAttachments)
    val copied = stringResource(R.string.conversation_copied)
    val inputs = rememberComposerInputs(
        onPhotosPicked = viewModel::addAttachments,
        onDictation = viewModel::insertDictation,
        onVoiceUnavailable = { scope.launch { snackbar.showSnackbar(voiceUnavailable) } },
    )
    LaunchedEffect(state.photoLimitReached) {
        if (state.photoLimitReached) {
            viewModel.onNoticeShown()
            snackbar.showSnackbar(photoLimit)
        }
    }
    val copy: (String) -> Unit = { text ->
        scope.launch {
            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Abby", text)))
            // Android 13+ shows its own confirmation.
            if (Build.VERSION.SDK_INT < 33) snackbar.showSnackbar(copied)
        }
    }

    // Follow the conversation while it grows, unless the user has scrolled up
    // to read. Only scrolling changes this (not the reply growing), so a long
    // reply can't knock it off by itself.
    var follow by remember { mutableStateOf(true) }
    LaunchedEffect(list) {
        snapshotFlow { list.isScrollInProgress to list.canScrollForward }.collect { (scrolling, more) ->
            if (scrolling) follow = !more
        }
    }
    val growth = Triple(messages.size, messages.lastOrNull()?.text?.length, messages.lastOrNull()?.status)
    LaunchedEffect(growth) {
        if (messages.lastOrNull()?.author == Author.User) follow = true
        // The zero-height "end" item (after intro, notice and the messages) can't
        // reach the top of the list, so scrolling to it lands on the very bottom.
        if (messages.isNotEmpty() && follow) list.scrollToItem(LEADING_ITEMS + messages.size)
    }
    // A fresh session from a Home card: put the cursor in the composer.
    val focus = remember { FocusRequester() }
    var autoFocused by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!autoFocused && messages.isEmpty()) runCatching { focus.requestFocus() }
        autoFocused = true
    }

    Box(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxSize()) {
            LazyColumn(
                state = list,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = spacing.screen, vertical = spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                item(key = "intro", contentType = "intro") { AbbyIntro(state.conversation.mode) }
                item(key = "notice", contentType = "notice") { PreviewNotice() }
                items(messages, key = { it.id }, contentType = { it.author }) { message ->
                    if (message.author == Author.User) {
                        UserBubble(message)
                    } else {
                        AbbyReply(
                            message = message,
                            canRetry = !state.replying && message.id == state.lastAbbyMessageId,
                            onCopy = { copy(message.text) },
                            onRetry = { viewModel.retry(message.id) },
                        )
                    }
                }
                item(key = "end", contentType = "end") { Spacer(Modifier.height(0.dp)) }
            }
            AbbyComposer(
                state = viewModel.draft,
                placeholder = stringResource(R.string.composer_placeholder_reply),
                attachments = state.attachments,
                onRemoveAttachment = viewModel::removeAttachment,
                onAttach = inputs.pickPhotos,
                onVoice = inputs.startVoice,
                onSend = viewModel::send,
                focusRequester = focus,
                replying = state.replying,
                onStop = viewModel::stop,
                modifier = Modifier
                    .padding(horizontal = spacing.screen)
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                    .padding(bottom = spacing.sm),
            )
        }
        AbbySnackbarHost(snackbar, Modifier.align(Alignment.TopCenter).padding(horizontal = spacing.screen))
    }
}

/** Items before the messages: intro and notice. */
private const val LEADING_ITEMS = 2

@Composable
private fun AbbyIntro(mode: SessionMode) {
    Text(
        stringResource(mode.intro),
        style = AbbyTheme.type.subhead,
        color = AbbyTheme.colors.textPrimary,
        modifier = Modifier.fillMaxWidth().padding(top = AbbyTheme.spacing.sm),
    )
}

@Composable
private fun UserBubble(message: Message) {
    val colors = AbbyTheme.colors
    val youSaid = stringResource(R.string.conversation_you_sent)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Column(
            Modifier
                .widthIn(max = 320.dp)
                .background(colors.accentSoft, RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .semantics(mergeDescendants = true) { contentDescription = "$youSaid: ${message.text}" },
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(AbbyTheme.spacing.xs),
        ) {
            if (message.attachments.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    message.attachments.forEach { uri ->
                        ImageThumbnail(uri, stringResource(R.string.conversation_photo), size = 72.dp)
                    }
                }
            }
            if (message.text.isNotEmpty()) {
                SelectionContainer {
                    Text(message.text, style = AbbyTheme.type.bodyLarge, color = colors.textPrimary)
                }
            }
        }
    }
}

/** Abby's side: plain text on the canvas (no bubble), its status, and actions. */
@Composable
private fun AbbyReply(message: Message, canRetry: Boolean, onCopy: () -> Unit, onRetry: () -> Unit) {
    val colors = AbbyTheme.colors
    val spacing = AbbyTheme.spacing
    val abbySaid = stringResource(R.string.cd_abby_said)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        if (message.preview) PreviewTag()
        when {
            message.text.isEmpty() && message.status == MessageStatus.Streaming -> TypingDots()
            message.text.isNotEmpty() -> SelectionContainer {
                Text(
                    message.text,
                    style = AbbyTheme.type.bodyLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { contentDescription = "$abbySaid: ${message.text}" },
                )
            }
        }
        when (message.status) {
            MessageStatus.Streaming -> Unit
            MessageStatus.Complete -> Row(horizontalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                ReplyAction(R.drawable.ic_copy, stringResource(R.string.conversation_copy), onCopy)
                if (canRetry) ReplyAction(R.drawable.ic_retry, stringResource(R.string.conversation_retry), onRetry)
            }
            MessageStatus.Stopped -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.conversation_stopped), style = AbbyTheme.type.labelSmall, color = colors.textTertiary)
                Spacer(Modifier.width(spacing.xs))
                if (message.text.isNotEmpty()) ReplyAction(R.drawable.ic_copy, stringResource(R.string.conversation_copy), onCopy)
                if (canRetry) ReplyAction(R.drawable.ic_retry, stringResource(R.string.conversation_retry), onRetry)
            }
            MessageStatus.Failed -> Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(
                    stringResource(R.string.conversation_failed),
                    style = AbbyTheme.type.body,
                    color = colors.notify,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
                if (canRetry) ReplyAction(R.drawable.ic_retry, stringResource(R.string.conversation_try_again), onRetry)
            }
        }
    }
}

@Composable
private fun PreviewTag() {
    val colors = AbbyTheme.colors
    Row(
        Modifier
            .background(colors.surfaceSunken, AbbyTheme.shapes.pill)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(painterResource(R.drawable.ic_sparkle), null, tint = colors.accentText, modifier = Modifier.size(12.dp))
        Text(stringResource(R.string.conversation_preview_tag), style = AbbyTheme.type.labelSmall, color = colors.textSecondary)
    }
}

/** Small text button with an icon; 48 dp tall touch target. */
@Composable
private fun ReplyAction(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    val colors = AbbyTheme.colors
    Row(
        Modifier
            .heightIn(min = 48.dp)
            .clip(AbbyTheme.shapes.pill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(painterResource(icon), null, tint = colors.iconSecondary, modifier = Modifier.size(18.dp))
        Text(label, style = AbbyTheme.type.labelSmall, color = colors.textSecondary)
    }
}

/** Three soft dots while the first words are on their way. Still under reduced motion. */
@Composable
private fun TypingDots() {
    val colors = AbbyTheme.colors
    val reduced = AbbyTheme.motion.reduced
    val description = stringResource(R.string.conversation_replying)
    val pulse = rememberInfiniteTransition(label = "typing")
    val t by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1100, easing = LinearEasing)), label = "t")
    Row(
        Modifier
            .heightIn(min = 24.dp)
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(3) { i ->
            Box(
                Modifier
                    .size(8.dp)
                    .graphicsLayer {
                        val phase = ((t - i * 0.18f) % 1f + 1f) % 1f
                        val wave = if (reduced) 0.5f else (1f - abs(phase * 2f - 1f))
                        alpha = 0.35f + 0.65f * wave
                        translationY = if (reduced) 0f else -3.dp.toPx() * wave
                    }
                    .background(colors.accent, CircleShape),
            )
        }
    }
}

@Composable
private fun PreviewNotice() {
    val colors = AbbyTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.surfaceSunken.copy(alpha = 0.7f), AbbyTheme.shapes.medium)
            .padding(AbbyTheme.spacing.sm),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(AbbyTheme.spacing.xs),
    ) {
        Icon(painterResource(R.drawable.ic_sparkle), null, tint = colors.accentText, modifier = Modifier.size(18.dp))
        Text(stringResource(R.string.conversation_not_connected), style = AbbyTheme.type.bodySmall, color = colors.textSecondary)
    }
}
