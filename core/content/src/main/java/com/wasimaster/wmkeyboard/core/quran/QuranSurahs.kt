package com.wasimaster.wmkeyboard.core.quran

import java.text.Normalizer
import java.util.Locale

/**
 * A surah: its place in the mushaf, its name as each script writes it, and how
 * many ayahs it has. [aliases] are its other names and the spellings
 * [QuranSurahs.fold] cannot bring to the same key, separated by `|`.
 */
class Surah(val number: Int, val arabic: String, val english: String, val ayahs: Int, internal val aliases: String)

/** Text to put in place of [consumed], which ends at the caret. */
class QuranText(val consumed: String, val text: String)

/**
 * The 114 surahs and the names people type for them.
 *
 * A name is matched by how it sounds, not by a list of spellings: `tahreem`,
 * `tehrim` and `at-tahrīm` fold to one key, and a longer name forgives a letter
 * or two on top of that. It is only ever asked about a word behind "surah" (or
 * one with a verse number on it), so a name that is also an ordinary word
 * costs nothing in ordinary typing.
 */
object QuranSurahs {

    /** Names and ayah counts of the Hafs mushaf, from the Quran metadata at quran.com. */
    val all: List<Surah> = listOf(
        Surah(1, "الفاتحة", "Al-Fatihah", 7, "fatheha|fathiha|fatihatul kitab|umm al kitab|hamd|الحمد"),
        Surah(2, "البقرة", "Al-Baqarah", 286, ""),
        Surah(3, "آل عمران", "Ali 'Imran", 200, "ali imran|ale imran|al e imran|aal imran|aal e imran|al i imran|ala imran|imran|emraan"),
        Surah(4, "النساء", "An-Nisa", 176, "nissa"),
        Surah(5, "المائدة", "Al-Ma'idah", 120, "maeda|maedah|maidha|maidhah|maaedah|mayidah"),
        Surah(6, "الأنعام", "Al-An'am", 165, "enam|inam"),
        Surah(7, "الأعراف", "Al-A'raf", 206, "aaraaf|earaf"),
        Surah(8, "الأنفال", "Al-Anfal", 75, "infal"),
        Surah(9, "التوبة", "At-Tawbah", 129, "baraah|bara'a|bara'at|toba|touba|tawbat|براءة"),
        Surah(10, "يونس", "Yunus", 109, "younis|yoonus|jonah"),
        Surah(11, "هود", "Hud", 123, "hood|houd"),
        Surah(12, "يوسف", "Yusuf", 111, "yousef|yousuf|yusef|yousaf|joseph"),
        Surah(13, "الرعد", "Ar-Ra'd", 43, "raad|rad|ra'ad"),
        Surah(14, "إبراهيم", "Ibrahim", 52, "ebrahim|ibraheem|abraham"),
        Surah(15, "الحجر", "Al-Hijr", 99, "hejr|hijar"),
        Surah(16, "النحل", "An-Nahl", 128, "nahal"),
        Surah(17, "الإسراء", "Al-Isra", 111, "bani israel|bani israil|bani israeel|asra|بني إسرائيل"),
        Surah(18, "الكهف", "Al-Kahf", 110, "kahaf|kehf|kahfi|qahf|khaf|kaff"),
        Surah(19, "مريم", "Maryam", 98, "mariam|meryem|miriam|mary"),
        Surah(20, "طه", "Taha", 135, "ta ha|toha|thaha"),
        Surah(21, "الأنبياء", "Al-Anbiya", 112, "ambiya|ambia|enbiya|anbia"),
        Surah(22, "الحج", "Al-Hajj", 78, "haj|hadj"),
        Surah(23, "المؤمنون", "Al-Mu'minun", 118, "mominoon|mominun|mumineen|muminin"),
        Surah(24, "النور", "An-Nur", 64, "noor|nour"),
        Surah(25, "الفرقان", "Al-Furqan", 77, "furkan|forqan|furqaan"),
        Surah(26, "الشعراء", "Ash-Shu'ara", 227, "shoara|shuara|shu'araa|shoaraa"),
        Surah(27, "النمل", "An-Naml", 93, "namal"),
        Surah(28, "القصص", "Al-Qasas", 88, "kasas|qissas"),
        Surah(29, "العنكبوت", "Al-'Ankabut", 69, "ankaboot|ankabout|ankabut"),
        Surah(30, "الروم", "Ar-Rum", 60, "room|roum"),
        Surah(31, "لقمان", "Luqman", 34, "lokman|luqmaan|loqman"),
        Surah(32, "السجدة", "As-Sajdah", 30, "sajda|sejda|alif lam mim sajdah"),
        Surah(33, "الأحزاب", "Al-Ahzab", 73, "ahzaab|azhab"),
        Surah(34, "سبأ", "Saba", 54, "sabaa|sheba"),
        Surah(35, "فاطر", "Fatir", 45, "faatir|malaika|malaikah"),
        Surah(36, "يس", "Ya-Sin", 83, "yaseen|yasen|yassin|ya seen|yaasin|yasiin"),
        Surah(37, "الصافات", "As-Saffat", 182, "saaffat|safaat|saffaat|safat"),
        Surah(38, "ص", "Sad", 88, "saad|suad|swad"),
        Surah(39, "الزمر", "Az-Zumar", 75, "zumur|zomar|zumer"),
        Surah(40, "غافر", "Ghafir", 85, "mumin|momin|mu'min|gafir|ghaafir|المؤمن"),
        Surah(41, "فصلت", "Fussilat", 54, "fusilat|ha mim sajdah|ha mim as sajdah|hamim sajdah|حم السجدة"),
        Surah(42, "الشورى", "Ash-Shura", 53, "shoora|shoura|shuraa"),
        Surah(43, "الزخرف", "Az-Zukhruf", 89, "zukhruff|zokhrof|zukhraf"),
        Surah(44, "الدخان", "Ad-Dukhan", 59, "dukhaan|dokhan"),
        Surah(45, "الجاثية", "Al-Jathiyah", 37, "jasiya|jathiya|jaathiyah"),
        Surah(46, "الأحقاف", "Al-Ahqaf", 35, "ahkaf|ahqaaf"),
        Surah(47, "محمد", "Muhammad", 38, "mohammed|mohamed|muhammed|mohammad|qital|القتال"),
        Surah(48, "الفتح", "Al-Fath", 29, "fateh|fat'h|fatah"),
        Surah(49, "الحجرات", "Al-Hujurat", 18, "hujrat|hujuraat|hojorat|hujraat"),
        Surah(50, "ق", "Qaf", 45, "kaf|qaaf|kaaf"),
        Surah(51, "الذاريات", "Adh-Dhariyat", 60, "zariyat|thariyat|dhariat|zaariyat|dariyat|daariyat"),
        Surah(52, "الطور", "At-Tur", 49, "toor|tour"),
        Surah(53, "النجم", "An-Najm", 62, "najam|nejm"),
        Surah(54, "القمر", "Al-Qamar", 55, "kamar|qamer"),
        Surah(55, "الرحمن", "Ar-Rahman", 78, "rehman|rahmaan|rehmaan|rahmon"),
        Surah(56, "الواقعة", "Al-Waqi'ah", 96, "waqia|waqiya|waqi'a|waaqiah|waqeea|waqiaa"),
        Surah(57, "الحديد", "Al-Hadid", 29, "hadeed|hadid"),
        Surah(58, "المجادلة", "Al-Mujadila", 22, "mujadalah|mujadala|mujaadila|mujadlah"),
        Surah(59, "الحشر", "Al-Hashr", 24, "hasher|hashar"),
        Surah(60, "الممتحنة", "Al-Mumtahanah", 13, "mumtahina|mumtahinah|mumtahena|imtihan"),
        Surah(61, "الصف", "As-Saf", 14, "saff"),
        Surah(62, "الجمعة", "Al-Jumu'ah", 11, "jumuah|jumah|jumma|jummah|juma|jumua|jumu'a"),
        Surah(63, "المنافقون", "Al-Munafiqun", 11, "munafiqoon|munafiqeen|munafikun|munafiqin"),
        Surah(64, "التغابن", "At-Taghabun", 18, "taghaabun|tagabun|taghabon"),
        Surah(65, "الطلاق", "At-Talaq", 12, "talaaq|talak"),
        Surah(66, "التحريم", "At-Tahrim", 12, "tahreem|tehrim|tahrem"),
        Surah(67, "الملك", "Al-Mulk", 30, "mulq|molk|tabarak|moulk"),
        Surah(68, "القلم", "Al-Qalam", 52, "qalum|kalam|nun|noon"),
        Surah(69, "الحاقة", "Al-Haqqah", 52, "haaqqah|haaqah|haqa|haqqa"),
        Surah(70, "المعارج", "Al-Ma'arij", 44, "maarij|ma'arij|mearij|maaarij"),
        Surah(71, "نوح", "Nuh", 28, "nooh|nouh|noah"),
        Surah(72, "الجن", "Al-Jinn", 28, "jin|jinnat|djinn"),
        Surah(73, "المزمل", "Al-Muzzammil", 20, "muzzamil|muzamil|muzammil|mozammel"),
        Surah(74, "المدثر", "Al-Muddaththir", 56, "muddathir|mudathir|muddassir|mudassir|mudathar|mudaththir"),
        Surah(75, "القيامة", "Al-Qiyamah", 40, "qiyama|qiyaamah|kiyamah|qiamah|qiyamat"),
        Surah(76, "الإنسان", "Al-Insan", 31, "insaan|dahr|ensan|الدهر"),
        Surah(77, "المرسلات", "Al-Mursalat", 50, "mursalaat|morsalat"),
        Surah(78, "النبأ", "An-Naba", 40, "nabaa|amma|nebe"),
        Surah(79, "النازعات", "An-Nazi'at", 46, "naziat|naazi'aat|naziaat|nazi'at"),
        Surah(80, "عبس", "'Abasa", 42, "abasa|abassa|abese"),
        Surah(81, "التكوير", "At-Takwir", 29, "takweer|takwer|taqwir"),
        Surah(82, "الانفطار", "Al-Infitar", 19, "infitaar|enfetar"),
        Surah(83, "المطففين", "Al-Mutaffifin", 36, "mutaffifeen|mutafifin|mutaffifoon|tatfif|tatfeef|التطفيف"),
        Surah(84, "الانشقاق", "Al-Inshiqaq", 25, "inshiqaaq|inshikak|enshiqaq"),
        Surah(85, "البروج", "Al-Buruj", 22, "burooj|borooj|buruuj"),
        Surah(86, "الطارق", "At-Tariq", 17, "tareq|taariq|tarik"),
        Surah(87, "الأعلى", "Al-A'la", 19, "aala|a'laa|a'la|alaa|ahla"),
        Surah(88, "الغاشية", "Al-Ghashiyah", 26, "gashiya|gashiyah|ghaashiyah|ghasiya|ghashia"),
        Surah(89, "الفجر", "Al-Fajr", 30, "fajar|fejr"),
        Surah(90, "البلد", "Al-Balad", 20, "beled|balad"),
        Surah(91, "الشمس", "Ash-Shams", 15, "shamsh|shames|shems"),
        Surah(92, "الليل", "Al-Layl", 21, "lail|leyl|lailah|laylah"),
        Surah(93, "الضحى", "Ad-Duha", 11, "duhaa|dhuha|zuha|duhah|doha"),
        Surah(94, "الشرح", "Ash-Sharh", 8, "inshirah|inshiraah|alam nashrah|sharah|insirah|الانشراح"),
        Surah(95, "التين", "At-Tin", 8, "teen|tiin"),
        Surah(96, "العلق", "Al-'Alaq", 19, "alak|iqra|iqraa|اقرأ"),
        Surah(97, "القدر", "Al-Qadr", 5, "qadar|kadr|kader|qader"),
        Surah(98, "البينة", "Al-Bayyinah", 8, "bayyina|baiyina|bayina|bayyinat"),
        Surah(99, "الزلزلة", "Az-Zalzalah", 8, "zilzal|zalzala|zilzala|zelzal|الزلزال"),
        Surah(100, "العاديات", "Al-'Adiyat", 11, "adiyaat|aadiyat|adiat|aadiyaat"),
        Surah(101, "القارعة", "Al-Qari'ah", 11, "qaria|qaari'ah|kariah|qariya|qaariah"),
        Surah(102, "التكاثر", "At-Takathur", 8, "takasur|takaathur|takaasur|takathor"),
        Surah(103, "العصر", "Al-'Asr", 3, "asar|aser"),
        Surah(104, "الهمزة", "Al-Humazah", 9, "humaza|hamza|humazaah|humaza"),
        Surah(105, "الفيل", "Al-Fil", 5, "feel|feil"),
        Surah(106, "قريش", "Quraysh", 4, "quraish|kuraish|quresh|qoreish|quraysh|koraysh"),
        Surah(107, "الماعون", "Al-Ma'un", 7, "maoon|maun|ma'oon|maa'un|maaoon"),
        Surah(108, "الكوثر", "Al-Kawthar", 3, "kauthar|kausar|kawsar|kosar|kowthar|kothar|kausar"),
        Surah(109, "الكافرون", "Al-Kafirun", 6, "kafiroon|kaafiroon|kafiruun|kafirin|kafiroun"),
        Surah(110, "النصر", "An-Nasr", 3, "nasar|nasser|nasur"),
        Surah(111, "المسد", "Al-Masad", 5, "lahab|abi lahab|masadd|tabbat|اللهب"),
        Surah(112, "الإخلاص", "Al-Ikhlas", 4, "ikhlaas|iklas|ekhlas|tawhid|tauhid|qul huwallah|التوحيد"),
        Surah(113, "الفلق", "Al-Falaq", 5, "falak|falaaq"),
        Surah(114, "الناس", "An-Nas", 6, "naas"),
    )

