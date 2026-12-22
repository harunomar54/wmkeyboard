package com.wasimaster.wmkeyboard.core.quran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Every way a surah's name is commonly typed finds that surah, and ordinary words find none. */
class QuranSurahsTest {

    /** Number, then spellings; a hyphen is tried as a hyphen and as a space. */
    private val spellings = """
        1 fatiha fatihah fateha fatihaa fatheha alfatiha al-fatiha al_fatiha faatiha
        2 baqarah baqara bakara bakarah baqra baqarrah albaqarah al-baqara bakarra baqqarah bakhara bacara
        3 imran ali-imran aal-e-imran al-imran ale-imran aali-imran aliimran alimran imraan al-i-imran
        4 nisa nisaa nissa an-nisa annisa al-nisa nisah
        5 maidah maida ma'idah maeda maaida mayida al-maida almaidah maidha
        6 anam an'am anaam al-anam al-an'aam alanam
        7 araf a'raf araaf al-araf al-a'raaf alaraf
        8 anfal anfaal al-anfal alanfaal
        9 tawbah tawba taubah tauba tobah toba at-tawbah attawba al-tawba taubat bara'ah
        10 yunus younus yunis younis yoonus yunoos
        11 hud hood houd
        12 yusuf yousuf yousef yoosuf yusef yousaf yosuf
        13 rad ra'd raad ar-rad arrad al-rad
        14 ibrahim ibraheem ebrahim ibraahim ibrahem
        15 hijr hejr al-hijr alhijr hijar
        16 nahl an-nahl annahl nahal al-nahl
        17 isra israa al-isra alisra bani-israel bani-israil
        18 kahf kahaf al-kahf alkahf kehf kahff
        19 maryam mariam miriam meryem maryum mariyam
        20 taha ta-ha taaha toha
        21 anbiya ambiya anbiyaa al-anbiya anbiyah ambiyaa al-anbya
        22 hajj haj al-hajj alhajj
        23 muminun mu'minun muminoon mominoon mu'minoon al-muminun mominun mumineen
        24 nur noor nour an-nur annur al-noor an-noor
        25 furqan furqaan furkan al-furqan forqan
        26 shuara shu'ara shuaraa ash-shuara asshuara
        27 naml an-naml namal annaml
        28 qasas al-qasas kasas qassas qasaas
        29 ankabut ankaboot ankabout al-ankabut
        30 rum room ar-rum arrum al-room
        31 luqman lukman luqmaan loqman
        32 sajdah sajda as-sajdah assajda al-sajda sejda
        33 ahzab ahzaab al-ahzab alahzab
        34 saba saba' sabaa
        35 fatir faatir fathir
        36 yasin yaseen ya-sin ya-seen yassin yaasin yaseeen yasiin
        37 saffat saaffat as-saffat assaffat safat saffaat
        38 sad saad suad
        39 zumar az-zumar zumur azzumar
        40 ghafir gafir ghaafir mumin
        41 fussilat fusilat fussilaat fusselat ha-mim-sajdah
        42 shura shuraa shoora ash-shura
        43 zukhruf az-zukhruf zukruf zukhroof zokhrof
        44 dukhan ad-dukhan dukhaan dukan addukhan
        45 jathiyah jathiya jasiya jaasiyah al-jathiya jathia
        46 ahqaf ahqaaf ahkaf al-ahqaf
        47 muhammad mohammed mohammad muhammed mohamed muhamad
        48 fath al-fath fateh fatah alfath
        49 hujurat hujraat al-hujurat hujurath hujurat hojorat
        50 qaf qaaf kaf
        51 dhariyat zariyat adh-dhariyat thariyat dhaariyat zaariyat dariyat
        52 tur toor at-tur attur
        53 najm an-najm najam annajm
        54 qamar al-qamar kamar qamer
        55 rahman rahmaan ar-rahman arrahman rehman al-rahman rahmann
        56 waqiah waqia waqi'ah waqiya al-waqiah waaqia alwaqia waqeah waqea vaqia
        57 hadid hadeed al-hadid
        58 mujadila mujadalah mujadilah mujadala
        59 hashr al-hashr hasher hashar
        60 mumtahanah mumtahina mumtahana al-mumtahanah mumtahinah
        61 saff saf as-saff assaff
        62 jumuah jumah jumu'ah jummah jumma al-jumuah juma jumuaa
        63 munafiqun munafiqoon munafiqeen al-munafiqun
        64 taghabun taghaabun at-taghabun tagabun
        65 talaq talaaq at-talaq attalaq talak
        66 tahrim tahreem at-tahrim attahreem al-tahrim tehrim tahrem taahrim tahrm
        67 mulk al-mulk almulk mulq molk
        68 qalam al-qalam qalum kalam
        69 haqqah haqqa al-haqqah haaqqah haqah
        70 maarij ma'arij al-maarij maarij
        71 nuh nooh nouh
        72 jinn jin al-jinn aljinn
        73 muzzammil muzammil muzzamil al-muzzammil muzamil
        74 muddaththir muddathir mudathir muddassir mudassir muddatthir al-muddathir
        75 qiyamah qiyama qiyaamah al-qiyamah kiyama qiamah
        76 insan insaan al-insan dahr
        77 mursalat mursalaat al-mursalat
        78 naba an-naba annaba nabaa naba'
        79 naziat nazi'at an-naziat naaziaat annaziat
        80 abasa abassa 'abasa
        81 takwir takweer at-takwir attakwir
        82 infitar infitaar al-infitar
        83 mutaffifin mutaffifeen mutafifeen al-mutaffifin
        84 inshiqaq inshiqaaq al-inshiqaq inshikak
        85 buruj burooj al-buruj
        86 tariq taariq at-tariq attariq tareq
        87 ala a'la aala al-ala al-a'la alaa
        88 ghashiyah ghashiya al-ghashiyah gashiya ghaashiyah
        89 fajr al-fajr alfajr fajar
        90 balad al-balad albalad
        91 shams ash-shams asshams al-shams
        92 layl lail al-layl allayl al-lail leyl
        93 duha dhuha ad-duha adduha zuha al-duha
        94 sharh inshirah ash-sharh alam-nashrah
        95 tin teen at-tin attin at-teen
        96 alaq al-alaq iqra alalaq
        97 qadr al-qadr qadar alqadr
        98 bayyinah bayyina bayinah al-bayyinah baiyinah
        99 zalzalah zilzal zalzala az-zalzalah zilzaal
        100 adiyat aadiyat al-adiyat adiyaat
        101 qariah qaria al-qariah qaari'ah
        102 takathur takaathur at-takathur attakathur takasur
        103 asr al-asr alasr
        104 humazah humaza al-humazah
        105 fil feel al-fil alfeel
        106 quraysh quraish quresh kuraish
        107 maun ma'un maoon al-maun
        108 kawthar kauthar kausar kawsar kosar al-kawthar alkauthar kowsar kouthar
        109 kafirun kafiroon kaafiroon al-kafirun alkafiroon kafirun
        110 nasr an-nasr annasr al-nasr
        111 masad lahab al-masad al-lahab
        112 ikhlas ikhlaas al-ikhlas iklas ikhlass alikhlas
        113 falaq al-falaq alfalaq falak
        114 nas naas an-nas annas al-nas an-naas
        2 البقره بقره
        18 كهف الكهف
        17 الاسراء الإسراء
        66 التحريم تحريم
        36 يس
        114 الناس
        78 النبا النبإ
    """.trimIndent()

