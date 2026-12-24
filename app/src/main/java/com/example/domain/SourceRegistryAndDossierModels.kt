package com.example.domain

/**
 * Core metadata & attribution models for the Global Islamic Encyclopedia (v3.0).
 * Strict rule: Never invent fake URLs, page numbers, or unverified hadith numbers.
 */
data class SourceReference(
    val sourceNameAr: String,
    val authorAr: String = "",
    val volumeAndPageAr: String = "",
    val referenceNumberAr: String = "",
    val hadithGradeAr: String = "",
    val url: String = "", // Only verified public URLs; empty for print/classical citations without deep links
    val lastReviewedDate: String = ContentVersionRegistry.LAST_REVIEW_DATE,
    val verificationStatusAr: String = "موثّق",
    val licenseNoteAr: String = "مرجع تراثي/علمي مفتوح أو واجهة رسمية موثوقة"
)

data class ScholarlyOpinion(
    val schoolOrScholarAr: String,
    val opinionAr: String,
    val evidenceAr: String,
    val sourceAr: String
)

data class EncyclopediaDossier(
    val id: String,
    val domainNumber: Int, // 1..25
    val branchAr: String,
    val titleAr: String,
    val definitionAr: String,
    val statusInIslamAr: String = "",
    val quranEvidenceAr: String = "",
    val sunnahEvidenceAr: String = "",
    val conditionsAr: List<String> = emptyList(),
    val pillarsAr: List<String> = emptyList(),
    val obligationsAr: List<String> = emptyList(),
    val sunanAr: List<String> = emptyList(),
    val invalidatorsAr: List<String> = emptyList(),
    val rulingsAndDetailsAr: List<EncyclopediaSubSection> = emptyList(),
    val commonMistakesAr: List<String> = emptyList(),
    val fiqhDifferencesAr: List<ScholarlyOpinion> = emptyList(),
    val faqsAr: List<Pair<String, String>> = emptyList(),
    val benefitsAr: List<String> = emptyList(),
    val relatedDossierIds: List<String> = emptyList(),
    val sources: List<SourceReference> = emptyList(),
    val lastReviewedDate: String = ContentVersionRegistry.LAST_REVIEW_DATE,
    val version: String = ContentVersionRegistry.CURRENT_VERSION
)

data class LearningGlossaryTerm(
    val termAr: String,
    val definitionAr: String,
    val sourceAr: String
)

data class LearningLesson(
    val id: String,
    val trackAr: String,
    val levelAr: String, // تمهيدي | متوسط | متقدم (اختياري دون XP أو نجوم)
    val orderNumber: Int,
    val titleAr: String,
    val summaryAr: String,
    val contentAr: String,
    val glossary: List<LearningGlossaryTerm>,
    val reviewQuestions: List<Pair<String, String>>, // Question to verified answer
    val linkedDossierId: String? = null,
    val sourceAr: String
)

data class SupportedLanguageEntry(
    val code: String,
    val nameNative: String,
    val nameAr: String,
    val isRtl: Boolean,
    val isEnabled: Boolean,
    val statusNoteAr: String
)

/**
 * Versioned content catalog contract.
 * Updating knowledge content NEVER removes user favorites, reading bookmarks,
 * worship logs, or saved Sheikh answers.
 */
object ContentVersionRegistry {
    const val CURRENT_VERSION = "3.0.0"
    const val LAST_REVIEW_DATE = "2026-12-24"

    val changelogAr: List<String> = listOf(
        "الإصدار 3.0.0: توسيع الموسوعة إلى 25 بابًا معرفيًا بملفات متعددة المصادر وخلاف فقهي منسوب.",
        "إضافة مقارنة التفسير القرآني عبر AlQuran Cloud (الميسّر، الجلالين، القرطبي، البغوي) مع حفظ محلي.",
        "ترقية علوم الحديث بالبحث بالنص والموضوع والراوي والمصدر والدرجة وبيان أقوال العلماء.",
        "توسيع الدعاء حسب حاجة المستخدم إلى 12 مجالًا، وتوسيع المحتوى اليومي إلى 10 عناصر متجددة.",
        "تجهيز بنية التعلم المنظّم وتعدد اللغات وسجل التوثيق والمراجعة دون التأثير على بيانات المستخدم."
    )

    val supportedLanguages: List<SupportedLanguageEntry> = listOf(
        SupportedLanguageEntry("ar", "العربية", "العربية (اللغة الأساسية)", true, true, "مفعّلة بالكامل — النصوص الأصلية"),
        SupportedLanguageEntry("en", "English", "الإنجليزية", false, false, "قيد الإعداد — تتطلب ترجمات علمية معتمدة"),
        SupportedLanguageEntry("fr", "Français", "الفرنسية", false, false, "قيد الإعداد — تتطلب مراجعة متخصصة"),
        SupportedLanguageEntry("id", "Bahasa Indonesia", "الإندونيسية", false, false, "قيد الإعداد — فصل النص العربي عن الترجمة"),
        SupportedLanguageEntry("ur", "اردو", "الأردية", true, false, "قيد الإعداد — تتطلب ترجمات موثّقة"),
        SupportedLanguageEntry("tr", "Türkçe", "التركية", false, false, "قيد الإعداد — تتطلب مراجعة علمية")
    )

    /**
     * Verified live API endpoints and licensing notes used by the app.
     */
    val connectedSources: List<SourceReference> = listOf(
        SourceReference(
            sourceNameAr = "AlQuran Cloud API (الرسم العثماني والتفاسير)",
            authorAr = "القرآن الكريم + الميسّر، الجلالين، القرطبي، البغوي",
            url = "https://alquran.cloud/api",
            verificationStatusAr = "متصل فعليًا (إنترنت + تخزين محلي)",
            licenseNoteAr = "واجهة عامة مجانية؛ النصوص التراثية عامة وتُنسب كل طبعة لصاحبها"
        ),
        SourceReference(
            sourceNameAr = "AlAdhan Prayer Times API",
            authorAr = "الهيئة المصرية العامة للمساحة (method=5, school=0)",
            url = "https://aladhan.com/prayer-times-api",
            verificationStatusAr = "متصل فعليًا مع حساب فلكي محلي بديل",
            licenseNoteAr = "واجهة عامة؛ يُراعى توقيت القاهرة الصيفي والشتوي"
        ),
        SourceReference(
            sourceNameAr = "MP3Quran API v3",
            authorAr = "تلاوات وإذاعات إسلامية موثقة",
            url = "https://www.mp3quran.net",
            verificationStatusAr = "متصل فعليًا (بث مباشر + تنزيل سور)",
            licenseNoteAr = "الروابط الصوتية الرسمية تُبث وتُحفظ للاستماع الشخصي"
        ),
        SourceReference(
            sourceNameAr = "Firebase AI Logic + App Check",
            authorAr = "خدمة «اسأل الشيخ» والدعاء الذكي",
            url = "https://firebase.google.com/docs/ai-logic",
            verificationStatusAr = "مهيّأ ومؤمّن بـ App Check (يتطلب إنترنت)",
            licenseNoteAr = "لا توجد مفاتيح API داخل APK؛ لا يغني عن العالم أو دار الإفتاء"
        ),
        SourceReference(
            sourceNameAr = "Tanzil & Quran.com (مراجع توثيق)",
            authorAr = "مراجع قرآنية معيارية موثوقة",
            url = "https://quran.com",
            verificationStatusAr = "مرجع توثيقي قابل للفتح (يخضع لشروط المصدر)",
            licenseNoteAr = "يُراعى عدم إعادة نشر محتوى محمي دون إذن"
        )
    )
}
