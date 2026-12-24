package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.sharePlainText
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
import com.example.ui.theme.QuranWhiteBg
import com.example.ui.theme.QuranWhiteInk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    prefs: UserPrefsState,
    currentSurahNumber: Int,
    surahAyahs: List<QuranAyahDisplay>,
    isLoading: Boolean,
    errorAr: String?,
    searchResults: List<QuranAyahDisplay>,
    searchLoading: Boolean,
    searchErrorAr: String?,
    favorites: List<FavoriteEntity>,
    activeKhatma: KhatmaPlanEntity?,
    onOpenSurah: (Int) -> Unit,
    onJumpToPage: (Int) -> Unit,
    onRetryLoad: () -> Unit,
    onSearch: (String) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onChangePaperTheme: (QuranPaperTheme) -> Unit,
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit,
    onSaveKhatma: (String, Int, Int, String, Int) -> Unit,
    onClearKhatma: () -> Unit,
    onOpenAudio: () -> Unit,
    compareTafsirs: Map<String, String> = emptyMap(),
    compareTafsirLoading: Boolean = false,
    compareTafsirError: String? = null,
    onLoadComparativeTafsir: (surahNumber: Int, numberInSurah: Int) -> Unit = { _, _ -> },
    onClearComparativeTafsir: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = Reader, 1 = Index (Surah/Juz/Hizb), 2 = Search, 3 = Khatma
    var indexTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var pageInput by remember { mutableStateOf("") }
    var selectedAyahForTafsir by remember { mutableStateOf<QuranAyahDisplay?>(null) }
    var showKhatmaDialog by remember { mutableStateOf(false) }
    var shareCardRequest by remember { mutableStateOf<ShareCardRequest?>(null) }

    LaunchedEffect(currentSurahNumber) {
        if (surahAyahs.isEmpty() || surahAyahs.firstOrNull()?.surahNumber != currentSurahNumber) {
            onOpenSurah(currentSurahNumber)
        }
    }

    val currentSurah = remember(currentSurahNumber) { QuranMetadata.surahByNumber(currentSurahNumber) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "القرآن الكريم",
            subtitleAr = "١١٤ سورة • ٦٢٣٦ آية • رسم عثماني وتفسير ميسّر",
            onBack = onBack,
            trailing = {
                IconButton(onClick = onOpenAudio, modifier = Modifier.testTag("quran_open_audio_button")) {
                    Icon(Icons.Rounded.Headphones, contentDescription = "الاستماع للتلاوات", tint = MaterialTheme.colorScheme.primary)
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

        when (modeIndex) {
            0 -> MushafReaderPane(
                prefs = prefs,
                surahNameAr = currentSurah.nameAr,
                isMeccan = currentSurah.isMeccan,
                ayahCount = currentSurah.ayahCount,
                surahNumber = currentSurahNumber,
                ayahs = surahAyahs,
                isLoading = isLoading,
                errorAr = errorAr,
                onRetry = onRetryLoad,
                onPrevSurah = { if (currentSurahNumber > 1) onOpenSurah(currentSurahNumber - 1) },
                onNextSurah = { if (currentSurahNumber < 114) onOpenSurah(currentSurahNumber + 1) },
                onChangeFontSize = onChangeFontSize,
                onChangePaperTheme = onChangePaperTheme,
                onTapAyah = { selectedAyahForTafsir = it }
            )

            1 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Quick page jump bar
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
                                if (p != null && p in 1..604) {
                                    onJumpToPage(p)
                                    modeIndex = 0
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("السور (١١٤)", "الأجزاء (٣٠)", "الأحزاب (٦٠)").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = indexTab == idx,
                                onClick = { indexTab = idx },
                                label = { Text(label) }
                            )
                        }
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
                                            modeIndex = 0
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
                                                "${if (s.isMeccan) "مكية" else "مدنية"} • ${s.ayahCount} آية • صفحة ${s.startPage}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                            onOpenSurah(juz.startSurahNumber)
                                            modeIndex = 0
                                        },
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(juz.titleAr, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        Text(
                                            "يبدأ من ${QuranMetadata.surahByNumber(juz.startSurahNumber).nameAr} • ص ${juz.startPage}",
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
                                        onOpenSurah(s.number)
                                        modeIndex = 0
                                    }
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    "سورة ${s.nameAr} (${s.ayahCount} آية)",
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
                                        onOpenSurah(res.surahNumber)
                                        modeIndex = 0
                                    }
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        "${res.surahNameAr} • آية ${res.numberInSurah}",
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
                // Distinct Quranic text block separated from scholarly commentary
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

@Composable
private fun MushafReaderPane(
    prefs: UserPrefsState,
    surahNameAr: String,
    isMeccan: Boolean,
    ayahCount: Int,
    surahNumber: Int,
    ayahs: List<QuranAyahDisplay>,
    isLoading: Boolean,
    errorAr: String?,
    onRetry: () -> Unit,
    onPrevSurah: () -> Unit,
    onNextSurah: () -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onChangePaperTheme: (QuranPaperTheme) -> Unit,
    onTapAyah: (QuranAyahDisplay) -> Unit
) {
    val (paperBg, paperInk) = when (prefs.quranPaperTheme) {
        QuranPaperTheme.CREAM -> QuranCreamBg to QuranCreamInk
        QuranPaperTheme.WHITE -> QuranWhiteBg to QuranWhiteInk
        QuranPaperTheme.NIGHT -> QuranNightBg to QuranNightInk
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Subtle Reader Controls Strip (font zoom & paper background)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onChangeFontSize(prefs.quranFontSizeSp - 2f) }) {
                Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط")
            }
            Text("${prefs.quranFontSizeSp.toInt()}", style = MaterialTheme.typography.labelMedium)
            IconButton(onClick = { onChangeFontSize(prefs.quranFontSizeSp + 2f) }) {
                Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط")
            }
            Spacer(Modifier.weight(1f))
            QuranPaperTheme.entries.forEach { t ->
                val selected = prefs.quranPaperTheme == t
                val swatch = when (t) {
                    QuranPaperTheme.CREAM -> QuranCreamBg
                    QuranPaperTheme.WHITE -> QuranWhiteBg
                    QuranPaperTheme.NIGHT -> QuranNightBg
                }
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) Gold600 else Color.Gray.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                        .clickable { onChangePaperTheme(t) }
                )
            }
        }

        // Paper Area (zero annoying blue selection highlight)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            color = paperBg
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, Gold600.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .padding(vertical = 12.dp, horizontal = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "سُورَةُ $surahNameAr",
                            fontFamily = AmiriFontFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = paperInk
                        )
                        Text(
                            text = "${if (isMeccan) "مكية" else "مدنية"} • ${QuranMetadata.toArabicDigits(ayahCount)} آية • اضغط على أي آية للتفسير الميسّر",
                            style = MaterialTheme.typography.labelSmall,
                            color = paperInk.copy(alpha = 0.65f)
                        )
                    }
                    if (surahNumber != 1 && surahNumber != 9) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            fontFamily = AmiriFontFamily,
                            fontSize = (prefs.quranFontSizeSp + 2f).sp,
                            color = paperInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (isLoading && ayahs.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Gold600)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "جارٍ تحميل النص العثماني الموثوق...",
                                style = MaterialTheme.typography.bodySmall,
                                color = paperInk.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                errorAr?.let { err ->
                    item { ErrorBanner(messageAr = err, onRetry = onRetry) }
                }

                items(ayahs, key = { it.globalNumber }) { ayah ->
                    val interaction = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = interaction,
                                indication = null // Removes distracting blue/gray flash while reading
                            ) { onTapAyah(ayah) }
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "${ayah.textUthmani}  ﴿${QuranMetadata.toArabicDigits(ayah.numberInSurah)}﴾",
                            fontFamily = AmiriFontFamily,
                            fontSize = prefs.quranFontSizeSp.sp,
                            lineHeight = (prefs.quranFontSizeSp * 1.85f).sp,
                            color = paperInk,
                            textAlign = TextAlign.Justify,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(10.dp))
                    IslamicStarDivider(color = Gold600)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(onClick = onPrevSurah, enabled = surahNumber > 1) {
                            Text("السورة السابقة", color = paperInk)
                        }
                        OutlinedButton(onClick = onNextSurah, enabled = surahNumber < 114) {
                            Text("السورة التالية", color = paperInk)
                        }
                    }
                }
            }
        }
    }
}
