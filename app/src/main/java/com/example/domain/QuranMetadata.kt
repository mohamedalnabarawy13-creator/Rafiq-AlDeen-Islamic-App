package com.example.domain

/**
 * Complete, accurate metadata index for all 114 Surahs (6,236 ayahs, 604 Madinah Mushaf pages, 30 Juz).
 * Quranic text itself is fetched verbatim from api.alquran.cloud/v1 (quran-uthmani) and cached locally.
 */
object QuranMetadata {
    const val TOTAL_SURAHS = 114
    const val TOTAL_AYAHS = 6236
    const val TOTAL_PAGES = 604
    const val TOTAL_JUZ = 30
    const val TOTAL_HIZB = 60

    val surahs: List<SurahInfo> = listOf(
        SurahInfo(1, "الفاتحة", "Al-Fatihah", 7, true, 1, 1),
        SurahInfo(2, "البقرة", "Al-Baqarah", 286, false, 2, 1),
        SurahInfo(3, "آل عمران", "Ali 'Imran", 200, false, 50, 3),
        SurahInfo(4, "النساء", "An-Nisa", 176, false, 77, 4),
        SurahInfo(5, "المائدة", "Al-Ma'idah", 120, false, 106, 6),
        SurahInfo(6, "الأنعام", "Al-An'am", 165, true, 128, 7),
        SurahInfo(7, "الأعراف", "Al-A'raf", 206, true, 151, 8),
        SurahInfo(8, "الأنفال", "Al-Anfal", 75, false, 177, 9),
        SurahInfo(9, "التوبة", "At-Tawbah", 129, false, 187, 10),
        SurahInfo(10, "يونس", "Yunus", 109, true, 208, 11),
        SurahInfo(11, "هود", "Hud", 123, true, 221, 11),
        SurahInfo(12, "يوسف", "Yusuf", 111, true, 235, 12),
        SurahInfo(13, "الرعد", "Ar-Ra'd", 43, false, 249, 13),
        SurahInfo(14, "إبراهيم", "Ibrahim", 52, true, 255, 13),
        SurahInfo(15, "الحجر", "Al-Hijr", 99, true, 262, 14),
        SurahInfo(16, "النحل", "An-Nahl", 128, true, 267, 14),
        SurahInfo(17, "الإسراء", "Al-Isra", 111, true, 282, 15),
        SurahInfo(18, "الكهف", "Al-Kahf", 110, true, 293, 15),
        SurahInfo(19, "مريم", "Maryam", 98, true, 305, 16),
        SurahInfo(20, "طه", "Taha", 135, true, 312, 16),
        SurahInfo(21, "الأنبياء", "Al-Anbya", 112, true, 322, 17),
        SurahInfo(22, "الحج", "Al-Hajj", 78, false, 332, 17),
        SurahInfo(23, "المؤمنون", "Al-Mu'minun", 118, true, 342, 18),
        SurahInfo(24, "النور", "An-Nur", 64, false, 350, 18),
        SurahInfo(25, "الفرقان", "Al-Furqan", 77, true, 359, 18),
        SurahInfo(26, "الشعراء", "Ash-Shu'ara", 227, true, 367, 19),
        SurahInfo(27, "النمل", "An-Naml", 93, true, 377, 19),
        SurahInfo(28, "القصص", "Al-Qasas", 88, true, 385, 20),
        SurahInfo(29, "العنكبوت", "Al-'Ankabut", 69, true, 396, 20),
        SurahInfo(30, "الروم", "Ar-Rum", 60, true, 404, 21),
        SurahInfo(31, "لقمان", "Luqman", 34, true, 411, 21),
        SurahInfo(32, "السجدة", "As-Sajdah", 30, true, 415, 21),
        SurahInfo(33, "الأحزاب", "Al-Ahzab", 73, false, 418, 21),
        SurahInfo(34, "سبأ", "Saba", 54, true, 428, 22),
        SurahInfo(35, "فاطر", "Fatir", 45, true, 434, 22),
        SurahInfo(36, "يس", "Ya-Sin", 83, true, 440, 22),
        SurahInfo(37, "الصافات", "As-Saffat", 182, true, 446, 23),
        SurahInfo(38, "ص", "Sad", 88, true, 453, 23),
        SurahInfo(39, "الزمر", "Az-Zumar", 75, true, 458, 23),
        SurahInfo(40, "غافر", "Ghafir", 85, true, 467, 24),
        SurahInfo(41, "فصلت", "Fussilat", 54, true, 477, 24),
        SurahInfo(42, "الشورى", "Ash-Shuraa", 53, true, 483, 25),
        SurahInfo(43, "الزخرف", "Az-Zukhruf", 89, true, 489, 25),
        SurahInfo(44, "الدخان", "Ad-Dukhan", 59, true, 496, 25),
        SurahInfo(45, "الجاثية", "Al-Jathiyah", 37, true, 499, 25),
        SurahInfo(46, "الأحقاف", "Al-Ahqaf", 35, true, 502, 26),
        SurahInfo(47, "محمد", "Muhammad", 38, false, 507, 26),
        SurahInfo(48, "الفتح", "Al-Fath", 29, false, 511, 26),
        SurahInfo(49, "الحجرات", "Al-Hujurat", 18, false, 515, 26),
        SurahInfo(50, "ق", "Qaf", 45, true, 518, 26),
        SurahInfo(51, "الذاريات", "Adh-Dhariyat", 60, true, 520, 26),
        SurahInfo(52, "الطور", "At-Tur", 49, true, 523, 27),
        SurahInfo(53, "النجم", "An-Najm", 62, true, 526, 27),
        SurahInfo(54, "القمر", "Al-Qamar", 55, true, 528, 27),
        SurahInfo(55, "الرحمن", "Ar-Rahman", 78, false, 531, 27),
        SurahInfo(56, "الواقعة", "Al-Waqi'ah", 96, true, 534, 27),
        SurahInfo(57, "الحديد", "Al-Hadid", 29, false, 537, 27),
        SurahInfo(58, "المجادلة", "Al-Mujadila", 22, false, 542, 28),
        SurahInfo(59, "الحشر", "Al-Hashr", 24, false, 545, 28),
        SurahInfo(60, "الممتحنة", "Al-Mumtahanah", 13, false, 549, 28),
        SurahInfo(61, "الصف", "As-Saf", 14, false, 551, 28),
        SurahInfo(62, "الجمعة", "Al-Jumu'ah", 11, false, 553, 28),
        SurahInfo(63, "المنافقون", "Al-Munafiqun", 11, false, 554, 28),
        SurahInfo(64, "التغابن", "At-Taghabun", 18, false, 556, 28),
        SurahInfo(65, "الطلاق", "At-Talaq", 12, false, 558, 28),
        SurahInfo(66, "التحريم", "At-Tahrim", 12, false, 560, 28),
        SurahInfo(67, "الملك", "Al-Mulk", 30, true, 562, 29),
        SurahInfo(68, "القلم", "Al-Qalam", 52, true, 564, 29),
        SurahInfo(69, "الحاقة", "Al-Haqqah", 52, true, 566, 29),
        SurahInfo(70, "المعارج", "Al-Ma'arij", 44, true, 568, 29),
        SurahInfo(71, "نوح", "Nuh", 28, true, 570, 29),
        SurahInfo(72, "الجن", "Al-Jinn", 28, true, 572, 29),
        SurahInfo(73, "المزمل", "Al-Muzzammil", 20, true, 574, 29),
        SurahInfo(74, "المدثر", "Al-Muddaththir", 56, true, 575, 29),
        SurahInfo(75, "القيامة", "Al-Qiyamah", 40, true, 577, 29),
        SurahInfo(76, "الإنسان", "Al-Insan", 31, false, 578, 29),
        SurahInfo(77, "المرسلات", "Al-Mursalat", 50, true, 580, 29),
        SurahInfo(78, "النبأ", "An-Naba", 40, true, 582, 30),
        SurahInfo(79, "النازعات", "An-Nazi'at", 46, true, 583, 30),
        SurahInfo(80, "عبس", "Abasa", 42, true, 585, 30),
        SurahInfo(81, "التكوير", "At-Takwir", 29, true, 586, 30),
        SurahInfo(82, "الانفطار", "Al-Infitar", 19, true, 587, 30),
        SurahInfo(83, "المطففين", "Al-Mutaffifin", 36, true, 587, 30),
        SurahInfo(84, "الانشقاق", "Al-Inshiqaq", 25, true, 589, 30),
        SurahInfo(85, "البروج", "Al-Buruj", 22, true, 590, 30),
        SurahInfo(86, "الطارق", "At-Tariq", 17, true, 591, 30),
        SurahInfo(87, "الأعلى", "Al-A'la", 19, true, 591, 30),
        SurahInfo(88, "الغاشية", "Al-Ghashiyah", 26, true, 592, 30),
        SurahInfo(89, "الفجر", "Al-Fajr", 30, true, 593, 30),
        SurahInfo(90, "البلد", "Al-Balad", 20, true, 594, 30),
        SurahInfo(91, "الشمس", "Ash-Shams", 15, true, 595, 30),
        SurahInfo(92, "الليل", "Al-Layl", 21, true, 595, 30),
        SurahInfo(93, "الضحى", "Ad-Duhaa", 11, true, 596, 30),
        SurahInfo(94, "الشرح", "Ash-Sharh", 8, true, 596, 30),
        SurahInfo(95, "التين", "At-Tin", 8, true, 597, 30),
        SurahInfo(96, "العلق", "Al-'Alaq", 19, true, 597, 30),
        SurahInfo(97, "القدر", "Al-Qadr", 5, true, 598, 30),
        SurahInfo(98, "البينة", "Al-Bayyinah", 8, false, 598, 30),
        SurahInfo(99, "الزلزلة", "Az-Zalzalah", 8, false, 599, 30),
        SurahInfo(100, "العاديات", "Al-'Adiyat", 11, true, 599, 30),
        SurahInfo(101, "القارعة", "Al-Qari'ah", 11, true, 600, 30),
        SurahInfo(102, "التكاثر", "At-Takathur", 8, true, 600, 30),
        SurahInfo(103, "العصر", "Al-'Asr", 3, true, 601, 30),
        SurahInfo(104, "الهمزة", "Al-Humazah", 9, true, 601, 30),
        SurahInfo(105, "الفيل", "Al-Fil", 5, true, 601, 30),
        SurahInfo(106, "قريش", "Quraysh", 4, true, 602, 30),
        SurahInfo(107, "الماعون", "Al-Ma'un", 7, true, 602, 30),
        SurahInfo(108, "الكوثر", "Al-Kawthar", 3, true, 602, 30),
        SurahInfo(109, "الكافرون", "Al-Kafirun", 6, true, 603, 30),
        SurahInfo(110, "النصر", "An-Nasr", 3, false, 603, 30),
        SurahInfo(111, "المسد", "Al-Masad", 5, true, 603, 30),
        SurahInfo(112, "الإخلاص", "Al-Ikhlas", 4, true, 604, 30),
        SurahInfo(113, "الفلق", "Al-Falaq", 5, true, 604, 30),
        SurahInfo(114, "الناس", "An-Nas", 6, true, 604, 30)
    )

