package com.abby.app.feature.activity

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abby.app.R
import com.abby.app.core.design.component.CenteredScroll
import com.abby.app.core.design.component.EmptyState
import com.abby.app.core.design.component.TabPage

/**
 * Activity tab. Abby can't act on anything until the agent layer (Phase 5),
 * so this explains the rules it will follow instead of showing sample data.
 * No ViewModel yet: it arrives with the activity log.
 */
@Composable
fun ActivityScreen(contentPadding: PaddingValues) {
    TabPage(title = stringResource(R.string.activity_title), contentPadding = contentPadding) {
        CenteredScroll {
            EmptyState(
                title = stringResource(R.string.activity_empty_title),
                body = stringResource(R.string.activity_empty_body),
                points = listOf(
                    stringResource(R.string.activity_point_list),
                    stringResource(R.string.activity_point_confirm),
                    stringResource(R.string.activity_point_verify),
                ),
            )
        }
    }
}
