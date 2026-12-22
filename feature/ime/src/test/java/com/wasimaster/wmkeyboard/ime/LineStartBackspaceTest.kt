package com.wasimaster.wmkeyboard.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.wasimaster.wmkeyboard.core.layout.Key
import com.wasimaster.wmkeyboard.core.layout.KeyAction
import com.wasimaster.wmkeyboard.core.settings.HapticSettings
import com.wasimaster.wmkeyboard.core.settings.KeyboardSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Backspace with the cursor at the start of a line, as BlackBerry's keyboard
 * had it: a press takes one letter, a hold repeats it letter by letter, and a
 * swipe takes whole words, all from the text after the cursor.
 */
@RunWith(RobolectricTestRunner::class)
class LineStartBackspaceTest {

    private class TextKeyboard(private val editor: InputConnection, private val type: Int) : WMKeyboardService() {
        init { attachBaseContext(RuntimeEnvironment.getApplication()) }
        override fun getCurrentInputConnection(): InputConnection = editor
        override fun getCurrentInputEditorInfo(): EditorInfo = EditorInfo().also { it.inputType = type }
    }

    private fun keyboard(field: RecordingEditor, type: Int = InputType.TYPE_CLASS_TEXT): WMKeyboardService {
        val service = TextKeyboard(field, type)
        plantPersonalStores(service)
        seedState(
            service,
            glideReadyState(
                settings = KeyboardSettings(learnFromTyping = false, haptics = HapticSettings(enabled = false)),
            ),
        )
        return service
    }

    private val backspace = Key(label = "", action = KeyAction.Delete)

    @Test
    fun `a press at the start of the field takes one letter after the cursor`() {
        val field = RecordingEditor(after = "hello world")
        keyboard(field).onKey(backspace)
        assertEquals("ello world", field.textAfter)
    }

    @Test
    fun `a press at the start of a later line still joins the lines`() {
        val field = RecordingEditor(initial = "one\n", after = "two")
        keyboard(field).onKey(backspace)
        assertEquals("one", field.text.toString())
        assertEquals("two", field.textAfter)
    }

    @Test
    fun `quick presses clearing the text before the cursor stop at the start`() {
        val field = RecordingEditor(initial = "ab", after = "hello")
        val service = keyboard(field)
        repeat(4) { service.onKey(backspace) }
        assertEquals("", field.text.toString())
        assertEquals("hello", field.textAfter)
    }

    @Test
    fun `a press in a web page never takes the text after the cursor`() {
        val field = RecordingEditor(after = "hello")
        keyboard(field, InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT).onKey(backspace)
        assertEquals("hello", field.textAfter)
    }

    @Test
    fun `a hold or swipe goes forward only from the start of a line with text after it`() {
        assertTrue(keyboard(RecordingEditor(after = "two")).backspaceGoesForward())
        assertTrue(keyboard(RecordingEditor(initial = "one\n", after = "two")).backspaceGoesForward())
        assertFalse(keyboard(RecordingEditor(initial = "one ", after = "two")).backspaceGoesForward())
        assertFalse(keyboard(RecordingEditor(initial = "one\n")).backspaceGoesForward())
    }

    @Test
    fun `one step of a hold takes a letter and one step of a swipe takes a word`() {
        val field = RecordingEditor(after = "hello world")
        val service = keyboard(field)
        service.onDeleteSwipeUnit(byWord = false, forward = true)
        assertEquals("ello world", field.textAfter)
        service.onDeleteSwipeUnit(byWord = true, forward = true)
        assertTrue(field.textAfter, field.textAfter.trim() == "world")
    }
}