    private val leads = Regex("(?:s(?:u|uu|oo|ou|o)r+(?:a+t|a+h?|e+h?)(?:[- ]?u[lnrstz])?|سورة|سوره|سُورَة)")
    private val articles = setOf(
        "al", "el", "ul", "an", "ar", "as", "at", "ash", "ad", "adh", "az", "ath", "aal", "all", "en", "er", "es", "et",
    )
    /** Ordinary words that sound like a surah's name and are not a way to write one. */
    private val plainWords = setOf(
        "nor", "non", "mon", "moon", "fall", "fell", "fill", "fail", "fate", "marry", "cases", "annual", "allah",
    )
    /** An article written onto the name: `albaqarah`, `annisa`. */
    private val gluedArticle = Regex("^(?:al|el|ul|ash|adh|ath|an|ar|as|at|ad|az)(?=.{3})")
    private val nameWord = Regex("[\\p{L}\\p{M}'’‘ʿʾ`-]+")

    /** Folded name to surah. */
    private val byKey: Map<String, Surah> by lazy {
        val keys = HashMap<String, Surah>()
        // The names proper go in first, so another surah's alias never takes one.
        for (s in all) {
            for (key in keysOf(s.english) + keysOf(s.arabic)) keys.putIfAbsent(key, s)
        }
        for (s in all) {
            for (alias in s.aliases.split('|')) {
                for (key in keysOf(alias)) keys.putIfAbsent(key, s)
            }
        }
        keys
    }

