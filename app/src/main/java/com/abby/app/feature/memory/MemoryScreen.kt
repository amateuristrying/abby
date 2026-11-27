package com.abby.app.feature.memory

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abby.app.R
import com.abby.app.core.design.component.EmptyState
import com.abby.app.core.design.component.TabPage

/** Memory tab. Empty until the data behind it exists (M1.4–M1.5). */
@Composable
fun MemoryScreen(contentPadding: PaddingValues) {
    TabPage(title = stringResource(R.string.memory_title), contentPadding = contentPadding) {
        EmptyState(
            title = stringResource(R.string.memory_empty_title),
            body = stringResource(R.string.memory_empty_body),
        )
    }
}
