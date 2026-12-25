package com.example.domain

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * The 15 approved primary sections of Rafeeq Al-Deen Al-Islami.
 * All sub-tools live inside their parent section rather than cluttering the Home screen.
 */
enum class AppSection(
    val route: String,
    val titleAr: String,
    val subtitleAr: String,
    val icon: ImageVector
) {
    HOME("home", "الرئيسية", "لوحة اليوم والصلاة القادمة والمحتوى المتجدد", Icons.Rounded.Home),
    QURAN("quran", "القرآن الكريم", "المصحف العثماني والتفسير والختمة والبحث", Icons.Rounded.MenuBook),
    WORSHIP("worship", "العبادات", "الصلاة والوضوء والصيام والزكاة والحج والمتابعة", Icons.Rounded.Mosque),
    ADHKAR("adhkar", "الأذكار والدعاء", "أذكار اليوم والأدعية المأثورة والسبحة الإلكترونية", Icons.Rounded.VolunteerActivism),
    ASK_SHEIKH("ask_sheikh", "اسأل الشيخ", "مساعد إسلامي ذكي بالأدلة والمراجع والخلاف المعتبر", Icons.Rounded.AutoAwesome),
    HADITH("hadith", "الأحاديث النبوية", "البحث بالـموضوع مع الشرح والمصدر والدرجة", Icons.Rounded.FormatQuote),
    ENCYCLOPEDIA("encyclopedia", "الموسوعة الإسلامية", "العقيدة والفقه والسيرة والأخلاق والأسرة والتربية", Icons.Rounded.AutoStories),
    KNOWLEDGE("knowledge", "معلومات إسلامية", "معلومة اليوم والحكم وأسماء الله الحسنى", Icons.Rounded.Lightbulb),
    PRAYER_QIBLA("prayer_qibla", "مواقيت الصلاة والقبلة", "الهيئة المصرية للمساحة واتجاه القبلة والهجري", Icons.Rounded.CompassCalibration),
    OCCASIONS("occasions", "المناسبات الإسلامية", "رمضان والعيدان وعرفة وعاشوراء والأشهر الحرم", Icons.Rounded.Celebration),
    MISCONCEPTIONS("misconceptions", "تصحيح المفاهيم", "الأخطاء الشائعة والردود الموثقة بالأدلة", Icons.Rounded.FactCheck),
    STORIES("stories", "قصص وسيرة", "الأنبياء والسيرة النبوية والصحابة والخلفاء والتاريخ", Icons.Rounded.HistoryEdu),
    LIBRARY("library", "المكتبة الإسلامية", "كتب موثوقة في الحديث والتفسير والفقه والسيرة", Icons.Rounded.Book),
    BROADCAST("broadcast", "البث والاستماع", "القراء والإذاعات الإسلامية والمشغل المستقل", Icons.Rounded.Radio),
    SETTINGS("settings", "إعداداتي", "الاسم والمدينة والمظهر والتخزين والمفضلة والخصوصية", Icons.Rounded.Settings)
}

enum class QuranPaperTheme(val labelAr: String) {
    CREAM("ورق دافئ"),
    WHITE("أبيض ناصع"),
    NIGHT("ليلي زمردي")
}

data class EgyptCity(
    val id: String,
    val governorateAr: String,
    val nameAr: String,
    val latitude: Double,
    val longitude: Double
)

data class PrayerTimeSlot(
    val key: String,
    val nameAr: String,
    val time24: String,
    val timeDisplayAr: String,
    val minutesFromMidnight: Int
)

data class DailyPrayerTimes(
    val cityNameAr: String,
    val governorateAr: String,
    val dateIso: String,
    val hijriDisplayAr: String,
    val gregorianDisplayAr: String,
    val slots: List<PrayerTimeSlot>,
    val methodLabelAr: String,
    val sourceLabelAr: String,
    val lastUpdatedMillis: Long,
    val isFromNetwork: Boolean
)

data class SurahInfo(
    val number: Int,
    val nameAr: String,
    val englishName: String,
    val ayahCount: Int,
    val isMeccan: Boolean,
    val startPage: Int,
    val startJuz: Int
)

data class JuzInfo(
    val number: Int,
    val titleAr: String,
    val startPage: Int,
    val startSurahNumber: Int,
    val startAyah: Int
)

data class QuranAyahDisplay(
    val globalNumber: Int,
    val surahNumber: Int,
    val surahNameAr: String,
    val numberInSurah: Int,
    val textUthmani: String,
    val tafsirMuyassar: String?,
    val page: Int,
    val juz: Int,
    val hizbQuarter: Int
)

data class DailyFact(
    val id: String,
    val titleAr: String,
    val categoryAr: String,
    val explanationAr: String,
    val benefitAr: String,
    val sourceAr: String,
    val relatedIds: List<String> = emptyList()
)

data class NameOfAllah(
    val number: Int,
    val nameAr: String,
    val meaningAr: String
)

data class HadithItem(
    val id: String,
    val topicAr: String,
    val textAr: String,
    val narratorAr: String,
    val sourceAr: String,
    val hadithNumber: String,
    val gradeAr: String,
    val explanationAr: String,
    val benefitsAr: List<String>,
    val relatedIds: List<String> = emptyList()
)

data class DhikrItem(
    val id: String,
    val categoryAr: String,
    val titleAr: String,
    val textAr: String,
    val repeatCount: Int,
    val sourceAr: String,
    val isPropheticMaathur: Boolean, // Distinguishes authentic مأثور from general دعاء عام
    val virtueAr: String = ""
)

data class IslamicOccasion(
    val id: String,
    val nameAr: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val descriptionAr: String,
    val recommendedActsAr: String
)

data class KnowledgeArticle(
    val id: String,
    val sectionType: String, // encyclopedia, misconception, story, worship_guide
    val categoryAr: String,
    val titleAr: String,
    val summaryAr: String,
    val contentAr: String,
    val sourceAr: String
)

data class LibraryBookItem(
    val id: String,
    val categoryAr: String,
    val titleAr: String,
    val authorAr: String,
    val descriptionAr: String,
    val statusNoteAr: String
)

data class ReciterInfo(
    val id: Int,
    val nameAr: String,
    val riwayahAr: String,
    val serverUrl: String,
    val availableSurahs: List<Int>,
    val countryTagAr: String
)

data class RadioStation(
    val id: Int,
    val nameAr: String,
    val streamUrl: String
)

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isLiveStream: Boolean = false,
    val reconnecting: Boolean = false,
    val titleAr: String = "",
    val subtitleAr: String = "",
    val reciterId: Int? = null,
    val surahNumber: Int? = null,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val repeatEnabled: Boolean = false,
    val effectsSupported: Boolean = true,
    val clarityEnabled: Boolean = false,
    val warmthEnabled: Boolean = false,
    val softReverbEnabled: Boolean = false,
    val errorMessageAr: String? = null
)

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val messageAr: String) : AiResponseState
}