    val juzList: List<JuzInfo> = listOf(
        JuzInfo(1, "الجزء الأول", 1, 1, 1),
        JuzInfo(2, "الجزء الثاني", 22, 2, 142),
        JuzInfo(3, "الجزء الثالث", 42, 2, 253),
        JuzInfo(4, "الجزء الرابع", 62, 3, 93),
        JuzInfo(5, "الجزء الخامس", 82, 4, 24),
        JuzInfo(6, "الجزء السادس", 102, 4, 148),
        JuzInfo(7, "الجزء السابع", 121, 5, 82),
        JuzInfo(8, "الجزء الثامن", 142, 6, 111),
        JuzInfo(9, "الجزء التاسع", 162, 7, 88),
        JuzInfo(10, "الجزء العاشر", 182, 8, 41),
        JuzInfo(11, "الجزء الحادي عشر", 201, 9, 93),
        JuzInfo(12, "الجزء الثاني عشر", 222, 11, 6),
        JuzInfo(13, "الجزء الثالث عشر", 242, 12, 53),
        JuzInfo(14, "الجزء الرابع عشر", 262, 15, 1),
        JuzInfo(15, "الجزء الخامس عشر", 282, 17, 1),
        JuzInfo(16, "الجزء السادس عشر", 302, 18, 75),
        JuzInfo(17, "الجزء السابع عشر", 322, 21, 1),
        JuzInfo(18, "الجزء الثامن عشر", 342, 23, 1),
        JuzInfo(19, "الجزء التاسع عشر", 362, 25, 21),
        JuzInfo(20, "الجزء العشرون", 382, 27, 56),
        JuzInfo(21, "الجزء الحادي والعشرون", 402, 29, 46),
        JuzInfo(22, "الجزء الثاني والعشرون", 422, 33, 31),
        JuzInfo(23, "الجزء الثالث والعشرون", 442, 36, 28),
        JuzInfo(24, "الجزء الرابع والعشرون", 462, 39, 32),
        JuzInfo(25, "الجزء الخامس والعشرون", 482, 41, 47),
        JuzInfo(26, "الجزء السادس والعشرون", 502, 46, 1),
        JuzInfo(27, "الجزء السابع والعشرون", 522, 51, 31),
        JuzInfo(28, "الجزء الثامن والعشرون", 542, 58, 1),
        JuzInfo(29, "الجزء التاسع والعشرون", 562, 67, 1),
        JuzInfo(30, "الجزء الثلاثون", 582, 78, 1)
    )

