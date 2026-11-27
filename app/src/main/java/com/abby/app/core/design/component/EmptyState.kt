package com.abby.app.core.design.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.abby.app.R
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

/**
 * Honest "nothing here yet" state: small orb, serif title, one plain
 * sentence, and optionally a few [points] on how it will work.
 */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    points: List<String> = emptyList(),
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
        if (points.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(top = AbbyTheme.spacing.xs),
                verticalArrangement = Arrangement.spacedBy(AbbyTheme.spacing.sm),
            ) {
                points.forEach { point ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = AbbyTheme.colors.accentText,
                            modifier = Modifier.padding(top = 1.dp).size(18.dp),
                        )
                        Text(
                            point,
                            style = AbbyTheme.type.body,
                            color = AbbyTheme.colors.textPrimary,
                            modifier = Modifier.padding(start = AbbyTheme.spacing.xs),
                        )
                    }
                }
            }
        }
        if (action != null) action()
    }
}
