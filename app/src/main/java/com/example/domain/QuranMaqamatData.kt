package com.example.domain

/**
 * Verified educational reference for the 8 classic Arabic Quranic Maqamat
 * (صُنع في إطار الأداء الصوتي الموروث في المدرسة المصرية دون اختلاق نسب غير موثقة).
 *
 * Strict honesty policy:
 *  - General renown of master Egyptian reciters (e.g., Sheikh Muhammad Siddiq Al-Minshawi
 *    in Al-Nahawand / Al-Saba / Al-Bayat / Al-Rast / Al-Hijaz) is cited from well-known
 *    recitation heritage descriptions.
 *  - Because MP3Quran API v3 does NOT publish per-surah maqam tags, individual surah files
 *    are NOT labeled with fabricated maqam tags. Users can listen directly to the reciter's
 *    official recordings while learning how each maqam feels and functions.
 */
data class MaqamReciterHighlight(
    val reciterKeyword: String,
    val displayNameAr: String,
    val noteAr: String,
    val isMinshawiFeatured: Boolean = false
)

data class QuranMaqamInfo(
    val id: String,
    val order: Int,
    val nameAr: String,
    val subtitleAr: String,
    val moodAr: String,
    val quranicUseAr: String,
    val technicalNoteAr: String,
    val famousReciters: List<MaqamReciterHighlight>,
    val suggestedSurahNumbers: List<Int>
)

object QuranMaqamatData {

    const val HONESTY_NOTE_AR =
        "ملحوظة علمية أمينة: يُعرض تعريف المقامات الثمانية وأشهر من عُرفوا بإجادتها في التراث المصري عمومًا. ولأن واجهة MP3Quran الرسمية لا تتضمن وسم المقام لكل سورة أو مقطع بعينه، فإننا لا ننسب مقامًا محددًا إلى ملف صوتي دون تحقق مباشر."