    /** The surah [name] means, or null. With [exact], only a spelling that folds to a name. */
    fun byName(name: String, exact: Boolean = false): Surah? {
        if (name.lowercase(Locale.ROOT) in plainWords) return null
        val bare = words(name).dropWhile { it in articles }
        if (bare.isEmpty()) return null
        // Several words are a name only when they are one of the names that
        // have several. Run together, "al-Mulk is" is two letters off al-Mulk,
        // and the word after a name would be taken for the end of it.
        if (bare.size > 1) return phrase(words(name)).let(byPhrase::get) ?: byPhrase[phrase(bare)]
        val keys = keysOf(name) + keysOf(gluedArticle.replaceFirst(bare[0], ""))
        keys.firstNotNullOfOrNull { byKey[it] }?.let { return it }
        if (exact) return null
        return keys.firstNotNullOfOrNull(::nearest)
    }

    private fun phrase(words: List<String>): String = words.joinToString(" ", transform = ::fold)

    /** The names of several words, each word folded on its own. */
    private val byPhrase: Map<String, Surah> by lazy {
        val phrases = HashMap<String, Surah>()
        for (s in all) {
            for (name in listOf(s.english, s.arabic) + s.aliases.split('|')) {
                val words = words(name)
                if (words.size < 2) continue
                phrases.putIfAbsent(phrase(words), s)
                phrases.putIfAbsent(phrase(words.dropWhile { it in articles }), s)
            }
        }
        phrases
    }

