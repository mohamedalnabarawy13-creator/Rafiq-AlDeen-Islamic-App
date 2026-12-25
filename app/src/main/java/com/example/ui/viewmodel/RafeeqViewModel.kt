package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ArabicTtsHelper
import com.example.audio.AudioPlayerManager
import com.example.audio.DownloadAndStorageManager
import com.example.data.local.CachedAyahEntity
import com.example.data.local.DailyWorshipEntity
import com.example.data.local.DownloadedRecitationEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.KhatmaPlanEntity
import com.example.data.local.LibraryBookmarkEntity
import com.example.data.local.OfflinePackEntity
import com.example.data.local.PrayerAlarmKeys
import com.example.data.local.PrayerAlarmPref
import com.example.data.local.PrayerAlertMode
import com.example.data.local.PrayerSlotAlert
import com.example.data.local.PrayerTimesCacheEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RafeeqDatabase
import com.example.data.local.ReminderType
import com.example.data.local.SheikhChatMessageEntity
import com.example.data.local.TafsirCacheEntity
import com.example.data.local.TasbihCounterEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefsState
import com.example.data.remote.NetworkClient
import com.example.data.remote.SheikhAiService
import com.example.domain.AiResponseState
import com.example.domain.AudioPlaybackState
import com.example.domain.DailyPrayerTimes
import com.example.domain.EgyptCitiesData
import com.example.domain.EgyptCity
import com.example.domain.EncyclopediaData
import com.example.domain.GlobalEncyclopedia25Data
import com.example.domain.GlobalSearchEngine
import com.example.domain.IslamicKnowledgeData
import com.example.domain.IslamicRagRetriever
import com.example.domain.IslamicWorshipAndHadithData
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerTimeSlot
import com.example.domain.ProphetsAndCompanionsData
import com.example.domain.QuizAndGuidanceData
import com.example.domain.QuranAyahDisplay
import com.example.domain.QuranMetadata
import com.example.domain.QuranPaperTheme
import com.example.domain.RadioStation
import com.example.domain.ReciterInfo
import com.example.domain.UnifiedSearchResult
import com.example.notifications.AdhanAlarmManager
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private const val TAG = "RafeeqViewModel"

class RafeeqViewModel(application: Application) : AndroidViewModel(application) {
    private val db = RafeeqDatabase.getInstance(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val aiService = SheikhAiService()
    val audioManager = AudioPlayerManager(application)
    val storageManager = DownloadAndStorageManager(application)
    val ttsHelper = ArabicTtsHelper(application)

    val prefs: StateFlow<UserPrefsState> = prefsRepo.prefsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPrefsState())

    val favorites: StateFlow<List<FavoriteEntity>> = db.favoritesDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val todayIso = PrayerTimeCalculator.currentCairoDateIso()
    val todayWorship: StateFlow<DailyWorshipEntity?> = db.worshipDao().observeDay(todayIso)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val recentWorshipDays: StateFlow<List<DailyWorshipEntity>> = db.worshipDao().observeRecentDays()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihCounters: StateFlow<List<TasbihCounterEntity>> = db.worshipDao().observeTasbihs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeKhatma: StateFlow<KhatmaPlanEntity?> = db.worshipDao().observeActiveKhatma()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val sheikhMessages: StateFlow<List<SheikhChatMessageEntity>> = db.sheikhChatDao().observeMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedRecitations: StateFlow<List<DownloadedRecitationEntity>> = db.downloadsDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryBookmarks: StateFlow<List<LibraryBookmarkEntity>> = db.libraryDao().observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = db.quizDao().observeAttempts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offlinePacks: StateFlow<List<OfflinePackEntity>> = db.offlinePacksDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audioManager.state

    // Prayer times
    private val _prayerTimes = MutableStateFlow(
        PrayerTimeCalculator.calculateLocal(EgyptCitiesData.cities.first())
    )
    val prayerTimes: StateFlow<DailyPrayerTimes> = _prayerTimes.asStateFlow()

    private val _prayerLoading = MutableStateFlow(false)
    val prayerLoading: StateFlow<Boolean> = _prayerLoading.asStateFlow()

    private val _prayerError = MutableStateFlow<String?>(null)
    val prayerError: StateFlow<String?> = _prayerError.asStateFlow()

    // Quran Reader state
    private val _currentSurahNumber = MutableStateFlow(1)
    val currentSurahNumber: StateFlow<Int> = _currentSurahNumber.asStateFlow()

    private val _surahAyahs = MutableStateFlow<List<QuranAyahDisplay>>(emptyList())
    val surahAyahs: StateFlow<List<QuranAyahDisplay>> = _surahAyahs.asStateFlow()

    private val _quranLoading = MutableStateFlow(false)
    val quranLoading: StateFlow<Boolean> = _quranLoading.asStateFlow()

    private val _quranError = MutableStateFlow<String?>(null)
    val quranError: StateFlow<String?> = _quranError.asStateFlow()

    // 604-page Mushaf cache & status
    private val _pagesCache = MutableStateFlow<Map<Int, List<QuranAyahDisplay>>>(emptyMap())
    val pagesCache: StateFlow<Map<Int, List<QuranAyahDisplay>>> = _pagesCache.asStateFlow()

    private val _pageLoadingSet = MutableStateFlow<Set<Int>>(emptySet())
    val pageLoadingSet: StateFlow<Set<Int>> = _pageLoadingSet.asStateFlow()

    private val _pageErrors = MutableStateFlow<Map<Int, String>>(emptyMap())
    val pageErrors: StateFlow<Map<Int, String>> = _pageErrors.asStateFlow()

    private val _activeTourStep = MutableStateFlow<Int?>(null)
    val activeTourStep: StateFlow<Int?> = _activeTourStep.asStateFlow()

    private val _quranSearchResults = MutableStateFlow<List<QuranAyahDisplay>>(emptyList())
    val quranSearchResults: StateFlow<List<QuranAyahDisplay>> = _quranSearchResults.asStateFlow()

    private val _quranSearchLoading = MutableStateFlow(false)
    val quranSearchLoading: StateFlow<Boolean> = _quranSearchLoading.asStateFlow()

    private val _quranSearchError = MutableStateFlow<String?>(null)
    val quranSearchError: StateFlow<String?> = _quranSearchError.asStateFlow()

    // Comparative Multi-Source Tafsir state (editionId -> text for the selected ayah)
    private val _compareTafsirs = MutableStateFlow<Map<String, String>>(emptyMap())
    val compareTafsirs: StateFlow<Map<String, String>> = _compareTafsirs.asStateFlow()

