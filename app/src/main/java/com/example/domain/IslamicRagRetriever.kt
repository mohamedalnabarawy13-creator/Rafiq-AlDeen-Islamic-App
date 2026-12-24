package com.example.domain

/**
 * Lightweight on-device Arabic RAG retriever.
 * Searches verified local Islamic databases BEFORE calling Firebase AI Logic
 * so Ask Sheikh and Dua-by-Need responses are grounded in authentic cited sources.
 */
data class RagSnippet(
    val titleAr: String,
    val sourceAr: String,
    val categoryAr: String,
    val contentAr: String,
    val score: Int
)

object IslamicRagRetriever {
    private val diacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val nonWordRegex = Regex("[^\\p{L}\\p{N}\\s]+")

    private val stopWords = setOf(
        "ما", "هل", "من", "في", "على", "عن", "الى", "إلى", "هو", "هي", "ان", "أن",
        "او", "أو", "مع", "كل", "هذا", "هذه", "ذلك", "التي", "الذي", "كان", "كيف",
        "لماذا", "متى", "أين", "ايه", "إيه", "اذا", "إذا", "لو", "طب", "يعني", "ممكن",
        "حكم", "عايز", "محتاج", "ادعية", "أدعية", "دعاء", "حديث", "سؤال", "لي", "فيها",
        "مش", "دي", "ده", "بتاع", "اللي", "عشان", "لا"
    )

    // Egyptian dialect & common synonym expansion to improve local retrieval accuracy
    private val synonymMap = mapOf(
        "زعلان" to listOf("حزن", "هم", "كرب", "ضيق"),
        "مخنوق" to listOf("ضيق", "هم", "حزن", "كرب"),
        "تعبان" to listOf("مرض", "شفاء", "هم", "صبر"),
        "مريض" to listOf("مرض", "شفاء", "رقية"),
        "فلوس" to listOf("رزق", "دين", "زكاة", "ربا"),
        "شغل" to listOf("رزق", "عمل", "تيسير"),
        "امتحان" to listOf("نجاح", "دراسة", "توفيق", "تيسير"),
        "مذاكرة" to listOf("دراسة", "علم", "نجاح"),
        "خايف" to listOf("خوف", "قلق", "طمأنينة", "سكينة"),
        "قلقان" to listOf("قلق", "خوف", "سكينة", "طمأنينة"),
        "اغاني" to listOf("غناء", "معازف", "موسيقى", "لهو"),
        "موسيقى" to listOf("غناء", "معازف", "موسيقى"),
        "جواز" to listOf("زواج", "نكاح", "أسرة", "مودة"),
        "مراتي" to listOf("زوجة", "أسرة", "طلاق", "زواج"),
        "طلاق" to listOf("طلاق", "عدة", "أسرة"),
        "ميت" to listOf("متوفين", "جنازة", "وفاة", "قبر"),
        "ذنب" to listOf("توبة", "استغفار", "مغفرة"),
        "سفر" to listOf("سفر", "قصر", "جمع", "صلاة"),
        "سرحان" to listOf("خشوع", "صلاة", "صبر"),
        "خشوع" to listOf("خشوع", "صلاة"),
        "دين" to listOf("دين", "قضاء", "رزق")
    )

    fun normalizeArabic(input: String): String {
        val stripped = diacriticsRegex.replace(input, "")
        val unified = stripped
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
        return nonWordRegex.replace(unified, " ").lowercase().trim()
    }

    fun extractTokens(query: String): Set<String> {
        val norm = normalizeArabic(query)
        val rawTokens = norm.split(Regex("\\s+")).filter { it.length >= 2 }
        val expanded = linkedSetOf<String>()
        for (tok in rawTokens) {
            if (tok !in stopWords) {
                expanded.add(tok)
                if (tok.startsWith("ال") && tok.length > 4) {
                    expanded.add(tok.removePrefix("ال"))
                }
            }
            synonymMap[tok]?.forEach { expanded.add(normalizeArabic(it)) }
            val withoutAl = if (tok.startsWith("ال")) tok.removePrefix("ال") else tok
            synonymMap[withoutAl]?.forEach { expanded.add(normalizeArabic(it)) }
        }
        return expanded
    }

    private fun scoreText(tokens: Set<String>, titleNorm: String, bodyNorm: String): Int {
        var score = 0
        for (tok in tokens) {
            if (tok.length < 2) continue
            if (titleNorm.contains(tok)) score += 6
            if (bodyNorm.contains(tok)) score += 2
        }
        return score
    }

