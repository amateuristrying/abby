package com.abby.app.core.design.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.abby.app.core.design.theme.AbbyTheme

/** Rounded content card. Clickable when [onClick] is set. */
@Composable
fun AbbyCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    contentPadding: PaddingValues = PaddingValues(AbbyTheme.spacing.md),
    content: @Composable ColumnScope.() -> Unit,
) {
    AbbySurface(
        modifier = modifier,
        shape = AbbyTheme.shapes.large,
        onClick = onClick,
        onClickLabel = onClickLabel,
    ) {
        Column(Modifier.padding(contentPadding), content = content)
    }
}
