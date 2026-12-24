package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CachedAyahEntity::class,
        FavoriteEntity::class,
        DailyWorshipEntity::class,
        TasbihCounterEntity::class,
        SheikhChatMessageEntity::class,
        KhatmaPlanEntity::class,
        PrayerTimesCacheEntity::class,
        DownloadedRecitationEntity::class,
        LibraryBookmarkEntity::class,
        QuizAttemptEntity::class,
        OfflinePackEntity::class,
        TafsirCacheEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class RafeeqDatabase : RoomDatabase() {
    abstract fun quranCacheDao(): QuranCacheDao
    abstract fun favoritesDao(): FavoritesDao
    abstract fun worshipDao(): WorshipDao
    abstract fun sheikhChatDao(): SheikhChatDao
    abstract fun prayerCacheDao(): PrayerCacheDao
    abstract fun downloadsDao(): DownloadsDao
    abstract fun libraryDao(): LibraryDao
    abstract fun quizDao(): QuizDao
    abstract fun offlinePacksDao(): OfflinePacksDao
    abstract fun tafsirCacheDao(): TafsirCacheDao

    companion object {
        @Volatile
        private var INSTANCE: RafeeqDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE daily_worship ADD COLUMN sadaqahDone INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_worship ADD COLUMN fastingDone INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_worship ADD COLUMN qiyamDone INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_worship ADD COLUMN goodDeedsNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE khatma_plans ADD COLUMN unitMode TEXT NOT NULL DEFAULT 'pages'")
                db.execSQL("ALTER TABLE khatma_plans ADD COLUMN dailyTargetValue INTEGER NOT NULL DEFAULT 20")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS library_bookmarks (
                        bookId TEXT NOT NULL PRIMARY KEY,
                        lastChapterIndex INTEGER NOT NULL,
                        lastScrollOffset INTEGER NOT NULL,
                        isDownloadedOffline INTEGER NOT NULL,
                        localSizeBytes INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS quiz_attempts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        categoryAr TEXT NOT NULL,
                        difficultyAr TEXT NOT NULL,
                        correctCount INTEGER NOT NULL,
                        totalCount INTEGER NOT NULL,
                        timestampMillis INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS offline_packs (
                        packId TEXT NOT NULL PRIMARY KEY,
                        titleAr TEXT NOT NULL,
                        categoryAr TEXT NOT NULL,
                        sizeBytes INTEGER NOT NULL,
                        localPath TEXT NOT NULL,
                        downloadedAtMillis INTEGER NOT NULL
                    )"""
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS tafsir_cache (
                        surahNumber INTEGER NOT NULL,
                        numberInSurah INTEGER NOT NULL,
                        editionId TEXT NOT NULL,
                        text TEXT NOT NULL,
                        fetchedAtMillis INTEGER NOT NULL,
                        PRIMARY KEY(surahNumber, numberInSurah, editionId)
                    )"""
                )
            }
        }

        fun getInstance(context: Context): RafeeqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RafeeqDatabase::class.java,
                    "rafeeq_aldeen.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
