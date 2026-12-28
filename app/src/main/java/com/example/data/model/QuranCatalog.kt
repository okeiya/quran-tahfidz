package com.example.data.model

data class SurahMeta(
    val number: Int,
    val nameArabic: String,
    val nameLatin: String,
    val meaningId: String,
    val revelationType: String, // "Makkiyah" or "Madaniyah"
    val ayahCount: Int,
    val globalStartAyah: Int
)

data class ReciterMeta(
    val id: String,
    val name: String,
    val origin: String,
    val style: String,
    val bitrate: Int = 128
)

data class JuzMeta(
    val number: Int,
    val nameArabic: String,
    val nameLatin: String,
    val startSurah: Int,
    val startAyah: Int
)

object QuranCatalog {

    val reciters: List<ReciterMeta> = listOf(
        ReciterMeta(
            id = "ar.alafasy",
            name = "Mishary Rashid Alafasy",
            origin = "Kuwait",
            style = "Murattal",
            bitrate = 128
        ),
        ReciterMeta(
            id = "ar.husary",
            name = "Mahmoud Khalil Al-Husary",
            origin = "Mesir",
            style = "Murattal Tartil",
            bitrate = 128
        ),
        ReciterMeta(
            id = "ar.abdulbasitmurattal",
            name = "Abdul Basit Abdus Samad",
            origin = "Mesir",
            style = "Murattal",
            bitrate = 192
        ),
        ReciterMeta(
            id = "ar.minshawi",
            name = "Muhammad Siddiq Al-Minshawi",
            origin = "Mesir",
            style = "Murattal",
            bitrate = 128
        ),
        ReciterMeta(
            id = "ar.mahermuaiqly",
            name = "Maher Al-Muaiqly",
            origin = "Arab Saudi",
            style = "Murattal",
            bitrate = 128
        ),
        ReciterMeta(
            id = "ar.saoodshuraym",
            name = "Saud Al-Shuraim",
            origin = "Arab Saudi",
            style = "Murattal",
            bitrate = 64
        )
    )

    fun reciterById(id: String): ReciterMeta =
        reciters.firstOrNull { it.id == id } ?: reciters.first()

    fun audioUrlForAyah(reciterId: String, globalAyahNumber: Int): String {
        val reciter = reciterById(reciterId)
        return "https://cdn.islamic.network/quran/audio/${reciter.bitrate}/${reciter.id}/$globalAyahNumber.mp3"
    }

    private data class RawSurah(
        val number: Int,
        val arabic: String,
        val latin: String,
        val meaning: String,
        val type: String,
        val ayahs: Int
    )