    fun retrieveForSheikh(query: String, maxSnippets: Int = 5): List<RagSnippet> {
        val tokens = extractTokens(query)
        if (tokens.isEmpty()) return emptyList()
        val candidates = mutableListOf<RagSnippet>()

        GlobalEncyclopedia25Data.dossiers.forEach { d ->
            val tNorm = normalizeArabic("${d.branchAr} ${d.titleAr}")
            val bNorm = normalizeArabic("${d.definitionAr} ${d.quranEvidenceAr} ${d.sunnahEvidenceAr} ${d.rulingsAndDetailsAr.joinToString(" ") { "${it.headingAr} ${it.bodyAr}" }}")
            val sc = scoreText(tokens, tNorm, bNorm)
            if (sc >= 2) {
                val src = d.sources.firstOrNull()?.sourceNameAr ?: "الموسوعة الإسلامية"
                candidates.add(
                    RagSnippet(
                        titleAr = "${d.branchAr}: ${d.titleAr}",
                        sourceAr = src,
                        categoryAr = "الموسوعة الإسلامية",
                        contentAr = "${d.definitionAr} | الأدلة: ${d.quranEvidenceAr} / ${d.sunnahEvidenceAr}".take(420),
                        score = sc
                    )
                )
            }
        }

        HadithSciencesData.records.forEach { h ->
            val tNorm = normalizeArabic("${h.topicAr} ${h.sourceBookAr}")
            val bNorm = normalizeArabic("${h.textAr} ${h.explanationAr}")
            val sc = scoreText(tokens, tNorm, bNorm)
            if (sc >= 2) {
                candidates.add(
                    RagSnippet(
                        titleAr = "حديث: ${h.topicAr}",
                        sourceAr = "${h.sourceBookAr} — ${h.referenceNumberAr} (${h.gradeCategoryAr})",
                        categoryAr = "علوم الحديث",
                        contentAr = "${h.textAr} | الشرح: ${h.explanationAr}".take(380),
                        score = sc + 1
                    )
                )
            }
        }

        ExpandedHadithCatalog.allHadiths.forEach { h ->
            val tNorm = normalizeArabic("${h.categoryAr} ${h.topicAr}")
            val bNorm = normalizeArabic("${h.textAr} ${h.explanationAr}")
            val sc = scoreText(tokens, tNorm, bNorm)
            if (sc >= 2) {
                candidates.add(
                    RagSnippet(
                        titleAr = "حديث (${h.categoryAr}): ${h.topicAr}",
                        sourceAr = "${h.sourceBookAr} ${h.referenceNumberAr} (${h.gradeAr})".trim(),
                        categoryAr = "الأحاديث النبوية",
                        contentAr = "${h.textAr} | راويه: ${h.narratorAr}".take(380),
                        score = sc + 1
                    )
                )
            }
        }

        EncyclopediaData.entries.forEach { e ->
            val tNorm = normalizeArabic("${e.branchAr} ${e.titleAr}")
            val bNorm = normalizeArabic("${e.introAr} ${e.evidenceAr}")
            val sc = scoreText(tokens, tNorm, bNorm)
            if (sc >= 4) {
                candidates.add(
                    RagSnippet(
                        titleAr = "${e.branchAr}: ${e.titleAr}",
                        sourceAr = e.sourceAr,
                        categoryAr = "الموسوعة",
                        contentAr = "${e.introAr} | ${e.evidenceAr}".take(360),
                        score = sc
                    )
                )
            }
        }

        return candidates
            .distinctBy { it.titleAr }
            .sortedByDescending { it.score }
            .take(maxSnippets)
    }

    fun retrieveForDua(needQuery: String, maxSnippets: Int = 6): List<RagSnippet> {
        val tokens = extractTokens(needQuery)
        if (tokens.isEmpty()) return emptyList()
        val candidates = mutableListOf<RagSnippet>()

        ExpandedDuaCatalog.allDuas.forEach { d ->
            val tNorm = normalizeArabic("${d.needCategoryAr} ${d.titleAr}")
            val bNorm = normalizeArabic("${d.textAr} ${d.explanationAr}")
            val sc = scoreText(tokens, tNorm, bNorm)
            if (sc >= 2) {
                val label = if (d.isMaathur) "مأثور موثق" else "دعاء عام غير منسوب للنبي ﷺ"
                candidates.add(
                    RagSnippet(
                        titleAr = "${d.titleAr} [$label]",
                        sourceAr = d.sourceAr,
                        categoryAr = d.needCategoryAr,
                        contentAr = d.textAr.take(320),
                        score = sc + if (d.isMaathur) 2 else 0
                    )
                )
            }
        }

        return candidates
            .distinctBy { it.contentAr }
            .sortedByDescending { it.score }
            .take(maxSnippets)
    }

    fun formatContextBlock(snippets: List<RagSnippet>): String {
        if (snippets.isEmpty()) return ""
        return buildString {
            appendLine("مراجع موثقة مسترجعة من قاعدة بيانات التطبيق المحلية (استعن بها بدقة وأمانة، ولا تختلق مصادر إضافية):")
            snippets.forEachIndexed { idx, s ->
                appendLine("${idx + 1}. [${s.categoryAr}] ${s.titleAr}")
                appendLine("   النص/الخلاصة: ${s.contentAr}")
                appendLine("   المصدر: ${s.sourceAr}")
            }
        }.trim()
    }
}
