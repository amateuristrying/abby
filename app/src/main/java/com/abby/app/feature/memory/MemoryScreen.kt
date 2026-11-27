package com.abby.app.feature.memory

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abby.app.R
import com.abby.app.core.design.component.CenteredScroll
import com.abby.app.core.design.component.EmptyState
import com.abby.app.core.design.component.TabPage

/**
 * Memory tab. There's no memory store until Phase 4, so this explains how
 * memory will behave instead of showing sample data. No ViewModel yet: it
 * arrives with the data it would hold.
 */
@Composable
fun MemoryScreen(contentPadding: PaddingValues) {
    TabPage(title = stringResource(R.string.memory_title), contentPadding = contentPadding) {
        CenteredScroll {
            EmptyState(
                title = stringResource(R.string.memory_empty_title),
                body = stringResource(R.string.memory_empty_body),
                points = listOf(
                    stringResource(R.string.memory_point_ask),
                    stringResource(R.string.memory_point_see),
                    stringResource(R.string.memory_point_control),
                ),
            )
        }
    }
}