    private val rawSurahs = listOf(
        RawSurah(1, "الفاتحة", "Al-Fatihah", "Pembukaan", "Makkiyah", 7),
        RawSurah(2, "البقرة", "Al-Baqarah", "Sapi Betina", "Madaniyah", 286),
        RawSurah(3, "آل عمران", "Ali 'Imran", "Keluarga Imran", "Madaniyah", 200),
        RawSurah(4, "النساء", "An-Nisa'", "Wanita", "Madaniyah", 176),
        RawSurah(5, "المائدة", "Al-Ma'idah", "Hidangan", "Madaniyah", 120),
        RawSurah(6, "الأنعام", "Al-An'am", "Binatang Ternak", "Makkiyah", 165),
        RawSurah(7, "الأعراف", "Al-A'raf", "Tempat Tertinggi", "Makkiyah", 206),
        RawSurah(8, "الأنفال", "Al-Anfal", "Rampasan Perang", "Madaniyah", 75),
        RawSurah(9, "التوبة", "At-Taubah", "Pengampunan", "Madaniyah", 129),
        RawSurah(10, "يونس", "Yunus", "Yunus", "Makkiyah", 109),
        RawSurah(11, "هود", "Hud", "Hud", "Makkiyah", 123),
        RawSurah(12, "يوسف", "Yusuf", "Yusuf", "Makkiyah", 111),
        RawSurah(13, "الرعد", "Ar-Ra'd", "Guruh", "Madaniyah", 43),
        RawSurah(14, "إبراهيم", "Ibrahim", "Ibrahim", "Makkiyah", 52),
        RawSurah(15, "الحجر", "Al-Hijr", "Al-Hijr", "Makkiyah", 99),
        RawSurah(16, "النحل", "An-Nahl", "Lebah", "Makkiyah", 128),
        RawSurah(17, "الإسراء", "Al-Isra'", "Perjalanan Malam", "Makkiyah", 111),
        RawSurah(18, "الكهف", "Al-Kahf", "Gua", "Makkiyah", 110),
        RawSurah(19, "مريم", "Maryam", "Maryam", "Makkiyah", 98),
        RawSurah(20, "طه", "Taha", "Taha", "Makkiyah", 135),
        RawSurah(21, "الأنبياء", "Al-Anbiya'", "Para Nabi", "Makkiyah", 112),
        RawSurah(22, "الحج", "Al-Hajj", "Haji", "Madaniyah", 78),
        RawSurah(23, "المؤمنون", "Al-Mu'minun", "Orang-Orang Mukmin", "Makkiyah", 118),
        RawSurah(24, "النور", "An-Nur", "Cahaya", "Madaniyah", 64),
        RawSurah(25, "الفرقان", "Al-Furqan", "Pembeda", "Makkiyah", 77),
        RawSurah(26, "الشعراء", "Asy-Syu'ara'", "Para Penyair", "Makkiyah", 227),
        RawSurah(27, "النمل", "An-Naml", "Semut", "Makkiyah", 93),
        RawSurah(28, "القصص", "Al-Qasas", "Kisah-Kisah", "Makkiyah", 88),
        RawSurah(29, "العنكبوت", "Al-'Ankabut", "Laba-Laba", "Makkiyah", 69),
        RawSurah(30, "الروم", "Ar-Rum", "Romawi", "Makkiyah", 60),
        RawSurah(31, "لقمان", "Luqman", "Luqman", "Makkiyah", 34),
        RawSurah(32, "السجدة", "As-Sajdah", "Sujud", "Makkiyah", 30),
        RawSurah(33, "الأحزاب", "Al-Ahzab", "Golongan Bersekutu", "Madaniyah", 73),
        RawSurah(34, "سبأ", "Saba'", "Kaum Saba'", "Makkiyah", 54),
        RawSurah(35, "فاطر", "Fatir", "Pencipta", "Makkiyah", 45),
        RawSurah(36, "يس", "Yasin", "Yasin", "Makkiyah", 83),
        RawSurah(37, "الصافات", "As-Saffat", "Barisan-Barisan", "Makkiyah", 182),
        RawSurah(38, "ص", "Sad", "Sad", "Makkiyah", 88),
        RawSurah(39, "الزمر", "Az-Zumar", "Rombongan", "Makkiyah", 75),
        RawSurah(40, "غافر", "Ghafir", "Maha Pengampun", "Makkiyah", 85),
        RawSurah(41, "فصلت", "Fussilat", "Yang Dijelaskan", "Makkiyah", 54),
        RawSurah(42, "الشورى", "Asy-Syura", "Musyawarah", "Makkiyah", 53),
        RawSurah(43, "الزخرف", "Az-Zukhruf", "Perhiasan", "Makkiyah", 89),
        RawSurah(44, "الدخان", "Ad-Dukhan", "Kabut", "Makkiyah", 59),
        RawSurah(45, "الجاثية", "Al-Jasiyah", "Yang Berlutut", "Makkiyah", 37),
        RawSurah(46, "الأحقاف", "Al-Ahqaf", "Bukit Pasir", "Makkiyah", 35),
        RawSurah(47, "محمد", "Muhammad", "Muhammad", "Madaniyah", 38),
        RawSurah(48, "الفتح", "Al-Fath", "Kemenangan", "Madaniyah", 29),
        RawSurah(49, "الحجرات", "Al-Hujurat", "Kamar-Kamar", "Madaniyah", 18),
        RawSurah(50, "ق", "Qaf", "Qaf", "Makkiyah", 45),
        RawSurah(51, "الذاريات", "Az-Zariyat", "Angin yang Menerbangkan", "Makkiyah", 60),
        RawSurah(52, "الطور", "At-Tur", "Bukit Tur", "Makkiyah", 49),
        RawSurah(53, "النجم", "An-Najm", "Bintang", "Makkiyah", 62),
        RawSurah(54, "القمر", "Al-Qamar", "Bulan", "Makkiyah", 55),
        RawSurah(55, "الرحمن", "Ar-Rahman", "Maha Pengasih", "Madaniyah", 78),
        RawSurah(56, "الواقعة", "Al-Waqi'ah", "Hari Kiamat", "Makkiyah", 96),
        RawSurah(57, "الحديد", "Al-Hadid", "Besi", "Madaniyah", 29),
        RawSurah(58, "المجادلة", "Al-Mujadalah", "Gugatan", "Madaniyah", 22),
        RawSurah(59, "الحشر", "Al-Hasyr", "Pengusiran", "Madaniyah", 24),
        RawSurah(60, "الممتحنة", "Al-Mumtahanah", "Wanita yang Diuji", "Madaniyah", 13),
        RawSurah(61, "الصف", "As-Saff", "Barisan", "Madaniyah", 14),
        RawSurah(62, "الجمعة", "Al-Jumu'ah", "Jumat", "Madaniyah", 11),
        RawSurah(63, "المنافقون", "Al-Munafiqun", "Orang-Orang Munafik", "Madaniyah", 11),
        RawSurah(64, "التغابن", "At-Tagabun", "Pengungkapan Kesalahan", "Madaniyah", 18),
        RawSurah(65, "الطلاق", "At-Talaq", "Talak", "Madaniyah", 12),
        RawSurah(66, "التحريم", "At-Tahrim", "Mengharamkan", "Madaniyah", 12),
        RawSurah(67, "الملك", "Al-Mulk", "Kerajaan", "Makkiyah", 30),
        RawSurah(68, "القلم", "Al-Qalam", "Pena", "Makkiyah", 52),
        RawSurah(69, "الحاقة", "Al-Haqqah", "Hari Kiamat", "Makkiyah", 52),
        RawSurah(70, "المعارج", "Al-Ma'arij", "Tempat Naik", "Makkiyah", 44),
        RawSurah(71, "نوح", "Nuh", "Nuh", "Makkiyah", 28),
        RawSurah(72, "الجن", "Al-Jinn", "Jin", "Makkiyah", 28),
        RawSurah(73, "المزمل", "Al-Muzzammil", "Orang yang Berselimut", "Makkiyah", 20),
        RawSurah(74, "المدثر", "Al-Muddassir", "Orang yang Berkemul", "Makkiyah", 56),
        RawSurah(75, "القيامة", "Al-Qiyamah", "Hari Kiamat", "Makkiyah", 40),
        RawSurah(76, "الإنسان", "Al-Insan", "Manusia", "Madaniyah", 31),
        RawSurah(77, "المرسلات", "Al-Mursalat", "Malaikat yang Diutus", "Makkiyah", 50),
        RawSurah(78, "النبأ", "An-Naba'", "Berita Besar", "Makkiyah", 40),
        RawSurah(79, "النازعات", "An-Nazi'at", "Malaikat yang Mencabut", "Makkiyah", 46),
        RawSurah(80, "عبس", "'Abasa", "Bermuka Masam", "Makkiyah", 42),
        RawSurah(81, "التكوير", "At-Takwir", "Menggulung", "Makkiyah", 29),
        RawSurah(82, "الانفطار", "Al-Infitar", "Terbelah", "Makkiyah", 19),
        RawSurah(83, "المطففين", "Al-Mutaffifin", "Orang-Orang Curang", "Makkiyah", 36),
        RawSurah(84, "الانشقاق", "Al-Insyiqaq", "Terbelah", "Makkiyah", 25),
        RawSurah(85, "البروج", "Al-Buruj", "Gugusan Bintang", "Makkiyah", 22),
        RawSurah(86, "الطارق", "At-Tariq", "Yang Datang Malam Hari", "Makkiyah", 17),
        RawSurah(87, "الأعلى", "Al-A'la", "Maha Tinggi", "Makkiyah", 19),
        RawSurah(88, "الغاشية", "Al-Gasyiyah", "Hari Pembalasan", "Makkiyah", 26),
        RawSurah(89, "الفجر", "Al-Fajr", "Fajar", "Makkiyah", 30),
        RawSurah(90, "البلد", "Al-Balad", "Negeri", "Makkiyah", 20),
        RawSurah(91, "الشمس", "Asy-Syams", "Matahari", "Makkiyah", 15),
        RawSurah(92, "الليل", "Al-Lail", "Malam", "Makkiyah", 21),
        RawSurah(93, "الضحى", "Ad-Duha", "Duha", "Makkiyah", 11),
        RawSurah(94, "الشرح", "Asy-Syarh", "Kelapangan", "Makkiyah", 8),
        RawSurah(95, "التين", "At-Tin", "Buah Tin", "Makkiyah", 8),
        RawSurah(96, "العلق", "Al-'Alaq", "Segumpal Darah", "Makkiyah", 19),
        RawSurah(97, "القدر", "Al-Qadr", "Kemuliaan", "Makkiyah", 5),
        RawSurah(98, "البينة", "Al-Bayyinah", "Bukti Nyata", "Madaniyah", 8),
        RawSurah(99, "الزلزلة", "Az-Zalzalah", "Guncangan", "Madaniyah", 8),
        RawSurah(100, "العاديات", "Al-'Adiyat", "Kuda Perang", "Makkiyah", 11),
        RawSurah(101, "القارعة", "Al-Qari'ah", "Hari Kiamat", "Makkiyah", 11),
        RawSurah(102, "التكاثر", "At-Takasur", "Bermegah-Megahan", "Makkiyah", 8),
        RawSurah(103, "العصر", "Al-'Asr", "Masa", "Makkiyah", 3),
        RawSurah(104, "الهمزة", "Al-Humazah", "Pengumpat", "Makkiyah", 9),
        RawSurah(105, "الفيل", "Al-Fil", "Gajah", "Makkiyah", 5),
        RawSurah(106, "قريش", "Quraisy", "Suku Quraisy", "Makkiyah", 4),
        RawSurah(107, "الماعون", "Al-Ma'un", "Barang Berguna", "Makkiyah", 7),
        RawSurah(108, "الكوثر", "Al-Kausar", "Nikmat Berlimpah", "Makkiyah", 3),
        RawSurah(109, "الكافرون", "Al-Kafirun", "Orang-Orang Kafir", "Makkiyah", 6),
        RawSurah(110, "النصر", "An-Nasr", "Pertolongan", "Madaniyah", 3),
        RawSurah(111, "المسد", "Al-Lahab", "Gejolak Api", "Makkiyah", 5),
        RawSurah(112, "الإخلاص", "Al-Ikhlas", "Kemurnian Keesaan", "Makkiyah", 4),
        RawSurah(113, "الفلق", "Al-Falaq", "Waktu Subuh", "Makkiyah", 5),
        RawSurah(114, "الناس", "An-Nas", "Manusia", "Makkiyah", 6)
    )

