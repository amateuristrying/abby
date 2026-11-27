package com.abby.app.feature.conversations

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abby.app.R
import com.abby.app.core.design.component.AbbyCard
import com.abby.app.core.design.component.AbbyConfirmDialog
import com.abby.app.core.design.component.AbbyIconButton
import com.abby.app.core.design.component.EmptyState
import com.abby.app.core.design.component.TabPage
import com.abby.app.core.design.theme.AbbyTheme
import com.abby.app.domain.model.Conversation
import com.abby.app.feature.conversation.icon
import com.abby.app.feature.conversation.label

/** Conversations tab: every chat this session, newest first. */
@Composable
fun ConversationsScreen(
    contentPadding: PaddingValues,
    onOpenConversation: (String) -> Unit,
    viewModel: ConversationsViewModel = hiltViewModel(),
) {
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    var pendingDelete by rememberSaveable { mutableStateOf<String?>(null) }
    TabPage(title = stringResource(R.string.conversations_title), contentPadding = contentPadding) {
        val all = conversations
        when {
            all == null -> Unit
            all.isEmpty() -> EmptyState(
                title = stringResource(R.string.conversations_empty_title),
                body = stringResource(R.string.conversations_empty_body),
            )
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = AbbyTheme.spacing.sm),
                verticalArrangement = Arrangement.spacedBy(AbbyTheme.spacing.sm),
            ) {
                item(key = "note") {
                    Text(
                        stringResource(R.string.conversations_not_saved),
                        style = AbbyTheme.type.bodySmall,
                        color = AbbyTheme.colors.textSecondary,
                        modifier = Modifier.padding(bottom = AbbyTheme.spacing.xs),
                    )
                }
                items(all, key = { it.id }) {
                    ConversationRow(
                        conversation = it,
                        onClick = { onOpenConversation(it.id) },
                        onDelete = { pendingDelete = it.id },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    val doomed = pendingDelete?.let { id -> conversations?.firstOrNull { it.id == id } }
    if (doomed != null) {
        AbbyConfirmDialog(
            title = stringResource(R.string.conversations_delete_title),
            body = stringResource(R.string.conversations_delete_body, doomed.title ?: stringResource(doomed.mode.label)),
            confirmLabel = stringResource(R.string.action_delete),
            cancelLabel = stringResource(R.string.action_cancel),
            onConfirm = {
                viewModel.delete(doomed.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun ConversationRow(conversation: Conversation, onClick: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AbbyTheme.colors
    val modeLabel = stringResource(conversation.mode.label)
    val last = conversation.messages.lastOrNull()
    // A second line only when it adds something: the latest text, or "No messages yet".
    val preview = when {
        last == null -> stringResource(R.string.conversations_no_messages)
        last.text.isNotEmpty() && last.text != conversation.title -> last.text
        else -> null
    }
    val now = System.currentTimeMillis()
    val time = if (now - conversation.updatedAt < DateUtils.MINUTE_IN_MILLIS) {
        stringResource(R.string.conversations_just_now)
    } else {
        DateUtils.getRelativeTimeSpanString(conversation.updatedAt, now, DateUtils.MINUTE_IN_MILLIS).toString()
    }
    val photoCount = conversation.messages.sumOf { it.attachments.size }
    val photos = if (photoCount > 0) pluralStringResource(R.plurals.conversations_photos, photoCount, photoCount) else null
    val meta = listOfNotNull(modeLabel, time, photos).joinToString(" · ")

    var menuOpen by remember { mutableStateOf(false) }
    AbbyCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        onClickLabel = conversation.title ?: modeLabel,
        contentPadding = PaddingValues(start = AbbyTheme.spacing.md, top = AbbyTheme.spacing.md, bottom = AbbyTheme.spacing.md, end = AbbyTheme.spacing.xxs),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(colors.accentSoft, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(conversation.mode.icon), null, tint = colors.iconPrimary, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f).padding(start = AbbyTheme.spacing.sm)) {
                Text(
                    conversation.title ?: modeLabel,
                    style = AbbyTheme.type.label,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(meta, style = AbbyTheme.type.labelSmall, color = colors.textTertiary)
                if (preview != null) {
                    Text(preview, style = AbbyTheme.type.bodySmall, color = colors.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Box {
                AbbyIconButton(
                    painterResource(R.drawable.ic_more),
                    contentDescription = stringResource(R.string.cd_chat_options, conversation.title ?: modeLabel),
                    onClick = { menuOpen = true },
                    iconSize = 20.dp,
                )
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = colors.surface,
                    shape = AbbyTheme.shapes.medium,
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.conversations_delete), style = AbbyTheme.type.label, color = colors.notify) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}
