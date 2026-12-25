package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.ReminderType
import com.example.domain.AppSection
import com.example.ui.components.GuidedTourOverlay
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.WelcomeOverviewScreen
import com.example.ui.components.rafeeqGuidedTourSteps
import com.example.ui.screens.AdhkarDuaScreen
import com.example.ui.screens.AskSheikhScreen
import com.example.ui.screens.AudioBroadcastScreen
import com.example.ui.screens.EncyclopediaFullScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HadithScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KnowledgeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.OccasionsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrayerQiblaScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SectionTemporarilyClosedScreen
import com.example.ui.screens.SectionsHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoriesFullScreen
import com.example.ui.screens.SurahStoriesScreen
import com.example.ui.screens.WorshipScreen
import com.example.ui.theme.RafeeqTheme
import com.example.ui.viewmodel.RafeeqViewModel

private const val ROUTE_SECTIONS_HUB = "sections_hub"
private const val ROUTE_GLOBAL_SEARCH = "global_search"
private const val ROUTE_QUIZ = "quiz"
private const val ROUTE_SURAH_STORIES = "surah_stories"
private const val ROUTE_LIVE_RADIO = "live_radio"
private const val ROUTE_MAQAMAT = "maqamat"

private data class BottomNavTab(
    val route: String,
    val labelAr: String,
    val icon: ImageVector
)

