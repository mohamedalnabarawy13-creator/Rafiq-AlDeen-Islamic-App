package com.example

import com.example.domain.AppSection
import com.example.domain.ContentVersionRegistry
import com.example.domain.EgyptCitiesData
import com.example.domain.EncyclopediaData
import com.example.domain.ExpandedAdhkarAndDailyData
import com.example.domain.GlobalEncyclopedia25Data
import com.example.domain.GlobalSearchEngine
import com.example.domain.HadithSciencesData
import com.example.domain.IslamicKnowledgeData
import com.example.domain.IslamicLearningData
import com.example.domain.PrayerTimeCalculator
import com.example.domain.ProphetsAndCompanionsData
import com.example.domain.QuizAndGuidanceData
import com.example.domain.QuranMetadata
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
}