    @Test
    fun `the list is the mushaf's`() {
        assertEquals((1..114).toList(), QuranSurahs.all.map { it.number })
        assertEquals(6236, QuranSurahs.all.sumOf { it.ayahs })
    }

    @Test
    fun `every spelling finds its surah`() {
        val wrong = spellings.lines().flatMap { line ->
            val words = line.trim().split(' ')
            words.drop(1).flatMap { listOf(it, it.replace('-', ' ')) }.distinct()
                .filter { QuranSurahs.byName(it)?.number != words[0].toInt() }
                .map { "$it -> ${QuranSurahs.byName(it)?.english}, wanted ${words[0]}" }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test
    fun `a name's last word is enough to look at the field`() {
        val missed = spellings.lines().flatMap { line -> line.trim().split(' ').drop(1) }
            .map { it.substringAfterLast('-') }
            .filterNot(QuranSurahs::couldEndName)
        assertEquals(emptyList<String>(), missed)
    }

    @Test
    fun `an ordinary word after surah is left alone`() {
        val words = "is was in on of the and that this which from for number name names every about again recited " +
            "today please now no not nor after before with by to me my we you he she it are be will can says said " +
            "recitation tonight together first last one ten chapter moon fall allah al an ya ha"
        assertEquals(emptyList<String>(), words.split(' ').filter { QuranSurahs.match("surah $it") != null })
    }

    @Test
    fun `the words surah and the name become the proper spelling`() {
        fun put(typed: String) = QuranSurahs.match(typed)?.let { typed.removeSuffix(it.consumed) + it.text }
        assertEquals("read Surah At-Tahrim", put("read surah tahreem"))
        assertEquals("Surah At-Tahrim", put("Soorah at tehrim"))
        assertEquals("Surah Al-Baqarah", put("suratul baqara"))
        assertEquals("Surah Al-Mulk", put("surat-ul-mulk"))
        assertEquals("Surah Ali 'Imran", put("surah ale imran"))
        assertEquals("سورة البقرة", put("سوره البقره"))
        assertNull(put("Surah Al-Mulk"))
        assertNull(put("mulk"))
        assertNull(put("surah al"))
    }

    @Test
    fun `the word after a name is never taken for part of it`() {
        val after = listOf("is", "a", "as", "in", "at", "and", "i", "he", "has", "an", "on", "so", "was", "h", "n", "t")
        val eaten = QuranSurahs.all.flatMap { s -> after.map { "Surah ${s.english} $it" } }
            .filter { QuranSurahs.match(it) != null }
        assertEquals(emptyList<String>(), eaten)
    }
}