    val allMaqamat: List<QuranMaqamInfo> = listOf(
        QuranMaqamInfo(
            id = "rast",
            order = 1,
            nameAr = "مقام الرست",
            subtitleAr = "سيد المقامات • الفخامة والوقار",
            moodAr = "مهيب، متّزن، ثابت، يبعث الطمأنينة والهيبة.",
            quranicUseAr = "يُستحب غالبًا في آيات العظمة والتوحيد والتشريع والبدايات الجليلة.",
            technicalNoteAr = "يُعد المقام الأساسي والأكثر حضورًا في افتتاح كثير من التلاوات المصرية المجوّدة.",
            famousReciters = listOf(
                MaqamReciterHighlight("المنشاوي", "الشيخ محمد صديق المنشاوي", "عُرف بعمقه الخاشع وإتقانه الانتقال السلس في الرست.", true),
                MaqamReciterHighlight("عبد الباسط", "الشيخ عبد الباسط عبد الصمد", "يبرز في أدائه صفاء الرست وقوة القرار والجواب."),
                MaqamReciterHighlight("الحصري", "الشيخ محمود خليل الحصري", "مدرسة الانضباط والوقار المتزن في القراءة المرتلة.")
            ),
            suggestedSurahNumbers = listOf(1, 2, 36)
        ),
        QuranMaqamInfo(
            id = "bayat",
            order = 2,
            nameAr = "مقام البيات",
            subtitleAr = "الخشوع والهدوء • مقام البدايات",
            moodAr = "هادئ، خاشع، قريب من القلب، يغلب عليه التواضع واللين.",
            quranicUseAr = "أشهر مقام يُفتتح ويُختم به في التلاوة المصرية، ويناسب آيات العبادة والدعاء والسكينة.",
            technicalNoteAr = "يمتاز بانسيابيته السهلة التي تريح السامع وتفتح الباب للتنقل نحو النهاوند أو الرست.",
            famousReciters = listOf(
                MaqamReciterHighlight("المنشاوي", "الشيخ محمد صديق المنشاوي", "من أبرز أعلام الخشوع في أداء البيات في التلاوة المصرية.", true),
                MaqamReciterHighlight("مصطفى إسماعيل", "الشيخ مصطفى إسماعيل", "عُرف بثراء تنقلاته المقامية بدءًا بالبيات."),
                MaqamReciterHighlight("البنا", "الشيخ محمود علي البنا", "يمتاز برقة البيات وصفاء الأداء.")
            ),
            suggestedSurahNumbers = listOf(1, 18, 67)
        ),
        QuranMaqamInfo(
            id = "hijaz",
            order = 3,
            nameAr = "مقام الحجاز",
            subtitleAr = "الروحانية والهيبة المهتزة",
            moodAr = "مهيب، شجيّ، يوقظ الانتباه والخشوع العميق.",
            quranicUseAr = "يُستخدم كثيرًا في آيات القصص والآخرة والوعيد والتنبيه والتأمل الكوني.",
            technicalNoteAr = "سهل التمييز بأبعاده الواضحة التي تمنح التلاوة أثرًا روحانيًا مهيبًا.",
            famousReciters = listOf(
                MaqamReciterHighlight("المنشاوي", "الشيخ محمد صديق المنشاوي", "يُبدع في توظيف الحجاز لإبراز الجلال والخشوع دون تكلّف.", true),
                MaqamReciterHighlight("عبد الباسط", "الشيخ عبد الباسط عبد الصمد", "مشهور بطول النفس وبروز الجمال الحجازي في تلاواته."),
                MaqamReciterHighlight("نعينع", "الشيخ أحمد نعينع", "يجمع بين الدقة الصوتية والروح المصرية الأصيلة.")
            ),
            suggestedSurahNumbers = listOf(19, 55, 56)
        ),
        QuranMaqamInfo(
            id = "nahawand",
            order = 4,
            nameAr = "مقام النهاوند",
            subtitleAr = "الرقة والعاطفة الإيمانية العميقة",
            moodAr = "عاطفي، دافئ، حنون، قريب من الدمعة الهادئة والتأمل الصادق.",
            quranicUseAr = "يتألق في آيات الرحمة والمغفرة والمناجاة والرجاء وبشارة المتقين، وهو من أحب المقامات للمستمعين.",
            technicalNoteAr = "أكثر ما يميز المدرسة النهاوندية الراقية الصدق الإيماني بعيدًا عن الاستعراض الصوتي.",
            famousReciters = listOf(
                MaqamReciterHighlight("المنشاوي", "الشيخ محمد صديق المنشاوي", "أيقونة الطابع النهاوندي الخاشع لدى عشاق التلاوة المصرية — اهتمام خاص بهذا الطراز الروحاني الفريد.", true),
                MaqamReciterHighlight("مصطفى إسماعيل", "الشيخ مصطفى إسماعيل", "برع في تصوير المعاني النهاوندية بمرونة عالية."),
                MaqamReciterHighlight("العفاسي", "الشيخ مشاري راشد العفاسي", "يُعرف في كثير من قراءاته بالانسيابية والهدوء القريب من النهاوند.")
            ),
            suggestedSurahNumbers = listOf(12, 19, 39, 55, 93)
        ),
        QuranMaqamInfo(
            id = "saba",
            order = 5,
            nameAr = "مقام الصبا",
            subtitleAr = "الشجن والحزن الرقيق",
            moodAr = "حزين برقة، متضرّع، يثير الخشية والانكسار بين يدي الله.",
            quranicUseAr = "يُناسب آيات التوبة والاستغفار والقصص المؤثرة ووصف يوم القيامة.",
            technicalNoteAr = "من أدق المقامات حساسيةً؛ يحتاج صدقًا وإتقانًا لعدم المبالغة في الحزن.",
            famousReciters = listOf(
                MaqamReciterHighlight("المنشاوي", "الشيخ محمد صديق المنشاوي", "يُعد في التراث المصري رمز التلاوة الخاشعة الشجيّة في الصبا والنهاوند.", true),
                MaqamReciterHighlight("عبد الباسط", "الشيخ عبد الباسط عبد الصمد", "يظهر الصبا المؤثر في العديد من تسجيلاته المحفلية.")
            ),
            suggestedSurahNumbers = listOf(12, 23, 75)
        ),
        QuranMaqamInfo(
            id = "sika",
            order = 6,
            nameAr = "مقام السيكا",
            subtitleAr = "البهاء الهادئ والطمأنينة",
            moodAr = "مستقر، مبهج باعتدال، يحمل نفحة روحانية دافئة.",
            quranicUseAr = "يتجلى في آيات البشارات والنِّعم والحوارات القرآنية اللطيفة.",
            technicalNoteAr = "من المقامات التراثية الأصيلة في مدرسة التلاوة المصرية والعربية القديمة.",
            famousReciters = listOf(
                MaqamReciterHighlight("المنشاوي", "الشيخ محمد صديق المنشاوي", "وظّفه بتوازن بديع ضمن انتقالاته الكلاسيكية.", true),
                MaqamReciterHighlight("مصطفى إسماعيل", "الشيخ مصطفى إسماعيل", "امتاز بجمال تلوين السيكا وتفرعاته في المجوّد.")
            ),
            suggestedSurahNumbers = listOf(16, 24, 50)
        ),
        QuranMaqamInfo(
            id = "ajam",
            order = 7,
            nameAr = "مقام العجم",
            subtitleAr = "الإشراق والوضوح والجلال",
            moodAr = "مشرق، قوي، واضح، يبعث الهمة واليقين.",
            quranicUseAr = "يُستحسن في آيات النصر والعزة والبشرى والتأكيد.",
            technicalNoteAr = "يمتاز بنقائه الصوتي وسهولة إدراكه من أول سماع.",
            famousReciters = listOf(
                MaqamReciterHighlight("مصطفى إسماعيل", "الشيخ مصطفى إسماعيل", "عُرف بقدرته الفائقة على الانتقال من العجم إلى غيره بسلاسة."),
                MaqamReciterHighlight("المنشاوي", "الشيخ محمد صديق المنشاوي", "يُحسن استحضاره بوقار واتزان دون صخب.", true)
            ),
            suggestedSurahNumbers = listOf(3, 48, 110)
        ),
        QuranMaqamInfo(
            id = "kurd",
            order = 8,
            nameAr = "مقام الكرد",
            subtitleAr = "اللين والانسيابية والسكينة",
            moodAr = "ناعم، حليم، قريب من الأذن المعاصرة.",
            quranicUseAr = "يكثر استعماله في التلاوات الهادئة والمناجاة وآيات الرحمة.",
            technicalNoteAr = "يُشبه النهاوند في رقته لكنه يميل إلى سلاسة أهدأ وتكرار مريح للسمع.",
            famousReciters = listOf(
                MaqamReciterHighlight("الدوسري", "الشيخ ياسر الدوسري", "يميل في تلاواته المشهورة إلى أسلوب عاطفي قريب من الطابع الكردي/الهادئ."),
                MaqamReciterHighlight("المعيقلي", "الشيخ ماهر المعيقلي", "يُعرف ببساطة أدائه المريح للقلب."),
                MaqamReciterHighlight("المنشاوي", "الشيخ محمد صديق المنشاوي", "حاضر بروح الخشوع المصرية في مختلف الطوابع الهادئة.", true)
            ),
            suggestedSurahNumbers = listOf(18, 25, 36, 94)
        )
    )

    fun filterMaqamat(query: String): List<QuranMaqamInfo> {
        val q = query.trim()
        if (q.isEmpty()) return allMaqamat
        val qNorm = IslamicRagRetriever.normalizeArabic(q)
        return allMaqamat.filter { m ->
            IslamicRagRetriever.normalizeArabic(
                "${m.nameAr} ${m.subtitleAr} ${m.moodAr} ${m.famousReciters.joinToString(" ") { it.displayNameAr }}"
            ).contains(qNorm)
        }
    }
}
