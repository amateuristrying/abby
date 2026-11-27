package com.abby.app.core.design.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.abby.app.core.design.theme.AbbyTheme

/**
 * Asks before anything that can't be undone. Cancel is the safe default:
 * dismissing the dialog (back, tap outside) cancels.
 */
@Composable
fun AbbyConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
) {
    val colors = AbbyTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        shape = AbbyTheme.shapes.large,
        title = { Text(title, style = AbbyTheme.type.title) },
        text = { Text(body, style = AbbyTheme.type.body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    confirmLabel,
                    style = AbbyTheme.type.label.copy(fontWeight = FontWeight.SemiBold),
                    color = if (destructive) colors.notify else colors.accentText,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelLabel, style = AbbyTheme.type.label, color = colors.textPrimary)
            }
        },
    )
}