private val mainTabs = listOf(
    BottomNavTab(AppSection.HOME.route, "الرئيسية", Icons.Rounded.Home),
    BottomNavTab(AppSection.QURAN.route, "القرآن", Icons.Rounded.MenuBook),
    BottomNavTab(AppSection.ASK_SHEIKH.route, "اسأل الشيخ", Icons.Rounded.AutoAwesome),
    BottomNavTab(AppSection.ADHKAR.route, "الأذكار", Icons.Rounded.VolunteerActivism),
    BottomNavTab(ROUTE_SECTIONS_HUB, "الأقسام", Icons.Rounded.GridView)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE any UI, ViewModel, or Firebase calls.
        configureAppCheck(this, intent)

        // STEP 2: Enable modern edge-to-edge rendering.
        enableEdgeToEdge()

        setContent {
            val viewModel: RafeeqViewModel = viewModel()
            val prefs by viewModel.prefs.collectAsStateWithLifecycle()

            RafeeqTheme(themeMode = prefs.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when {
                        !prefs.onboardingDone -> {
                            OnboardingScreen(
                                onFinished = { name, cityId, enableReminder ->
                                    viewModel.completeOnboarding(name, cityId)
                                    if (enableReminder) viewModel.setDailyReminder(true)
                                }
                            )
                        }
                        !prefs.welcomeOverviewDone -> {
                            WelcomeOverviewScreen(
                                userName = prefs.userName,
                                onStartTour = { viewModel.completeWelcomeOverview(startTour = true) },
                                onSkipToHome = { viewModel.completeWelcomeOverview(startTour = false) }
                            )
                        }
                        else -> {
                            RafeeqMainShell(viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RafeeqMainShell(viewModel: RafeeqViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppSection.HOME.route

    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    val prayerLoading by viewModel.prayerLoading.collectAsStateWithLifecycle()
    val prayerError by viewModel.prayerError.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val todayWorship by viewModel.todayWorship.collectAsStateWithLifecycle()
    val recentWorshipDays by viewModel.recentWorshipDays.collectAsStateWithLifecycle()
    val tasbihCounters by viewModel.tasbihCounters.collectAsStateWithLifecycle()
    val activeKhatma by viewModel.activeKhatma.collectAsStateWithLifecycle()
    val currentSurah by viewModel.currentSurahNumber.collectAsStateWithLifecycle()
    val surahAyahs by viewModel.surahAyahs.collectAsStateWithLifecycle()
    val pagesCache by viewModel.pagesCache.collectAsStateWithLifecycle()
    val pageLoadingSet by viewModel.pageLoadingSet.collectAsStateWithLifecycle()
    val pageErrors by viewModel.pageErrors.collectAsStateWithLifecycle()
    val quranLoading by viewModel.quranLoading.collectAsStateWithLifecycle()
    val quranError by viewModel.quranError.collectAsStateWithLifecycle()
    val searchResults by viewModel.quranSearchResults.collectAsStateWithLifecycle()
    val searchLoading by viewModel.quranSearchLoading.collectAsStateWithLifecycle()
    val searchError by viewModel.quranSearchError.collectAsStateWithLifecycle()
    val compareTafsirs by viewModel.compareTafsirs.collectAsStateWithLifecycle()
    val compareTafsirLoading by viewModel.compareTafsirLoading.collectAsStateWithLifecycle()
    val compareTafsirError by viewModel.compareTafsirError.collectAsStateWithLifecycle()
    val sheikhMessages by viewModel.sheikhMessages.collectAsStateWithLifecycle()
    val sheikhAiState by viewModel.sheikhAiState.collectAsStateWithLifecycle()
    val duaAiState by viewModel.duaAiState.collectAsStateWithLifecycle()
    val reciters by viewModel.reciters.collectAsStateWithLifecycle()
    val radios by viewModel.radios.collectAsStateWithLifecycle()
    val audioDirLoading by viewModel.audioDirectoryLoading.collectAsStateWithLifecycle()
    val audioDirError by viewModel.audioDirectoryError.collectAsStateWithLifecycle()
    val downloads by viewModel.downloadedRecitations.collectAsStateWithLifecycle()
    val downloadingKey by viewModel.downloadingKey.collectAsStateWithLifecycle()
    val downloadFeedback by viewModel.downloadFeedback.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsHelper.state.collectAsStateWithLifecycle()
    val cachedAyahCount by viewModel.cachedAyahCount.collectAsStateWithLifecycle()
    val downloadsBytes by viewModel.downloadsBytes.collectAsStateWithLifecycle()
    val packsBytes by viewModel.packsBytes.collectAsStateWithLifecycle()
    val offlinePacks by viewModel.offlinePacks.collectAsStateWithLifecycle()
    val storageFeedback by viewModel.storageFeedback.collectAsStateWithLifecycle()
    val libraryBookmarks by viewModel.libraryBookmarks.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val globalSearchResults by viewModel.globalSearchResults.collectAsStateWithLifecycle()
    val activeTourStep by viewModel.activeTourStep.collectAsStateWithLifecycle()

    var pendingStorySurah by remember { mutableIntStateOf(0) } // 0 = show list, 1..114 = show detail
    val tourTargets = remember { mutableStateMapOf<String, Rect>() }

    fun navigateToRoute(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Automatically move the screen behind the interactive guided tour card so users see each real tab
    LaunchedEffect(activeTourStep) {
        val idx = activeTourStep ?: return@LaunchedEffect
        val step = rafeeqGuidedTourSteps.getOrNull(idx) ?: return@LaunchedEffect
        if (step.openSurahStories) {
            pendingStorySurah = 0
            navigateToRoute(ROUTE_SURAH_STORIES)
        } else {
            navigateToRoute(step.targetSection.route)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                Column {
                    if (currentRoute != AppSection.BROADCAST.route &&
                        currentRoute != ROUTE_LIVE_RADIO &&
                        currentRoute != ROUTE_MAQAMAT &&
                        audioState.titleAr.isNotBlank()
                    ) {
                        MiniAudioPlayerBar(
                            state = audioState,
                            onTogglePlay = { viewModel.audioManager.togglePlayPause() },
                            onOpenPlayer = { navigateToRoute(if (audioState.isLiveStream) ROUTE_LIVE_RADIO else AppSection.BROADCAST.route) },
                            onClose = { viewModel.audioManager.stopAndDismiss() }
                        )
                    }
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route ||
                                (tab.route == ROUTE_SECTIONS_HUB && mainTabs.none { it.route == currentRoute })
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToRoute(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.labelAr) },
                                label = { Text(tab.labelAr, maxLines = 1) },
                                modifier = Modifier
                                    .onGloballyPositioned { coords ->
                                        tourTargets["tab_${tab.route}"] = coords.boundsInRoot()
                                    }
                                    .testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = AppSection.HOME.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(AppSection.HOME.route) {
                    HomeScreen(
                        prefs = prefs,
                        prayerTimes = prayerTimes,
                        prayerLoading = prayerLoading,
                        favorites = favorites,
                        onNavigate = { navigateToRoute(it.route) },
                        onContinueQuran = { surahNum ->
                            viewModel.openSurah(surahNum)
                            navigateToRoute(AppSection.QURAN.route)
                        },
                        onRefreshPrayerTimes = { viewModel.refreshPrayerTimesManually() },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onToggleReminder = { viewModel.setDailyReminder(it) },
                        onOpenGlobalSearch = { navigateToRoute(ROUTE_GLOBAL_SEARCH) },
                        onOpenLiveRadio = { navigateToRoute(ROUTE_LIVE_RADIO) },
                        onOpenMaqamat = { navigateToRoute(ROUTE_MAQAMAT) },
                        onOpenSurahStories = {
                            pendingStorySurah = 0
                            navigateToRoute(ROUTE_SURAH_STORIES)
                        }
                    )
                }

                composable(ROUTE_SECTIONS_HUB) {
                    SectionsHubScreen(
                        onOpenSection = { navigateToRoute(it.route) },
                        onOpenGlobalSearch = { navigateToRoute(ROUTE_GLOBAL_SEARCH) },
                        onOpenQuiz = { navigateToRoute(ROUTE_QUIZ) }
                    )
                }

                composable(ROUTE_GLOBAL_SEARCH) {
                    GlobalSearchScreen(
                        results = globalSearchResults,
                        onSearch = viewModel::runGlobalSearch,
                        onOpenResult = { res ->
                            if (res.id.startsWith("sstory_") && res.surahNumber != null) {
                                pendingStorySurah = res.surahNumber
                                navigateToRoute(ROUTE_SURAH_STORIES)
                            } else {
                                res.surahNumber?.let { viewModel.openSurah(it) }
                                navigateToRoute(res.targetSection.route)
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_QUIZ) {
                    QuizScreen(
                        attempts = quizAttempts,
                        onSaveAttempt = viewModel::saveQuizAttempt,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_SURAH_STORIES) {
                    SurahStoriesScreen(
                        initialSurahNumber = pendingStorySurah,
                        favorites = favorites,
                        ttsState = ttsState,
                        onSpeakStory = { text, tag, rate -> viewModel.ttsHelper.speak(text, tag, rate) },
                        onStopTts = { viewModel.ttsHelper.stop() },
                        onChangeTtsRate = { viewModel.ttsHelper.setSpeechRate(it) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onOpenInMushaf = { sNum, page ->
                            viewModel.jumpToPage(page)
                            navigateToRoute(AppSection.QURAN.route)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppSection.QURAN.route) {
                    QuranScreen(
                        prefs = prefs,
                        currentSurahNumber = currentSurah,
                        surahAyahs = surahAyahs,
                        pagesCache = pagesCache,
                        pageLoadingSet = pageLoadingSet,
                        pageErrors = pageErrors,
                        isLoading = quranLoading,
                        errorAr = quranError,
                        searchResults = searchResults,
                        searchLoading = searchLoading,
                        searchErrorAr = searchError,
                        favorites = favorites,
                        activeKhatma = activeKhatma,
                        onOpenSurah = viewModel::openSurah,
                        onJumpToPage = viewModel::jumpToPage,
                        onRequestPage = viewModel::loadPageContent,
                        onPageChanged = viewModel::onMushafPageChanged,
                        onRetryLoad = {
                            viewModel.loadPageContent(prefs.lastQuranPage)
                            viewModel.loadSurahContent(currentSurah)
                        },
                        onSearch = viewModel::searchQuran,
                        onChangeFontSize = viewModel::updateQuranFontSize,
                        onChangePaperTheme = viewModel::updateQuranPaperTheme,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onSaveKhatma = viewModel::saveKhatmaPlan,
                        onClearKhatma = viewModel::clearKhatmaPlan,
                        onOpenAudio = { navigateToRoute(AppSection.BROADCAST.route) },
                        onOpenSurahStories = { sNum ->
                            pendingStorySurah = sNum
                            navigateToRoute(ROUTE_SURAH_STORIES)
                        },
                        compareTafsirs = compareTafsirs,
                        compareTafsirLoading = compareTafsirLoading,
                        compareTafsirError = compareTafsirError,
                        onLoadComparativeTafsir = { s, a -> viewModel.loadComparativeTafsir(s, a) },
                        onClearComparativeTafsir = viewModel::clearComparativeTafsirState
                    )
                }

                composable(AppSection.WORSHIP.route) {
                    WorshipScreen(
                        todayWorship = todayWorship,
                        recentWorshipDays = recentWorshipDays,
                        selectedCityId = prefs.cityId,
                        onUpdateWorship = viewModel::updateTodayWorship,
                        onDeleteWorshipDay = viewModel::deleteWorshipDay,
                        onEnableRamadanReminder = {
                            viewModel.updateReminderType(ReminderType.RAMADAN, true, 3, 30)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppSection.ADHKAR.route) {
                    AdhkarDuaScreen(
                        favorites = favorites,
                        tasbihCounters = tasbihCounters,
                        duaAiState = duaAiState,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onIncrementTasbih = viewModel::incrementTasbih,
                        onResetTasbih = viewModel::resetTasbih,
                        onAddCustomTasbih = viewModel::addCustomTasbih,
                        onFindDua = viewModel::findDuasForNeed,
                        onFindMoreDuas = viewModel::findMoreDuas,
                        onSpeakText = { viewModel.ttsHelper.speak(it) }
                    )
                }

                composable(AppSection.ASK_SHEIKH.route) {
                    AskSheikhScreen(
                        messages = sheikhMessages,
                        aiState = sheikhAiState,
                        onSendQuestion = viewModel::askSheikh,
                        onClearChat = viewModel::clearSheikhChat,
                        favorites = favorites,
                        onToggleFavorite = viewModel::toggleFavorite
                    )
                }

                composable(AppSection.HADITH.route) {
                    HadithScreen(
                        favorites = favorites,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppSection.ENCYCLOPEDIA.route) {
                    EncyclopediaFullScreen(
                        favorites = favorites,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppSection.KNOWLEDGE.route) {
                    KnowledgeScreen(
                        favorites = favorites,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onSpeakText = { viewModel.ttsHelper.speak(it) },
                        onOpenQuiz = { navigateToRoute(ROUTE_QUIZ) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppSection.PRAYER_QIBLA.route) {
                    PrayerQiblaScreen(
                        selectedCityId = prefs.cityId,
                        prayerTimes = prayerTimes,
                        isLoading = prayerLoading,
                        errorAr = prayerError,
                        alertMode = prefs.prayerAlertMode,
                        prayerAlarms = prefs.prayerAlarms,
                        onSelectCity = viewModel::updateCity,
                        onChangeAlertMode = viewModel::updatePrayerAlertMode,
                        onUpdatePrayerAlarm = viewModel::updatePrayerAlarm,
                        onRefresh = { viewModel.refreshPrayerTimesManually() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppSection.OCCASIONS.route) {
                    OccasionsScreen(onBack = { navController.popBackStack() })
                }

                composable(AppSection.MISCONCEPTIONS.route) {
                    EncyclopediaFullScreen(
                        favorites = favorites,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onBack = { navController.popBackStack() },
                        initialBranch = "تصحيح المفاهيم"
                    )
                }

                composable(AppSection.STORIES.route) {
                    // Temporarily closed per user request; StoriesFullScreen & ProphetsAndCompanionsData remain preserved in the project.
                    SectionTemporarilyClosedScreen(
                        sectionTitleAr = AppSection.STORIES.titleAr,
                        onBackToHome = { navigateToRoute(AppSection.HOME.route) }
                    )
                }

                composable(AppSection.LIBRARY.route) {
                    LibraryScreen(
                        favorites = favorites,
                        bookmarks = libraryBookmarks,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onSaveBookmark = viewModel::saveLibraryBookmark,
                        onDownloadBookPack = { book ->
                            val text = "${book.titleAr}\n${book.authorAr}\n${book.licenseNoteAr}\n\n" +
                                book.chapters.joinToString("\n\n") { "## ${it.first}\n${it.second}" }
                            viewModel.downloadTextPack("book_${book.id}", book.titleAr, book.categoryAr, text)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppSection.BROADCAST.route) {
                    AudioBroadcastScreen(
                        reciters = reciters,
                        radios = radios,
                        loading = audioDirLoading,
                        errorAr = audioDirError,
                        downloads = downloads,
                        downloadingKey = downloadingKey,
                        downloadFeedback = downloadFeedback,
                        audioState = audioState,
                        initialTab = 0,
                        onLoadDirectory = viewModel::loadAudioDirectory,
                        onPlaySurah = viewModel::playSurahRecitation,
                        onPlayRadio = viewModel::playRadioStation,
                        onStopAudio = { viewModel.audioManager.stopAndDismiss() },
                        onDownloadSurah = viewModel::downloadSurah,
                        onTogglePlay = { viewModel.audioManager.togglePlayPause() },
                        onSeekTo = { viewModel.audioManager.seekTo(it) },
                        onSeekBy = { viewModel.audioManager.seekBy(it) },
                        onToggleRepeat = { viewModel.audioManager.toggleRepeat() },
                        onPrev = { viewModel.playPreviousSurahIfAvailable() },
                        onNext = { viewModel.playNextSurahIfAvailable() },
                        volume = prefs.audioVolume,
                        onVolumeChange = viewModel::updateAudioVolume,
                        clarityEnabled = prefs.audioClarityEnabled,
                        warmthEnabled = prefs.audioWarmthEnabled,
                        softReverbEnabled = prefs.audioSoftReverbEnabled,
                        onUpdateAudioEffects = viewModel::updateAudioEnhancements,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_LIVE_RADIO) {
                    AudioBroadcastScreen(
                        reciters = reciters,
                        radios = radios,
                        loading = audioDirLoading,
                        errorAr = audioDirError,
                        downloads = downloads,
                        downloadingKey = downloadingKey,
                        downloadFeedback = downloadFeedback,
                        audioState = audioState,
                        initialTab = 1,
                        onLoadDirectory = viewModel::loadAudioDirectory,
                        onPlaySurah = viewModel::playSurahRecitation,
                        onPlayRadio = viewModel::playRadioStation,
                        onStopAudio = { viewModel.audioManager.stopAndDismiss() },
                        onDownloadSurah = viewModel::downloadSurah,
                        onTogglePlay = { viewModel.audioManager.togglePlayPause() },
                        onSeekTo = { viewModel.audioManager.seekTo(it) },
                        onSeekBy = { viewModel.audioManager.seekBy(it) },
                        onToggleRepeat = { viewModel.audioManager.toggleRepeat() },
                        onPrev = { viewModel.playPreviousSurahIfAvailable() },
                        onNext = { viewModel.playNextSurahIfAvailable() },
                        volume = prefs.audioVolume,
                        onVolumeChange = viewModel::updateAudioVolume,
                        clarityEnabled = prefs.audioClarityEnabled,
                        warmthEnabled = prefs.audioWarmthEnabled,
                        softReverbEnabled = prefs.audioSoftReverbEnabled,
                        onUpdateAudioEffects = viewModel::updateAudioEnhancements,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_MAQAMAT) {
                    AudioBroadcastScreen(
                        reciters = reciters,
                        radios = radios,
                        loading = audioDirLoading,
                        errorAr = audioDirError,
                        downloads = downloads,
                        downloadingKey = downloadingKey,
                        downloadFeedback = downloadFeedback,
                        audioState = audioState,
                        initialTab = 2,
                        onLoadDirectory = viewModel::loadAudioDirectory,
                        onPlaySurah = viewModel::playSurahRecitation,
                        onPlayRadio = viewModel::playRadioStation,
                        onStopAudio = { viewModel.audioManager.stopAndDismiss() },
                        onDownloadSurah = viewModel::downloadSurah,
                        onTogglePlay = { viewModel.audioManager.togglePlayPause() },
                        onSeekTo = { viewModel.audioManager.seekTo(it) },
                        onSeekBy = { viewModel.audioManager.seekBy(it) },
                        onToggleRepeat = { viewModel.audioManager.toggleRepeat() },
                        onPrev = { viewModel.playPreviousSurahIfAvailable() },
                        onNext = { viewModel.playNextSurahIfAvailable() },
                        volume = prefs.audioVolume,
                        onVolumeChange = viewModel::updateAudioVolume,
                        clarityEnabled = prefs.audioClarityEnabled,
                        warmthEnabled = prefs.audioWarmthEnabled,
                        softReverbEnabled = prefs.audioSoftReverbEnabled,
                        onUpdateAudioEffects = viewModel::updateAudioEnhancements,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppSection.SETTINGS.route) {
                    SettingsScreen(
                        prefs = prefs,
                        favorites = favorites,
                        cachedAyahCount = cachedAyahCount,
                        downloadsBytes = downloadsBytes,
                        packsBytes = packsBytes,
                        offlinePacks = offlinePacks,
                        storageFeedback = storageFeedback,
                        onUpdateName = viewModel::updateUserName,
                        onUpdateCity = viewModel::updateCity,
                        onUpdateTheme = viewModel::updateThemeMode,
                        onUpdateFontSize = viewModel::updateQuranFontSize,
                        onUpdateAudioVolume = viewModel::updateAudioVolume,
                        onUpdatePrayerAlertMode = viewModel::updatePrayerAlertMode,
                        onToggleReminder = { viewModel.setDailyReminder(it) },
                        onUpdateReminderType = viewModel::updateReminderType,
                        onUpdateStorageLimitMb = viewModel::updateStorageLimitMb,
                        onUpdateWifiOnly = viewModel::updateWifiOnly,
                        onDownloadBuiltInPack = viewModel::downloadBuiltInContentPack,
                        onDeleteOfflinePack = viewModel::deleteOfflinePack,
                        onRemoveFavorite = viewModel::removeFavorite,
                        onClearQuranCache = viewModel::clearQuranCache,
                        onClearDownloads = viewModel::clearDownloadedAudio,
                        onWipeAllLocalData = viewModel::wipeAllLocalData,
                        onReplayTour = { viewModel.startGuidedTour() },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        // Real Spotlight Interactive 9-step Guided Tour overlay above live app screens
        activeTourStep?.let { stepIdx ->
            GuidedTourOverlay(
                stepIndex = stepIdx,
                targetRects = tourTargets,
                onNext = {
                    if (stepIdx >= rafeeqGuidedTourSteps.lastIndex) {
                        viewModel.setTourStep(null)
                        navigateToRoute(AppSection.HOME.route)
                    } else {
                        viewModel.setTourStep(stepIdx + 1)
                    }
                },
                onPrev = {
                    if (stepIdx > 0) viewModel.setTourStep(stepIdx - 1)
                },
                onSkip = {
                    viewModel.setTourStep(null)
                    navigateToRoute(AppSection.HOME.route)
                }
            )
        }
    }
}
