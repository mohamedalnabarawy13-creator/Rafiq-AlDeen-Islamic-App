package com.example

import com.example.data.local.PrayerAlarmKeys
import com.example.domain.AppSection
import com.example.domain.ContentVersionRegistry
import com.example.domain.EgyptCitiesData
import com.example.domain.EncyclopediaData
import com.example.domain.ExpandedAdhkarAndDailyData
import com.example.domain.ExpandedDuaCatalog
import com.example.domain.ExpandedHadithCatalog
import com.example.domain.GlobalEncyclopedia25Data
import com.example.domain.GlobalSearchEngine
import com.example.domain.HadithSciencesData
import com.example.domain.IslamicKnowledgeData
import com.example.domain.IslamicLearningData
import com.example.domain.IslamicRagRetriever
import com.example.domain.PrayerTimeCalculator
import com.example.domain.ProphetsAndCompanionsData
import com.example.domain.QuizAndGuidanceData
import com.example.data.remote.SheikhAiService
import com.example.domain.QuranMaqamatData
import com.example.domain.QuranMetadata
import com.example.domain.RevelationReasonStatus
import com.example.domain.SurahStoriesData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class RafeeqDomainUnitTest {

    @Test
    fun quranMetadata_has114SurahsAnd6236Ayahs() {
        assertEquals(114, QuranMetadata.surahs.size)
        assertEquals(6236, QuranMetadata.surahs.sumOf { it.ayahCount })
        assertEquals(30, QuranMetadata.juzList.size)
    }

    @Test
    fun asmaUlHusna_contains99Names() {
        assertEquals(99, IslamicKnowledgeData.asmaUlHusna.size)
    }

    @Test
    fun appSections_areExactly15WithUniqueRoutes() {
        val sections = AppSection.entries
        assertEquals(15, sections.size)
        assertEquals(15, sections.map { it.route }.distinct().size)
    }

    @Test
    fun cairoPrayerTimes_followChronologicalOrder() {
        val cairo = EgyptCitiesData.findById("cairo_cairo")
        val cal = Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ).apply {
            set(2026, Calendar.DECEMBER, 23, 10, 0, 0)
        }
        val times = PrayerTimeCalculator.calculateLocal(cairo, cal.timeInMillis)
        assertEquals(6, times.slots.size)
        for (i in 0 until times.slots.size - 1) {
            assertTrue(
                "Expected ${times.slots[i].nameAr} before ${times.slots[i + 1].nameAr}",
                times.slots[i].minutesFromMidnight < times.slots[i + 1].minutesFromMidnight
            )
        }
    }

    @Test
    fun cairoQiblaBearingAndDistance_areAccurate() {
        val cairo = EgyptCitiesData.findById("cairo_cairo")
        val bearing = PrayerTimeCalculator.qiblaBearingDegrees(cairo.latitude, cairo.longitude)
        val distanceKm = PrayerTimeCalculator.distanceToKaabaKm(cairo.latitude, cairo.longitude)
        assertTrue("Expected Cairo Qibla ~136 deg, got $bearing", bearing in 134.0..139.0)
        assertTrue("Expected Cairo distance ~1285 km, got $distanceKm", distanceKm in 1250..1320)
    }

    @Test
    fun prayerRefreshRule_detectsNoonCairoTarget() {
        val morning = Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ).apply {
            set(2026, Calendar.DECEMBER, 23, 9, 0, 0)
        }
        val afternoon = Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ).apply {
            set(2026, Calendar.DECEMBER, 23, 12, 5, 0)
        }
        val todayIso = PrayerTimeCalculator.currentCairoDateIso(morning.timeInMillis)
        assertFalse(PrayerTimeCalculator.needsRefresh(todayIso, morning.timeInMillis, morning.timeInMillis))
        assertTrue(PrayerTimeCalculator.needsRefresh(todayIso, morning.timeInMillis, afternoon.timeInMillis))
    }

    @Test
    fun egyptCities_coversAll27Governorates() {
        assertEquals(27, EgyptCitiesData.governorates.size)
    }

    @Test
    fun calendarAndConverter_roundTripAndMonthLengthValid() {
        val hijri = PrayerTimeCalculator.gregorianToHijri(2026, 12, 23)
        val back = PrayerTimeCalculator.hijriToGregorian(hijri.year, hijri.month, hijri.day)
        assertTrue("Year should match roughly", kotlin.math.abs(back.year - 2026) <= 1)
        val dec = PrayerTimeCalculator.buildGregorianMonthCalendar(2026, 12)
        assertEquals(31, dec.size)
    }

    @Test
    fun ramadanSchedule_has30DaysForCairo() {
        val cairo = EgyptCitiesData.findById("cairo_cairo")
        val schedule = PrayerTimeCalculator.buildRamadanSchedule(cairo, 1448)
        assertEquals(30, schedule.size)
        assertEquals(1, schedule.first().ramadanDay)
        assertEquals(30, schedule.last().ramadanDay)
        assertTrue(schedule.all { it.imsakDisplayAr.isNotBlank() && it.fajrDisplayAr.isNotBlank() && it.maghribDisplayAr.isNotBlank() })
    }

    @Test
    fun encyclopedia_hasAll13BranchesWithUniqueIds() {
        val actualBranches = EncyclopediaData.branches.filter { it != "الكل" }
        assertEquals(13, actualBranches.size)
        val entryBranches = EncyclopediaData.entries.map { it.branchAr }.toSet()
        actualBranches.forEach { branch ->
            assertTrue("Missing entry for branch: $branch", entryBranches.contains(branch))
        }
        assertEquals(EncyclopediaData.entries.size, EncyclopediaData.entries.map { it.id }.distinct().size)
    }

    @Test
    fun storiesLibrary_hasAuthenticNotesAndOrderedEvents() {
        assertTrue(ProphetsAndCompanionsData.stories.size >= 8)
        ProphetsAndCompanionsData.stories.forEach { st ->
            assertTrue("Story ${st.id} must have timeline events", st.timelineEventsAr.isNotEmpty())
            assertTrue("Story ${st.id} must have authenticity note", st.authenticityNoteAr.isNotBlank())
        }
    }

    @Test
    fun quizAndLibraryData_areValidAndComplete() {
        assertTrue(QuizAndGuidanceData.quizQuestions.size >= 16)
        QuizAndGuidanceData.quizQuestions.forEach { q ->
            assertTrue("Question ${q.id} correctIndex out of range", q.correctIndex in q.optionsAr.indices)
            assertTrue("Question ${q.id} missing explanation", q.explanationAr.isNotBlank())
            assertTrue("Question ${q.id} missing source", q.sourceAr.isNotBlank())
        }
        assertTrue(QuizAndGuidanceData.readableBooks.size >= 5)
        assertEquals(7, QuizAndGuidanceData.salahSteps.size)
        assertEquals(5, QuizAndGuidanceData.wuduSteps.size)
        assertTrue(QuizAndGuidanceData.funeralGuideSections.size >= 4)
    }

    @Test
    fun globalSearch_returnsCategorizedMatchesAcrossMultipleSections() {
        val res = GlobalSearchEngine.search("الصلاة")
        assertTrue("Expected non-empty categorized search results", res.isNotEmpty())
        assertTrue("Expected at least 2 categories for الصلاة", res.keys.size >= 2)
        assertTrue(GlobalSearchEngine.search("ا").isEmpty())
    }

    @Test
    fun globalEncyclopedia25_coversAll25DomainsWithUniqueIdsAndSources() {
        val actualDomains = GlobalEncyclopedia25Data.all25Domains.filter { it != "الكل" }
        assertEquals(25, actualDomains.size)
        val dossierBranches = GlobalEncyclopedia25Data.dossiers.map { it.branchAr }.toSet()
        actualDomains.forEach { domain ->
            assertTrue("Missing dossier for domain: $domain", dossierBranches.contains(domain))
        }
        assertEquals(
            GlobalEncyclopedia25Data.dossiers.size,
            GlobalEncyclopedia25Data.dossiers.map { it.id }.distinct().size
        )
        GlobalEncyclopedia25Data.dossiers.forEach { d ->
            assertTrue("Dossier ${d.id} missing sources", d.sources.isNotEmpty())
        }
    }

    @Test
    fun prayerFlagshipDossier_hasConditionsPillarsAndFourMadhhabs() {
        val salah = GlobalEncyclopedia25Data.dossiers.first { it.id == "dos_salah" }
        assertTrue(salah.conditionsAr.isNotEmpty())
        assertTrue(salah.pillarsAr.isNotEmpty())
        assertTrue(salah.obligationsAr.isNotEmpty())
        assertTrue(salah.sunanAr.isNotEmpty())
        assertTrue(salah.invalidatorsAr.isNotEmpty())
        assertEquals(4, salah.fiqhDifferencesAr.size)
        assertTrue(salah.faqsAr.isNotEmpty())
    }

    @Test
    fun hadithSciences_coversMajorBooksAndMarksWeakAsEducationalOnly() {
        val books = HadithSciencesData.records.map { it.sourceBookAr }.toSet()
        assertTrue(books.contains("صحيح البخاري"))
        assertTrue(books.contains("صحيح مسلم"))
        assertTrue(books.contains("سنن أبي داود"))
        assertTrue(books.contains("جامع الترمذي"))
        assertTrue(books.contains("سنن النسائي"))
        assertTrue(books.contains("سنن ابن ماجه"))
        assertTrue(books.contains("موطأ مالك"))
        assertTrue(books.contains("مسند أحمد"))
        val weakRecords = HadithSciencesData.records.filter { it.gradeCategoryAr.contains("ضعيف") }
        assertTrue("Expected explicit weak educational record check", weakRecords.all { it.gradeCategoryAr.contains("للبيان العلمي") })
    }

    @Test
    fun expandedDuas_coverAll12CategoriesAndSeparateMaathur() {
        val cats = ExpandedAdhkarAndDailyData.duaNeedCategories.filter { it != "الكل" }
        assertEquals(12, cats.size)
        val present = ExpandedAdhkarAndDailyData.categorizedDuas.map { it.needCategoryAr }.toSet()
        cats.forEach { c ->
            assertTrue("Missing dua for category: $c", present.contains(c))
        }
        assertTrue(ExpandedAdhkarAndDailyData.categorizedDuas.any { it.isMaathur })
        assertTrue(ExpandedAdhkarAndDailyData.categorizedDuas.any { !it.isMaathur })
    }

    @Test
    fun dailyDigest_populatesAll10RotatingElements() {
        val snap = ExpandedAdhkarAndDailyData.digestForDayOfYear(42)
        assertTrue(snap.factTitleAr.isNotBlank())
        assertTrue(snap.verseAr.isNotBlank())
        assertTrue(snap.hadithAr.isNotBlank())
        assertTrue(snap.dhikrAr.isNotBlank())
        assertTrue(snap.duaAr.isNotBlank())
        assertTrue(snap.benefitAr.isNotBlank())
        assertTrue(snap.shortStoryBodyAr.isNotBlank())
        assertTrue(snap.nameAr.isNotBlank())
        assertTrue(snap.questionAr.isNotBlank())
        assertTrue(snap.misconceptionCorrectionAr.isNotBlank())
    }

    @Test
    fun learningLessonsAndVersionRegistry_areValid() {
        assertTrue(IslamicLearningData.lessons.size >= 4)
        IslamicLearningData.lessons.forEach { l ->
            assertTrue(l.glossary.isNotEmpty())
            assertTrue(l.reviewQuestions.isNotEmpty())
        }
        assertEquals("3.0.0", ContentVersionRegistry.CURRENT_VERSION)
        assertTrue(ContentVersionRegistry.supportedLanguages.any { it.code == "ar" && it.isEnabled && it.isRtl })
        assertTrue(ContentVersionRegistry.supportedLanguages.filter { it.code != "ar" }.all { !it.isEnabled })
        assertTrue(ContentVersionRegistry.connectedSources.all { it.url.startsWith("https://") })
    }

    @Test
    fun islamicRagRetriever_normalizesAndExpandsEgyptianDialect() {
        val norm = IslamicRagRetriever.normalizeArabic("الصَّلَاةُ عَلَى النَّبِيِّ ﷺ")
        assertFalse(norm.contains("َّ"))
        val sadTokens = IslamicRagRetriever.extractTokens("أنا زعلان ومخنوق")
        assertTrue(sadTokens.contains("حزن"))
        assertTrue(sadTokens.contains("هم"))
        val duaHits = IslamicRagRetriever.retrieveForDua("زعلان ومخنوق")
        assertTrue("Expected relevant dua hits for dialect query", duaHits.isNotEmpty())
        val sheikhHits = IslamicRagRetriever.retrieveForSheikh("هل الأغاني حرام؟")
        assertTrue(IslamicRagRetriever.formatContextBlock(duaHits).contains("مراجع موثقة"))
        // Sheikh RAG either finds verified hits or returns empty cleanly without throwing
        assertTrue(sheikhHits.all { it.score >= 2 })
    }

    @Test
    fun expandedHadithCatalog_covers16CategoriesWithUniqueIds() {
        val actualCategories = ExpandedHadithCatalog.categories.filter { it != "الكل" }
        assertEquals(16, actualCategories.size)
        val all = ExpandedHadithCatalog.allHadiths
        assertEquals(all.size, all.map { it.id }.distinct().size)
        actualCategories.forEach { cat ->
            val count = ExpandedHadithCatalog.countInCategory(cat)
            assertTrue("Category '$cat' should have at least 1 hadith", count >= 1)
        }
        assertTrue(all.all { it.textAr.isNotBlank() && it.sourceBookAr.isNotBlank() && it.gradeAr.isNotBlank() })
        assertTrue(ExpandedHadithCatalog.filterBy("الصلاة", "السجود").isNotEmpty())
    }

    @Test
    fun expandedDuaCatalog_covers16CategoriesAndSeparatesMaathur() {
        val actualCategories = ExpandedDuaCatalog.categories.filter { it != "الكل" }
        assertEquals(16, actualCategories.size)
        val all = ExpandedDuaCatalog.allDuas
        assertEquals(all.size, all.map { it.id }.distinct().size)
        actualCategories.forEach { cat ->
            assertTrue("Dua category '$cat' should have at least 1 dua", ExpandedDuaCatalog.countInCategory(cat) >= 1)
        }
        assertTrue(all.any { it.isMaathur })
        assertTrue(all.any { !it.isMaathur })
        assertTrue(ExpandedDuaCatalog.filterBy("الكل", true, "").all { it.isMaathur })
        assertTrue(ExpandedDuaCatalog.filterBy("الكل", false, "").all { !it.isMaathur })
    }

    @Test
    fun surahStoriesData_hasAll114SurahsWithHonestStatuses() {
        val stories = SurahStoriesData.allStories
        assertEquals(114, stories.size)
        assertEquals(QuranMetadata.surahs.map { it.number }, stories.map { it.surahNumber })
        stories.forEach { st ->
            assertTrue(st.contextAndStoryAr.isNotBlank())
            assertTrue(st.sourceAr.isNotBlank())
            assertTrue(st.reasonStatus in RevelationReasonStatus.entries)
        }
        assertTrue(stories.any { it.reasonStatus == RevelationReasonStatus.AUTHENTIC })
        assertTrue(stories.any { it.reasonStatus == RevelationReasonStatus.GENERAL_CONTEXT })
        assertEquals(18, SurahStoriesData.storyBySurah(18).surahNumber)
    }

    @Test
    fun quranMetadata_mushafHelpersFormatCorrectly() {
        assertEquals("الحزب ٥٤", QuranMetadata.formatHizbQuarterLabel(213))
        assertEquals("١/٤ الحزب ٥٤", QuranMetadata.formatHizbQuarterLabel(214))
        assertEquals("١/٢ الحزب ٥٤", QuranMetadata.formatHizbQuarterLabel(215))
        assertEquals("٣/٤ الحزب ٥٤", QuranMetadata.formatHizbQuarterLabel(216))
        assertEquals("الجزء السابع والعشرون", QuranMetadata.juzNameByNumber(27))
        assertEquals(27, QuranMetadata.juzByPage(534))
        assertEquals(56, QuranMetadata.surahByPage(534).number)
    }

    @Test
    fun multiCityQiblaBearings_areGeographicallyReasonable() {
        val cairo = EgyptCitiesData.findById("cairo_cairo")
        val alex = EgyptCitiesData.findById("alex_alex")
        val aswan = EgyptCitiesData.findById("aswan")
        val bCairo = PrayerTimeCalculator.qiblaBearingDegrees(cairo.latitude, cairo.longitude)
        val bAlex = PrayerTimeCalculator.qiblaBearingDegrees(alex.latitude, alex.longitude)
        val bAswan = PrayerTimeCalculator.qiblaBearingDegrees(aswan.latitude, aswan.longitude)
        assertTrue("Cairo bearing unexpected: $bCairo", bCairo in 134.0..139.0)
        assertTrue("Alexandria bearing unexpected: $bAlex", bAlex in 133.0..139.0)
        assertTrue("Aswan bearing unexpected: $bAswan", bAswan in 107.0..118.0)
    }

    @Test
    fun prayerAlarmKeys_defineFiveIndependentPrayers() {
        assertEquals(listOf("fajr", "dhuhr", "asr", "maghrib", "isha"), PrayerAlarmKeys.ALL_KEYS)
        assertEquals("الفجر", PrayerAlarmKeys.labelAr("fajr"))
        assertEquals("العشاء", PrayerAlarmKeys.labelAr("isha"))
    }

    @Test
    fun sheikhHistorySanitizer_enforcesAlternatingUserModelPairs() {
        val messy = listOf(
            "model" to "رد مبكر بدون سؤال",
            "user" to "السؤال الأول",
            "user" to "   ",
            "user" to "السؤال الأول بعد تعديل",
            "model" to "الجواب الأول",
            "user" to "سؤال فشل دون رد"
        )
        val cleaned = SheikhAiService.sanitizeAlternatingHistory(messy)
        assertEquals(2, cleaned.size)
        assertEquals("user" to "السؤال الأول بعد تعديل", cleaned[0])
        assertEquals("model" to "الجواب الأول", cleaned[1])

        assertTrue(SheikhAiService.sanitizeAlternatingHistory(listOf("user" to "سؤال واحد")).isEmpty())
    }

    @Test
    fun quranMaqamat_containsAllEightWithMinshawiSpotlightAndFiltering() {
        val all = QuranMaqamatData.allMaqamat
        assertEquals(8, all.size)
        assertEquals(8, all.map { it.id }.distinct().size)
        assertTrue(all.any { it.id == "nahawand" })
        assertTrue(all.any { m -> m.famousReciters.any { it.isMinshawiFeatured } })
        assertTrue(QuranMaqamatData.HONESTY_NOTE_AR.contains("MP3Quran"))
        assertTrue(QuranMaqamatData.filterMaqamat("المنشاوي").isNotEmpty())
        assertTrue(QuranMaqamatData.filterMaqamat("النهاوند").any { it.id == "nahawand" })
        assertEquals(8, QuranMaqamatData.filterMaqamat("").size)
    }
}

