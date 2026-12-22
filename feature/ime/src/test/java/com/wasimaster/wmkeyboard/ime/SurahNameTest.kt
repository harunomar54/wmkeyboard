package com.wasimaster.wmkeyboard.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.wasimaster.wmkeyboard.core.layout.Key
import com.wasimaster.wmkeyboard.core.layout.KeyAction
import com.wasimaster.wmkeyboard.core.settings.HapticSettings
import com.wasimaster.wmkeyboard.core.settings.KeyboardSettings
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** A space after "surah" and a surah's name, however it is spelled, writes both properly. */
@RunWith(RobolectricTestRunner::class)
class SurahNameTest {

    private class TextKeyboard(private val editor: InputConnection) : WMKeyboardService() {
        init { attachBaseContext(RuntimeEnvironment.getApplication()) }
        override fun getCurrentInputConnection(): InputConnection = editor
        override fun getCurrentInputEditorInfo(): EditorInfo =
            EditorInfo().also { it.inputType = InputType.TYPE_CLASS_TEXT }
    }

    private fun type(text: String): String {
        val field = RecordingEditor()
        val service = TextKeyboard(field)
        plantPersonalStores(service)
        seedState(
            service,
            glideReadyState(
                settings = KeyboardSettings(learnFromTyping = false, haptics = HapticSettings(enabled = false)),
            ),
        )
        for (c in text) {
            service.onKey(
                if (c == ' ') Key(label = " ", action = KeyAction.Space) else Key(label = c.toString(), output = c.toString()),
            )
        }
        return field.text.toString()
    }

    @Test
    fun `a loose spelling behind surah becomes the proper one`() {
        assertEquals("Surah At-Tahrim ", type("surah tahreem "))
        assertEquals("Surah Al-Waqi'ah ", type("surah al waqia "))
    }

    @Test
    fun `an ordinary word behind surah is left as typed`() {
        assertEquals("surah number ", type("surah number "))
    }
}
