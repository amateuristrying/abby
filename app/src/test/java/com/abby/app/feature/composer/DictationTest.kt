package com.abby.app.feature.composer

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.text.TextRange
import org.junit.Assert.assertEquals
import org.junit.Test

class DictationTest {

    @Test fun `fills an empty draft`() {
        val state = TextFieldState()
        state.insertDictation("  buy eggs tonight ")
        assertEquals("buy eggs tonight", state.text.toString())
        assertEquals(TextRange(16), state.selection)
    }

    @Test fun `adds a space after an existing word`() {
        val state = TextFieldState("Remind me to", TextRange(12))
        state.insertDictation("buy eggs")
        assertEquals("Remind me to buy eggs", state.text.toString())
        assertEquals(TextRange(21), state.selection)
    }

    @Test fun `replaces the selection and keeps words apart`() {
        val state = TextFieldState("call Sam tomorrow", TextRange(5, 8))
        state.insertDictation("Alex")
        assertEquals("call Alex tomorrow", state.text.toString())
        assertEquals(TextRange(9), state.selection)
    }

    @Test fun `separates from a following word`() {
        val state = TextFieldState("tonight", TextRange(0))
        state.insertDictation("buy eggs")
        assertEquals("buy eggs tonight", state.text.toString())
        assertEquals(TextRange(8), state.selection)
    }

    @Test fun `ignores blank results`() {
        val state = TextFieldState("hi", TextRange(2))
        state.insertDictation("   ")
        assertEquals("hi", state.text.toString())
    }
}
