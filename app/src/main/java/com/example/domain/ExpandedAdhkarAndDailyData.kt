package com.example.domain

/**
 * Expanded Dua-by-Need library (all 12 life categories) strictly separating
 * prophetic/Quranic supplications (مأثور موثق) from general supplications (دعاء عام).
 * Also contains the 10-slot Daily Rotating Digest repository.
 */
data class CategorizedDuaItem(
    val id: String,
    val needCategoryAr: String,
    val titleAr: String,
    val textAr: String,
    val isMaathur: Boolean,
    val sourceAr: String,
    val explanationAr: String = ""
)

data class DailyDigestSnapshot(
    val factTitleAr: String,
    val factBodyAr: String,
    val factSourceAr: String,
    val verseAr: String,
    val verseRefAr: String,
    val hadithAr: String,
    val hadithRefAr: String,
    val dhikrAr: String,
    val dhikrRefAr: String,
    val duaAr: String,
    val duaRefAr: String,
    val benefitAr: String,
    val shortStoryTitleAr: String,
    val shortStoryBodyAr: String,
    val shortStoryRefAr: String,
    val nameAr: String,
    val nameMeaningAr: String,
    val questionAr: String,
    val answerAr: String,
    val misconceptionTitleAr: String,
    val misconceptionCorrectionAr: String
)

object ExpandedAdhkarAndDailyData {
    val duaNeedCategories = listOf(
        "الكل",
        "الرزق والعمل",
        "المرض والشفاء",
        "الهم والحزن",
        "الخوف والقلق",
        "النجاح والتوفيق",
        "الزواج والأسرة",
        "الأبناء والوالدان",
        "المتوفون",
        "التوبة والاستغفار",
        "السفر",
        "قضاء الحاجة",
        "الشكر والامتنان"
    )

