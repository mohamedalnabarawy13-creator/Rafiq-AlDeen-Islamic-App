package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.components.MiniAudioPlayerBar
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
import com.example.ui.screens.SectionsHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoriesFullScreen
import com.example.ui.screens.WorshipScreen
import com.example.ui.theme.RafeeqTheme
import com.example.ui.viewmodel.RafeeqViewModel

private const val ROUTE_SECTIONS_HUB = "sections_hub"
private const val ROUTE_GLOBAL_SEARCH = "global_search"
private const val ROUTE_QUIZ = "quiz"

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
                    if (!prefs.onboardingDone) {
                        OnboardingScreen(
                            onFinished = { name, cityId, enableReminder ->
                                viewModel.completeOnboarding(name, cityId)
                                if (enableReminder) viewModel.setDailyReminder(true)
                            }
                        )
                    } else {
                        RafeeqMainShell(viewModel)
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
    val cachedAyahCount by viewModel.cachedAyahCount.collectAsStateWithLifecycle()
    val downloadsBytes by viewModel.downloadsBytes.collectAsStateWithLifecycle()
    val packsBytes by viewModel.packsBytes.collectAsStateWithLifecycle()
    val offlinePacks by viewModel.offlinePacks.collectAsStateWithLifecycle()
    val storageFeedback by viewModel.storageFeedback.collectAsStateWithLifecycle()
    val libraryBookmarks by viewModel.libraryBookmarks.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val globalSearchResults by viewModel.globalSearchResults.collectAsStateWithLifecycle()

    fun navigateToRoute(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Column {
                if (currentRoute != AppSection.BROADCAST.route && audioState.titleAr.isNotBlank()) {
                    MiniAudioPlayerBar(
                        state = audioState,
                        onTogglePlay = { viewModel.audioManager.togglePlayPause() },
                        onOpenPlayer = { navigateToRoute(AppSection.BROADCAST.route) },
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
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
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
                    onOpenGlobalSearch = { navigateToRoute(ROUTE_GLOBAL_SEARCH) }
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
                        res.surahNumber?.let { viewModel.openSurah(it) }
                        navigateToRoute(res.targetSection.route)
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

            composable(AppSection.QURAN.route) {
                QuranScreen(
                    prefs = prefs,
                    currentSurahNumber = currentSurah,
                    surahAyahs = surahAyahs,
                    isLoading = quranLoading,
                    errorAr = quranError,
                    searchResults = searchResults,
                    searchLoading = searchLoading,
                    searchErrorAr = searchError,
                    favorites = favorites,
                    activeKhatma = activeKhatma,
                    onOpenSurah = viewModel::openSurah,
                    onJumpToPage = viewModel::jumpToPage,
                    onRetryLoad = { viewModel.loadSurahContent(currentSurah) },
                    onSearch = viewModel::searchQuran,
                    onChangeFontSize = viewModel::updateQuranFontSize,
                    onChangePaperTheme = viewModel::updateQuranPaperTheme,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onSaveKhatma = viewModel::saveKhatmaPlan,
                    onClearKhatma = viewModel::clearKhatmaPlan,
                    onOpenAudio = { navigateToRoute(AppSection.BROADCAST.route) },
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
                    onFindDua = viewModel::findDuasForNeed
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
                    onSelectCity = viewModel::updateCity,
                    onChangeAlertMode = viewModel::updatePrayerAlertMode,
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
                StoriesFullScreen(
                    favorites = favorites,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onBack = { navController.popBackStack() }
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
                    onLoadDirectory = viewModel::loadAudioDirectory,
                    onPlaySurah = viewModel::playSurahRecitation,
                    onPlayRadio = viewModel::playRadioStation,
                    onDownloadSurah = viewModel::downloadSurah,
                    onTogglePlay = { viewModel.audioManager.togglePlayPause() },
                    onSeekTo = { viewModel.audioManager.seekTo(it) },
                    onSeekBy = { viewModel.audioManager.seekBy(it) },
                    onToggleRepeat = { viewModel.audioManager.toggleRepeat() },
                    onPrev = { viewModel.playPreviousSurahIfAvailable() },
                    onNext = { viewModel.playNextSurahIfAvailable() },
                    volume = prefs.audioVolume,
                    onVolumeChange = viewModel::updateAudioVolume,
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
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
