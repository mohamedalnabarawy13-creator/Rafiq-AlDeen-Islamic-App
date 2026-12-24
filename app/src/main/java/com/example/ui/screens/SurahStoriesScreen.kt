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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.TtsPlaybackState
import com.example.data.local.FavoriteEntity
import com.example.domain.QuranMetadata
import com.example.domain.RevelationReasonStatus
import com.example.domain.SurahStoriesData
import com.example.domain.SurahStoryItem
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.sharePlainText

/**
 * Full library of 114 Surah Stories with honest asbab al-nuzul classification,
 * synthetic Arabic TTS audio playback (explicitly labeled as synthetic), speed control,
 * prev/next navigation, favorites, share, and direct jump into the Mushaf.
 */
@Composable
fun SurahStoriesScreen(
    initialSurahNumber: Int = 1,
    favorites: List<FavoriteEntity>,
    ttsState: TtsPlaybackState,
    onSpeakStory: (text: String, tag: String, rate: Float) -> Boolean,
    onStopTts: () -> Unit,
    onChangeTtsRate: (Float) -> Unit,
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit,
    onOpenInMushaf: (surahNumber: Int, page: Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableIntStateOf(0) } // 0 All, 1 Authentic, 2 Meccan, 3 Madani
    var selectedSurahNum by remember(initialSurahNumber) { mutableIntStateOf(initialSurahNumber.coerceIn(1, 114)) }
    var showDetail by remember(initialSurahNumber) { mutableStateOf(initialSurahNumber > 0) }
    var ttsNotice by remember { mutableStateOf<String?>(null) }

    val filtered = remember(searchQuery, filterMode) {
        val q = searchQuery.trim()
        SurahStoriesData.allStories.filter { item ->
            val matchesFilter = when (filterMode) {
                1 -> item.reasonStatus == RevelationReasonStatus.AUTHENTIC
                2 -> item.isMeccan
                3 -> !item.isMeccan
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                item.surahNameAr.contains(q) ||
                item.titleAr.contains(q) ||
                item.mainThemesAr.contains(q) ||
                item.surahNumber.toString() == q
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "قصص سور القرآن الكريم",
            subtitleAr = "١١٤ سورة • توثيق نزول السور ومقاصدها • قراءة واستماع",
            onBack = {
                if (showDetail) {
                    onStopTts()
                    showDetail = false
                } else {
                    onStopTts()
                    onBack()
                }
            }
        )

        if (!showDetail) {
            // Honest audio & scholarly notice
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ) {
                Text(
                    text = "نميّز بدقة بين: سبب النزول الثابت، والمختلف فيه، والسياق العام. الاستماع هنا يعتمد على نطق صوتي اصطناعي (TTS) وليس صوت إنسان حقيقي.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("ابحث باسم السورة أو الموضوع أو رقمها") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("surah_stories_search")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    "الكل (${SurahStoriesData.allStories.size})",
                    "سبب نزول ثابت (${SurahStoriesData.allStories.count { it.reasonStatus == RevelationReasonStatus.AUTHENTIC }})",
                    "مكية (${SurahStoriesData.allStories.count { it.isMeccan }})",
                    "مدنية (${SurahStoriesData.allStories.count { !it.isMeccan }})"
                )
                items(tabs.indices.toList()) { idx ->
                    FilterChip(
                        selected = filterMode == idx,
                        onClick = { filterMode = idx },
                        label = { Text(tabs[idx]) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.surahNumber }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                            .clickable {
                                selectedSurahNum = item.surahNumber
                                showDetail = true
                                ttsNotice = null
                            }
                            .testTag("surah_story_card_${item.surahNumber}"),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = QuranMetadata.toArabicDigits(item.surahNumber),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("سورة ${item.surahNameAr} — ${item.titleAr}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${if (item.isMeccan) "مكية" else "مدنية"} • ${QuranMetadata.toArabicDigits(item.ayahCount)} آية • ${item.reasonStatus.labelAr}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val item = remember(selectedSurahNum) { SurahStoriesData.storyBySurah(selectedSurahNum) }
            val favKey = "surah_story:${item.surahNumber}"
            val isFav = favorites.any { it.key == favKey }
            val storyTag = "story_${item.surahNumber}"
            val isThisSpeaking = ttsState.isSpeaking && ttsState.activeTag == storyTag

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "سورة ${item.surahNameAr} (${QuranMetadata.toArabicDigits(item.surahNumber)})",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${if (item.isMeccan) "مكية" else "مدنية"} • ${QuranMetadata.toArabicDigits(item.ayahCount)} آية • الجزء ${QuranMetadata.toArabicDigits(item.startJuz)} • ص ${QuranMetadata.toArabicDigits(item.startPage)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                onToggleFavorite(favKey, "قصة سورة", "سورة ${item.surahNameAr}: ${item.titleAr}", item.contextAndStoryAr, item.sourceAr)
                            }) {
                                Icon(if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ القصة")
                            }
                            IconButton(onClick = {
                                sharePlainText(
                                    context,
                                    "سورة ${item.surahNameAr} — ${item.titleAr}\n\n${item.contextAndStoryAr}\n\nالمقاصد: ${item.mainThemesAr}\n\nالمصدر: ${item.sourceAr}",
                                    "مشاركة قصة السورة"
                                )
                            }) {
                                Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "التصنيف العلمي: ${item.reasonStatus.labelAr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Audio Controls Card (Explicitly labeled synthetic TTS)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "الاستماع إلى القصة (صوت اصطناعي وليس صوت إنسان حقيقي)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = {
                                    if (isThisSpeaking) {
                                        onStopTts()
                                    } else {
                                        val script = "سورة ${item.surahNameAr}. ${item.titleAr}. ${item.contextAndStoryAr} أهم المقاصد: ${item.mainThemesAr} الدروس المستفادة: ${item.lessonsAr}"
                                        val started = onSpeakStory(script, storyTag, ttsState.speechRate)
                                        ttsNotice = if (started) null else "محرك النطق العربي غير مثبت أو غير جاهز على هذا الجهاز بعد."
                                    }
                                },
                                modifier = Modifier.testTag("surah_story_play_button")
                            ) {
                                Icon(
                                    if (isThisSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (isThisSpeaking) "إيقاف" else "تشغيل")
                            }
                            Spacer(Modifier.weight(1f))
                            listOf(0.8f to "بطيء", 1.0f to "عادي", 1.25f to "سريع").forEach { (rate, label) ->
                                FilterChip(
                                    selected = kotlin.math.abs(ttsState.speechRate - rate) < 0.08f,
                                    onClick = { onChangeTtsRate(rate) },
                                    label = { Text(label) }
                                )
                            }
                        }
                        ttsNotice?.let { msg ->
                            Text(msg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                // Story Content Cards
                StorySectionBlock("العنوان", item.titleAr)
                StorySectionBlock("السياق وقصة السورة", item.contextAndStoryAr)
                StorySectionBlock("أبرز المحاور والمقاصد", item.mainThemesAr)
                StorySectionBlock("الدروس والعِبر العملية", item.lessonsAr)
                StorySectionBlock("المصدر والتوثيق", item.sourceAr)

                // Jump to Mushaf button
                Button(
                    onClick = { onOpenInMushaf(item.surahNumber, item.startPage) },
                    modifier = Modifier.fillMaxWidth().testTag("surah_story_open_mushaf")
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("فتح سورة ${item.surahNameAr} في المصحف الشريف")
                }

                // Previous / Next Surah Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onStopTts()
                            selectedSurahNum = (selectedSurahNum - 1).coerceAtLeast(1)
                            ttsNotice = null
                        },
                        enabled = selectedSurahNum > 1,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("السابقة")
                    }
                    OutlinedButton(
                        onClick = {
                            onStopTts()
                            selectedSurahNum = (selectedSurahNum + 1).coerceAtMost(114)
                            ttsNotice = null
                        },
                        enabled = selectedSurahNum < 114,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("التالية")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }

                OutlinedButton(
                    onClick = {
                        onStopTts()
                        showDetail = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("العودة إلى قائمة الـ ١١٤ سورة")
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StorySectionBlock(heading: String, body: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 28.sp
            )
        }
    }
}