    /**
     * Whether [word] could be the last word of a surah's name: the free half
     * of the question, asked of the word in hand before the field is read.
     */
    fun couldEndName(word: String): Boolean {
        if (word.length < 2) return false
        val key = fold(word)
        if (key.length < 2) return false
        if (key in lastWords || byName(word) != null) return true
        return key.length >= FUZZY_ONE && lastWords.any { it.length >= FUZZY_ONE && distance(key, it, 1) <= 1 }
    }

    /** Names of several words end in these. */
    private val lastWords: Set<String> by lazy {
        all.flatMapTo(HashSet()) { s ->
            (listOf(s.english, s.arabic) + s.aliases.split('|')).map { fold(words(it).lastOrNull().orEmpty()) }
        }.apply { remove("") }
    }

    /**
     * The surah named at the end of [before], behind the word "surah", and the
     * proper spelling to put in its place. Null when there is none, or when it
     * is already written that way.
     */
    fun match(before: String): QuranText? {
        val line = before.substringAfterLast('\n')
        val named = namedAtEnd(line) ?: return null
        val arabic = named.first.any { it in '\u0600'..'\u06FF' }
        val text = if (arabic) "سورة ${named.second.arabic}" else "Surah ${named.second.english}"
        return if (named.first == text) null else QuranText(named.first, text)
    }

