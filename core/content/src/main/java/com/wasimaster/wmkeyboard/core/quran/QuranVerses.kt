package com.wasimaster.wmkeyboard.core.quran

import java.io.InputStream

/**
 * The text of the ayahs, read from the files the app ships and never kept: a
 * reference is rare, and one pass over a file is a few milliseconds.
 *
 * A file holds one ayah a line in mushaf order, 6,236 of them, either as
 * `surah|ayah|text` or as the text alone, which are the two plain forms
 * Tanzil gives out. Its own notice, on `#` lines, stays in it. [open] answers
 * null for a file that is not there, and then the reference is left as typed.
 */
class QuranVerses(private val open: (path: String) -> InputStream?) {

    private val here by lazy { open(ARABIC)?.use { true } == true }

    /** Whether this build carries the text at all. */
    fun available(): Boolean = here

    /** What [reference] puts in the field, with where it is from, or null when its text is not here. */
    fun render(reference: QuranReference): String? {
        val arabic = if (reference.script == QuranScript.ENGLISH) null else arabic(reference) ?: return null
        val english = if (reference.script == QuranScript.ARABIC) null else english(reference) ?: return null
        return listOfNotNull(arabic, english).joinToString("\n")
    }

    private fun arabic(ref: QuranReference): String? {
        val ayahs = read(ARABIC, ref) ?: return null
        val number = arabicDigits(if (ref.to > ref.from) "${ref.from}-${ref.to}" else "${ref.from}")
        return "﴿${ayahs.joinToString(" ۝ ")}﴾ [${ref.surah.arabic}: $number]"
    }

    private fun english(ref: QuranReference): String? {
        val ayahs = read(ENGLISH, ref) ?: return null
        return "“${ayahs.joinToString(" ")}” (Surah ${ref.label})"
    }

    private fun read(path: String, ref: QuranReference): List<String>? {
        val first = QuranSurahs.all.take(ref.surah.number - 1).sumOf { it.ayahs } + ref.from
        val last = first + ref.to - ref.from
        val out = ArrayList<String>()
        open(path)?.bufferedReader()?.useLines { lines ->
            var at = 0
            for (line in lines) {
                if (line.isBlank() || line[0] == '#') continue
                at++
                if (at < first) continue
                out += text(line.trim('\uFEFF', ' '), ref, ref.from + at - first) ?: return null
                if (at == last) break
            }
        }
        return out.takeIf { it.size == last - first + 1 }
    }

    /** One line's text, or null when the line says it is some other ayah. */
    private fun text(line: String, ref: QuranReference, ayah: Int): String? {
        val parts = line.split('|', limit = 3)
        if (parts.size == 1) return withoutBasmala(line, ref, ayah)
        if (parts.size < 3 || parts[0].toIntOrNull() != ref.surah.number || parts[1].toIntOrNull() != ayah) return null
        return withoutBasmala(parts[2], ref, ayah)
    }

    /**
     * Tanzil writes the basmala that opens a surah on the line of its first
     * ayah, of which it is no part except in al-Fatihah.
     */
    private fun withoutBasmala(text: String, ref: QuranReference, ayah: Int): String {
        if (ayah != 1 || ref.surah.number == 1) return text
        val words = text.split(' ', limit = BASMALA.size + 1)
        if (words.size <= BASMALA.size) return text
        val opens = BASMALA.indices.all { i -> letters(words[i]) == BASMALA[i] }
        return if (opens) words.last() else text
    }

    private fun letters(word: String): String =
        word.filter { it in '\u0621'..'\u064A' || it == '\u0671' }.replace('\u0671', '\u0627').replace("\u0640", "")

    private fun arabicDigits(text: String): String =
        text.map { if (it in '0'..'9') '\u0660' + (it - '0') else it }.joinToString("")

    companion object {
        const val ARABIC = "quran/quran-uthmani.txt"
        const val ENGLISH = "quran/quran-en.txt"
        private val BASMALA = listOf("بسم", "الله", "الرحمن", "الرحيم")
    }
}