    private val _compareTafsirLoading = MutableStateFlow(false)
    val compareTafsirLoading: StateFlow<Boolean> = _compareTafsirLoading.asStateFlow()

    private val _compareTafsirError = MutableStateFlow<String?>(null)
    val compareTafsirError: StateFlow<String?> = _compareTafsirError.asStateFlow()

    // Reciters & Radios
    private val _reciters = MutableStateFlow<List<ReciterInfo>>(emptyList())
    val reciters: StateFlow<List<ReciterInfo>> = _reciters.asStateFlow()

    private val _radios = MutableStateFlow<List<RadioStation>>(emptyList())
    val radios: StateFlow<List<RadioStation>> = _radios.asStateFlow()

    private val _audioDirectoryLoading = MutableStateFlow(false)
    val audioDirectoryLoading: StateFlow<Boolean> = _audioDirectoryLoading.asStateFlow()

    private val _audioDirectoryError = MutableStateFlow<String?>(null)
    val audioDirectoryError: StateFlow<String?> = _audioDirectoryError.asStateFlow()

    private val _downloadingKey = MutableStateFlow<String?>(null)
    val downloadingKey: StateFlow<String?> = _downloadingKey.asStateFlow()

    private val _downloadFeedback = MutableStateFlow<String?>(null)
    val downloadFeedback: StateFlow<String?> = _downloadFeedback.asStateFlow()

    // AI States
    private val _sheikhAiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val sheikhAiState: StateFlow<AiResponseState> = _sheikhAiState.asStateFlow()

    private val _duaAiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val duaAiState: StateFlow<AiResponseState> = _duaAiState.asStateFlow()

    // Storage metrics
    private val _cachedAyahCount = MutableStateFlow(0)
    val cachedAyahCount: StateFlow<Int> = _cachedAyahCount.asStateFlow()

    private val _downloadsBytes = MutableStateFlow(0L)
    val downloadsBytes: StateFlow<Long> = _downloadsBytes.asStateFlow()

    private val _packsBytes = MutableStateFlow(0L)
    val packsBytes: StateFlow<Long> = _packsBytes.asStateFlow()

    private val _globalSearchResults = MutableStateFlow<Map<String, List<UnifiedSearchResult>>>(emptyMap())
    val globalSearchResults: StateFlow<Map<String, List<UnifiedSearchResult>>> = _globalSearchResults.asStateFlow()

    private val _storageFeedback = MutableStateFlow<String?>(null)
    val storageFeedback: StateFlow<String?> = _storageFeedback.asStateFlow()

    init {
        seedDefaultTasbihs()
        observeCityChanges()
        observeVolumeChanges()
        observeAudioEnhancementChanges()
        refreshStorageStats()
        audioManager.setOnTrackCompletedListener { playNextSurahIfAvailable() }
    }

    private fun observeVolumeChanges() {
        viewModelScope.launch {
            prefs.map { it.audioVolume }.distinctUntilChanged().collect { vol ->
                audioManager.setVolume(vol)
            }
        }
    }

