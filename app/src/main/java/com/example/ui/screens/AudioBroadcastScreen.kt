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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
    var tabIdx by remember { mutableIntStateOf(0) } // 0 = Reciters, 1 = Radios
    var selectedReciter by remember { mutableStateOf<ReciterInfo?>(null) }

    LaunchedEffect(Unit) { onLoadDirectory(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "البث والاستماع",
            subtitleAr = "قراء موثّقون عبر MP3Quran وإذاعات إسلامية مباشرة",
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
            Text("الصوت ${(volume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
            Slider(value = volume, onValueChange = onVolumeChange, valueRange = 0f..1f, modifier = Modifier.weight(1f))
        }
        Text(
            "ملاحظة: البث الإذاعي المباشر يتطلب إنترنت مستمر، بينما تعمل السور المنزّلة دون إنترنت.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )

        if (!downloadFeedback.isNullOrBlank()) {
            Text(
                text = downloadFeedback,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        TabRow(selectedTabIndex = tabIdx) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("القراء والتلاوات") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("الإذاعات المباشرة") })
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
                val activeReciter = selectedReciter
                if (activeReciter == null) {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (reciters.isEmpty() && !loading) {
                            item {
                                EmptyPlaceholderCard(
                                    titleAr = "لا توجد قائمة محمّلة بعد",
                                    messageAr = "يتطلب جلب روابط القراء الموثقة اتصالًا بالإنترنت أول مرة.",
                                    actionLabelAr = "تحديث القائمة",
                                    onAction = { onLoadDirectory(true) }
                                )
                            }
                        }
                        items(reciters, key = { it.id }) { rec ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                    .clickable { selectedReciter = rec },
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
                                        Text(rec.nameAr, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${rec.countryTagAr} • ${rec.riwayahAr} • ${rec.availableSurahs.size} سورة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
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
                                Text(activeReciter.riwayahAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.clickable { selectedReciter = null }
                            ) {
                                Text(
                                    "تغيير القارئ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(activeReciter.availableSurahs, key = { it }) { surahNum ->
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
                                                if (isDownloaded) "منزّلة — متاحة دون إنترنت" else "تشغيل مباشر كامل",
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

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                .clickable { onPlayRadio(st) },
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.nameAr, style = MaterialTheme.typography.titleMedium)
                                    Text("بث مباشر عبر مصدر MP3Quran", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