    val categorizedDuas: List<CategorizedDuaItem> = listOf(
        // الرزق والعمل
        CategorizedDuaItem("dn_1", "الرزق والعمل", "دعاء الكفاية بالحلال", "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ.", true, "جامع الترمذي (3563 — حسّنه جمع من العلماء)", "يجمع بين طلب الرزق الحلال وعفة القلب عن سؤال الخلق."),
        CategorizedDuaItem("dn_2", "الرزق والعمل", "دعاء العلم والرزق والعمل المتقبل", "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا.", true, "سنن ابن ماجه (925 — صحيح)", "يُقال بعد السلام من صلاة الفجر."),
        CategorizedDuaItem("dn_3", "الرزق والعمل", "دعاء عام لتيسير العمل", "اللهم بارك في جهدي ووقتي، وافتح لي أبواب رزق حلال واسع مبارك فيه.", false, "دعاء عام غير منسوب بلفظه للنبي ﷺ", "دعاء مشروع بالمعنى الطيب مع الأخذ بالأسباب."),

        // المرض والشفاء
        CategorizedDuaItem("dn_4", "المرض والشفاء", "دعاء الشفاء المأثور", "اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ الْبَأْسَ، اشْفِهِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا.", true, "صحيح البخاري (5675) ومسلم (2191)", "من أجمع أدعية الرقية الشرعية للمريض مع التداوي المباح."),
        CategorizedDuaItem("dn_5", "المرض والشفاء", "دعاء موضع الألم", "بسم الله (ثلاثًا)، أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ (سبع مرات).", true, "صحيح مسلم (2202)", "يُقال مع وضع اليد على موضع الألم."),

        // الهم والحزن
        CategorizedDuaItem("dn_6", "الهم والحزن", "دعاء تفريج الكرب والهم", "لَا إِلَٰهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَٰهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَٰهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ.", true, "صحيح البخاري (6346) ومسلم (2730)", "دعاء الكرب المأثور الثابت في الصحيحين."),
        CategorizedDuaItem("dn_7", "الهم والحزن", "دعاء الاستعاذة من الهم والحزن", "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ.", true, "صحيح البخاري (6369)", "يرد فيه طلب السلامة من ضغوط المستقبل والماضي والعجز."),

        // الخوف والقلق
        CategorizedDuaItem("dn_8", "الخوف والقلق", "حسبنا الله ونعم الوكيل", "﴿حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ﴾.", true, "سورة آل عمران: 173 وصحيح البخاري (4563)", "دعاء السكينة عند الخوف وتقلب الأحوال."),
        CategorizedDuaItem("dn_9", "الخوف والقلق", "دعاء الطمأنينة العام", "اللهم أنزل على قلبي سكينةً وطمأنينة، واصرف عني القلق والوسواس، ودبّر أمري بلطفك.", false, "دعاء عام غير منسوب بلفظه للنبي ﷺ"),

        // النجاح والتوفيق
        CategorizedDuaItem("dn_10", "النجاح والتوفيق", "دعاء تيسير الصعب", "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا.", true, "صحيح ابن حبان (974 — صحيح)", "يُقال عند مواجهة اختبار أو عمل شاق مع الجد والاجتهاد."),
        CategorizedDuaItem("dn_11", "النجاح والتوفيق", "دعاء موسى عليه السلام لشرح الصدر", "﴿رَبِّ اشْرَحْ لِي صَدْرِي * وَيَسِّرْ لِي أَمْرِي﴾.", true, "سورة طه: 25–26"),

        // الزواج والأسرة
        CategorizedDuaItem("dn_12", "الزواج والأسرة", "دعاء قرة العين في الأسرة", "﴿رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا﴾.", true, "سورة الفرقان: 74"),
        CategorizedDuaItem("dn_13", "الزواج والأسرة", "دعاء المودة والسكينة للبيت", "اللهم ألّف بين قلوبنا، وارزق بيوتنا المودة والرحمة والرضا والصبر الجميل.", false, "دعاء عام غير منسوب بلفظه للنبي ﷺ"),

        // الأبناء والوالدان
        CategorizedDuaItem("dn_14", "الأبناء والوالدان", "دعاء الرحمة للوالدين", "﴿رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا﴾.", true, "سورة الإسراء: 24"),
        CategorizedDuaItem("dn_15", "الأبناء والوالدان", "دعاء صلاح الذرية", "﴿رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي ۚ رَبَّنَا وَتَقَبَّلْ دُعَاءِ﴾.", true, "سورة إبراهيم: 40"),

        // المتوفون
        CategorizedDuaItem("dn_16", "المتوفون", "دعاء المغفرة للميت", "اللَّهُمَّ اغْفِرْ لَهُ وَارْحَمْهُ، وَعَافِهِ وَاعْفُ عَنْهُ، وَأَكْرِمْ نُزُلَهُ، وَوَسِّعْ مُدْخَلَهُ، وَاغْسِلْهُ بِالْمَاءِ وَالثَّلْجِ وَالْبَرَدِ، وَنَقِّهِ مِنَ الْخَطَايَا كَمَا يُنَقَّى الثَّوْبُ الْأَبْيَضُ مِنَ الدَّنَسِ.", true, "صحيح مسلم (963)"),

        // التوبة والاستغفار
        CategorizedDuaItem("dn_17", "التوبة والاستغفار", "سيد الاستغفار", "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.", true, "صحيح البخاري (6306)"),
        CategorizedDuaItem("dn_18", "التوبة والاستغفار", "دعاء ذي النون", "﴿لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ﴾.", true, "سورة الأنبياء: 87 • جامع الترمذي (3505 — صحيح)"),

        // السفر
        CategorizedDuaItem("dn_19", "السفر", "دعاء السفر المأثور", "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ. اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَٰذَا الْبِرَّ وَالتَّقْوَى...", true, "صحيح مسلم (1342) • سورة الزخرف: 13–14"),

        // قضاء الحاجة
        CategorizedDuaItem("dn_20", "قضاء الحاجة", "دعاء الاستخارة لقضاء الأمور", "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ...", true, "صحيح البخاري (1162)", "يُقال بعد ركعتين من غير الفريضة عند التردد في أمر مباح."),

        // الشكر والامتنان
        CategorizedDuaItem("dn_21", "الشكر والامتنان", "دعاء المعونة على الذكر والشكر", "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.", true, "سنن أبي داود (1522 — صحيح)"),
        CategorizedDuaItem("dn_22", "الشكر والامتنان", "شكر النعمة", "اللَّهُمَّ مَا أَصْبَحَ بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ.", true, "سنن أبي داود (5073 — مختلف في إسناده وحسّنه جمع من العلماء)")
    )

