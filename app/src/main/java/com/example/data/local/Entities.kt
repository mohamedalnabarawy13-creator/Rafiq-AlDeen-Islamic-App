package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_ayahs")
data class CachedAyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val textUthmani: String,
    val tafsirMuyassar: String? = null,
    val page: Int,
    val juz: Int,
    val hizbQuarter: Int
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val key: String, // e.g. "hadith:h_1", "fact:fact_1", "dhikr:az_m1", "ayah:2:255", "book:lib_1", "name:1"
    val itemType: String,
    val titleAr: String,
    val bodyAr: String,
    val sourceAr: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_worship")
data class DailyWorshipEntity(
    @PrimaryKey val dateIso: String,
    val fajrDone: Boolean = false,
    val dhuhrDone: Boolean = false,
    val asrDone: Boolean = false,
    val maghribDone: Boolean = false,
    val ishaDone: Boolean = false,
    val sunnahDone: Boolean = false,
    val morningAdhkarDone: Boolean = false,
    val eveningAdhkarDone: Boolean = false,
    val quranPagesRead: Int = 0,
    val sadaqahDone: Boolean = false,
    val fastingDone: Boolean = false,
    val qiyamDone: Boolean = false,
    val goodDeedsNote: String = ""
)

@Entity(tableName = "tasbih_counters")
data class TasbihCounterEntity(
    @PrimaryKey val id: String,
    val labelAr: String,
    val count: Int,
    val target: Int,
    val totalLifetime: Int = 0
)

@Entity(tableName = "sheikh_chat_messages")
data class SheikhChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val role: String, // "user" or "model"
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "khatma_plans")
data class KhatmaPlanEntity(
    @PrimaryKey val id: Int = 1,
    val titleAr: String,
    val targetDays: Int,
    val currentPage: Int,
    val startedAtMillis: Long,
    val unitMode: String = "pages", // pages | juz | hizb
    val dailyTargetValue: Int = 20
)

@Entity(tableName = "prayer_times_cache")
data class PrayerTimesCacheEntity(
    @PrimaryKey val cityId: String,
    val dateIso: String,
    val hijriDisplayAr: String,
    val gregorianDisplayAr: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val isFromNetwork: Boolean,
    val lastUpdatedMillis: Long
)

@Entity(tableName = "downloaded_recitations")
data class DownloadedRecitationEntity(
    @PrimaryKey val key: String, // "{reciterId}:{surahNumber}"
    val reciterId: Int,
    val reciterNameAr: String,
    val surahNumber: Int,
    val surahNameAr: String,
    val localFilePath: String,
    val fileSizeBytes: Long,
    val downloadedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "library_bookmarks")
data class LibraryBookmarkEntity(
    @PrimaryKey val bookId: String,
    val lastChapterIndex: Int = 0,
    val lastScrollOffset: Int = 0,
    val isDownloadedOffline: Boolean = false,
    val localSizeBytes: Long = 0L,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val categoryAr: String,
    val difficultyAr: String,
    val correctCount: Int,
    val totalCount: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_packs")
data class OfflinePackEntity(
    @PrimaryKey val packId: String, // "quran_text", "tafsir_muyassar", "adhkar_pack", "encyclopedia_pack", "book:lib_1"
    val titleAr: String,
    val categoryAr: String,
    val sizeBytes: Long,
    val localPath: String,
    val downloadedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tafsir_cache",
    primaryKeys = ["surahNumber", "numberInSurah", "editionId"]
)
data class TafsirCacheEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val editionId: String, // e.g., "ar.muyassar", "ar.jalalayn", "ar.qurtubi", "ar.baghawi"
    val text: String,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