    fun surahByNumber(number: Int): SurahInfo =
        surahs.firstOrNull { it.number == number } ?: surahs.first()

    fun juzNameByNumber(juz: Int): String =
        juzList.firstOrNull { it.number == juz.coerceIn(1, TOTAL_JUZ) }?.titleAr
            ?: "الجزء ${toArabicDigits(juz.coerceIn(1, TOTAL_JUZ))}"

    fun juzByPage(page: Int): Int {
        val clamped = page.coerceIn(1, TOTAL_PAGES)
        return juzList.lastOrNull { it.startPage <= clamped }?.number ?: 1
    }

    fun surahByPage(page: Int): SurahInfo {
        val clamped = page.coerceIn(1, TOTAL_PAGES)
        return surahs.lastOrNull { it.startPage <= clamped } ?: surahs.first()
    }

    fun hizbStartPage(hizb: Int): Int {
        val clamped = hizb.coerceIn(1, 60)
        val juzIdx = (clamped - 1) / 2
        val juzStart = juzList[juzIdx].startPage
        val nextStart = if (juzIdx < 29) juzList[juzIdx + 1].startPage else 604
        return if (clamped % 2 == 1) juzStart else (juzStart + nextStart) / 2
    }

    /**
     * Formats Madinah Mushaf hizbQuarter (1..240) into Arabic pill text matching the Ayah app:
     * e.g. 214 -> "١/٤ الحزب ٥٤", 213 -> "الحزب ٥٤", 215 -> "١/٢ الحزب ٥٤", 216 -> "٣/٤ الحزب ٥٤".
     */
    fun formatHizbQuarterLabel(hizbQuarter: Int): String {
        val clamped = hizbQuarter.coerceIn(1, 240)
        val hizb = ((clamped - 1) / 4) + 1
        val quarter = ((clamped - 1) % 4)
        val hizbAr = toArabicDigits(hizb)
        return when (quarter) {
            0 -> "الحزب $hizbAr"
            1 -> "١/٤ الحزب $hizbAr"
            2 -> "١/٢ الحزب $hizbAr"
            else -> "٣/٤ الحزب $hizbAr"
        }
    }

    /** Formats ayah numbers in authentic Arabic-Indic numerals for the Mushaf. */
    fun toArabicDigits(value: Int): String = buildString {
        value.toString().forEach { ch ->
            append(
                when (ch) {
                    '0' -> '٠'
                    '1' -> '١'
                    '2' -> '٢'
                    '3' -> '٣'
                    '4' -> '٤'
                    '5' -> '٥'
                    '6' -> '٦'
                    '7' -> '٧'
                    '8' -> '٨'
                    '9' -> '٩'
                    else -> ch
                }
            )
        }
    }
}

