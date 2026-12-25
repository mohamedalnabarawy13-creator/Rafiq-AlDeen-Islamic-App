package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.QuranPaperTheme
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rafeeq_prefs")

enum class ReminderType(val id: String, val titleAr: String, val defaultHour: Int, val defaultMinute: Int) {
    PRAYER("prayer", "تنبيه الصلاة والأذان", 12, 0),
    MORNING_ADHKAR("morning_adhkar", "أذكار الصباح", 6, 30),
    EVENING_ADHKAR("evening_adhkar", "أذكار المساء", 17, 30),
    DAILY_WIRD("daily_wird", "الورد اليومي", 20, 0),
    QURAN_READING("quran_reading", "قراءة القرآن الكريم", 21, 0),
    DAILY_FACT("daily_fact", "معلومة اليوم", 8, 0),
    HADITH_DAY("hadith_day", "حديث اليوم", 10, 0),
    DUA_DAY("dua_day", "دعاء اليوم", 15, 0),
    FRIDAY("friday", "تذكير يوم الجمعة وسورة الكهف", 10, 30),
    RAMADAN("ramadan", "رمضان والسحور والإفطار", 3, 30),
    OCCASIONS("occasions", "المناسبات الإسلامية", 9, 0)
}

enum class PrayerAlertMode(val labelAr: String) {
    NOTIFICATION("إشعار هادئ"),
    SOUND("صوت تنبيه قصير"),
    SILENT("صامت")
}

/**
 * Independent per-prayer alert mode for full-screen Adhan alarm scheduling.
 */
enum class PrayerSlotAlert(val labelAr: String) {
    FULL_ADHAN("أذان كامل"),
    SHORT_ALERT("تنبيه قصير"),
    SILENT("بدون صوت")
}

data class PrayerAlarmPref(
    val enabled: Boolean = false,
    val mode: PrayerSlotAlert = PrayerSlotAlert.FULL_ADHAN
)

object PrayerAlarmKeys {
    val ALL_KEYS = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
    fun labelAr(key: String): String = when (key) {
        "fajr" -> "الفجر"
        "dhuhr" -> "الظهر"
        "asr" -> "العصر"
        "maghrib" -> "المغرب"
        "isha" -> "العشاء"
        else -> key
    }
}

data class ReminderSetting(
    val enabled: Boolean = false,
    val hour: Int = 8,
    val minute: Int = 0
)

