package com.abby.app.feature.conversation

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
 * One conversation. Abby can't reply yet (the chat engine arrives in M1.4),
 * and the screen says so instead of faking a response.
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
    val voiceUnavailable = stringResource(R.string.composer_voice_unavailable)
    val photoLimit = pluralStringResource(R.plurals.composer_photo_limit, MaxAttachments, MaxAttachments)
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
    // Keep the newest message (and the notice under it) in view.
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) list.animateScrollToItem(list.layoutInfo.totalItemsCount.coerceAtLeast(1) - 1)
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
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                item(key = "intro") { AbbyIntro(state.conversation.mode) }
                items(messages, key = { it.id }) { message -> MessageBubble(message) }
                item(key = "notice") { NotConnectedNotice() }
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
                modifier = Modifier
                    .padding(horizontal = spacing.screen)
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                    .padding(bottom = spacing.sm),
            )
        }
        AbbySnackbarHost(snackbar, Modifier.align(Alignment.TopCenter).padding(horizontal = spacing.screen))
    }
}

@Composable
private fun AbbyIntro(mode: SessionMode) {
    Text(
        stringResource(mode.intro),
        style = AbbyTheme.type.subhead,
        color = AbbyTheme.colors.textPrimary,
        modifier = Modifier.fillMaxWidth().padding(vertical = AbbyTheme.spacing.sm),
    )
}

@Composable
private fun MessageBubble(message: Message) {
    val colors = AbbyTheme.colors
    val mine = message.author == Author.User
    val youSaid = stringResource(R.string.conversation_you_sent)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
        Column(
            Modifier
                .widthIn(max = 320.dp)
                .background(
                    if (mine) colors.accentSoft else colors.surface,
                    RoundedCornerShape(22.dp, 22.dp, if (mine) 6.dp else 22.dp, if (mine) 22.dp else 6.dp),
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .semantics(mergeDescendants = true) { if (mine) contentDescription = "$youSaid: ${message.text}" },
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
                Text(message.text, style = AbbyTheme.type.bodyLarge, color = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun NotConnectedNotice() {
    val colors = AbbyTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = AbbyTheme.spacing.xs)
            .background(colors.surfaceSunken.copy(alpha = 0.7f), AbbyTheme.shapes.medium)
            .padding(AbbyTheme.spacing.sm),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(AbbyTheme.spacing.xs),
    ) {
        Icon(painterResource(R.drawable.ic_sparkle), null, tint = colors.accentText, modifier = Modifier.size(18.dp))
        Text(stringResource(R.string.conversation_not_connected), style = AbbyTheme.type.bodySmall, color = colors.textSecondary)
    }
}
