package com.abby.app.feature.composer

import androidx.compose.foundation.text.input.TextFieldState

/**
 * Puts dictated text where the cursor is (replacing any selection), adding a
 * space if it would otherwise run into the previous word. Leaves the cursor
 * after the inserted text.
 */
fun TextFieldState.insertDictation(spoken: String) {
    val words = spoken.trim()
    if (words.isEmpty()) return
    edit {
        val start = selection.min
        val end = selection.max
        val before = if (start > 0) originalText[start - 1] else null
        val after = if (end < originalText.length) originalText[end] else null
        val text = buildString {
            if (before != null && !before.isWhitespace()) append(' ')
            append(words)
            if (after != null && !after.isWhitespace()) append(' ')
        }
        replace(start, end, text)
        val cursor = start + text.length - if (after != null && !after.isWhitespace()) 1 else 0
        placeCursorBeforeCharAt(cursor)
    }
}