    private val questionsAndAnswers = listOf(
        "ما الفرق بين الركن والواجب في الصلاة؟" to "الركن لا يسقط عمدًا ولا سهوًا وتبطل الصلاة بتركه (كالفاتحة والركوع والسجود)، أما الواجب عند الجمهور فيُجبر بسجود السهو إذا تُرك نسيانًا.",
        "ما معنى «متفق عليه» في الحديث؟" to "تعني أن الإمامين البخاري ومسلم اتفقا على رواية الحديث في صحيحيهما عن الصحابي نفسه.",
        "هل يلزم التلفظ بالنية عند الصلاة أو الوضوء؟" to "لا يلزم؛ النية محلها القلب باتفاق جماهير العلماء، وهي القصد للعبادة."
    )

    private val shortStories = listOf(
        Triple("رحمة النبي ﷺ بالأعرابي", "لمّا بال أعرابي في المسجد نهاهم النبي ﷺ عن زجره وتركه حتى فرغ، ثم أمر بدلو ماء فصُبّ عليه، وعلّمه بلطف أن المساجد للذكر والصلاة.", "صحيح البخاري (220) ومسلم (285)"),
        Triple("عدل عمر رضي الله عنه", "اشتهر الفاروق بتفقد أحوال الناس بنفسه ومراقبة الله في شؤون الرعية وتطبيق قاعدة الشورى والإنصاف بين القوي والضعيف.", "كتب السيرة والتاريخ الإسلامي"),
        Triple("أمانة خديجة ونصرتها", "كانت أم المؤمنين خديجة رضي الله عنها أول من آمن بالنبي ﷺ وواسَتْه بمالها وثباتها عند بدء الوحي في غار حراء.", "صحيح البخاري (3)")
    )

    private val misconceptions = listOf(
        "الظن أن النية لا تصح إلا بصوت مرتفع" to "النية محلها القلب، والتلفظ بها ليس شرطًا ولا واجبًا في الصحيح عند الجمهور.",
        "نسبة كل دعاء متداول إلى النبي ﷺ" to "يجب التفريق بين الدعاء المأثور الثابت والدعاء العام المباح بالمعنى دون نسبته بلفظه للرسول ﷺ.",
        "الاعتقاد بأن الفقه رأي واحد بلا خلاف" to "الخلاف الفقهي المعتبر بين المذاهب الأربعة ثمرة اجتهاد علمي بالأدلة، وليس تعارضًا في أصول الدين."
    )

    fun digestForDayOfYear(dayOfYear: Int): DailyDigestSnapshot {
        val fact = IslamicKnowledgeData.dailyFacts[dayOfYear % IslamicKnowledgeData.dailyFacts.size]
        val verse = IslamicKnowledgeData.dailyVerses[dayOfYear % IslamicKnowledgeData.dailyVerses.size]
        val hadith = HadithSciencesData.records[dayOfYear % HadithSciencesData.records.size]
        val maathur = categorizedDuas.filter { it.isMaathur }
        val dua = maathur[dayOfYear % maathur.size]
        val dhikr = IslamicWorshipAndHadithData.adhkarList[dayOfYear % IslamicWorshipAndHadithData.adhkarList.size]
        val story = shortStories[dayOfYear % shortStories.size]
        val name = IslamicKnowledgeData.asmaUlHusna[dayOfYear % IslamicKnowledgeData.asmaUlHusna.size]
        val qa = questionsAndAnswers[dayOfYear % questionsAndAnswers.size]
        val misc = misconceptions[dayOfYear % misconceptions.size]
        return DailyDigestSnapshot(
            factTitleAr = fact.titleAr,
            factBodyAr = fact.explanationAr,
            factSourceAr = fact.sourceAr,
            verseAr = verse.textUthmani,
            verseRefAr = "${verse.surahNameAr}: ${verse.ayahNumber}",
            hadithAr = hadith.textAr,
            hadithRefAr = "${hadith.sourceBookAr} (${hadith.referenceNumberAr})",
            dhikrAr = dhikr.textAr,
            dhikrRefAr = dhikr.sourceAr,
            duaAr = dua.textAr,
            duaRefAr = dua.sourceAr,
            benefitAr = fact.benefitAr,
            shortStoryTitleAr = story.first,
            shortStoryBodyAr = story.second,
            shortStoryRefAr = story.third,
            nameAr = name.nameAr,
            nameMeaningAr = name.meaningAr,
            questionAr = qa.first,
            answerAr = qa.second,
            misconceptionTitleAr = misc.first,
            misconceptionCorrectionAr = misc.second
        )
    }
}
