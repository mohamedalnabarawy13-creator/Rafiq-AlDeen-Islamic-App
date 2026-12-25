package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.absoluteValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.FavoriteEntity
import com.example.data.local.KhatmaPlanEntity
import com.example.data.local.UserPrefsState
import com.example.domain.QuranAyahDisplay
import com.example.domain.QuranMetadata
import com.example.domain.QuranPaperTheme
import com.example.ui.components.EmptyPlaceholderCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.IslamicStarDivider
import com.example.ui.components.MushafAyahMarker
import com.example.ui.components.MushafFooterPill
import com.example.ui.components.MushafPageSideFrame
import com.example.ui.components.MushafSurahBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.ShareCardDialog
import com.example.ui.components.ShareCardRequest
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold600
import com.example.ui.theme.QuranCreamBg
import com.example.ui.theme.QuranCreamInk
import com.example.ui.theme.QuranNightBg
import com.example.ui.theme.QuranNightInk
import com.example.ui.theme.QuranNightOrnament
import com.example.ui.theme.QuranWhiteBg
import com.example.ui.theme.QuranWhiteInk
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    prefs: UserPrefsState,
    currentSurahNumber: Int,
    surahAyahs: List<QuranAyahDisplay>,
    pagesCache: Map<Int, List<QuranAyahDisplay>> = emptyMap(),
    pageLoadingSet: Set<Int> = emptySet(),
    pageErrors: Map<Int, String> = emptyMap(),
    isLoading: Boolean,
    errorAr: String?,
    searchResults: List<QuranAyahDisplay>,
    searchLoading: Boolean,
    searchErrorAr: String?,
    favorites: List<FavoriteEntity>,
    activeKhatma: KhatmaPlanEntity?,
    onOpenSurah: (Int) -> Unit,
    onJumpToPage: (Int) -> Unit,
    onRequestPage: (Int) -> Unit = {},
    onPageChanged: (Int) -> Unit = {},
    onRetryLoad: () -> Unit,
    onSearch: (String) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onChangePaperTheme: (QuranPaperTheme) -> Unit,
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit,
    onSaveKhatma: (String, Int, Int, String, Int) -> Unit,
    onClearKhatma: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenSurahStories: (Int) -> Unit = {},
    compareTafsirs: Map<String, String> = emptyMap(),
    compareTafsirLoading: Boolean = false,
    compareTafsirError: String? = null,
    onLoadComparativeTafsir: (surahNumber: Int, numberInSurah: Int) -> Unit = { _, _ -> },
    onClearComparativeTafsir: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = 604-page Mushaf, 1 = Index, 2 = Search, 3 = Khatma
    var indexTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var pageInput by remember { mutableStateOf("") }
    var selectedAyahForTafsir by remember { mutableStateOf<QuranAyahDisplay?>(null) }
    var showKhatmaDialog by remember { mutableStateOf(false) }
    var shareCardRequest by remember { mutableStateOf<ShareCardRequest?>(null) }
    var showReaderControls by remember { mutableStateOf(false) }

    val initialPageIndex = remember { (prefs.lastQuranPage - 1).coerceIn(0, QuranMetadata.TOTAL_PAGES - 1) }
    val pagerState = rememberPagerState(
        initialPage = initialPageIndex,
        pageCount = { QuranMetadata.TOTAL_PAGES }
    )
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage + 1 }
            .distinctUntilChanged()
            .collect { page ->
                onPageChanged(page)
                onRequestPage(page)
                if (page > 1) onRequestPage(page - 1)
                if (page < QuranMetadata.TOTAL_PAGES) onRequestPage(page + 1)
            }
    }

    // Keep pager synchronized if parent changes lastQuranPage via external search/home jump
    LaunchedEffect(prefs.lastQuranPage) {
        val target = (prefs.lastQuranPage - 1).coerceIn(0, QuranMetadata.TOTAL_PAGES - 1)
        if (pagerState.currentPage != target && modeIndex != 0) {
            pagerState.scrollToPage(target)
        }
    }

    val activePage = pagerState.currentPage + 1
    val activeSurah = remember(activePage) { QuranMetadata.surahByPage(activePage) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (modeIndex == 0 && prefs.quranPaperTheme == QuranPaperTheme.NIGHT) QuranNightBg else MaterialTheme.colorScheme.background)
    ) {
        // Hide noisy chrome in pure Mushaf reading mode only when user toggles controls closed
        if (modeIndex != 0 || showReaderControls) {
            SectionHeaderRow(
                titleAr = "القرآن الكريم",
                subtitleAr = "المصحف الشريف • ٦٠٤ صفحات • رسم عثماني وتفسير مقارن",
                onBack = onBack,
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onOpenSurahStories(activeSurah.number) },
                            modifier = Modifier.testTag("quran_open_surah_stories_button")
                        ) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = "قصص السور", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(
                            onClick = onOpenAudio,
                            modifier = Modifier.testTag("quran_open_audio_button")
                        ) {
                            Icon(Icons.Rounded.Headphones, contentDescription = "الاستماع للتلاوات", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )

            TabRow(selectedTabIndex = modeIndex) {
                listOf("المصحف", "الفهرس", "بحث", "الختمة").forEachIndexed { idx, label ->
                    Tab(
                        selected = modeIndex == idx,
                        onClick = { modeIndex = idx },
                        text = { Text(label, style = MaterialTheme.typography.labelLarge) }
                    )
                }
            }
        }

        when (modeIndex) {
            0 -> {
                val (paperBg, paperInk, ornamentColor) = when (prefs.quranPaperTheme) {
                    QuranPaperTheme.NIGHT -> Triple(QuranNightBg, QuranNightInk, QuranNightOrnament)
                    QuranPaperTheme.CREAM -> Triple(QuranCreamBg, QuranCreamInk, Gold600)
                    QuranPaperTheme.WHITE -> Triple(QuranWhiteBg, QuranWhiteInk, Gold600)
                }

                Box(modifier = Modifier.fillMaxSize().background(paperBg)) {
                    // RTL 604-Page Horizontal Mushaf Pager (book-style page turn transform)
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize().testTag("mushaf_horizontal_pager")
                    ) { pageIdx ->
                        val pageNumber = pageIdx + 1
                        val pageAyahs = pagesCache[pageNumber]
                            ?: surahAyahs.filter { it.page == pageNumber }
                        val pageLoading = pageNumber in pageLoadingSet || (isLoading && pageAyahs.isEmpty())
                        val pageErr = pageErrors[pageNumber] ?: if (pageAyahs.isEmpty()) errorAr else null
                        val pageOffset = ((pagerState.currentPage - pageIdx) + pagerState.currentPageOffsetFraction)
                        val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)

                        LaunchedEffect(pageNumber) {
                            onRequestPage(pageNumber)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    cameraDistance = 14f * density
                                    rotationY = (-pageOffset * 18f).coerceIn(-22f, 22f)
                                    val scale = 1f - (absOffset * 0.045f)
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = 1f - (absOffset * 0.28f)
                                }
                        ) {
                            MushafPageCanvas(
                                pageNumber = pageNumber,
                                ayahs = pageAyahs,
                                isLoading = pageLoading,
                                errorAr = pageErr,
                                fontSizeSp = prefs.quranFontSizeSp,
                                paperBg = paperBg,
                                paperInk = paperInk,
                                ornamentColor = ornamentColor,
                                onRetry = {
                                    onRequestPage(pageNumber)
                                    onRetryLoad()
                                },
                                onZoomFontSize = { delta ->
                                    val next = (prefs.quranFontSizeSp + delta).coerceIn(18f, 34f)
                                    onChangeFontSize(next)
                                },
                                onToggleControls = { showReaderControls = !showReaderControls },
                                onTapAyah = { ayah ->
                                    selectedAyahForTafsir = ayah
                                }
                            )
                        }
                    }

                    // Compact floating pill bar at bottom-right to jump to controls/index without cluttering the Ayah canvas
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !showReaderControls,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { onOpenSurahStories(activeSurah.number) },
                                shape = CircleShape,
                                color = paperBg.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .border(0.8.dp, ornamentColor.copy(alpha = 0.35f), CircleShape)
                                    .testTag("mushaf_quick_stories_button")
                            ) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoStories,
                                        contentDescription = "قصة السورة",
                                        tint = paperInk.copy(alpha = 0.78f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { showReaderControls = true },
                                shape = CircleShape,
                                color = paperBg.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .border(0.8.dp, ornamentColor.copy(alpha = 0.35f), CircleShape)
                                    .testTag("mushaf_show_controls_button")
                            ) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Tune,
                                        contentDescription = "إظهار أدوات القراءة والفهرس",
                                        tint = paperInk.copy(alpha = 0.78f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Reader Controls Overlay Strip when expanded
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showReaderControls,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            shadowElevation = 6.dp,
                            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(onClick = { onChangeFontSize(prefs.quranFontSizeSp - 2f) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط")
                                }
                                Text(
                                    "${QuranMetadata.toArabicDigits(prefs.quranFontSizeSp.toInt())}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                IconButton(onClick = { onChangeFontSize(prefs.quranFontSizeSp + 2f) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط")
                                }
                                Spacer(Modifier.weight(1f))
                                QuranPaperTheme.entries.forEach { t ->
                                    val selected = prefs.quranPaperTheme == t
                                    val swatch = when (t) {
                                        QuranPaperTheme.NIGHT -> QuranNightBg
                                        QuranPaperTheme.CREAM -> QuranCreamBg
                                        QuranPaperTheme.WHITE -> QuranWhiteBg
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clickable { onChangePaperTheme(t) }
                                            .testTag("mushaf_theme_${t.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(swatch)
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) Gold600 else Color.Gray.copy(alpha = 0.45f),
                                                    shape = CircleShape
                                                )
                                        )
                                    }
                                }
                                TextButton(onClick = { showReaderControls = false }) {
                                    Text("إخفاء")
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Quick jump bar + Surah Stories link
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = pageInput,
                            onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) pageInput = it },
                            label = { Text("انتقال إلى صفحة (1-604)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Button(
                            onClick = {
                                val p = pageInput.toIntOrNull()
                                if (p != null && p in 1..QuranMetadata.TOTAL_PAGES) {
                                    onJumpToPage(p)
                                    modeIndex = 0
                                    showReaderControls = false
                                    scope.launch { pagerState.scrollToPage(p - 1) }
                                }
                            },
                            modifier = Modifier.height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("انتقال")
                        }
                    }

                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("السور (١١٤)", "الأجزاء (٣٠)", "الأحزاب (٦٠)").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = indexTab == idx,
                                onClick = { indexTab = idx },
                                label = { Text(label) }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onOpenSurahStories(activeSurah.number) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("index_open_surah_stories_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("قصص سور القرآن الكريم كاملة (١١٤ سورة — قراءة واستماع)")
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (indexTab) {
                            0 -> items(QuranMetadata.surahs, key = { it.number }) { s ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                        .clickable {
                                            onOpenSurah(s.number)
                                            onJumpToPage(s.startPage)
                                            modeIndex = 0
                                            showReaderControls = false
                                            scope.launch { pagerState.scrollToPage((s.startPage - 1).coerceIn(0, 603)) }
                                        }
                                        .testTag("surah_item_${s.number}"),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = QuranMetadata.toArabicDigits(s.number),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("سورة ${s.nameAr}", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${if (s.isMeccan) "مكية" else "مدنية"} • ${QuranMetadata.toArabicDigits(s.ayahCount)} آية • صفحة ${QuranMetadata.toArabicDigits(s.startPage)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onOpenSurahStories(s.number) }) {
                                            Icon(
                                                Icons.Rounded.AutoStories,
                                                contentDescription = "قصة سورة ${s.nameAr}",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            "جزء ${QuranMetadata.toArabicDigits(s.startJuz)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            1 -> items(QuranMetadata.juzList, key = { it.number }) { juz ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                        .clickable {
                                            onJumpToPage(juz.startPage)
                                            modeIndex = 0
                                            showReaderControls = false
                                            scope.launch { pagerState.scrollToPage((juz.startPage - 1).coerceIn(0, 603)) }
                                        },
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(juz.titleAr, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        Text(
                                            "يبدأ من ${QuranMetadata.surahByNumber(juz.startSurahNumber).nameAr} • ص ${QuranMetadata.toArabicDigits(juz.startPage)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            else -> items((1..60).toList(), key = { it }) { hizb ->
                                val page = QuranMetadata.hizbStartPage(hizb)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                        .clickable {
                                            onJumpToPage(page)
                                            modeIndex = 0
                                            showReaderControls = false
                                            scope.launch { pagerState.scrollToPage((page - 1).coerceIn(0, 603)) }
                                        },
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("الحزب ${QuranMetadata.toArabicDigits(hizb)}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        Text("صفحة ${QuranMetadata.toArabicDigits(page)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("ابحث في السور والآيات") },
                            placeholder = { Text("مثال: الصبر أو الفاتحة") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("quran_search_input")
                        )
                        Button(
                            onClick = { onSearch(searchQuery) },
                            modifier = Modifier.height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("بحث")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (searchLoading) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    searchErrorAr?.let { ErrorBanner(messageAr = it, onRetry = { onSearch(searchQuery) }) }
                    val surahMatches = remember(searchQuery) {
                        if (searchQuery.trim().isEmpty()) emptyList()
                        else QuranMetadata.surahs.filter { it.nameAr.contains(searchQuery.trim()) }
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(surahMatches, key = { "sm_${it.number}" }) { s ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onJumpToPage(s.startPage)
                                        modeIndex = 0
                                        showReaderControls = false
                                        scope.launch { pagerState.scrollToPage((s.startPage - 1).coerceIn(0, 603)) }
                                    }
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    "سورة ${s.nameAr} (${QuranMetadata.toArabicDigits(s.ayahCount)} آية • ص ${QuranMetadata.toArabicDigits(s.startPage)})",
                                    modifier = Modifier.padding(14.dp),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                        items(searchResults, key = { "sr_${it.globalNumber}_${it.numberInSurah}" }) { res ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val p = if (res.page in 1..604) res.page else QuranMetadata.surahByNumber(res.surahNumber).startPage
                                        onJumpToPage(p)
                                        modeIndex = 0
                                        showReaderControls = false
                                        scope.launch { pagerState.scrollToPage((p - 1).coerceIn(0, 603)) }
                                    }
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        "${res.surahNameAr} • آية ${QuranMetadata.toArabicDigits(res.numberInSurah)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(res.textUthmani, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_quran_banner),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Emerald950.copy(alpha = 0.85f))))
                        )
                        Text(
                            text = "خطط ختمة القرآن الكريم",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Gold400,
                            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                        )
                    }

                    if (activeKhatma == null) {
                        EmptyPlaceholderCard(
                            titleAr = "لا توجد خطة ختمة نشطة بعد",
                            messageAr = "أنشئ خطتك اليومية المناسبة (١٥ أو ٣٠ أو ٦٠ يومًا) وسيتابع التطبيق صفحتك الحالية تلقائيًا.",
                            actionLabelAr = "إنشاء خطة ختمة جديدة",
                            onAction = { showKhatmaDialog = true }
                        )
                    } else {
                        val dailyPages = (QuranMetadata.TOTAL_PAGES / activeKhatma.targetDays.coerceAtLeast(1)).coerceAtLeast(1)
                        val weeklyPages = dailyPages * 7
                        val unitLabel = when (activeKhatma.unitMode) {
                            "juz" -> "تقسيم بالأجزاء (نحو ${String.format(java.util.Locale.US, "%.1f", 30.0 / activeKhatma.targetDays.coerceAtLeast(1))} جزء/يوم)"
                            "hizb" -> "تقسيم بالأحزاب (نحو ${String.format(java.util.Locale.US, "%.1f", 60.0 / activeKhatma.targetDays.coerceAtLeast(1))} حزب/يوم)"
                            else -> "تقسيم بالصفحات ($dailyPages صفحة/يوم)"
                        }
                        val progress = (activeKhatma.currentPage.toFloat() / QuranMetadata.TOTAL_PAGES.toFloat()).coerceIn(0f, 1f)
                        Surface(
                            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(activeKhatma.titleAr, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "المدة: ${activeKhatma.targetDays} يومًا • $unitLabel\nالتوزيع الأسبوعي: ~$weeklyPages صفحة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Text(
                                    "وصلت إلى الصفحة ${activeKhatma.currentPage} من ${QuranMetadata.TOTAL_PAGES} (${(progress * 100).toInt()}%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val next = (activeKhatma.currentPage + dailyPages).coerceAtMost(604)
                                            onSaveKhatma(activeKhatma.titleAr, activeKhatma.targetDays, next, activeKhatma.unitMode, dailyPages)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("إنجاز ورد اليوم")
                                    }
                                    OutlinedButton(onClick = { showKhatmaDialog = true }) {
                                        Text("تعديل")
                                    }
                                    OutlinedButton(onClick = onClearKhatma) {
                                        Text("إنهاء")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Comparative Multi-Source Tafsir Bottom Sheet
    selectedAyahForTafsir?.let { ayah ->
        val favKey = "ayah:${ayah.surahNumber}:${ayah.numberInSurah}"
        val isFav = favorites.any { it.key == favKey }
        val tafsirEditions = remember {
            listOf(
                Triple("ar.muyassar", "الميسّر", "التفسير الميسّر — مجمع الملك فهد لطباعة المصحف الشريف"),
                Triple("ar.jalalayn", "الجلالين", "تفسير الجلالين — جلال الدين المحلي والسيوطي"),
                Triple("ar.qurtubi", "القرطبي", "الجامع لأحكام القرآن — الإمام القرطبي"),
                Triple("ar.baghawi", "البغوي", "معالم التنزيل — الإمام البغوي")
            )
        }
        var selectedEdition by remember(ayah.globalNumber) { mutableStateOf("ar.muyassar") }

        ModalBottomSheet(
            onDismissRequest = {
                selectedAyahForTafsir = null
                onClearComparativeTafsir()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "سورة ${ayah.surahNameAr} • الآية ${QuranMetadata.toArabicDigits(ayah.numberInSurah)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onOpenSurahStories(ayah.surahNumber) }) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = "قصة السورة")
                    }
                    IconButton(onClick = {
                        onToggleFavorite(favKey, "آية", "سورة ${ayah.surahNameAr} (${ayah.numberInSurah})", ayah.textUthmani, "القرآن الكريم")
                    }) {
                        Icon(if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ الآية")
                    }
                    IconButton(onClick = {
                        shareCardRequest = ShareCardRequest(
                            badgeAr = "آية كريمة • سورة ${ayah.surahNameAr}",
                            mainTextAr = "﴿${ayah.textUthmani}﴾",
                            sourceAr = "سورة ${ayah.surahNameAr} • الآية ${ayah.numberInSurah}"
                        )
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "بطاقة مشاركة")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "النص القرآني بالرسم العثماني (AlQuran Cloud — quran-uthmani)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "﴿${ayah.textUthmani}﴾",
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 38.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                IslamicStarDivider(color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))

                Text(
                    "مقارنة التفاسير الموثوقة (مفصولة عن النص القرآني)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tafsirEditions, key = { it.first }) { (editionId, shortLabel, _) ->
                        FilterChip(
                            selected = selectedEdition == editionId,
                            onClick = {
                                selectedEdition = editionId
                                if (editionId != "ar.muyassar" && editionId !in compareTafsirs) {
                                    onLoadComparativeTafsir(ayah.surahNumber, ayah.numberInSurah)
                                }
                            },
                            label = { Text(shortLabel) }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                val activeMeta = tafsirEditions.first { it.first == selectedEdition }
                val activeText = if (selectedEdition == "ar.muyassar") {
                    ayah.tafsirMuyassar
                } else {
                    compareTafsirs[selectedEdition]
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = activeMeta.third,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (selectedEdition != "ar.muyassar" && compareTafsirLoading && activeText.isNullOrBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("جارٍ جلب تفسير ${activeMeta.second} من AlQuran Cloud...", style = MaterialTheme.typography.bodySmall)
                            }
                        } else if (!activeText.isNullOrBlank()) {
                            Text(
                                text = activeText,
                                style = MaterialTheme.typography.bodyLarge,
                                lineHeight = 28.sp
                            )
                        } else {
                            Text(
                                text = if (selectedEdition == "ar.muyassar")
                                    "التفسير الميسّر غير متوفر دون اتصال لهذه الآية حاليًا. أعد التحميل أثناء الاتصال بالإنترنت."
                                else
                                    "اضغط لتحميل التفاسير المقارنة لهذه السورة وحفظها محليًا للقراءة دون إنترنت.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                compareTafsirError?.let { err ->
                    Spacer(Modifier.height(8.dp))
                    ErrorBanner(messageAr = err, onRetry = {
                        onLoadComparativeTafsir(ayah.surahNumber, ayah.numberInSurah)
                    })
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onLoadComparativeTafsir(ayah.surahNumber, ayah.numberInSurah) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (compareTafsirs.size >= 3) "تحديث التفاسير المقارنة (محفوظة محليًا)" else "تحميل جميع التفاسير المقارنة وحفظها")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showKhatmaDialog) {
        var days by remember { mutableIntStateOf(activeKhatma?.targetDays ?: 30) }
        var unitMode by remember { mutableStateOf(activeKhatma?.unitMode ?: "pages") }
        AlertDialog(
            onDismissRequest = { showKhatmaDialog = false },
            title = { Text(if (activeKhatma == null) "إنشاء خطة ختمة" else "تعديل خطة الختمة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("اختر المدة المناسبة لختم المصحف كاملًا (٦٠٤ صفحات):", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 60, 90).forEach { opt ->
                            FilterChip(
                                selected = days == opt,
                                onClick = { days = opt },
                                label = { Text("$opt يومًا") }
                            )
                        }
                    }
                    Text("طريقة التقسيم:", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = unitMode == "pages", onClick = { unitMode = "pages" }, label = { Text("صفحات") })
                        FilterChip(selected = unitMode == "juz", onClick = { unitMode = "juz" }, label = { Text("أجزاء") })
                        FilterChip(selected = unitMode == "hizb", onClick = { unitMode = "hizb" }, label = { Text("أحزاب") })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val daily = (QuranMetadata.TOTAL_PAGES / days.coerceAtLeast(1)).coerceAtLeast(1)
                    onSaveKhatma("ختمة في $days يومًا", days, activeKhatma?.currentPage ?: 1, unitMode, daily)
                    showKhatmaDialog = false
                }) { Text("حفظ الخطة") }
            },
            dismissButton = {
                TextButton(onClick = { showKhatmaDialog = false }) { Text("إلغاء") }
            }
        )
    }

    shareCardRequest?.let { req ->
        ShareCardDialog(request = req, onDismiss = { shareCardRequest = null })
    }
}

/**
 * Single authentic Madinah Mushaf page modeled cleanly after the attached Ayah dark screenshot:
 * - Minimal header: Juz title (start/right in RTL) & Surah name (end/left in RTL)
 * - Ornate horizontal Surah banner + Bismillah wherever a Surah starts
 * - Flowing justified Uthmani lines with inline ornate circular ayah-end rosettes
 * - Soft translucent tap highlight (no blue/gray Android flash) opening comparative Tafsir sheet
 * - Bottom ornate pill: [ page | ١/٤ الحزب X ]
 */
@Composable
private fun MushafPageCanvas(
    pageNumber: Int,
    ayahs: List<QuranAyahDisplay>,
    isLoading: Boolean,
    errorAr: String?,
    fontSizeSp: Float,
    paperBg: Color,
    paperInk: Color,
    ornamentColor: Color,
    onRetry: () -> Unit,
    onZoomFontSize: (Float) -> Unit,
    onToggleControls: () -> Unit,
    onTapAyah: (QuranAyahDisplay) -> Unit
) {
    val juzNumber = ayahs.firstOrNull()?.juz ?: QuranMetadata.juzByPage(pageNumber)
    val juzTitle = remember(juzNumber) { QuranMetadata.juzNameByNumber(juzNumber) }
    val headerSurahName = ayahs.lastOrNull()?.surahNameAr
        ?: QuranMetadata.surahByPage(pageNumber).nameAr
    val hizbQuarter = ayahs.lastOrNull()?.hizbQuarter ?: (((pageNumber - 1) * 240) / 604 + 1)
    val isCenteredOpeningPage = pageNumber == 1 || pageNumber == 2

    val segments = remember(ayahs) {
        val out = mutableListOf<List<QuranAyahDisplay>>()
        for (a in ayahs) {
            if (out.isEmpty() || out.last().first().surahNumber != a.surahNumber) {
                out.add(mutableListOf(a))
            } else {
                (out.last() as MutableList<QuranAyahDisplay>).add(a)
            }
        }
        out.toList()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(paperBg)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onToggleControls() })
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoom, _ ->
                    if (zoom > 1.03f) onZoomFontSize(0.8f)
                    else if (zoom < 0.97f) onZoomFontSize(-0.8f)
                }
            }
    ) {
        // Double antique-gold vertical side borders matching the attached Al-Fatihah reference
        MushafPageSideFrame(accentColor = ornamentColor)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            // Minimal Mushaf Header (Right in RTL: الجزء ... | Left in RTL: Surah Name)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = juzTitle,
                    fontFamily = AmiriFontFamily,
                    fontSize = 13.5.sp,
                    color = ornamentColor.copy(alpha = 0.85f),
                    maxLines = 1
                )
                Text(
                    text = headerSurahName,
                    fontFamily = AmiriFontFamily,
                    fontSize = 13.5.sp,
                    color = ornamentColor.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }

            // Scrollable page body with authentic centered opening for Al-Fatihah & Al-Baqarah start
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = if (isCenteredOpeningPage) Arrangement.Center else Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when {
                    isLoading && ayahs.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 80.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = ornamentColor)
                            Text(
                                text = "جارٍ تحميل صفحة ${QuranMetadata.toArabicDigits(pageNumber)}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = paperInk.copy(alpha = 0.72f)
                            )
                        }
                    }
                    errorAr != null && ayahs.isEmpty() -> {
                        Box(modifier = Modifier.padding(vertical = 24.dp)) {
                            ErrorBanner(messageAr = errorAr, onRetry = onRetry)
                        }
                    }
                    else -> {
                        segments.forEachIndexed { idx, segAyahs ->
                            val firstAyah = segAyahs.first()
                            val startsSurah = firstAyah.numberInSurah == 1
                            if (startsSurah) {
                                if (idx > 0) Spacer(Modifier.height(14.dp))
                                MushafSurahBanner(
                                    surahNameAr = firstAyah.surahNameAr,
                                    inkColor = paperInk,
                                    accentColor = ornamentColor
                                )
                                Spacer(Modifier.height(if (isCenteredOpeningPage) 18.dp else 6.dp))
                                if (firstAyah.surahNumber != 1 && firstAyah.surahNumber != 9) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = (fontSizeSp + 2f).sp,
                                        color = paperInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp, bottom = 8.dp)
                                    )
                                }
                            }

                            FlowingMushafSegmentText(
                                ayahs = segAyahs,
                                fontSizeSp = if (isCenteredOpeningPage) (fontSizeSp + 3f).coerceAtMost(36f) else fontSizeSp,
                                paperInk = paperInk,
                                ornamentColor = ornamentColor,
                                centered = isCenteredOpeningPage,
                                onTapAyah = onTapAyah
                            )
                        }
                    }
                }
            }

            // Clean Footer Bar (page number & Hizb quarter)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                MushafFooterPill(
                    hizbQuarter = hizbQuarter,
                    pageNumber = pageNumber,
                    inkColor = paperInk,
                    accentColor = ornamentColor
                )
            }
        }
    }
}

