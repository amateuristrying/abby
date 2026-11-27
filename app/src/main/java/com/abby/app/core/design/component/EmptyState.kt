package com.abby.app.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abby.app.core.design.theme.AbbyTheme

/** Honest "nothing here yet" state: small orb, serif title, one plain sentence. */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = AbbyTheme.spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AbbyTheme.spacing.sm),
    ) {
        AbbyOrb(size = 56.dp, showOrbit = false)
        Text(
            title,
            style = AbbyTheme.type.title,
            color = AbbyTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(body, style = AbbyTheme.type.body, color = AbbyTheme.colors.textSecondary, textAlign = TextAlign.Center)
        if (action != null) action()
    }
}
