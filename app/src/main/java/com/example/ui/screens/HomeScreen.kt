package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.local.UserPrefsState
import com.example.domain.AppSection
import com.example.domain.DailyPrayerTimes
import com.example.domain.ExpandedAdhkarAndDailyData
import com.example.domain.IslamicKnowledgeData
import com.example.domain.IslamicWorshipAndHadithData
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QuranMetadata
import com.example.ui.components.IslamicStarDivider
import com.example.ui.components.sharePlainText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Gold300
import com.example.ui.theme.Gold400
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HomeScreen(
    prefs: UserPrefsState,
    prayerTimes: DailyPrayerTimes,
    prayerLoading: Boolean,
    favorites: List<FavoriteEntity>,
    onNavigate: (AppSection) -> Unit,
    onContinueQuran: (Int) -> Unit,
    onRefreshPrayerTimes: () -> Unit,
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onOpenGlobalSearch: () -> Unit = {},
    onOpenLiveRadio: () -> Unit = { onNavigate(AppSection.BROADCAST) },
    onOpenSurahStories: () -> Unit = { onNavigate(AppSection.QURAN) }
) {
    val context = LocalContext.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val (nextSlot, remainingSeconds) = remember(prayerTimes, nowMillis / 1000L) {
        PrayerTimeCalculator.nextPrayer(prayerTimes, nowMillis)
    }

    val daySeed = remember {
        Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ).get(Calendar.DAY_OF_YEAR)
    }
    val dailyFact = remember(daySeed) {
        IslamicKnowledgeData.dailyFacts[daySeed % IslamicKnowledgeData.dailyFacts.size]
    }
    val dailyVerse = remember(daySeed) {
        IslamicKnowledgeData.dailyVerses[daySeed % IslamicKnowledgeData.dailyVerses.size]
    }
    val dailyHadith = remember(daySeed) {
        IslamicWorshipAndHadithData.hadiths[daySeed % IslamicWorshipAndHadithData.hadiths.size]
    }
    val dailyDhikr = remember(daySeed) {
        val morning = IslamicWorshipAndHadithData.adhkarList.filter { it.isPropheticMaathur }
        morning[daySeed % morning.size]
    }
    val dailyDigest = remember(daySeed) {
        ExpandedAdhkarAndDailyData.digestForDayOfYear(daySeed)
    }

    val greeting = remember(prefs.userName) {
        val hr = Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ).get(Calendar.HOUR_OF_DAY)
        val base = if (hr < 12) "صباح الخير والبركة" else "السلام عليكم ورحمة الله"
        if (prefs.userName.isNotBlank()) "$base، ${prefs.userName}" else base
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> onToggleReminder(granted) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Greeting & Dates
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${prayerTimes.hijriDisplayAr}  •  ${prayerTimes.gregorianDisplayAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenGlobalSearch,
                    modifier = Modifier.testTag("home_global_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "البحث الشامل",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onRefreshPrayerTimes,
                    modifier = Modifier.testTag("home_refresh_prayer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "تحديث مواقيت الصلاة",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 2. Hero Next Prayer & Compact Strip Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Gold400.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                    .clickable { onNavigate(AppSection.PRAYER_QIBLA) }
                    .testTag("home_prayer_hero_card")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_emerald_arch_banner),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Emerald950.copy(alpha = 0.55f),
                                    Emerald900.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الصلاة القادمة • ${prayerTimes.cityNameAr}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Gold300
                            )
                            Text(
                                text = nextSlot.nameAr,
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = nextSlot.timeDisplayAr,
                                style = MaterialTheme.typography.titleLarge,
                                color = Gold400
                            )
                            Text(
                                text = "متبقّي ${PrayerTimeCalculator.formatCountdown(remainingSeconds)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        prayerTimes.slots.filter { it.key != "sunrise" }.forEach { slot ->
                            val isNext = slot.key == nextSlot.key
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isNext) Gold400.copy(alpha = 0.22f) else Color.Transparent)
                                    .padding(horizontal = 6.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = slot.nameAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isNext) Gold300 else Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = slot.timeDisplayAr.replace(" ص", "").replace(" م", ""),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isNext) Color.White else Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (prayerLoading) "جارٍ تحديث المواقيت..." else "آخر تحديث: ${PrayerTimeCalculator.formatLastUpdatedArabic(prayerTimes.lastUpdatedMillis)} • ${prayerTimes.sourceLabelAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 3. Concise Shortcuts Row + Live Radio & Surah Stories Quick Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickShortcutItem("القرآن", Icons.Rounded.MenuBook) { onNavigate(AppSection.QURAN) }
                    QuickShortcutItem("اسأل الشيخ", Icons.Rounded.AutoAwesome) { onNavigate(AppSection.ASK_SHEIKH) }
                    QuickShortcutItem("الأذكار", Icons.Rounded.VolunteerActivism) { onNavigate(AppSection.ADHKAR) }
                    QuickShortcutItem("القبلة", Icons.Rounded.CompassCalibration) { onNavigate(AppSection.PRAYER_QIBLA) }
                    QuickShortcutItem("القراء", Icons.Rounded.Headphones) { onNavigate(AppSection.BROADCAST) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenLiveRadio)
                            .testTag("home_live_radio_quick"),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text("الإذاعة المباشرة", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenSurahStories)
                            .testTag("home_surah_stories_quick"),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text("قصص السور (١١٤)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // 4. Continue last Quran reading / listening
        item {
            val lastSurah = QuranMetadata.surahByNumber(prefs.lastQuranSurah)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    .clickable { onContinueQuran(lastSurah.number) }
                    .testTag("home_continue_reading_card"),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "متابعة آخر قراءة",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "سورة ${lastSurah.nameAr} • صفحة ${QuranMetadata.toArabicDigits(prefs.lastQuranPage)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (prefs.lastReciterName.isNotBlank()) {
                            Text(
                                text = "آخر استماع: ${prefs.lastReciterName} (${QuranMetadata.surahByNumber(prefs.lastListenedSurah).nameAr})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 5. Daily Fact Card
        item {
            val favKey = "fact:${dailyFact.id}"
            val isFav = favorites.any { it.key == favKey }
            DailyHighlightCard(
                badge = "معلومة اليوم • ${dailyFact.categoryAr}",
                title = dailyFact.titleAr,
                body = "${dailyFact.explanationAr}\n\nالفائدة: ${dailyFact.benefitAr}",
                source = dailyFact.sourceAr,
                isFavorite = isFav,
                onClick = { onNavigate(AppSection.KNOWLEDGE) },
                onToggleFav = {
                    onToggleFavorite(favKey, "معلومة", dailyFact.titleAr, dailyFact.explanationAr, dailyFact.sourceAr)
                },
                onShare = {
                    sharePlainText(
                        context,
                        dailyFact.titleAr,
                        "${dailyFact.titleAr}\n\n${dailyFact.explanationAr}\nالفائدة: ${dailyFact.benefitAr}\nالمصدر: ${dailyFact.sourceAr}\n\n— تطبيق رفيق الدين الإسلامي"
                    )
                }
            )
        }

        // 6. Verse of the Day Card
        item {
            val favKey = "verse:${dailyVerse.surahNumber}:${dailyVerse.ayahNumber}"
            val isFav = favorites.any { it.key == favKey }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                    .clickable { onContinueQuran(dailyVerse.surahNumber) },
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "آية اليوم • سورة ${dailyVerse.surahNameAr} (${dailyVerse.ayahNumber})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            onToggleFavorite(favKey, "آية", "سورة ${dailyVerse.surahNameAr}", dailyVerse.textUthmani, "القرآن الكريم")
                        }) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "حفظ الآية",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = {
                            sharePlainText(
                                context,
                                "آية اليوم",
                                "﴿${dailyVerse.textUthmani}﴾\n[سورة ${dailyVerse.surahNameAr}: ${dailyVerse.ayahNumber}]\n\n${dailyVerse.reflectionAr}"
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "مشاركة الآية",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IslamicStarDivider(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "﴿${dailyVerse.textUthmani}﴾",
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        lineHeight = 38.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = dailyVerse.reflectionAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 7. Hadith of the Day Card
        item {
            val favKey = "hadith:${dailyHadith.id}"
            val isFav = favorites.any { it.key == favKey }
            DailyHighlightCard(
                badge = "حديث اليوم • ${dailyHadith.gradeAr}",
                title = dailyHadith.topicAr,
                body = "«${dailyHadith.textAr}»\nالراوي: ${dailyHadith.narratorAr}",
                source = "${dailyHadith.sourceAr} • رقم ${dailyHadith.hadithNumber}",
                isFavorite = isFav,
                onClick = { onNavigate(AppSection.HADITH) },
                onToggleFav = {
                    onToggleFavorite(favKey, "حديث", dailyHadith.topicAr, dailyHadith.textAr, dailyHadith.sourceAr)
                },
                onShare = {
                    sharePlainText(
                        context,
                        "حديث اليوم",
                        "«${dailyHadith.textAr}»\nالراوي: ${dailyHadith.narratorAr}\nالمصدر: ${dailyHadith.sourceAr} (${dailyHadith.hadithNumber})\nالدرجة: ${dailyHadith.gradeAr}"
                    )
                }
            )
        }

        // 8. Dhikr of the Day Card
        item {
            val favKey = "dhikr:${dailyDhikr.id}"
            val isFav = favorites.any { it.key == favKey }
            DailyHighlightCard(
                badge = "ذكر اليوم • ${if (dailyDhikr.isPropheticMaathur) "مأثور" else "دعاء عام"}",
                title = dailyDhikr.titleAr,
                body = dailyDhikr.textAr,
                source = dailyDhikr.sourceAr,
                isFavorite = isFav,
                onClick = { onNavigate(AppSection.ADHKAR) },
                onToggleFav = {
                    onToggleFavorite(favKey, "ذكر", dailyDhikr.titleAr, dailyDhikr.textAr, dailyDhikr.sourceAr)
                },
                onShare = {
                    sharePlainText(context, dailyDhikr.titleAr, "${dailyDhikr.textAr}\n\nالمصدر: ${dailyDhikr.sourceAr}")
                }
            )
        }

        // 9. Remaining 6 Daily Rotating Digest Elements (with subtle thin dividers)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "زاد اليوم المتجدد (٦ فقرات إضافية موثقة)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), thickness = 0.7.dp)
                    CompactDigestRow("دعاء اليوم", dailyDigest.duaAr, dailyDigest.duaRefAr) { onNavigate(AppSection.ADHKAR) }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), thickness = 0.6.dp)
                    CompactDigestRow("فائدة اليوم", dailyDigest.benefitAr, "تدبّر وعمل") { onNavigate(AppSection.ENCYCLOPEDIA) }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), thickness = 0.6.dp)
                    CompactDigestRow("قصة اليوم • ${dailyDigest.shortStoryTitleAr}", dailyDigest.shortStoryBodyAr, dailyDigest.shortStoryRefAr) { onNavigate(AppSection.STORIES) }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), thickness = 0.6.dp)
                    CompactDigestRow("اسم الله اليوم • ${dailyDigest.nameAr}", dailyDigest.nameMeaningAr, "أسماء الله الحسنى") { onNavigate(AppSection.KNOWLEDGE) }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), thickness = 0.6.dp)
                    CompactDigestRow("سؤال اليوم: ${dailyDigest.questionAr}", dailyDigest.answerAr, "سؤال وجواب") { onNavigate(AppSection.ENCYCLOPEDIA) }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), thickness = 0.6.dp)
                    CompactDigestRow("تصحيح مفهوم اليوم: ${dailyDigest.misconceptionTitleAr}", dailyDigest.misconceptionCorrectionAr, "تصحيح المفاهيم") { onNavigate(AppSection.MISCONCEPTIONS) }
                }
            }
        }

        // 9. Optional Daily Reminder Toggle
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تذكير يومي اختياري", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "إشعار هادئ يوميًا بمعلومة وذكر اليوم",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.dailyReminderEnabled,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleReminder(wantEnable)
                            }
                        },
                        modifier = Modifier.testTag("home_daily_reminder_switch")
                    )
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun QuickShortcutItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag("shortcut_$label")
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
    }
}

@Composable
private fun DailyHighlightCard(
    badge: String,
    title: String,
    body: String,
    source: String,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFav: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onToggleFav) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "حفظ",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "مشاركة",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "المصدر: $source",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompactDigestRow(
    label: String,
    body: String,
    source: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text("المصدر: $source", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

