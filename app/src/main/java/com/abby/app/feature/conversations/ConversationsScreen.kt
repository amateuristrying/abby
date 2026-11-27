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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
                items(all, key = { it.id }) { ConversationRow(it, onClick = { onOpenConversation(it.id) }) }
            }
        }
    }
}

@Composable
private fun ConversationRow(conversation: Conversation, onClick: () -> Unit) {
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

    AbbyCard(modifier = Modifier.fillMaxWidth(), onClick = onClick, onClickLabel = conversation.title ?: modeLabel) {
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
        }
    }
}