    private fun observeAudioEnhancementChanges() {
        viewModelScope.launch {
            prefs.map { Triple(it.audioClarityEnabled, it.audioWarmthEnabled, it.audioSoftReverbEnabled) }
                .distinctUntilChanged()
                .collect { (clarity, warmth, reverb) ->
                    audioManager.applyEnhancementPrefs(clarity, warmth, reverb)
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsHelper.release()
    }

    private fun seedDefaultTasbihs() {
        viewModelScope.launch {
            val defaults = listOf(
                TasbihCounterEntity("t1", "سُبْحَانَ اللَّهِ", 0, 33, 0),
                TasbihCounterEntity("t2", "الْحَمْدُ لِلَّهِ", 0, 33, 0),
                TasbihCounterEntity("t3", "اللَّهُ أَكْبَرُ", 0, 33, 0),
                TasbihCounterEntity("t4", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ", 0, 100, 0),
                TasbihCounterEntity("t5", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", 0, 100, 0)
            )
            // Only insert if empty
            val dao = db.worshipDao()
            dao.observeTasbihs().collect { existing ->
                if (existing.isEmpty()) {
                    defaults.forEach { dao.upsertTasbih(it) }
                }
                return@collect
            }
        }
    }

    private fun observeCityChanges() {
        viewModelScope.launch {
            prefs.map { it.cityId }.distinctUntilChanged().collect { cityId ->
                val city = EgyptCitiesData.findById(cityId)
                loadPrayerTimesForCity(city, forceNetwork = false)
            }
        }
    }

    // ---------- Onboarding & Settings ----------

    fun completeOnboarding(userName: String, cityId: String) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(userName, cityId)
            val city = EgyptCitiesData.findById(cityId)
            loadPrayerTimesForCity(city, forceNetwork = true)
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch { prefsRepo.updateUserName(name) }
    }

    fun updateCity(cityId: String) {
        viewModelScope.launch {
            prefsRepo.updateCity(cityId)
            loadPrayerTimesForCity(EgyptCitiesData.findById(cityId), forceNetwork = true)
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsRepo.updateThemeMode(mode) }
    }

    fun updateQuranPaperTheme(theme: QuranPaperTheme) {
        viewModelScope.launch { prefsRepo.updateQuranPaperTheme(theme) }
    }

    fun updateQuranFontSize(sp: Float) {
        viewModelScope.launch { prefsRepo.updateQuranFontSize(sp) }
    }

    fun setDailyReminder(enabled: Boolean, hour: Int = 8, minute: Int = 0) {
        viewModelScope.launch {
            prefsRepo.updateReminder(enabled, hour, minute)
            val app = getApplication<Application>()
            if (enabled) {
                ReminderScheduler.scheduleDaily(app, hour, minute)
            } else {
                ReminderScheduler.cancelDaily(app)
            }
        }
    }

    fun updateReminderType(type: ReminderType, enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.updateReminderType(type, enabled, hour, minute)
            val app = getApplication<Application>()
            if (enabled) {
                ReminderScheduler.scheduleReminder(app, type, hour, minute)
            } else {
                ReminderScheduler.cancelReminder(app, type)
            }
        }
    }

    fun updateStorageLimitMb(mb: Int) {
        viewModelScope.launch { prefsRepo.updateStorageLimitMb(mb) }
    }

    fun updateWifiOnly(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.updateWifiOnly(enabled) }
    }

    fun updateAudioVolume(vol: Float) {
        audioManager.setVolume(vol)
        viewModelScope.launch { prefsRepo.updateAudioVolume(vol) }
    }

    fun updateAudioEnhancements(clarity: Boolean, warmth: Boolean, softReverb: Boolean) {
        audioManager.applyEnhancementPrefs(clarity, warmth, softReverb)
        viewModelScope.launch { prefsRepo.updateAudioEnhancements(clarity, warmth, softReverb) }
    }

    fun completeWelcomeOverview(startTour: Boolean) {
        viewModelScope.launch {
            prefsRepo.completeWelcomeOverview()
            if (startTour) {
                _activeTourStep.value = 0
            } else {
                prefsRepo.setTourCompleted(true)
            }
        }
    }

    fun startGuidedTour() {
        _activeTourStep.value = 0
    }

    fun setTourStep(step: Int?) {
        _activeTourStep.value = step
        if (step == null) {
            viewModelScope.launch { prefsRepo.setTourCompleted(true) }
        }
    }

    fun updatePrayerAlarm(prayerKey: String, enabled: Boolean, mode: PrayerSlotAlert) {
        viewModelScope.launch {
            prefsRepo.updatePrayerAlarm(prayerKey, enabled, mode)
            val updatedMap = prefs.value.prayerAlarms.toMutableMap().apply {
                put(prayerKey, PrayerAlarmPref(enabled, mode))
            }
            AdhanAlarmManager.rescheduleAll(getApplication(), _prayerTimes.value, updatedMap)
        }
    }

    fun updatePrayerAlertMode(mode: PrayerAlertMode) {
        viewModelScope.launch { prefsRepo.updatePrayerAlertMode(mode) }
    }

    fun clearStorageFeedback() {
        _storageFeedback.value = null
    }

    // ---------- Prayer Times (Egypt Method 5, Standard Asr, Noon Refresh) ----------

    fun refreshPrayerTimesManually() {
        val city = EgyptCitiesData.findById(prefs.value.cityId)
        viewModelScope.launch {
            loadPrayerTimesForCity(city, forceNetwork = true)
        }
    }

    private suspend fun loadPrayerTimesForCity(city: EgyptCity, forceNetwork: Boolean) {
        val cached = db.prayerCacheDao().getForCity(city.id)
        val localFresh = PrayerTimeCalculator.calculateLocal(city)

        if (cached != null && !forceNetwork && !PrayerTimeCalculator.needsRefresh(cached.dateIso, cached.lastUpdatedMillis)) {
            _prayerTimes.value = cacheToDomain(city, cached)
            _prayerError.value = null
            return
        }

        // Show accurate local Egyptian Survey calculation immediately if no fresh cache exists
        _prayerTimes.value = if (cached != null && cached.dateIso == localFresh.dateIso) {
            cacheToDomain(city, cached)
        } else {
            localFresh
        }

        _prayerLoading.value = true
        _prayerError.value = null
        try {
            val response = NetworkClient.alAdhanApi.getTimings(
                ddMmYyyy = PrayerTimeCalculator.currentCairoDdMmYyyy(),
                latitude = city.latitude,
                longitude = city.longitude,
                method = 5,
                school = 0,
                timezone = "Africa/Cairo"
            )
            val timings = response.data?.timings
            if (timings != null &&
                !timings.fajr.isNullOrBlank() &&
                !timings.dhuhr.isNullOrBlank() &&
                !timings.asr.isNullOrBlank() &&
                !timings.maghrib.isNullOrBlank() &&
                !timings.isha.isNullOrBlank()
            ) {
                val now = System.currentTimeMillis()
                val hijriDto = response.data.date?.hijri
                val hijriText = if (hijriDto?.day != null && hijriDto.month?.ar != null && hijriDto.year != null) {
                    "${hijriDto.day} ${hijriDto.month.ar} ${hijriDto.year} هـ"
                } else {
                    localFresh.hijriDisplayAr
                }
                val cacheEntity = PrayerTimesCacheEntity(
                    cityId = city.id,
                    dateIso = PrayerTimeCalculator.currentCairoDateIso(now),
                    hijriDisplayAr = hijriText,
                    gregorianDisplayAr = PrayerTimeCalculator.formatGregorianArabic(now),
                    fajr = timings.fajr,
                    sunrise = timings.sunrise ?: "06:00",
                    dhuhr = timings.dhuhr,
                    asr = timings.asr,
                    maghrib = timings.maghrib,
                    isha = timings.isha,
                    isFromNetwork = true,
                    lastUpdatedMillis = now
                )
                db.prayerCacheDao().upsert(cacheEntity)
                _prayerTimes.value = cacheToDomain(city, cacheEntity)
            } else {
                _prayerError.value = "استجابة خادم المواقيت غير مكتملة؛ تم اعتماد الحساب الفلكي المصري المحلي."
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "AlAdhan refresh failed; using local Egyptian Survey calculation", e)
            _prayerError.value = "تعذّر الاتصال بخادم المواقيت الآن؛ تُعرض الأوقات المحسوبة محليًا بدقة الهيئة المصرية."
        } finally {
            _prayerLoading.value = false
        }
    }

    private fun cacheToDomain(city: EgyptCity, entity: PrayerTimesCacheEntity): DailyPrayerTimes {
        val slots = listOf(
            PrayerTimeCalculator.parseNetworkTimeToSlot("fajr", "الفجر", entity.fajr),
            PrayerTimeCalculator.parseNetworkTimeToSlot("sunrise", "الشروق", entity.sunrise),
            PrayerTimeCalculator.parseNetworkTimeToSlot("dhuhr", "الظهر", entity.dhuhr),
            PrayerTimeCalculator.parseNetworkTimeToSlot("asr", "العصر", entity.asr),
            PrayerTimeCalculator.parseNetworkTimeToSlot("maghrib", "المغرب", entity.maghrib),
            PrayerTimeCalculator.parseNetworkTimeToSlot("isha", "العشاء", entity.isha)
        )
        return DailyPrayerTimes(
            cityNameAr = city.nameAr,
            governorateAr = city.governorateAr,
            dateIso = entity.dateIso,
            hijriDisplayAr = entity.hijriDisplayAr,
            gregorianDisplayAr = entity.gregorianDisplayAr,
            slots = slots,
            methodLabelAr = PrayerTimeCalculator.EGYPT_METHOD_LABEL,
            sourceLabelAr = if (entity.isFromNetwork) "محدّثة من AlAdhan (الهيئة المصرية)" else "حساب فلكي محلي",
            lastUpdatedMillis = entity.lastUpdatedMillis,
            isFromNetwork = entity.isFromNetwork
        )
    }

    // ---------- Quran & Tafsir ----------

    fun openSurah(surahNumber: Int) {
        val target = surahNumber.coerceIn(1, 114)
        _currentSurahNumber.value = target
        val surahInfo = QuranMetadata.surahByNumber(target)
        viewModelScope.launch {
            prefsRepo.saveLastQuranPosition(target, surahInfo.startPage)
            loadSurahContent(target)
            loadPageContent(surahInfo.startPage)
        }
    }

    fun jumpToPage(page: Int) {
        val clamped = page.coerceIn(1, QuranMetadata.TOTAL_PAGES)
        val surah = QuranMetadata.surahByPage(clamped)
        _currentSurahNumber.value = surah.number
        viewModelScope.launch {
            prefsRepo.saveLastQuranPosition(surah.number, clamped)
            loadPageContent(clamped)
        }
    }

    fun onMushafPageChanged(page: Int) {
        val clamped = page.coerceIn(1, QuranMetadata.TOTAL_PAGES)
        val surah = QuranMetadata.surahByPage(clamped)
        if (_currentSurahNumber.value != surah.number) {
            _currentSurahNumber.value = surah.number
        }
        viewModelScope.launch {
            prefsRepo.saveLastQuranPosition(surah.number, clamped)
        }
    }

    fun loadPageContent(page: Int) {
        val clamped = page.coerceIn(1, QuranMetadata.TOTAL_PAGES)
        if (_pagesCache.value.containsKey(clamped) || clamped in _pageLoadingSet.value) return
        viewModelScope.launch {
            _pageLoadingSet.value = _pageLoadingSet.value + clamped
            _pageErrors.value = _pageErrors.value - clamped
            try {
                val cached = db.quranCacheDao().getPage(clamped)
                if (cached.isNotEmpty()) {
                    val mapped = cached.map { it.toDisplay(QuranMetadata.surahByNumber(it.surahNumber).nameAr) }
                    _pagesCache.value = _pagesCache.value + (clamped to mapped)
                    return@launch
                }

                val resp = NetworkClient.quranApi.getPageUthmani(clamped)
                val dtos = resp.data?.ayahs.orEmpty()
                if (dtos.isEmpty()) {
                    _pageErrors.value = _pageErrors.value + (clamped to "لم تتوفر بيانات الصفحة $clamped من المصدر الرسمي حاليًا.")
                    return@launch
                }

                val entities = dtos.mapNotNull { dto ->
                    val global = dto.number ?: return@mapNotNull null
                    val sNum = dto.surah?.number ?: QuranMetadata.surahByPage(clamped).number
                    val inSurah = dto.numberInSurah ?: return@mapNotNull null
                    val txt = dto.text ?: return@mapNotNull null
                    CachedAyahEntity(
                        globalNumber = global,
                        surahNumber = sNum,
                        numberInSurah = inSurah,
                        textUthmani = txt,
                        tafsirMuyassar = null,
                        page = dto.page ?: clamped,
                        juz = dto.juz ?: QuranMetadata.juzByPage(clamped),
                        hizbQuarter = dto.hizbQuarter ?: 1
                    )
                }
                db.quranCacheDao().upsertAyahs(entities)
                val mapped = entities.map { it.toDisplay(QuranMetadata.surahByNumber(it.surahNumber).nameAr) }
                _pagesCache.value = _pagesCache.value + (clamped to mapped)
                refreshStorageStats()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Failed to load Mushaf page $clamped", e)
                _pageErrors.value = _pageErrors.value + (clamped to "تعذّر تحميل صفحة ${QuranMetadata.toArabicDigits(clamped)}. تحقّق من الاتصال بالإنترنت وأعد المحاولة (تُحفظ محليًا بعد أول تحميل).")
            } finally {
                _pageLoadingSet.value = _pageLoadingSet.value - clamped
            }
        }
    }

    fun loadSurahContent(surahNumber: Int) {
        viewModelScope.launch {
            _quranLoading.value = true
            _quranError.value = null
            val surahInfo = QuranMetadata.surahByNumber(surahNumber)
            val cached = db.quranCacheDao().getSurah(surahNumber)
            if (cached.isNotEmpty()) {
                _surahAyahs.value = cached.map { it.toDisplay(surahInfo.nameAr) }
                _quranLoading.value = false
                if (cached.all { !it.tafsirMuyassar.isNullOrBlank() }) {
                    return@launch
                }
            }

            try {
                val uthmaniResp = NetworkClient.quranApi.getSurahUthmani(surahNumber)
                val tafsirResp = runCatching { NetworkClient.quranApi.getSurahTafsir(surahNumber) }.getOrNull()
                val uthmaniAyahs = uthmaniResp.data?.ayahs.orEmpty()
                if (uthmaniAyahs.isEmpty()) {
                    if (cached.isEmpty()) {
                        _quranError.value = "لم تتوفر آيات السورة من المصدر الرسمي حاليًا."
                    }
                    return@launch
                }
                val tafsirMap = tafsirResp?.data?.ayahs.orEmpty().associateBy { it.numberInSurah }
                val entities = uthmaniAyahs.mapNotNull { dto ->
                    val global = dto.number ?: return@mapNotNull null
                    val inSurah = dto.numberInSurah ?: return@mapNotNull null
                    val rawText = dto.text ?: return@mapNotNull null
                    CachedAyahEntity(
                        globalNumber = global,
                        surahNumber = surahNumber,
                        numberInSurah = inSurah,
                        textUthmani = rawText,
                        tafsirMuyassar = tafsirMap[inSurah]?.text,
                        page = dto.page ?: surahInfo.startPage,
                        juz = dto.juz ?: surahInfo.startJuz,
                        hizbQuarter = dto.hizbQuarter ?: 1
                    )
                }
                db.quranCacheDao().upsertAyahs(entities)
                _surahAyahs.value = entities.map { it.toDisplay(surahInfo.nameAr) }
                refreshStorageStats()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load Surah $surahNumber", e)
                if (cached.isEmpty()) {
                    _quranError.value = "تعذّر تحميل نص المصحف العثماني. تحقّق من الاتصال بالإنترنت وأعد المحاولة (يُحفظ النص محليًا للقراءة دون إنترنت بعد أول تحميل)."
                }
            } finally {
                _quranLoading.value = false
            }
        }
    }

    fun searchQuran(query: String) {
        val clean = query.trim()
        if (clean.length < 2) {
            _quranSearchResults.value = emptyList()
            _quranSearchError.value = null
            return
        }
        viewModelScope.launch {
            _quranSearchLoading.value = true
            _quranSearchError.value = null
            val localMatches = db.quranCacheDao().searchCached(clean).map {
                it.toDisplay(QuranMetadata.surahByNumber(it.surahNumber).nameAr)
            }
            if (localMatches.isNotEmpty()) {
                _quranSearchResults.value = localMatches
            }
            try {
                val remote = NetworkClient.quranApi.searchQuran(clean)
                val matches = remote.data?.matches.orEmpty().take(30).mapNotNull { m ->
                    val sNum = m.surah?.number ?: return@mapNotNull null
                    val sName = m.surah.name ?: QuranMetadata.surahByNumber(sNum).nameAr
                    QuranAyahDisplay(
                        globalNumber = m.number ?: 0,
                        surahNumber = sNum,
                        surahNameAr = sName,
                        numberInSurah = m.numberInSurah ?: 1,
                        textUthmani = m.text.orEmpty(),
                        tafsirMuyassar = null,
                        page = QuranMetadata.surahByNumber(sNum).startPage,
                        juz = QuranMetadata.surahByNumber(sNum).startJuz,
                        hizbQuarter = 1
                    )
                }
                if (matches.isNotEmpty()) _quranSearchResults.value = matches
                else if (localMatches.isEmpty()) _quranSearchResults.value = emptyList()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (localMatches.isEmpty()) {
                    _quranSearchError.value = "تعذّر البحث في الخادم حاليًا. تحقّق من الاتصال بالإنترنت."
                }
            } finally {
                _quranSearchLoading.value = false
            }
        }
    }

    fun loadComparativeTafsir(surahNumber: Int, numberInSurah: Int, forceNetwork: Boolean = false) {
        val editions = listOf("ar.jalalayn", "ar.qurtubi", "ar.baghawi")
        viewModelScope.launch {
            _compareTafsirLoading.value = true
            _compareTafsirError.value = null

            val cached = db.tafsirCacheDao().getAyahTafsirs(surahNumber, numberInSurah)
            val resultMap = linkedMapOf<String, String>()
            cached.forEach { resultMap[it.editionId] = it.text }
            _compareTafsirs.value = resultMap.toMap()

            val missingEditions = if (forceNetwork) editions else editions.filterNot { it in resultMap }
            if (missingEditions.isEmpty()) {
                _compareTafsirLoading.value = false
                return@launch
            }

            var failedAny = false
            for (edition in missingEditions) {
                try {
                    val resp = NetworkClient.quranApi.getSurahByEdition(surahNumber, edition)
                    val ayahs = resp.data?.ayahs.orEmpty()
                    if (ayahs.isNotEmpty()) {
                        val entities = ayahs.mapNotNull { dto ->
                            val inSurah = dto.numberInSurah ?: return@mapNotNull null
                            val text = dto.text?.trim().takeIf { !it.isNullOrBlank() } ?: return@mapNotNull null
                            TafsirCacheEntity(
                                surahNumber = surahNumber,
                                numberInSurah = inSurah,
                                editionId = edition,
                                text = text
                            )
                        }
                        if (entities.isNotEmpty()) {
                            db.tafsirCacheDao().upsertAll(entities)
                            entities.firstOrNull { it.numberInSurah == numberInSurah }?.let { match ->
                                resultMap[edition] = match.text
                                _compareTafsirs.value = resultMap.toMap()
                            }
                        }
                    } else {
                        failedAny = true
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Failed fetching tafsir edition=$edition for surah=$surahNumber", e)
                    failedAny = true
                }
            }
            if (failedAny && resultMap.isEmpty()) {
                _compareTafsirError.value = "تعذّر تحميل التفاسير المقارنة الآن. تحقّق من الاتصال بالإنترنت وأعد المحاولة (يبقى التفسير الميسّر متاحًا دون إنترنت بعد أول تحميل)."
            } else if (failedAny) {
                _compareTafsirError.value = "تعذّر جلب بعض التفاسير الإضافية حاليًا؛ تُعرض التفاسير المحفوظة أو المتوفرة."
            }
            _compareTafsirLoading.value = false
        }
    }

    fun clearComparativeTafsirState() {
        _compareTafsirs.value = emptyMap()
        _compareTafsirError.value = null
    }

    private fun CachedAyahEntity.toDisplay(surahNameAr: String) = QuranAyahDisplay(
        globalNumber = globalNumber,
        surahNumber = surahNumber,
        surahNameAr = surahNameAr,
        numberInSurah = numberInSurah,
        textUthmani = textUthmani,
        tafsirMuyassar = tafsirMuyassar,
        page = page,
        juz = juz,
        hizbQuarter = hizbQuarter
    )

    // ---------- Reciters, Radios & Standalone Player ----------

    private val preferredReciterKeywords = listOf(
        "المنشاوي", "الحصري", "عبد الباسط", "مصطفى إسماعيل",
        "البنا", "نعينع", "الدوسري", "المعيقلي", "السديس", "الشريم", "العفاسي"
    )

    fun loadAudioDirectory(force: Boolean = false) {
        if (!force && _reciters.value.isNotEmpty()) return
        viewModelScope.launch {
            _audioDirectoryLoading.value = true
            _audioDirectoryError.value = null
            try {
                val recResp = NetworkClient.mp3QuranApi.getReciters("ar")
                val parsedReciters = recResp.reciters.flatMap { dto ->
                    val baseId = dto.id ?: return@flatMap emptyList()
                    val name = dto.name?.trim().orEmpty()
                    if (name.isBlank()) return@flatMap emptyList()
                    val country = when {
                        name.contains("المنشاوي") || name.contains("الحصري") || name.contains("عبد الباسط") ||
                            name.contains("مصطفى إسماعيل") || name.contains("البنا") || name.contains("نعينع") -> "مصر"
                        name.contains("السديس") || name.contains("الشريم") || name.contains("المعيقلي") ||
                            name.contains("الدوسري") -> "السعودية"
                        name.contains("العفاسي") -> "الكويت"
                        else -> "العالم الإسلامي"
                    }
                    dto.moshaf.mapIndexedNotNull { idx, moshaf ->
                        val rawServer = moshaf.server?.trim().orEmpty()
                        if (rawServer.isBlank()) return@mapIndexedNotNull null
                        val server = if (rawServer.endsWith("/")) rawServer else "$rawServer/"
                        val surahs = moshaf.surahList.orEmpty()
                            .split(",")
                            .mapNotNull { it.trim().toIntOrNull() }
                            .ifEmpty { (1..114).toList() }
                        ReciterInfo(
                            id = moshaf.id ?: (baseId * 100 + idx),
                            nameAr = name,
                            riwayahAr = moshaf.name?.trim().orEmpty().ifBlank { "حفص عن عاصم" },
                            serverUrl = server,
                            availableSurahs = surahs,
                            countryTagAr = country
                        )
                    }
                }

                // Prioritize trusted Egyptian, Saudi, and Arab reciters while preserving multiple riwayat per reciter.
                val sorted = parsedReciters.sortedByDescending { rec ->
                    val idx = preferredReciterKeywords.indexOfFirst { kw -> rec.nameAr.contains(kw) }
                    if (idx >= 0) 100 - idx else 0
                }.take(90)
                _reciters.value = sorted

                val radResp = NetworkClient.mp3QuranApi.getRadios("ar")
                _radios.value = radResp.radios.mapNotNull { dto ->
                    val url = dto.url?.trim().orEmpty()
                    val name = dto.name?.trim().orEmpty()
                    if (url.isBlank() || name.isBlank()) null
                    else RadioStation(dto.id ?: name.hashCode(), name, url)
                }.sortedByDescending {
                    when {
                        it.nameAr.contains("القاهرة") -> 3
                        it.nameAr.contains("المسجد الحرام") || it.nameAr.contains("مكة") -> 2
                        it.nameAr.contains("المدينة") || it.nameAr.contains("النبوي") -> 2
                        else -> 0
                    }
                }.take(25)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed loading MP3Quran directory", e)
                _audioDirectoryError.value = "تعذّر جلب قائمة القراء والإذاعات الموثقة. تحقّق من الاتصال بالإنترنت وأعد المحاولة."
            } finally {
                _audioDirectoryLoading.value = false
            }
        }
    }

    fun playSurahRecitation(reciter: ReciterInfo, surahNumber: Int) {
        val surah = QuranMetadata.surahByNumber(surahNumber)
        val key = "${reciter.id}:$surahNumber"
        viewModelScope.launch {
            prefsRepo.saveLastListening(reciter.id, reciter.nameAr, surahNumber)
            val local = db.downloadsDao().findByKey(key)
            val fileExists = local != null && File(local.localFilePath).exists()
            val url = if (fileExists) {
                local!!.localFilePath
            } else {
                val padded = String.format(Locale.US, "%03d.mp3", surahNumber)
                "${reciter.serverUrl}$padded"
            }
            audioManager.playSource(
                urlOrLocalPath = url,
                titleAr = "سورة ${surah.nameAr}",
                subtitleAr = if (fileExists) "${reciter.nameAr} • متاح دون إنترنت" else reciter.nameAr,
                isLiveStream = false,
                reciterId = reciter.id,
                surahNumber = surahNumber
            )
        }
    }

    fun playRadioStation(station: RadioStation) {
        audioManager.playSource(
            urlOrLocalPath = station.streamUrl,
            titleAr = station.nameAr,
            subtitleAr = "بث إذاعي مباشر",
            isLiveStream = true
        )
    }

    fun playNextSurahIfAvailable() {
        val cur = audioState.value
        val recId = cur.reciterId ?: return
        val sNum = cur.surahNumber ?: return
        val reciter = _reciters.value.firstOrNull { it.id == recId } ?: return
        if (sNum < 114) {
            playSurahRecitation(reciter, sNum + 1)
        }
    }

    fun playPreviousSurahIfAvailable() {
        val cur = audioState.value
        val recId = cur.reciterId ?: return
        val sNum = cur.surahNumber ?: return
        val reciter = _reciters.value.firstOrNull { it.id == recId } ?: return
        if (sNum > 1) {
            playSurahRecitation(reciter, sNum - 1)
        }
    }

    fun downloadSurah(reciter: ReciterInfo, surahNumber: Int) {
        val key = "${reciter.id}:$surahNumber"
        if (_downloadingKey.value != null) return
        val surah = QuranMetadata.surahByNumber(surahNumber)
        val padded = String.format(Locale.US, "%03d.mp3", surahNumber)
        val url = "${reciter.serverUrl}$padded"
        viewModelScope.launch {
            _downloadingKey.value = key
            _downloadFeedback.value = null
            val res = storageManager.downloadFileResumable(
                url = url,
                targetDir = storageManager.recitationsDir,
                fileName = "${reciter.id}_${surahNumber}.mp3",
                wifiOnly = prefs.value.wifiOnlyDownloads,
                limitMb = prefs.value.storageLimitMb
            )
            res.onSuccess { file ->
                db.downloadsDao().upsert(
                    DownloadedRecitationEntity(
                        key = key,
                        reciterId = reciter.id,
                        reciterNameAr = reciter.nameAr,
                        surahNumber = surahNumber,
                        surahNameAr = surah.nameAr,
                        localFilePath = file.absolutePath,
                        fileSizeBytes = file.length()
                    )
                )
                refreshStorageStats()
                _downloadFeedback.value = "تم تنزيل سورة ${surah.nameAr} للاستماع دون إنترنت."
            }.onFailure { err ->
                _downloadFeedback.value = err.localizedMessage ?: "تعذّر التنزيل؛ تحقّق من الاتصال بالإنترنت."
            }
            _downloadingKey.value = null
        }
    }

    fun clearDownloadFeedback() {
        _downloadFeedback.value = null
    }

    // ---------- Favorites, Worship Tracker, Tasbih, Khatma ----------

    fun toggleFavorite(key: String, type: String, titleAr: String, bodyAr: String, sourceAr: String) {
        viewModelScope.launch {
            val exists = favorites.value.any { it.key == key }
            if (exists) {
                db.favoritesDao().deleteByKey(key)
            } else {
                db.favoritesDao().upsert(FavoriteEntity(key, type, titleAr, bodyAr, sourceAr))
            }
        }
    }

    fun removeFavorite(key: String) {
        viewModelScope.launch { db.favoritesDao().deleteByKey(key) }
    }

    fun updateTodayWorship(transform: (DailyWorshipEntity) -> DailyWorshipEntity) {
        viewModelScope.launch {
            val base = todayWorship.value ?: DailyWorshipEntity(dateIso = todayIso)
            db.worshipDao().upsertDay(transform(base))
        }
    }

    fun deleteWorshipDay(dateIso: String) {
        viewModelScope.launch { db.worshipDao().deleteDay(dateIso) }
    }

    fun saveLibraryBookmark(bookId: String, chapterIndex: Int) {
        viewModelScope.launch {
            db.libraryDao().upsertBookmark(LibraryBookmarkEntity(bookId, chapterIndex))
        }
    }

    fun saveQuizAttempt(categoryAr: String, difficultyAr: String, score: Int, total: Int) {
        viewModelScope.launch {
            db.quizDao().insertAttempt(
                QuizAttemptEntity(
                    categoryAr = categoryAr,
                    difficultyAr = difficultyAr,
                    correctCount = score,
                    totalCount = total
                )
            )
        }
    }

    fun runGlobalSearch(query: String) {
        viewModelScope.launch {
            val clean = query.trim()
            if (clean.length < 2) {
                _globalSearchResults.value = emptyMap()
                return@launch
            }
            val localAyahs = db.quranCacheDao().searchCached(clean)
            val localTafsir = db.quranCacheDao().searchCachedTafsir(clean)
            val comparativeTafsirs = db.tafsirCacheDao().searchTafsir(clean)
            val savedSheikh = favorites.value.filter { it.itemType == "إجابة الشيخ" }
            _globalSearchResults.value = GlobalSearchEngine.search(
                query = clean,
                cachedAyahs = localAyahs,
                cachedTafsir = localTafsir,
                cachedComparativeTafsirs = comparativeTafsirs,
                savedSheikhFavorites = savedSheikh
            )
        }
    }

    fun incrementTasbih(counter: TasbihCounterEntity) {
        viewModelScope.launch {
            val next = if (counter.count + 1 > counter.target) 1 else counter.count + 1
            db.worshipDao().upsertTasbih(
                counter.copy(count = next, totalLifetime = counter.totalLifetime + 1)
            )
        }
    }

    fun resetTasbih(counter: TasbihCounterEntity) {
        viewModelScope.launch {
            db.worshipDao().upsertTasbih(counter.copy(count = 0))
        }
    }

    fun addCustomTasbih(label: String, target: Int) {
        if (label.isBlank()) return
        viewModelScope.launch {
            db.worshipDao().upsertTasbih(
                TasbihCounterEntity(
                    id = "custom_${System.currentTimeMillis()}",
                    labelAr = label.trim(),
                    count = 0,
                    target = target.coerceIn(7, 10000),
                    totalLifetime = 0
                )
            )
        }
    }

    fun saveKhatmaPlan(
        titleAr: String,
        targetDays: Int,
        currentPage: Int,
        unitMode: String = "pages",
        dailyTargetValue: Int = 20
    ) {
        viewModelScope.launch {
            db.worshipDao().upsertKhatma(
                KhatmaPlanEntity(
                    id = 1,
                    titleAr = titleAr.ifBlank { "خطة ختمة القرآن" },
                    targetDays = targetDays.coerceIn(7, 365),
                    currentPage = currentPage.coerceIn(1, 604),
                    startedAtMillis = System.currentTimeMillis(),
                    unitMode = unitMode,
                    dailyTargetValue = dailyTargetValue.coerceAtLeast(1)
                )
            )
        }
    }

    fun clearKhatmaPlan() {
        viewModelScope.launch { db.worshipDao().clearKhatma() }
    }

    // ---------- Ask the Sheikh & Smart Dua Finder (Firebase AI Logic) ----------

    fun askSheikh(question: String) {
        val clean = question.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val historySnapshot = sheikhMessages.value.takeLast(12).map { it.role to it.text }
            db.sheikhChatDao().insert(SheikhChatMessageEntity(role = "user", text = clean))
            _sheikhAiState.value = AiResponseState.Loading
            try {
                val ragBlock = IslamicRagRetriever.formatContextBlock(
                    IslamicRagRetriever.retrieveForSheikh(clean, maxSnippets = 5)
                )
                var finalAnswer = ""
                aiService.streamSheikhReply(getApplication(), historySnapshot, clean, ragBlock).collect { partial ->
                    finalAnswer = partial
                    _sheikhAiState.value = AiResponseState.Streaming(partial)
                }
                if (finalAnswer.isNotBlank()) {
                    db.sheikhChatDao().insert(SheikhChatMessageEntity(role = "model", text = finalAnswer))
                    _sheikhAiState.value = AiResponseState.Success(finalAnswer)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AskSheikh timed out", e)
                _sheikhAiState.value = AiResponseState.Error(SheikhAiService.describeErrorAr(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AskSheikh failed", e)
                _sheikhAiState.value = AiResponseState.Error(SheikhAiService.describeErrorAr(e))
            }
        }
    }

    fun clearSheikhChat() {
        viewModelScope.launch {
            db.sheikhChatDao().clearAll()
            _sheikhAiState.value = AiResponseState.Idle
        }
    }

    fun findDuasForNeed(need: String) {
        val clean = need.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            _duaAiState.value = AiResponseState.Loading
            try {
                val ragBlock = IslamicRagRetriever.formatContextBlock(
                    IslamicRagRetriever.retrieveForDua(clean, maxSnippets = 5)
                )
                var finalAnswer = ""
                aiService.streamDuaRecommendations(getApplication(), clean, ragBlock).collect { partial ->
                    finalAnswer = partial
                    _duaAiState.value = AiResponseState.Streaming(partial)
                }
                _duaAiState.value = AiResponseState.Success(finalAnswer)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "DuaFinder timed out", e)
                _duaAiState.value = AiResponseState.Error(SheikhAiService.describeErrorAr(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "DuaFinder failed", e)
                _duaAiState.value = AiResponseState.Error(SheikhAiService.describeErrorAr(e))
            }
        }
    }

    fun findMoreDuas(need: String, previousText: String) {
        val clean = need.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            _duaAiState.value = AiResponseState.Loading
            try {
                val ragBlock = IslamicRagRetriever.formatContextBlock(
                    IslamicRagRetriever.retrieveForDua(clean, maxSnippets = 5)
                )
                var finalAnswer = ""
                aiService.streamDuaRecommendations(
                    context = getApplication(),
                    userNeed = clean,
                    retrievedContext = ragBlock,
                    previousText = previousText,
                    requestMore = true
                ).collect { partial ->
                    finalAnswer = partial
                    _duaAiState.value = AiResponseState.Streaming(partial)
                }
                _duaAiState.value = AiResponseState.Success(finalAnswer)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "DuaFinder more timed out", e)
                _duaAiState.value = AiResponseState.Error(SheikhAiService.describeErrorAr(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "DuaFinder more failed", e)
                _duaAiState.value = AiResponseState.Error(SheikhAiService.describeErrorAr(e))
            }
        }
    }

    fun clearDuaAiState() {
        _duaAiState.value = AiResponseState.Idle
    }

    // ---------- Storage Management & Offline Packs ----------

    fun refreshStorageStats() {
        viewModelScope.launch {
            _cachedAyahCount.value = db.quranCacheDao().countCachedAyahs()
            _downloadsBytes.value = storageManager.calculateRecitationsBytes()
            _packsBytes.value = storageManager.calculatePacksBytes()
        }
    }

    fun downloadTextPack(packId: String, titleAr: String, categoryAr: String, content: String) {
        viewModelScope.launch {
            val res = storageManager.saveTextPack("$packId.txt", content, prefs.value.storageLimitMb)
            res.onSuccess { file ->
                db.offlinePacksDao().upsert(
                    OfflinePackEntity(
                        packId = packId,
                        titleAr = titleAr,
                        categoryAr = categoryAr,
                        sizeBytes = file.length(),
                        localPath = file.absolutePath
                    )
                )
                refreshStorageStats()
                _storageFeedback.value = "تم حفظ «$titleAr» للقراءة دون إنترنت."
            }.onFailure { err ->
                _storageFeedback.value = err.localizedMessage ?: "تعذّر حفظ الحزمة محليًا."
            }
        }
    }

    fun downloadBuiltInContentPack(packKey: String) {
        when (packKey) {
            "adhkar" -> {
                val txt = IslamicWorshipAndHadithData.adhkarList.joinToString("\n\n") {
                    "${it.titleAr} (${it.categoryAr})\n${it.textAr}\nالمصدر: ${it.sourceAr}"
                }
                downloadTextPack("pack_adhkar", "حزمة الأذكار والأدعية المأثورة", "الأذكار", txt)
            }
            "encyclopedia" -> {
                val dossiersTxt = GlobalEncyclopedia25Data.dossiers.joinToString("\n\n===\n\n") { d ->
                    "${d.domainNumber}. ${d.branchAr} - ${d.titleAr}\n${d.definitionAr}\n" +
                        "الأدلة: ${d.quranEvidenceAr}\n${d.sunnahEvidenceAr}\n" +
                        "المصادر: ${d.sources.joinToString(" • ") { it.sourceNameAr }}"
                }
                val legacyTxt = EncyclopediaData.entries.joinToString("\n\n---\n\n") { e ->
                    "${e.branchAr} - ${e.titleAr}\n${e.introAr}\n" +
                        e.subSections.joinToString("\n") { "${it.headingAr}: ${it.bodyAr}" } +
                        "\nالدليل: ${e.evidenceAr}\nالمصدر: ${e.sourceAr}"
                }
                downloadTextPack("pack_encyclopedia", "حزمة الموسوعة الإسلامية (25 بابًا)", "الموسوعة", "$dossiersTxt\n\n---\n\n$legacyTxt")
            }
            "stories" -> {
                val txt = ProphetsAndCompanionsData.stories.joinToString("\n\n---\n\n") { s ->
                    "${s.categoryAr} - ${s.titleAr}\n${s.summaryAr}\n${s.timelineEventsAr.joinToString("\n")}\n${s.authenticityNoteAr}"
                }
                downloadTextPack("pack_stories", "حزمة القصص والسيرة النبوية", "القصص", txt)
            }
            "names" -> {
                val txt = IslamicKnowledgeData.asmaUlHusna.joinToString("\n") {
                    "${it.number}. ${it.nameAr}: ${it.meaningAr}"
                }
                downloadTextPack("pack_names", "حزمة أسماء الله الحسنى", "المعلومات", txt)
            }
            "books" -> {
                val txt = QuizAndGuidanceData.readableBooks.joinToString("\n\n===\n\n") { b ->
                    "${b.titleAr} — ${b.authorAr}\n${b.licenseNoteAr}\n" +
                        b.chapters.joinToString("\n\n") { "## ${it.first}\n${it.second}" }
                }
                downloadTextPack("pack_books", "حزمة المكتبة الإسلامية المفتوحة", "الكتب", txt)
            }
        }
    }

    fun deleteOfflinePack(pack: OfflinePackEntity) {
        viewModelScope.launch {
            storageManager.deletePackFile(pack.localPath)
            db.offlinePacksDao().deleteById(pack.packId)
            refreshStorageStats()
            _storageFeedback.value = "تم حذف «${pack.titleAr}» وتوفير المساحة."
        }
    }

    fun clearQuranCache() {
        viewModelScope.launch {
            db.quranCacheDao().clearAll()
            _surahAyahs.value = emptyList()
            refreshStorageStats()
        }
    }

    fun clearDownloadedAudio() {
        viewModelScope.launch {
            storageManager.clearAllRecitations()
            db.downloadsDao().clearAll()
            refreshStorageStats()
        }
    }

    fun wipeAllLocalData() {
        viewModelScope.launch {
            audioManager.stopAndDismiss()
            storageManager.clearAllRecitations()
            storageManager.clearAllPacks()
            db.quranCacheDao().clearAll()
            db.tafsirCacheDao().clearAll()
            db.downloadsDao().clearAll()
            db.offlinePacksDao().clearAll()
            db.favoritesDao().clearAll()
            db.worshipDao().clearAllDays()
            db.worshipDao().clearKhatma()
            db.sheikhChatDao().clearAll()
            db.prayerCacheDao().clearAll()
            db.libraryDao().clearAllBookmarks()
            db.quizDao().clearAll()
            _surahAyahs.value = emptyList()
            _compareTafsirs.value = emptyMap()
            _compareTafsirError.value = null
            _sheikhAiState.value = AiResponseState.Idle
            _duaAiState.value = AiResponseState.Idle
            ReminderType.entries.forEach { ReminderScheduler.cancelReminder(getApplication(), it) }
            prefsRepo.resetAllPreferencesKeepOnboarding()
            refreshStorageStats()
            _storageFeedback.value = "تم مسح جميع البيانات المحلية والتنزيلات بنجاح."
        }
    }
}