    val surahs: List<SurahMeta> = buildList {
        var globalCursor = 1
        for (raw in rawSurahs) {
            add(
                SurahMeta(
                    number = raw.number,
                    nameArabic = raw.arabic,
                    nameLatin = raw.latin,
                    meaningId = raw.meaning,
                    revelationType = raw.type,
                    ayahCount = raw.ayahs,
                    globalStartAyah = globalCursor
                )
            )
            globalCursor += raw.ayahs
        }
    }

    fun surahByNumber(number: Int): SurahMeta =
        surahs.firstOrNull { it.number == number } ?: surahs.first()

    fun globalAyahNumber(surahNumber: Int, ayahNumber: Int): Int {
        val surah = surahByNumber(surahNumber)
        return surah.globalStartAyah + (ayahNumber - 1)
    }

    val juzList: List<JuzMeta> = listOf(
        JuzMeta(1, "الم", "Alif Lam Mim", 1, 1),
        JuzMeta(2, "سَيَقُولُ", "Sayaqul", 2, 142),
        JuzMeta(3, "تِلْكَ ٱلرُّسُلُ", "Tilkar Rusul", 2, 253),
        JuzMeta(4, "لَن تَنَالُوا۟", "Lan Tanalu", 3, 93),
        JuzMeta(5, "وَٱلْمُحْصَنَٰتُ", "Wal Muhshanat", 4, 24),
        JuzMeta(6, "لَا يُحِبُّ ٱللَّهُ", "La Yuhibbullah", 4, 148),
        JuzMeta(7, "وَإِذَا سَمِعُوا۟", "Wa Idza Sami'u", 5, 82),
        JuzMeta(8, "وَلَوْ أَنَّنَا", "Wa Lau Annana", 6, 111),
        JuzMeta(9, "قَالَ ٱلْمَلَأُ", "Qalal Mala'u", 7, 88),
        JuzMeta(10, "وَٱعْلَمُوٓا۟", "Wa'lamu", 8, 41),
        JuzMeta(11, "يَعْتَذِرُونَ", "Ya'tadzirun", 9, 93),
        JuzMeta(12, "وَمَا مِن دَآبَّةٍ", "Wa Ma Min Dabbah", 11, 6),
        JuzMeta(13, "وَمَآ أُبَرِّئُ", "Wa Ma Ubarri'u", 12, 53),
        JuzMeta(14, "رُّبَمَا", "Rubama", 15, 1),
        JuzMeta(15, "سُبْحَٰنَ ٱلَّذِىٓ", "Subhanalladzi", 17, 1),
        JuzMeta(16, "قَالَ أَلَمْ", "Qala Alam", 18, 75),
        JuzMeta(17, "ٱقْتَرَبَ لِلنَّاسِ", "Iqtaraba Linnas", 21, 1),
        JuzMeta(18, "قَدْ أَفْلَحَ", "Qad Aflaha", 23, 1),
        JuzMeta(19, "وَقَالَ ٱلَّذِينَ", "Wa Qalalladzina", 25, 21),
        JuzMeta(20, "أَمَّنْ خَلَقَ", "Amman Khalaqa", 27, 56),
        JuzMeta(21, "ٱتْلُ مَآ أُوحِىَ", "Utlu Ma Uhiya", 29, 46),
        JuzMeta(22, "وَمَن يَقْنُتْ", "Wa Man Yaqnut", 33, 31),
        JuzMeta(23, "وَمَا لِىَ", "Wa Maliya", 36, 28),
        JuzMeta(24, "فَمَنْ أَظْلَمُ", "Faman Azhlamu", 39, 32),
        JuzMeta(25, "إِلَيْهِ يُرَدُّ", "Ilaihi Yuraddu", 41, 47),
        JuzMeta(26, "حمٓ", "Ha Mim", 46, 1),
        JuzMeta(27, "قَالَ فَمَا خَطْبُكُمْ", "Qala Fama Khatbukum", 51, 31),
        JuzMeta(28, "قَدْ سَمِعَ ٱللَّهُ", "Qad Sami'allah", 58, 1),
        JuzMeta(29, "تَبَٰرَكَ ٱلَّذِى", "Tabarakalladzi", 67, 1),
        JuzMeta(30, "عَمَّ", "'Amma", 78, 1)
    )

    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toArabicIndic(number: Int): String {
        val raw = number.toString()
        return buildString(raw.length) {
            for (ch in raw) {
                if (ch in '0'..'9') {
                    append(arabicDigits[ch - '0'])
                } else {
                    append(ch)
                }
            }
        }
    }