    /** "surah" and the name behind it that end [line], as typed, with the surah meant. */
    internal fun namedAtEnd(line: String): Pair<String, Surah>? {
        val lead = leads.findAll(line.lowercase(Locale.ROOT)).lastOrNull { hit ->
            val ahead = line.getOrNull(hit.range.first - 1)
            val behind = line.getOrNull(hit.range.last + 1)
            (ahead == null || !ahead.isLetterOrDigit()) && (behind == ' ' || behind == '-')
        } ?: return null
        val name = line.substring(lead.range.last + 2)
        if (name.isBlank() || name.last().isWhitespace()) return null
        val typed = name.split(' ').filter { it.isNotEmpty() }
        if (typed.size > MAX_NAME_WORDS || typed.any { !nameWord.matches(it) }) return null
        val surah = byName(name) ?: return null
        return line.substring(lead.range.first) to surah
    }

    private fun words(name: String): List<String> =
        name.lowercase(Locale.ROOT).filterNot { it in "'’‘ʿʾ`" }.split(' ', '-').filter { it.isNotEmpty() }

    /** Every key [name] may stand under: whole, and without its article. */
    private fun keysOf(name: String): List<String> {
        val words = words(name)
        val bare = words.dropWhile { it in articles }
        if (bare.isEmpty()) return emptyList()
        val joined = bare.joinToString("")
        return listOf(words.joinToString(""), joined, joined.removePrefix("ال"))
            .map(::fold).filter { it.length > 1 || it == "ص" || it == "ق" }.distinct()
    }

