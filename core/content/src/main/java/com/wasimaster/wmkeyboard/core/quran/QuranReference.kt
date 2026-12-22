package com.wasimaster.wmkeyboard.core.quran

import java.util.Locale

/** What a reference puts in: the Arabic, the translation, or one under the other. */
enum class QuranScript { ARABIC, ENGLISH, BOTH }

/**
 * A reference to one ayah or a run of them, as typed: [consumed] ends at the
 * caret and is what the verse replaces.
 */
class QuranReference(
    val consumed: String,
    val surah: Surah,
    val from: Int,
    val to: Int,
    val script: QuranScript,
) {
    /** What the spacebar shows before it fires: `Al-Baqarah 2:255`. */
    val label: String get() = "${surah.english} ${surah.number}:$from${if (to > from) "-$to" else ""}"

    companion object {
        /** Longest run of ayahs one reference may put in. */
        const val MAX_AYAHS = 30

        /** Characters before the caret that [atEnd] needs to see. */
        const val WINDOW = 64

        private const val TAIL = "(\\d{1,3})(?:[-–](\\d{1,3}))?$"
        private val numbered = Regex("(?<![\\p{L}\\p{N}:.,/\\-–])(q[eb]?)?(\\d{1,3}):$TAIL", RegexOption.IGNORE_CASE)
        private val named = Regex("(?<=[\\p{L}\\p{M}]):( ?)$TAIL")
        private val lead = Regex("^q[eb]?\\d{1,3}$", RegexOption.IGNORE_CASE)

        /** Words a reference is cited behind, where the numbers are what was meant. */
        private val citing = setOf("quran", "qur'an", "qur’an", "koran", "surah", "verse", "verses", "ayah", "ayat", "ayahs", "chapter")

        /**
         * The reference that ends [before], or null.
         *
         * `q2:255` is always one. Bare `2:255` is one only with three digits
         * behind the colon, because `2:30` is a time and `80:20` a ratio.
         * `kahf:10` and `surah kahf:10` go by name. A number no surah or ayah
         * has is never one, and neither is a citation: "Quran 2:255" is text
         * somebody meant to write.
         */
        fun atEnd(before: String): QuranReference? {
            val line = westernDigits(before.substringAfterLast('\n'))
            val found = byNumber(line) ?: byName(line) ?: return null
            // Digits read one for one, so the same length of the field is what was typed.
            val typed = before.takeLast(found.consumed.length)
            return QuranReference(typed, found.surah, found.from, found.to, found.script)
        }

        /** Whether [word] is the start of a reference (`q2`, `qe18`), which autocorrect must leave alone. */
        fun isLead(word: CharSequence): Boolean = lead.matches(word)

        private fun byNumber(line: String): QuranReference? {
            val hit = numbered.find(line) ?: return null
            val (mark, number, first, last) = hit.destructured
            val surah = QuranSurahs.all.getOrNull(number.toInt() - 1) ?: return null
            if (first.toInt() < SURE_AYAH) {
                if (mark.isEmpty()) return null
                // "Q3:20" at the head of a line is the third quarter sooner than a surah.
                if (mark == "Q" && surah.number <= QUARTERS) return null
            }
            if (mark.isEmpty()) {
                val word = line.substring(0, hit.range.first).trimEnd().substringAfterLast(' ').trimStart('(', '[')
                if (word.lowercase(Locale.ROOT) in citing) return null
            }
            val script = when (mark.lowercase(Locale.ROOT)) {
                "qe" -> QuranScript.ENGLISH
                "qb" -> QuranScript.BOTH
                else -> QuranScript.ARABIC
            }
            return build(hit.value, surah, first, last, script)
        }

        private fun byName(line: String): QuranReference? {
            val hit = named.find(line) ?: return null
            val (gap, first, last) = hit.destructured
            val head = line.substring(0, hit.range.first)
            val behindSurah = QuranSurahs.namedAtEnd(head)
            // The space is the keyboard's own, after the colon. Without the
            // word "surah" in front, "Yusuf: 10" is somebody's score.
            if (behindSurah == null && gap.isNotEmpty()) return null
            val (typed, surah) = behindSurah ?: bareName(head) ?: return null
            return build(typed + hit.value, surah, first, last, QuranScript.ARABIC)
        }

        /** A name with no "surah" in front: the last word, or the last two, spelled as a name is. */
        private fun bareName(head: String): Pair<String, Surah>? {
            val words = head.split(' ')
            for (count in 2 downTo 1) {
                if (words.size < count) continue
                val typed = words.takeLast(count).joinToString(" ")
                if (typed.isBlank() || typed.any { !it.isLetter() && it !in " -'’" }) continue
                val surah = QuranSurahs.byName(typed, exact = true) ?: continue
                return typed to surah
            }
            return null
        }

        private fun build(consumed: String, surah: Surah, first: String, last: String, script: QuranScript): QuranReference? {
            val from = first.toInt()
            val to = if (last.isEmpty()) from else last.toInt()
            if (from !in 1..surah.ayahs || to !in from..surah.ayahs || to - from >= MAX_AYAHS) return null
            return QuranReference(consumed, surah, from, to, script)
        }

        /** Arabic and Persian digits as 0 to 9, one for one, so lengths hold. */
        private fun westernDigits(text: String): String = buildString(text.length) {
            for (c in text) {
                append(
                    when (c) {
                        in '\u0660'..'\u0669' -> '0' + (c - '\u0660')
                        in '\u06F0'..'\u06F9' -> '0' + (c - '\u06F0')
                        else -> c
                    },
                )
            }
        }

        private const val SURE_AYAH = 100
        private const val QUARTERS = 4
    }
}
