package com.abby.app.feature.conversations

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abby.app.R
import com.abby.app.core.design.component.EmptyState
import com.abby.app.core.design.component.TabPage

/** Conversations tab. Empty until the data behind it exists (M1.4–M1.5). */
@Composable
fun ConversationsScreen(contentPadding: PaddingValues) {
    TabPage(title = stringResource(R.string.conversations_title), contentPadding = contentPadding) {
        EmptyState(
            title = stringResource(R.string.conversations_empty_title),
            body = stringResource(R.string.conversations_empty_body),
        )
    }
}