    /** The one surah whose key is nearest to [key], within what its length allows. */
    private fun nearest(key: String): Surah? {
        val allowed = when {
            key.length >= FUZZY_TWO -> 2
            key.length >= FUZZY_ONE -> 1
            else -> return null
        }
        var best = allowed + 1
        var found: Surah? = null
        for ((name, surah) in byKey) {
            if (name.length < FUZZY_ONE || name[0] != key[0]) continue
            val d = distance(key, name, allowed)
            if (d < best) {
                best = d
                found = surah
            } else if (d == best && d <= allowed && found !== surah) {
                found = null
            }
        }
        return found
    }

    /**
     * The sound of a name, roughly: one spelling for each long vowel, each
     * pair of letters that stands for one Arabic one, and each letter English
     * writes two ways. Arabic keeps its letters and loses its marks.
     */
    internal fun fold(name: String): String {
        val plain = Normalizer.normalize(name.lowercase(Locale.ROOT), Normalizer.Form.NFD).filter { it.isLetter() && it !in "ʿʾʻʼـ" }
        if (plain.isEmpty()) return ""
        if (plain[0] in '\u0600'..'\u06FF') {
            return plain.map { arabicFolds[it] ?: it }.joinToString("")
        }
        var s = plain
        for ((from, to) in latinFolds) s = s.replace(from, to)
        val out = StringBuilder()
        for (c in s) if (out.isEmpty() || out.last() != c) out.append(c)
        // The silent h of ة: baqarah and baqara, but not the h of nuh.
        if (out.length > 3 && out.last() == 'h' && out[out.length - 2] in "aeiu") out.setLength(out.length - 1)
        return out.toString()
    }

    private val arabicFolds = mapOf('ٱ' to 'ا', 'ى' to 'ي', 'ة' to 'ه', 'ی' to 'ي', 'ک' to 'ك')

    /** In order. After these a doubled letter is one. */
    private val latinFolds = listOf(
        "kh" to "h", "gh" to "g", "sh" to "x", "th" to "s", "dh" to "z", "ph" to "f", "dj" to "j",
        "q" to "k", "c" to "k", "v" to "w",
        "ee" to "i", "oo" to "u", "ou" to "u", "aw" to "u", "au" to "u", "ow" to "u", "o" to "u", "w" to "u",
        "iy" to "i", "yy" to "y", "ay" to "e", "ai" to "e", "ey" to "e", "ei" to "e", "ae" to "e", "y" to "i",
    )

    /** Edits between [a] and [b], a swap of neighbours counting as one; more than [limit] is only "more". */
    private fun distance(a: String, b: String, limit: Int): Int {
        if (kotlin.math.abs(a.length - b.length) > limit) return limit + 1
        var older = IntArray(b.length + 1)
        var last = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val row = IntArray(b.length + 1)
            row[0] = i
            for (j in 1..b.length) {
                val same = if (a[i - 1] == b[j - 1]) 0 else 1
                var d = minOf(last[j] + 1, row[j - 1] + 1, last[j - 1] + same)
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) d = minOf(d, older[j - 2] + 1)
                row[j] = d
            }
            older = last
            last = row
        }
        return last[b.length]
    }

    private const val FUZZY_ONE = 5
    private const val FUZZY_TWO = 8
    private const val MAX_NAME_WORDS = 5
}
