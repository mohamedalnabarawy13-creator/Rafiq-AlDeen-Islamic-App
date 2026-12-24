package com.example.domain

import com.example.data.local.CachedAyahEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.TafsirCacheEntity

data class UnifiedSearchResult(
    val id: String,
    val categoryAr: String,
    val titleAr: String,
    val snippetAr: String,
    val targetSection: AppSection,
    val sourceAr: String = "",
    val surahNumber: Int? = null,
    val bookId: String? = null
)

/**
 * Unified internal search across all v3.0 knowledge categories:
 * Quran (surahs + cached ayahs), Multi-source Tafsir, Hadith Sciences,
 * 12-Category Duas & Adhkar, 25-Domain Encyclopedia Dossiers + Legacy Entries,
 * Islamic Learning Lessons & Glossary, Daily Knowledge, Stories & Seerah,
 * Library Books, 99 Names of Allah, Funeral Guide, and Saved Sheikh Answers.
 */
object GlobalSearchEngine {
    private val tafsirEditionLabels = mapOf(
        "ar.muyassar" to "التفسير الميسّر (مجمع الملك فهد)",
        "ar.jalalayn" to "تفسير الجلالين",
        "ar.qurtubi" to "الجامع لأحكام القرآن (القرطبي)",
        "ar.baghawi" to "معالم التنزيل (البغوي)"
    )

