package com.wasimaster.wmkeyboard.core.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranReferenceTest {

    private fun at(typed: String) = QuranReference.atEnd(typed)?.let { "${it.consumed} = ${it.label}" }

    @Test
    fun `a reference is read from the end of the line`() {
        assertEquals("q2:255 = Al-Baqarah 2:255", at("see q2:255"))
        assertEquals("2:255 = Al-Baqarah 2:255", at("see 2:255"))
        assertEquals("q112:1-4 = Al-Ikhlas 112:1-4", at("q112:1-4"))
        assertEquals("surah kahf:10 = Al-Kahf 18:10", at("read surah kahf:10"))
        assertEquals("Surah Al-Kahf: 10 = Al-Kahf 18:10", at("Surah Al-Kahf: 10"))
        assertEquals("al-kahf:10 = Al-Kahf 18:10", at("read al-kahf:10"))
        assertEquals("البقرة:255 = Al-Baqarah 2:255", at("البقرة:255"))
        assertEquals("٢:٢٥٥ = Al-Baqarah 2:255", at("٢:٢٥٥"))
    }

    @Test
    fun `times, ratios, quarters, citations and numbers no ayah has are left alone`() {
        for (typed in listOf(
            "at 2:30", "12:45", "80:20", "Q2:15", "Quran 2:255", "(Quran 2:255", "q1:8", "q115:1", "10:255",
            "1:2:255", "x2:255", "Yusuf: 10", "hello:10", "q2:1-286", "q2:20-10",
        )) {
            assertNull(typed, at(typed))
        }
    }

    @Test
    fun `the letter in front picks the language`() {
        assertEquals(QuranScript.ARABIC, QuranReference.atEnd("q2:2")?.script)
        assertEquals(QuranScript.ENGLISH, QuranReference.atEnd("qe2:2")?.script)
        assertEquals(QuranScript.BOTH, QuranReference.atEnd("qb2:2")?.script)
        assertTrue(QuranReference.isLead("qe18"))
        assertFalse(QuranReference.isLead("quit"))
    }

    /** Al-Fatihah and the opening of al-Baqarah, as Tanzil lays the file out. */
    private val sample = listOf(
        "# notice",
        "",
        "1|1|بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
        "1|2|ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَـٰلَمِينَ",
        "1|3|ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
        "1|4|مَـٰلِكِ يَوْمِ ٱلدِّينِ",
        "1|5|إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
        "1|6|ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
        "1|7|صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ",
        "2|1|بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ الٓمٓ",
        "2|2|ذَٰلِكَ ٱلْكِتَـٰبُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ",
    )

    private fun verses(lines: List<String>) = QuranVerses { path ->
        lines.joinToString("\n").byteInputStream().takeIf { path == QuranVerses.ARABIC }
    }

    private fun textOf(line: Int) = sample[line].substringAfterLast('|')

    @Test
    fun `an ayah goes in between its brackets with where it is from`() {
        val verses = verses(sample)
        assertEquals("﴿${textOf(6)}﴾ [الفاتحة: ٥]", verses.render(QuranReference.atEnd("q1:5")!!))
        assertEquals("﴿${textOf(3)} ۝ ${textOf(4)}﴾ [الفاتحة: ٢-٣]", verses.render(QuranReference.atEnd("q1:2-3")!!))
        assertEquals("﴿${textOf(10)}﴾ [البقرة: ٢]", verses.render(QuranReference.atEnd("q2:2")!!))
    }

    @Test
    fun `the basmala is al-Fatihah's first ayah and no part of al-Baqarah's`() {
        val verses = verses(sample)
        assertEquals("﴿${textOf(2)}﴾ [الفاتحة: ١]", verses.render(QuranReference.atEnd("q1:1")!!))
        assertEquals("﴿${textOf(9).substringAfterLast(' ')}﴾ [البقرة: ١]", verses.render(QuranReference.atEnd("q2:1")!!))
    }

    @Test
    fun `the plain layout reads the same`() {
        val plain = verses(sample.map { it.substringAfterLast('|') })
        assertEquals(verses(sample).render(QuranReference.atEnd("q2:2")!!), plain.render(QuranReference.atEnd("q2:2")!!))
    }

    @Test
    fun `a text that is missing or out of order puts in nothing`() {
        assertNull(verses(sample).render(QuranReference.atEnd("q3:1")!!))
        assertNull(verses(sample).render(QuranReference.atEnd("qe1:1")!!))
        assertNull(verses(sample - sample[4]).render(QuranReference.atEnd("q2:1")!!))
        assertFalse(QuranVerses { null }.available())
    }
}
