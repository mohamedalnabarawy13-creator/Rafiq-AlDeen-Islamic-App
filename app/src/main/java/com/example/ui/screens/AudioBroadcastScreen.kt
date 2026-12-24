package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DownloadedRecitationEntity
import com.example.domain.AudioPlaybackState
import com.example.domain.QuranMetadata
import com.example.domain.RadioStation
import com.example.domain.ReciterInfo
import com.example.ui.components.EmptyPlaceholderCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FullAudioControlsCard
import com.example.ui.components.SectionHeaderRow

@Composable
fun AudioBroadcastScreen(
    reciters: List<ReciterInfo>,
    radios: List<RadioStation>,
    loading: Boolean,
    errorAr: String?,
    downloads: List<DownloadedRecitationEntity>,
    downloadingKey: String?,
    downloadFeedback: String?,
    audioState: AudioPlaybackState,
    initialTab: Int = 0,
    onLoadDirectory: (Boolean) -> Unit,
    onPlaySurah: (ReciterInfo, Int) -> Unit,
    onPlayRadio: (RadioStation) -> Unit,
    onDownloadSurah: (ReciterInfo, Int) -> Unit,
    onTogglePlay: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onToggleRepeat: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    volume: Float = 1f,
    onVolumeChange: (Float) -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    var tabIdx by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) } // 0 = 4-Step Reciters, 1 = Live Radio
    var selectedReciterName by remember { mutableStateOf<String?>(null) }
    var selectedReciter by remember { mutableStateOf<ReciterInfo?>(null) }
    var reciterQuery by remember { mutableStateOf("") }
    var surahQuery by remember { mutableStateOf("") }
    var activeRadio by remember { mutableStateOf<RadioStation?>(null) }

    LaunchedEffect(Unit) { onLoadDirectory(false) }

    val uniqueNames = remember(reciters, reciterQuery) {
        val q = reciterQuery.trim()
        reciters
            .map { it.nameAr }
            .distinct()
            .filter { q.isEmpty() || it.contains(q) }
    }

    val riwayahOptionsForName = remember(reciters, selectedReciterName) {
        val nm = selectedReciterName ?: return@remember emptyList()
        reciters.filter { it.nameAr == nm }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "البث والاستماع",
            subtitleAr = "قراء وروايات موثّقة عبر MP3Quran وإذاعة القرآن المباشرة",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { onLoadDirectory(true) }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تحديث القائمة")
                }
            }
        )

        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            FullAudioControlsCard(
                state = audioState,
                onTogglePlay = onTogglePlay,
                onSeekTo = onSeekTo,
                onSeekBy = onSeekBy,
                onToggleRepeat = onToggleRepeat,
                onPrev = onPrev,
                onNext = onNext
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Text("الصوت ${(volume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
            Slider(value = volume, onValueChange = onVolumeChange, valueRange = 0f..1f, modifier = Modifier.weight(1f))
        }

        if (!downloadFeedback.isNullOrBlank()) {
            Text(
                text = downloadFeedback,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        TabRow(selectedTabIndex = tabIdx) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("القراء والروايات") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("الإذاعة المباشرة") })
        }

        if (loading && reciters.isEmpty() && radios.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        errorAr?.let { err ->
            Box(modifier = Modifier.padding(16.dp)) {
                ErrorBanner(messageAr = err, onRetry = { onLoadDirectory(true) })
            }
        }

        when (tabIdx) {
            0 -> {
                // 4-step breadcrumb indicator: 1. القارئ -> 2. الرواية -> 3. السورة -> 4. نوع التسجيل / المقام
                val stepIndex = when {
                    selectedReciterName == null -> 1
                    selectedReciter == null -> 2
                    else -> 3
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val steps = listOf(
                        1 to "١. القارئ",
                        2 to "٢. الرواية",
                        3 to "٣. السورة",
                        4 to "٤. نوع التسجيل"
                    )
                    items(steps) { (n, label) ->
                        FilterChip(
                            selected = stepIndex == n || (stepIndex == 3 && n == 4),
                            onClick = {
                                when (n) {
                                    1 -> { selectedReciterName = null; selectedReciter = null }
                                    2 -> if (selectedReciterName != null) selectedReciter = null
                                }
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                when {
                    // STEP 1: Pick Reciter
                    selectedReciterName == null -> {
                        OutlinedTextField(
                            value = reciterQuery,
                            onValueChange = { reciterQuery = it },
                            label = { Text("ابحث عن قارئ") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .testTag("reciter_search_input")
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uniqueNames.isEmpty() && !loading) {
                                item {
                                    EmptyPlaceholderCard(
                                        titleAr = "لا توجد قائمة محمّلة بعد",
                                        messageAr = "يتطلب جلب روابط القراء الموثقة من MP3Quran اتصالًا بالإنترنت أول مرة.",
                                        actionLabelAr = "تحديث القائمة",
                                        onAction = { onLoadDirectory(true) }
                                    )
                                }
                            }
                            items(uniqueNames, key = { it }) { name ->
                                val variants = reciters.filter { it.nameAr == name }
                                val first = variants.first()
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                        .clickable {
                                            selectedReciterName = name
                                            if (variants.size == 1) {
                                                selectedReciter = variants.first()
                                            } else {
                                                selectedReciter = null
                                            }
                                        },
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(name, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "${first.countryTagAr} • ${variants.size} رواية/نسخة • ${first.availableSurahs.size} سورة",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // STEP 2: Pick Riwayah
                    selectedReciter == null -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Text(
                                    "اختر الرواية أو المصحف للشيخ $selectedReciterName:",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            items(riwayahOptionsForName, key = { it.id }) { variant ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                        .clickable { selectedReciter = variant },
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(variant.riwayahAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${variant.availableSurahs.size} سورة متاحة عبر MP3Quran الرسمي",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // STEP 3 & 4: Pick Surah + Honest Recording Type / Maqam Notice
                    else -> {
                        val activeReciter = selectedReciter!!
                        val filteredSurahs = remember(activeReciter, surahQuery) {
                            val q = surahQuery.trim()
                            activeReciter.availableSurahs.filter { num ->
                                val s = QuranMetadata.surahByNumber(num)
                                q.isEmpty() || s.nameAr.contains(q) || num.toString() == q
                            }
                        }
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(activeReciter.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(activeReciter.riwayahAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clickable {
                                        selectedReciterName = null
                                        selectedReciter = null
                                    }
                                ) {
                                    Text(
                                        "تغيير القارئ",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            // Step 4 honest note on Recording Type / Maqam
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        "الخطوة ٤ (نوع التسجيل / المقام): الرواية المعروضة (${activeReciter.riwayahAr}) قادمة رسميًا من MP3Quran v3. لا يوفر المصدر الرسمي تصنيف مقام موسيقي (بياتي/صبا/نهاوند) لكل سورة، لذلك لا نختلق وسوم مقامات غير موثقة.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = surahQuery,
                                onValueChange = { surahQuery = it },
                                label = { Text("ابحث عن سورة") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            )

                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredSurahs, key = { it }) { surahNum ->
                                    val surah = QuranMetadata.surahByNumber(surahNum)
                                    val key = "${activeReciter.id}:$surahNum"
                                    val isDownloaded = downloads.any { it.key == key }
                                    val isDownloading = downloadingKey == key
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                            .clickable { onPlaySurah(activeReciter, surahNum) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل", tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("سورة ${surah.nameAr}", style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    if (isDownloaded) "منزّلة — متاحة دون إنترنت" else "تشغيل مباشر كامل (${activeReciter.riwayahAr})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isDownloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (isDownloading) {
                                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                            } else if (isDownloaded) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = "منزّلة", tint = MaterialTheme.colorScheme.primary)
                                            } else {
                                                IconButton(onClick = { onDownloadSurah(activeReciter, surahNum) }) {
                                                    Icon(Icons.Rounded.Download, contentDescription = "تنزيل السورة")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 1: Dedicated Live Radio Screen
            else -> {
                val isLiveActive = audioState.isLiveStream
                val liveStatusLabel = when {
                    isLiveActive && audioState.isBuffering -> "جارٍ الاتصال بالبث المباشر..."
                    isLiveActive && audioState.isPlaying -> "متصل الآن • بث مباشر"
                    isLiveActive && !audioState.errorMessageAr.isNullOrBlank() -> "تعذّر الاتصال بالإذاعة حاليًا"
                    isLiveActive -> "متوقف مؤقتًا"
                    else -> "اختر إذاعة للبدء بالبث المباشر"
                }
                val liveStatusColor = when {
                    isLiveActive && audioState.isPlaying -> Color(0xFF1F9D68)
                    isLiveActive && audioState.isBuffering -> MaterialTheme.colorScheme.primary
                    isLiveActive && !audioState.errorMessageAr.isNullOrBlank() -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(liveStatusColor)
                                    )
                                    Text(
                                        text = liveStatusLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = liveStatusColor
                                    )
                                }
                                Text(
                                    text = if (isLiveActive && audioState.titleAr.isNotBlank()) {
                                        "المحطة النشطة: ${audioState.titleAr}"
                                    } else {
                                        "بث إذاعي إسلامي مباشر من مصادر MP3Quran الرسمية (يتطلب اتصالًا مستمرًا بالإنترنت)."
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (isLiveActive && !audioState.errorMessageAr.isNullOrBlank() && activeRadio != null) {
                                    OutlinedButton(onClick = { onPlayRadio(activeRadio!!) }) {
                                        Text("إعادة محاولة البث")
                                    }
                                }
                            }
                        }
                    }

                    if (radios.isEmpty() && !loading) {
                        item {
                            EmptyPlaceholderCard(
                                titleAr = "لا توجد إذاعات محمّلة بعد",
                                messageAr = "حدّث القائمة أثناء الاتصال بالإنترنت لجلب بث إذاعة القرآن الكريم من القاهرة والمحطات الرسمية.",
                                actionLabelAr = "تحديث",
                                onAction = { onLoadDirectory(true) }
                            )
                        }
                    }
                    items(radios, key = { it.id }) { st ->
                        val isCurrent = audioState.isLiveStream && audioState.titleAr == st.nameAr
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    if (isCurrent) 1.5.dp else 1.dp,
                                    if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    activeRadio = st
                                    onPlayRadio(st)
                                }
                                .testTag("radio_station_${st.id}"),
                            color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium)
                                    Text(
                                        if (isCurrent && audioState.isPlaying) "يُبث الآن مباشرة" else "بث مباشر رسمي — MP3Quran",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل البث")
                            }
                        }
                    }
                }
            }
        }
    }
}