    /** End-of-ayah marker using classic Mushaf ornate parentheses and Arabic-Indic digits. */
    fun formatAyahMarker(ayahNumber: Int): String = "\uFD3F${toArabicIndic(ayahNumber)}\uFD3E"

    /**
     * Strips leading Basmalah from ayah 1 for surahs 2..114 (excluding At-Tawbah #9).
     * Al-Fatihah (#1) preserves Basmalah as its first ayah.
     */
    fun stripLeadingBismillahPlain(surahNumber: Int, ayahNumber: Int, text: String): String {
        if (surahNumber == 1 || surahNumber == 9 || ayahNumber != 1) return text.trim()
        val trimmed = text.trimStart('\uFEFF', ' ', '\t')
        // Match the first 4 whitespace-separated tokens if they spell the Basmalah without diacritics.
        val tokens = trimmed.split(Regex("\\s+"))
        if (tokens.size > 4) {
            val first4 = tokens.take(4).joinToString(" ")
            val skeleton = normalizeArabicSkeleton(first4)
            if (skeleton.contains("بسم") && skeleton.contains("الله") &&
                skeleton.contains("رحم") && skeleton.contains("رحيم")
            ) {
                return tokens.drop(4).joinToString(" ").trim()
            }
        }
        return trimmed.trim()
    }

