package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranCacheDao {
    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    fun observeSurah(surahNumber: Int): Flow<List<CachedAyahEntity>>

    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getSurah(surahNumber: Int): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE page = :page ORDER BY globalNumber ASC")
    fun observePage(page: Int): Flow<List<CachedAyahEntity>>

    @Query("SELECT * FROM cached_ayahs WHERE page = :page ORDER BY globalNumber ASC")
    suspend fun getPage(page: Int): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE textUthmani LIKE '%' || :query || '%' LIMIT 60")
    suspend fun searchCached(query: String): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE tafsirMuyassar LIKE '%' || :query || '%' LIMIT 40")
    suspend fun searchCachedTafsir(query: String): List<CachedAyahEntity>

    @Query("SELECT COUNT(*) FROM cached_ayahs")
    suspend fun countCachedAyahs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAyahs(ayahs: List<CachedAyahEntity>)

    @Query("DELETE FROM cached_ayahs")
    suspend fun clearAll()
}

@Dao
interface FavoritesDao {
    @Query("SELECT * FROM favorites ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE `key` = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM favorites")
    suspend fun clearAll()
}

@Dao
interface WorshipDao {
    @Query("SELECT * FROM daily_worship WHERE dateIso = :dateIso LIMIT 1")
    fun observeDay(dateIso: String): Flow<DailyWorshipEntity?>

    @Query("SELECT * FROM daily_worship ORDER BY dateIso DESC LIMIT 60")
    fun observeRecentDays(): Flow<List<DailyWorshipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(record: DailyWorshipEntity)

    @Query("DELETE FROM daily_worship WHERE dateIso = :dateIso")
    suspend fun deleteDay(dateIso: String)

    @Query("DELETE FROM daily_worship")
    suspend fun clearAllDays()

    @Query("SELECT * FROM tasbih_counters ORDER BY id ASC")
    fun observeTasbihs(): Flow<List<TasbihCounterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasbih(counter: TasbihCounterEntity)

    @Query("SELECT * FROM khatma_plans WHERE id = 1 LIMIT 1")
    fun observeActiveKhatma(): Flow<KhatmaPlanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKhatma(plan: KhatmaPlanEntity)

    @Query("DELETE FROM khatma_plans WHERE id = 1")
    suspend fun clearKhatma()
}

@Dao
interface SheikhChatDao {
    @Query("SELECT * FROM sheikh_chat_messages ORDER BY id ASC")
    fun observeMessages(): Flow<List<SheikhChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: SheikhChatMessageEntity): Long

    @Query("DELETE FROM sheikh_chat_messages")
    suspend fun clearAll()
}

@Dao
interface PrayerCacheDao {
    @Query("SELECT * FROM prayer_times_cache WHERE cityId = :cityId LIMIT 1")
    suspend fun getForCity(cityId: String): PrayerTimesCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cache: PrayerTimesCacheEntity)

    @Query("DELETE FROM prayer_times_cache")
    suspend fun clearAll()
}

@Dao
interface DownloadsDao {
    @Query("SELECT * FROM downloaded_recitations ORDER BY downloadedAtMillis DESC")
    fun observeAll(): Flow<List<DownloadedRecitationEntity>>

    @Query("SELECT * FROM downloaded_recitations WHERE `key` = :key LIMIT 1")
    suspend fun findByKey(key: String): DownloadedRecitationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DownloadedRecitationEntity)

    @Query("DELETE FROM downloaded_recitations WHERE `key` = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM downloaded_recitations")
    suspend fun clearAll()
}

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library_bookmarks")
    fun observeBookmarks(): Flow<List<LibraryBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: LibraryBookmarkEntity)

    @Query("DELETE FROM library_bookmarks WHERE bookId = :bookId")
    suspend fun deleteBookmark(bookId: String)

    @Query("DELETE FROM library_bookmarks")
    suspend fun clearAllBookmarks()
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quiz_attempts ORDER BY timestampMillis DESC LIMIT 40")
    fun observeAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: QuizAttemptEntity)

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearAll()
}

@Dao
interface OfflinePacksDao {
    @Query("SELECT * FROM offline_packs ORDER BY downloadedAtMillis DESC")
    fun observeAll(): Flow<List<OfflinePackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pack: OfflinePackEntity)

    @Query("DELETE FROM offline_packs WHERE packId = :packId")
    suspend fun deleteById(packId: String)

    @Query("DELETE FROM offline_packs")
    suspend fun clearAll()
}

@Dao
interface TafsirCacheDao {
    @Query("SELECT * FROM tafsir_cache WHERE surahNumber = :surahNumber AND numberInSurah = :numberInSurah")
    suspend fun getAyahTafsirs(surahNumber: Int, numberInSurah: Int): List<TafsirCacheEntity>

    @Query("SELECT * FROM tafsir_cache WHERE surahNumber = :surahNumber AND editionId = :editionId ORDER BY numberInSurah ASC")
    suspend fun getSurahEdition(surahNumber: Int, editionId: String): List<TafsirCacheEntity>

    @Query("SELECT * FROM tafsir_cache WHERE text LIKE '%' || :query || '%' LIMIT 40")
    suspend fun searchTafsir(query: String): List<TafsirCacheEntity>

    @Query("SELECT COUNT(*) FROM tafsir_cache")
    suspend fun countAll(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<TafsirCacheEntity>)

    @Query("DELETE FROM tafsir_cache")
    suspend fun clearAll()
}

