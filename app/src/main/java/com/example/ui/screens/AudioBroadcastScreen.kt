package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.domain.QuranMaqamatData
import com.example.domain.QuranMetadata
import com.example.domain.RadioStation
import com.example.domain.ReciterInfo
import com.example.ui.components.EmptyPlaceholderCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FullAudioControlsCard
import com.example.ui.components.GoldenSectionDivider
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500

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
    initialTab: Int = 0, // 0 = Reciters, 1 = Live Radio, 2 = Maqamat
    onLoadDirectory: (Boolean) -> Unit,
    onPlaySurah: (ReciterInfo, Int) -> Unit,
    onPlayRadio: (RadioStation) -> Unit,
    onStopAudio: () -> Unit = {},
    onDownloadSurah: (ReciterInfo, Int) -> Unit,
    onTogglePlay: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onToggleRepeat: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    volume: Float = 1f,
    onVolumeChange: (Float) -> Unit = {},
    clarityEnabled: Boolean = false,
    warmthEnabled: Boolean = false,
    softReverbEnabled: Boolean = false,
    onUpdateAudioEffects: (clarity: Boolean, warmth: Boolean, softReverb: Boolean) -> Unit = { _, _, _ -> },
    onBack: (() -> Unit)? = null
) {
    var tabIdx by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var selectedReciterName by remember { mutableStateOf<String?>(null) }
    var selectedReciter by remember { mutableStateOf<ReciterInfo?>(null) }
    var reciterQuery by remember { mutableStateOf("") }
    var surahQuery by remember { mutableStateOf("") }
    var maqamQuery by remember { mutableStateOf("") }
    var activeRadio by remember { mutableStateOf<RadioStation?>(null) }
    var showAudioEffects by remember { mutableStateOf(false) }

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
            titleAr = "البث والاستماع والمقامات",
            subtitleAr = "قراء وروايات موثّقة • ٨ مقامات قرآنية • إذاعة القرآن المباشرة",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = { showAudioEffects = !showAudioEffects },
                    modifier = Modifier.testTag("audio_effects_toggle_button")
                ) {
                    Icon(
                        Icons.Rounded.Equalizer,
                        contentDescription = "إعدادات وتحسينات الصوت",
                        tint = if (clarityEnabled || warmthEnabled || softReverbEnabled) Gold400 else MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { onLoadDirectory(true) }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تحديث القائمة")
                }
            }
        )

        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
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

        // Volume & Optional Audio Effects Trigger Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Text("${(volume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
            Slider(value = volume, onValueChange = onVolumeChange, valueRange = 0f..1f, modifier = Modifier.weight(1f))
            if (audioState.titleAr.isNotBlank()) {
                IconButton(onClick = onStopAudio, modifier = Modifier.testTag("audio_stop_button")) {
                    Icon(Icons.Rounded.Stop, contentDescription = "إيقاف التشغيل", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Optional non-destructive audio enhancement strip
        AnimatedVisibility(visible = showAudioEffects) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .border(1.dp, Gold500.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "تحسينات صوتية اختيارية (دون تشويه التلاوة)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Gold400
                    )
                    Text(
                        "الأولوية دائمًا لنقاء التسجيل الأصلي — لا تتغيّر سرعة القراءة أو الكلمات أو طبقة صوت القارئ.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AudioEffectSwitchRow(
                        label = "تحسين وضوح الصوت (EQ خفيف)",
                        checked = clarityEnabled,
                        onCheckedChange = { onUpdateAudioEffects(it, warmthEnabled, softReverbEnabled) }
                    )
                    AudioEffectSwitchRow(
                        label = "تحسين جودة ودفء الاستماع",
                        checked = warmthEnabled,
                        onCheckedChange = { onUpdateAudioEffects(clarityEnabled, it, softReverbEnabled) }
                    )
                    AudioEffectSwitchRow(
                        label = "صدى صوتي خفيف (قاعة هادئة)",
                        checked = softReverbEnabled,
                        onCheckedChange = { onUpdateAudioEffects(clarityEnabled, warmthEnabled, it) }
                    )
                    if (!audioState.effectsSupported) {
                        Text(
                            "ملاحظة: جهازك الحالي قد لا يدعم معالجة الصوت الإضافية أثناء هذا البث.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        if (!downloadFeedback.isNullOrBlank()) {
            Text(
                text = downloadFeedback,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
        }

        TabRow(selectedTabIndex = tabIdx) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("القراء") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("الإذاعة المباشرة") })
            Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text("المقامات (٨)") })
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
            // TAB 0: 4-Step Reciter -> Riwayah -> Surah -> Recording Type
            0 -> {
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
                    selectedReciterName == null -> {
                        OutlinedTextField(
                            value = reciterQuery,
                            onValueChange = { reciterQuery = it },
                            label = { Text("ابحث عن قارئ (مثال: المنشاوي)") },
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
                                            selectedReciter = if (variants.size == 1) variants.first() else null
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
                                        "تعرّف على المقامات الثمانية من تبويب «المقامات (٨)». هنا تُعرض رواية MP3Quran الرسمية دون اختلاق وسم مقام لكل ملف سورة.",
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
            1 -> {
                val isLiveActive = audioState.isLiveStream
                val liveStatusLabel = when {
                    isLiveActive && audioState.reconnecting -> "جارٍ إعادة الاتصال بالبث المباشر..."
                    isLiveActive && audioState.isBuffering -> "جارٍ الاتصال بالبث المباشر..."
                    isLiveActive && audioState.isPlaying -> "متصل الآن • بث مباشر"
                    isLiveActive && !audioState.errorMessageAr.isNullOrBlank() -> "تعذّر الاتصال بالإذاعة حاليًا"
                    isLiveActive -> "متوقف مؤقتًا"
                    else -> "اختر إذاعة للبدء بالبث المباشر"
                }
                val liveStatusColor = when {
                    isLiveActive && audioState.isPlaying -> Color(0xFF1F9D68)
                    isLiveActive && audioState.isBuffering -> Gold400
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Gold500.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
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
                                        "بث إذاعي إسلامي مباشر من مصادر MP3Quran الرسمية (إذاعة القرآن الكريم المصرية من القاهرة في المقدمة مع إعادة اتصال تلقائية عند الانقطاع المؤقت)."
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (isLiveActive && audioState.isPlaying) {
                                        OutlinedButton(onClick = onStopAudio) {
                                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("إيقاف البث")
                                        }
                                    }
                                    if (isLiveActive && !audioState.errorMessageAr.isNullOrBlank() && activeRadio != null) {
                                        Button(onClick = { onPlayRadio(activeRadio!!) }) {
                                            Text("إعادة محاولة البث")
                                        }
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
                        val isEgyptCairo = st.nameAr.contains("القاهرة") || st.nameAr.contains("مصر")
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    if (isCurrent || isEgyptCairo) 1.4.dp else 1.dp,
                                    when {
                                        isCurrent -> MaterialTheme.colorScheme.primary
                                        isEgyptCairo -> Gold500.copy(alpha = 0.65f)
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    },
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
                                Icon(Icons.Rounded.Radio, contentDescription = null, tint = if (isEgyptCairo) Gold400 else MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = if (isCurrent || isEgyptCairo) FontWeight.Bold else FontWeight.Medium)
                                    Text(
                                        when {
                                            isCurrent && audioState.isPlaying -> "يُبث الآن مباشرة"
                                            isEgyptCairo -> "بث مصري مباشر رسمي • MP3Quran"
                                            else -> "بث مباشر رسمي — MP3Quran"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(if (isCurrent && audioState.isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = "تشغيل أو إيقاف البث")
                            }
                        }
                    }
                }
            }

            // TAB 2: 8 Classic Quranic Maqamat with Sheikh Al-Minshawi spotlight
            else -> {
                val filteredMaqamat = remember(maqamQuery) { QuranMaqamatData.filterMaqamat(maqamQuery) }
                val minshawiReciter = remember(reciters) {
                    reciters.firstOrNull { it.nameAr.contains("المنشاوي") }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    OutlinedTextField(
                        value = maqamQuery,
                        onValueChange = { maqamQuery = it },
                        label = { Text("ابحث عن مقام أو قارئ (مثال: النهاوند أو المنشاوي)") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("maqam_search_input")
                    )

                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Honesty notice banner
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, tint = Gold400, modifier = Modifier.size(18.dp))
                                    Text(
                                        QuranMaqamatData.HONESTY_NOTE_AR,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Special Sheikh Muhammad Siddiq Al-Minshawi (Nahawand heritage) spotlight card
                        if (maqamQuery.isBlank() || maqamQuery.contains("المنشاوي") || maqamQuery.contains("نهاوند") || maqamQuery.contains("النهاوند")) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, Gold500, RoundedCornerShape(20.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Gold400)
                                            Text(
                                                "ركن الشيخ محمد صديق المنشاوي والطابع النهاوندي",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Gold400
                                            )
                                        }
                                        Text(
                                            "يحتل الشيخ المنشاوي رحمه الله مكانة خاصة في قلوب محبي التلاوة الخاشعة، ولا سيما في الأداء الهادئ الشجيّ القريب من النهاوند والصبا والبيات. استمع مباشرة إلى تسجيلاته الرسمية من MP3Quran:",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        if (minshawiReciter != null) {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                items(listOf(12, 19, 39, 55, 93)) { sNum ->
                                                    val s = QuranMetadata.surahByNumber(sNum)
                                                    Button(
                                                        onClick = { onPlaySurah(minshawiReciter, sNum) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Emerald950),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text(s.nameAr, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                            Text(
                                                "ملحوظة: هذه روابط السور الكاملة الرسمية للشيخ المنشاوي (${minshawiReciter.riwayahAr}) وليست مقاطع مقصوصة لمقام بعينه.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            OutlinedButton(onClick = { onLoadDirectory(true) }) {
                                                Text("جلب تسجيلات الشيخ المنشاوي (يتطلب إنترنت)")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        items(filteredMaqamat, key = { it.id }) { maqam ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Gold500.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                    .testTag("maqam_card_${maqam.id}")
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Gold500.copy(alpha = 0.16f))
                                                .border(1.dp, Gold500.copy(alpha = 0.6f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                QuranMetadata.toArabicDigits(maqam.order),
                                                fontWeight = FontWeight.Bold,
                                                color = Gold400
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(maqam.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(maqam.subtitleAr, style = MaterialTheme.typography.labelSmall, color = Gold400)
                                        }
                                    }

                                    GoldenSectionDivider(color = Gold500.copy(alpha = 0.45f))

                                    Text("الإحساس الصوتي: ${maqam.moodAr}", style = MaterialTheme.typography.bodySmall)
                                    Text("الاستخدام القرآني المعتاد: ${maqam.quranicUseAr}", style = MaterialTheme.typography.bodySmall)
                                    Text(maqam.technicalNoteAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Text("أبرز القراء المعروفين بإجادته عمومًا:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                                    maqam.famousReciters.forEach { hl ->
                                        val matchedReciter = reciters.firstOrNull { it.nameAr.contains(hl.reciterKeyword) }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (hl.isMinshawiFeatured) Gold500.copy(alpha = 0.10f)
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    hl.displayNameAr,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (hl.isMinshawiFeatured) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (hl.isMinshawiFeatured) Gold400 else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(hl.noteAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (matchedReciter != null) {
                                                IconButton(onClick = {
                                                    val sNum = maqam.suggestedSurahNumbers.firstOrNull { it in matchedReciter.availableSurahs }
                                                        ?: matchedReciter.availableSurahs.firstOrNull() ?: 1
                                                    onPlaySurah(matchedReciter, sNum)
                                                }) {
                                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "الاستماع لقراءة ${hl.displayNameAr}", tint = Gold400)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(Modifier.height(14.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioEffectSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