@Composable
private fun FlowingMushafSegmentText(
    ayahs: List<QuranAyahDisplay>,
    fontSizeSp: Float,
    paperInk: Color,
    ornamentColor: Color,
    centered: Boolean,
    onTapAyah: (QuranAyahDisplay) -> Unit
) {
    var textLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

    val annotated = remember(ayahs, paperInk) {
        buildAnnotatedString {
            ayahs.forEachIndexed { idx, ayah ->
                val start = length
                val cleanText = stripLeadingBismillahIfNeeded(ayah)
                append(cleanText)
                append(" ")
                appendInlineContent("ayah_${ayah.globalNumber}", "﴿${QuranMetadata.toArabicDigits(ayah.numberInSurah)}﴾")
                if (idx < ayahs.lastIndex) append(" ")
                val end = length
                addStringAnnotation(
                    tag = "ayah",
                    annotation = ayah.globalNumber.toString(),
                    start = start,
                    end = end
                )
            }
        }
    }

    val markerSizeSp = (fontSizeSp * 1.15f).coerceIn(24f, 38f)
    val inlineContent = remember(ayahs, paperInk, ornamentColor, markerSizeSp) {
        ayahs.associate { ayah ->
            "ayah_${ayah.globalNumber}" to InlineTextContent(
                placeholder = Placeholder(
                    width = markerSizeSp.sp,
                    height = markerSizeSp.sp,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                MushafAyahMarker(
                    ayahNumber = ayah.numberInSurah,
                    inkColor = paperInk,
                    accentColor = ornamentColor,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    Text(
        text = annotated,
        inlineContent = inlineContent,
        fontFamily = AmiriFontFamily,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * if (centered) 2.15f else 1.95f).sp,
        color = paperInk,
        textAlign = if (centered) TextAlign.Center else TextAlign.Justify,
        onTextLayout = { textLayout = it },
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(ayahs) {
                detectTapGestures { offset ->
                    val layout = textLayout ?: return@detectTapGestures
                    val pos = layout.getOffsetForPosition(offset)
                    val match = annotated.getStringAnnotations(tag = "ayah", start = pos, end = pos)
                        .firstOrNull()
                        ?.item
                        ?.toIntOrNull()
                    if (match != null) {
                        ayahs.firstOrNull { it.globalNumber == match }?.let(onTapAyah)
                    }
                }
            }
    )
}

/**
 * api.alquran.cloud prefixes ayah 1 of surahs (except 1 & 9) with Bismillah inside textUthmani.
 * Since we render Bismillah centered under the ornate Surah banner, strip the duplicated prefix cleanly.
 */
private fun stripLeadingBismillahIfNeeded(ayah: QuranAyahDisplay): String {
    if (ayah.numberInSurah != 1 || ayah.surahNumber == 1 || ayah.surahNumber == 9) return ayah.textUthmani
    val candidates = listOf(
        "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
        "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ"
    )
    val trimmed = ayah.textUthmani.trimStart()
    for (prefix in candidates) {
        if (trimmed.startsWith(prefix)) {
            return trimmed.removePrefix(prefix).trimStart()
        }
    }
    return ayah.textUthmani
}