    /**
     * Strips leading Basmalah from Al-Quran Cloud `quran-tajweed` bracketed markup
     * for surahs 2..114 (excluding At-Tawbah #9). Preserves Al-Fatihah (#1) ayah 1.
     */
    fun stripLeadingBismillahTajweed(surahNumber: Int, ayahNumber: Int, rawText: String): String {
        if (rawText.isBlank()) return ""
        if (surahNumber == 1 || surahNumber == 9 || ayahNumber != 1) return rawText.trim()
        val trimmed = rawText.trimStart('\uFEFF', ' ', '\t')
        // Split on whitespace OUTSIDE of [brackets] so we cleanly drop the 4 Basmalah words
        // regardless of which tajweed codes Al-Quran Cloud attached to them.
        val wordRanges = mutableListOf<IntRange>()
        var i = 0
        var bracketDepth = 0
        var wordStart = -1
        while (i < trimmed.length) {
            val ch = trimmed[i]
            when {
                ch == '[' -> {
                    bracketDepth++
                    if (wordStart == -1) wordStart = i
                }
                ch == ']' -> {
                    if (bracketDepth > 0) bracketDepth--
                }
                ch.isWhitespace() && bracketDepth == 0 -> {
                    if (wordStart != -1) {
                        wordRanges.add(wordStart until i)
                        wordStart = -1
                    }
                }
                else -> {
                    if (wordStart == -1) wordStart = i
                }
            }
            i++
        }
        if (wordStart != -1) {
            wordRanges.add(wordStart until trimmed.length)
        }

        if (wordRanges.size > 4) {
            val first4Raw = trimmed.substring(0, wordRanges[3].last + 1)
            val plainFirst4 = first4Raw
                .replace(Regex("\\[[a-zA-Z](?::\\d+)?\\["), "")
                .replace("]", "")
            val skeleton = normalizeArabicSkeleton(plainFirst4)
            if (skeleton.contains("بسم") && skeleton.contains("الله") &&
                skeleton.contains("رحم") && skeleton.contains("رحيم")
            ) {
                return trimmed.substring(wordRanges[4].first).trim()
            }
        }
        return trimmed.trim()
    }

    private fun normalizeArabicSkeleton(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                // Skip Arabic harakat, superscript alif, tatweel, and Quranic stop marks
                in '\u064B'..'\u065F', '\u0670', '\u0640', in '\u06D6'..'\u06ED', '\u200C', '\u200D', '\uFEFF' -> continue
                '\u0671', '\u0622', '\u0623', '\u0625' -> sb.append('\u0627') // normalize alif variants
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