data class UserPrefsState(
    val onboardingDone: Boolean = false,
    val welcomeOverviewDone: Boolean = false,
    val tourCompleted: Boolean = false,
    val userName: String = "",
    val cityId: String = "cairo_cairo",
    val themeMode: AppThemeMode = AppThemeMode.EMERALD_DARK,
    val quranPaperTheme: QuranPaperTheme = QuranPaperTheme.NIGHT,
    val quranFontSizeSp: Float = 24f,
    val dailyReminderEnabled: Boolean = false,
    val dailyReminderHour: Int = 8,
    val dailyReminderMinute: Int = 0,
    val lastQuranSurah: Int = 1,
    val lastQuranPage: Int = 1,
    val lastReciterId: Int = 0,
    val lastReciterName: String = "",
    val lastListenedSurah: Int = 1,
    val storageLimitMb: Int = 1024, // 500, 1024, 2048, 5120, 10240
    val wifiOnlyDownloads: Boolean = true,
    val audioVolume: Float = 1.0f,
    val audioClarityEnabled: Boolean = false,
    val audioWarmthEnabled: Boolean = false,
    val audioSoftReverbEnabled: Boolean = false,
    val prayerAlertMode: PrayerAlertMode = PrayerAlertMode.NOTIFICATION,
    val prayerAlarms: Map<String, PrayerAlarmPref> = PrayerAlarmKeys.ALL_KEYS.associateWith { PrayerAlarmPref() },
    val reminderSettings: Map<String, ReminderSetting> = ReminderType.entries.associate {
        it.id to ReminderSetting(false, it.defaultHour, it.defaultMinute)
    }
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val WELCOME_OVERVIEW_DONE = booleanPreferencesKey("welcome_overview_done")
        val TOUR_COMPLETED = booleanPreferencesKey("tour_completed")
        val USER_NAME = stringPreferencesKey("user_name")
        val CITY_ID = stringPreferencesKey("city_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val QURAN_PAPER = stringPreferencesKey("quran_paper")
        val QURAN_FONT_SP = floatPreferencesKey("quran_font_sp")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_QURAN_SURAH = intPreferencesKey("last_quran_surah")
        val LAST_QURAN_PAGE = intPreferencesKey("last_quran_page")
        val LAST_RECITER_ID = intPreferencesKey("last_reciter_id")
        val LAST_RECITER_NAME = stringPreferencesKey("last_reciter_name")
        val LAST_LISTENED_SURAH = intPreferencesKey("last_listened_surah")
        val STORAGE_LIMIT_MB = intPreferencesKey("storage_limit_mb")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
        val AUDIO_VOLUME = floatPreferencesKey("audio_volume")
        val AUDIO_CLARITY = booleanPreferencesKey("audio_clarity_enabled")
        val AUDIO_WARMTH = booleanPreferencesKey("audio_warmth_enabled")
        val AUDIO_REVERB = booleanPreferencesKey("audio_soft_reverb_enabled")
        val PRAYER_ALERT_MODE = stringPreferencesKey("prayer_alert_mode")
    }

    private fun reminderEnabledKey(id: String) = booleanPreferencesKey("rem_en_$id")
    private fun reminderHourKey(id: String) = intPreferencesKey("rem_hr_$id")
    private fun reminderMinKey(id: String) = intPreferencesKey("rem_mn_$id")
    private fun prayerAlarmEnabledKey(key: String) = booleanPreferencesKey("pray_en_$key")
    private fun prayerAlarmModeKey(key: String) = stringPreferencesKey("pray_mode_$key")

    val prefsFlow: Flow<UserPrefsState> = context.dataStore.data.map { p ->
        val remMap = ReminderType.entries.associate { rt ->
            rt.id to ReminderSetting(
                enabled = p[reminderEnabledKey(rt.id)] ?: (rt == ReminderType.DAILY_FACT && (p[Keys.REMINDER_ENABLED] ?: false)),
                hour = p[reminderHourKey(rt.id)] ?: rt.defaultHour,
                minute = p[reminderMinKey(rt.id)] ?: rt.defaultMinute
            )
        }
        val alarmMap = PrayerAlarmKeys.ALL_KEYS.associateWith { k ->
            val modeStr = p[prayerAlarmModeKey(k)]
            PrayerAlarmPref(
                enabled = p[prayerAlarmEnabledKey(k)] ?: false,
                mode = modeStr?.let { runCatching { PrayerSlotAlert.valueOf(it) }.getOrNull() }
                    ?: PrayerSlotAlert.FULL_ADHAN
            )
        }
        UserPrefsState(
            onboardingDone = p[Keys.ONBOARDING_DONE] ?: false,
            welcomeOverviewDone = p[Keys.WELCOME_OVERVIEW_DONE] ?: false,
            tourCompleted = p[Keys.TOUR_COMPLETED] ?: false,
            userName = p[Keys.USER_NAME].orEmpty(),
            cityId = p[Keys.CITY_ID] ?: "cairo_cairo",
            themeMode = p[Keys.THEME_MODE]?.let { name ->
                runCatching { AppThemeMode.valueOf(name) }.getOrNull()
            } ?: AppThemeMode.EMERALD_DARK,
            quranPaperTheme = p[Keys.QURAN_PAPER]?.let { name ->
                runCatching { QuranPaperTheme.valueOf(name) }.getOrNull()
            } ?: QuranPaperTheme.NIGHT,
            quranFontSizeSp = (p[Keys.QURAN_FONT_SP] ?: 24f).coerceIn(18f, 38f),
            dailyReminderEnabled = p[Keys.REMINDER_ENABLED] ?: false,
            dailyReminderHour = p[Keys.REMINDER_HOUR] ?: 8,
            dailyReminderMinute = p[Keys.REMINDER_MINUTE] ?: 0,
            lastQuranSurah = (p[Keys.LAST_QURAN_SURAH] ?: 1).coerceIn(1, 114),
            lastQuranPage = (p[Keys.LAST_QURAN_PAGE] ?: 1).coerceIn(1, 604),
            lastReciterId = p[Keys.LAST_RECITER_ID] ?: 0,
            lastReciterName = p[Keys.LAST_RECITER_NAME].orEmpty(),
            lastListenedSurah = (p[Keys.LAST_LISTENED_SURAH] ?: 1).coerceIn(1, 114),
            storageLimitMb = p[Keys.STORAGE_LIMIT_MB] ?: 1024,
            wifiOnlyDownloads = p[Keys.WIFI_ONLY] ?: true,
            audioVolume = (p[Keys.AUDIO_VOLUME] ?: 1.0f).coerceIn(0f, 1f),
            audioClarityEnabled = p[Keys.AUDIO_CLARITY] ?: false,
            audioWarmthEnabled = p[Keys.AUDIO_WARMTH] ?: false,
            audioSoftReverbEnabled = p[Keys.AUDIO_REVERB] ?: false,
            prayerAlertMode = p[Keys.PRAYER_ALERT_MODE]?.let {
                runCatching { PrayerAlertMode.valueOf(it) }.getOrNull()
            } ?: PrayerAlertMode.NOTIFICATION,
            prayerAlarms = alarmMap,
            reminderSettings = remMap
        )
    }

    suspend fun completeOnboarding(userName: String, cityId: String) {
        context.dataStore.edit { p ->
            p[Keys.USER_NAME] = userName.trim()
            p[Keys.CITY_ID] = cityId
            p[Keys.ONBOARDING_DONE] = true
            p[Keys.WELCOME_OVERVIEW_DONE] = false
        }
    }

    suspend fun completeWelcomeOverview() {
        context.dataStore.edit { it[Keys.WELCOME_OVERVIEW_DONE] = true }
    }

    suspend fun setTourCompleted(done: Boolean) {
        context.dataStore.edit { it[Keys.TOUR_COMPLETED] = done }
    }

    suspend fun updateUserName(userName: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = userName.trim() }
    }

    suspend fun updateCity(cityId: String) {
        context.dataStore.edit { it[Keys.CITY_ID] = cityId }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateQuranPaperTheme(theme: QuranPaperTheme) {
        context.dataStore.edit { it[Keys.QURAN_PAPER] = theme.name }
    }

    suspend fun updateQuranFontSize(sp: Float) {
        context.dataStore.edit { it[Keys.QURAN_FONT_SP] = sp.coerceIn(18f, 38f) }
    }

    suspend fun updateReminder(enabled: Boolean, hour: Int = 8, minute: Int = 0) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
            it[reminderEnabledKey(ReminderType.DAILY_FACT.id)] = enabled
            it[reminderHourKey(ReminderType.DAILY_FACT.id)] = hour
            it[reminderMinKey(ReminderType.DAILY_FACT.id)] = minute
        }
    }

    suspend fun updateReminderType(type: ReminderType, enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[reminderEnabledKey(type.id)] = enabled
            it[reminderHourKey(type.id)] = hour.coerceIn(0, 23)
            it[reminderMinKey(type.id)] = minute.coerceIn(0, 59)
            if (type == ReminderType.DAILY_FACT) {
                it[Keys.REMINDER_ENABLED] = enabled
                it[Keys.REMINDER_HOUR] = hour
                it[Keys.REMINDER_MINUTE] = minute
            }
        }
    }

    suspend fun updatePrayerAlarm(prayerKey: String, enabled: Boolean, mode: PrayerSlotAlert) {
        context.dataStore.edit {
            it[prayerAlarmEnabledKey(prayerKey)] = enabled
            it[prayerAlarmModeKey(prayerKey)] = mode.name
        }
    }

    suspend fun saveLastQuranPosition(surahNumber: Int, page: Int) {
        context.dataStore.edit {
            it[Keys.LAST_QURAN_SURAH] = surahNumber.coerceIn(1, 114)
            it[Keys.LAST_QURAN_PAGE] = page.coerceIn(1, 604)
        }
    }

    suspend fun saveLastListening(reciterId: Int, reciterName: String, surahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_RECITER_ID] = reciterId
            it[Keys.LAST_RECITER_NAME] = reciterName
            it[Keys.LAST_LISTENED_SURAH] = surahNumber.coerceIn(1, 114)
        }
    }

    suspend fun updateStorageLimitMb(mb: Int) {
        context.dataStore.edit { it[Keys.STORAGE_LIMIT_MB] = mb }
    }

    suspend fun updateWifiOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    }

    suspend fun updateAudioVolume(vol: Float) {
        context.dataStore.edit { it[Keys.AUDIO_VOLUME] = vol.coerceIn(0f, 1f) }
    }

    suspend fun updateAudioEnhancements(clarity: Boolean, warmth: Boolean, softReverb: Boolean) {
        context.dataStore.edit {
            it[Keys.AUDIO_CLARITY] = clarity
            it[Keys.AUDIO_WARMTH] = warmth
            it[Keys.AUDIO_REVERB] = softReverb
        }
    }

    suspend fun updatePrayerAlertMode(mode: PrayerAlertMode) {
        context.dataStore.edit { it[Keys.PRAYER_ALERT_MODE] = mode.name }
    }

    suspend fun resetAllPreferencesKeepOnboarding() {
        context.dataStore.edit { p ->
            val onboard = p[Keys.ONBOARDING_DONE] ?: true
            val welcome = p[Keys.WELCOME_OVERVIEW_DONE] ?: true
            val name = p[Keys.USER_NAME].orEmpty()
            val city = p[Keys.CITY_ID] ?: "cairo_cairo"
            p.clear()
            p[Keys.ONBOARDING_DONE] = onboard
            p[Keys.WELCOME_OVERVIEW_DONE] = welcome
            p[Keys.USER_NAME] = name
            p[Keys.CITY_ID] = city
        }
    }
}