    fun search(
        query: String,
        cachedAyahs: List<CachedAyahEntity> = emptyList(),
        cachedTafsir: List<CachedAyahEntity> = emptyList(),
        cachedComparativeTafsirs: List<TafsirCacheEntity> = emptyList(),
        savedSheikhFavorites: List<FavoriteEntity> = emptyList()
    ): Map<String, List<UnifiedSearchResult>> {
        val q = query.trim()
        if (q.length < 2) return emptyMap()

        val grouped = linkedMapOf<String, MutableList<UnifiedSearchResult>>()
        fun add(res: UnifiedSearchResult) {
            grouped.getOrPut(res.categoryAr) { mutableListOf() }.add(res)
        }

        // 1. Quran Surahs + Cached Ayahs
        QuranMetadata.surahs.filter { it.nameAr.contains(q) }.take(8).forEach { s ->
            add(
                UnifiedSearchResult(
                    "surah_${s.number}", "القرآن الكريم",
                    "سورة ${s.nameAr}",
                    "${if (s.isMeccan) "مكية" else "مدنية"} • ${s.ayahCount} آية • صفحة ${s.startPage}",
                    AppSection.QURAN,
                    sourceAr = "المصحف العثماني",
                    surahNumber = s.number
                )
            )
        }
        cachedAyahs.take(10).forEach { a ->
            val s = QuranMetadata.surahByNumber(a.surahNumber)
            add(
                UnifiedSearchResult(
                    "ayah_${a.globalNumber}", "القرآن الكريم",
                    "سورة ${s.nameAr} • آية ${a.numberInSurah}",
                    a.textUthmani,
                    AppSection.QURAN,
                    sourceAr = "AlQuran Cloud (quran-uthmani)",
                    surahNumber = a.surahNumber
                )
            )
        }

        // 2. Multi-source Tafsir
        cachedTafsir.take(8).forEach { a ->
            val s = QuranMetadata.surahByNumber(a.surahNumber)
            add(
                UnifiedSearchResult(
                    "taf_${a.globalNumber}", "التفسير المقارن",
                    "تفسير ${s.nameAr} (${a.numberInSurah}) — الميسّر",
                    a.tafsirMuyassar.orEmpty(),
                    AppSection.QURAN,
                    sourceAr = "التفسير الميسّر",
                    surahNumber = a.surahNumber
                )
            )
        }
        cachedComparativeTafsirs.take(12).forEach { t ->
            val s = QuranMetadata.surahByNumber(t.surahNumber)
            val label = tafsirEditionLabels[t.editionId] ?: t.editionId
            add(
                UnifiedSearchResult(
                    "ctaf_${t.surahNumber}_${t.numberInSurah}_${t.editionId}", "التفسير المقارن",
                    "تفسير ${s.nameAr} (${t.numberInSurah}) — $label",
                    t.text,
                    AppSection.QURAN,
                    sourceAr = label,
                    surahNumber = t.surahNumber
                )
            )
        }

        // 2b. Surah Stories (114 Surahs)
        SurahStoriesData.allStories.filter {
            it.surahNameAr.contains(q) || it.titleAr.contains(q) || it.contextAndStoryAr.contains(q) || it.mainThemesAr.contains(q)
        }.take(12).forEach { st ->
            add(
                UnifiedSearchResult(
                    "sstory_${st.surahNumber}", "قصص سور القرآن (١١٤)",
                    "سورة ${st.surahNameAr} — ${st.titleAr}",
                    st.contextAndStoryAr,
                    AppSection.QURAN,
                    sourceAr = st.sourceAr,
                    surahNumber = st.surahNumber
                )
            )
        }

        // 3. Expanded 16-Category Hadith Catalog + Hadith Sciences + Core Hadith
        ExpandedHadithCatalog.allHadiths.filter {
            it.textAr.contains(q) || it.categoryAr.contains(q) || it.topicAr.contains(q) ||
                it.explanationAr.contains(q) || it.narratorAr.contains(q) || it.sourceBookAr.contains(q)
        }.take(15).forEach { h ->
            add(
                UnifiedSearchResult(
                    "eh_${h.id}", "الأحاديث النبوية (١٦ بابًا)",
                    "${h.categoryAr} • ${h.topicAr} (${h.gradeAr})",
                    h.textAr,
                    AppSection.HADITH,
                    sourceAr = "${h.sourceBookAr} (${h.referenceNumberAr})"
                )
            )
        }
        HadithSciencesData.records.filter {
            it.textAr.contains(q) || it.topicAr.contains(q) || it.narratorAr.contains(q) ||
                it.sourceBookAr.contains(q) || it.gradeCategoryAr.contains(q) || it.explanationAr.contains(q)
        }.forEach { h ->
            add(
                UnifiedSearchResult(
                    "hs_${h.id}", "علوم الحديث النبوي",
                    "${h.topicAr} • ${h.gradeCategoryAr}",
                    h.textAr,
                    AppSection.HADITH,
                    sourceAr = "${h.sourceBookAr} — ${h.referenceNumberAr}"
                )
            )
        }
        IslamicWorshipAndHadithData.hadiths.filter {
            it.textAr.contains(q) || it.topicAr.contains(q) || it.explanationAr.contains(q)
        }.forEach { h ->
            add(
                UnifiedSearchResult(
                    "h_${h.id}", "الأحاديث النبوية", h.topicAr, h.textAr, AppSection.HADITH,
                    sourceAr = h.sourceAr
                )
            )
        }

        // 4. Expanded 16-Category Duas & Adhkar
        ExpandedDuaCatalog.allDuas.filter {
            it.titleAr.contains(q) || it.textAr.contains(q) || it.needCategoryAr.contains(q) || it.explanationAr.contains(q)
        }.take(15).forEach { d ->
            val tag = if (d.isMaathur) "مأثور موثق" else "دعاء عام"
            add(
                UnifiedSearchResult(
                    "ed_${d.id}", "الأذكار والدعاء (١٦ بابًا)",
                    "${d.titleAr} (${d.needCategoryAr} • $tag)",
                    d.textAr,
                    AppSection.ADHKAR,
                    sourceAr = d.sourceAr
                )
            )
        }
        ExpandedAdhkarAndDailyData.categorizedDuas.filter {
            it.titleAr.contains(q) || it.textAr.contains(q) || it.needCategoryAr.contains(q) || it.explanationAr.contains(q)
        }.forEach { d ->
            val tag = if (d.isMaathur) "مأثور موثق" else "دعاء عام"
            add(
                UnifiedSearchResult(
                    "dn_${d.id}", "الأذكار والدعاء",
                    "${d.titleAr} (${d.needCategoryAr} • $tag)",
                    d.textAr,
                    AppSection.ADHKAR,
                    sourceAr = d.sourceAr
                )
            )
        }
        IslamicWorshipAndHadithData.adhkarList.filter {
            it.titleAr.contains(q) || it.textAr.contains(q) || it.categoryAr.contains(q)
        }.forEach { d ->
            add(
                UnifiedSearchResult(
                    "d_${d.id}", "الأذكار والدعاء", d.titleAr, d.textAr, AppSection.ADHKAR,
                    sourceAr = d.sourceAr
                )
            )
        }

        // 5. Encyclopedia (25 Domains Dossiers + Extended Branch Entries)
        GlobalEncyclopedia25Data.dossiers.filter { d ->
            d.titleAr.contains(q) || d.branchAr.contains(q) || d.definitionAr.contains(q) ||
                d.quranEvidenceAr.contains(q) || d.sunnahEvidenceAr.contains(q) ||
                d.rulingsAndDetailsAr.any { it.headingAr.contains(q) || it.bodyAr.contains(q) } ||
                d.fiqhDifferencesAr.any { it.schoolOrScholarAr.contains(q) || it.opinionAr.contains(q) } ||
                d.faqsAr.any { it.first.contains(q) || it.second.contains(q) }
        }.forEach { d ->
            add(
                UnifiedSearchResult(
                    "dos_${d.id}", "الموسوعة الإسلامية (25 بابًا)",
                    "${d.branchAr} • ${d.titleAr}",
                    d.definitionAr,
                    AppSection.ENCYCLOPEDIA,
                    sourceAr = d.sources.firstOrNull()?.sourceNameAr ?: "الموسوعة v${d.version}"
                )
            )
        }
        EncyclopediaData.entries.filter {
            it.titleAr.contains(q) || it.branchAr.contains(q) || it.introAr.contains(q) ||
                it.subSections.any { s -> s.headingAr.contains(q) || s.bodyAr.contains(q) }
        }.forEach { e ->
            add(
                UnifiedSearchResult(
                    "e_${e.id}", "الموسوعة الإسلامية (25 بابًا)",
                    "${e.branchAr} • ${e.titleAr}",
                    e.introAr,
                    AppSection.ENCYCLOPEDIA,
                    sourceAr = e.sourceAr
                )
            )
        }

        // 6. Islamic Learning Lessons & Glossary
        IslamicLearningData.lessons.filter { l ->
            l.titleAr.contains(q) || l.trackAr.contains(q) || l.summaryAr.contains(q) ||
                l.contentAr.contains(q) || l.glossary.any { it.termAr.contains(q) || it.definitionAr.contains(q) }
        }.forEach { l ->
            add(
                UnifiedSearchResult(
                    "ls_${l.id}", "التعلم المنظّم والمصطلحات",
                    l.titleAr,
                    l.summaryAr,
                    AppSection.ENCYCLOPEDIA,
                    sourceAr = l.sourceAr
                )
            )
        }

        // 7. Daily Knowledge
        IslamicKnowledgeData.dailyFacts.filter {
            it.titleAr.contains(q) || it.explanationAr.contains(q) || it.categoryAr.contains(q)
        }.forEach { f ->
            add(
                UnifiedSearchResult(
                    "f_${f.id}", "المعلومات اليومية", f.titleAr, f.explanationAr, AppSection.KNOWLEDGE,
                    sourceAr = f.sourceAr
                )
            )
        }

        // 8. Stories & Seerah
        ProphetsAndCompanionsData.stories.filter {
            it.titleAr.contains(q) || it.summaryAr.contains(q) || it.categoryAr.contains(q)
        }.forEach { st ->
            add(
                UnifiedSearchResult(
                    "st_${st.id}", "القصص والسيرة", st.titleAr, st.summaryAr, AppSection.STORIES,
                    sourceAr = st.authenticityNoteAr
                )
            )
        }

        // 9. Library Books (including internal chapters)
        QuizAndGuidanceData.readableBooks.filter { b ->
            b.titleAr.contains(q) || b.authorAr.contains(q) || b.summaryAr.contains(q) ||
                b.chapters.any { it.first.contains(q) || it.second.contains(q) }
        }.forEach { b ->
            add(
                UnifiedSearchResult(
                    "bk_${b.id}", "الكتب الإسلامية", b.titleAr, b.summaryAr, AppSection.LIBRARY,
                    sourceAr = b.authorAr,
                    bookId = b.id
                )
            )
        }

        // 10. Names of Allah
        IslamicKnowledgeData.asmaUlHusna.filter {
            it.nameAr.contains(q) || it.meaningAr.contains(q)
        }.forEach { n ->
            add(
                UnifiedSearchResult(
                    "nm_${n.number}", "أسماء الله الحسنى", n.nameAr, n.meaningAr, AppSection.KNOWLEDGE,
                    sourceAr = "أسماء الله الحسنى"
                )
            )
        }

        // 11. Funeral Guide
        QuizAndGuidanceData.funeralGuideSections.filter {
            it.first.contains(q) || it.second.contains(q)
        }.forEachIndexed { idx, pair ->
            add(
                UnifiedSearchResult(
                    "fn_$idx", "دليل الجنائز", pair.first, pair.second, AppSection.WORSHIP,
                    sourceAr = "فقه الجنائز"
                )
            )
        }

        // 12. Saved Sheikh Answers
        savedSheikhFavorites.filter {
            it.titleAr.contains(q) || it.bodyAr.contains(q)
        }.forEach { fav ->
            add(
                UnifiedSearchResult(
                    "shk_${fav.key}", "إجابات الشيخ المحفوظة", fav.titleAr, fav.bodyAr, AppSection.ASK_SHEIKH,
                    sourceAr = fav.sourceAr
                )
            )
        }

        return grouped
    }
}

