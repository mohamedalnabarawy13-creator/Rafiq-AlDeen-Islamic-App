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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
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
import com.example.ui.components.GoldenSectionDivider
import com.example.ui.components.IslamicStarDivider
import com.example.ui.components.sharePlainText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Gold300
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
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
    onOpenMaqamat: () -> Unit = { onNavigate(AppSection.BROADCAST) },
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

    val sectionRows = remember { AppSection.entries.chunked(3) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Calm Luxury Emerald-and-Gold Greeting Header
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
                        color = Gold400.copy(alpha = 0.9f)
                    )
                }
                IconButton(
                    onClick = onOpenGlobalSearch,
                    modifier = Modifier.testTag("home_global_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "البحث الشامل",
                        tint = Gold400
                    )
                }
                IconButton(
                    onClick = onRefreshPrayerTimes,
                    modifier = Modifier.testTag("home_refresh_prayer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "تحديث مواقيت الصلاة",
                        tint = Gold400
                    )
                }
            }
        }

        // 2. Hero Next Prayer Card (compact & crisp)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.2.dp, Gold400.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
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
                                    Emerald950.copy(alpha = 0.58f),
                                    Emerald900.copy(alpha = 0.9f)
                                )
                            )
                        )
                )
                Column(modifier = Modifier.padding(16.dp)) {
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
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = nextSlot.timeDisplayAr,
                                style = MaterialTheme.typography.titleLarge,
                                color = Gold400,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "متبقّي ${PrayerTimeCalculator.formatCountdown(remainingSeconds)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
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
                                    .background(if (isNext) Gold400.copy(alpha = 0.24f) else Color.Transparent)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = slot.nameAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isNext) Gold300 else Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = slot.timeDisplayAr.replace(" ص", "").replace(" م", ""),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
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

        // Gold Section Divider
        item { GoldenSectionDivider() }

        // 3. ALL 15 Primary Sections Clearly Organized Right on the Home Screen
        item {
            SectionBlockTitle(
                titleAr = "الأقسام الرئيسية (١٥ قسمًا)",
                subtitleAr = "جميع أقسام رفيق الدين الإسلامي منظّمة في مكان واحد"
            )
        }

        sectionRows.forEachIndexed { rowIdx, rowItems ->
            item(key = "home_sections_row_$rowIdx") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { section ->
                        HomeSectionTile(
                            section = section,
                            isTemporarilyClosed = section == AppSection.STORIES,
                            onClick = { onNavigate(section) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Quick Featured Strip: Live Radio, Maqamat (8), Surah Stories (114)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeaturedQuickPill(
                    label = "الإذاعة المباشرة",
                    icon = Icons.Rounded.Radio,
                    tag = "home_live_radio_quick",
                    onClick = onOpenLiveRadio,
                    modifier = Modifier.weight(1f)
                )
                FeaturedQuickPill(
                    label = "المقامات (٨)",
                    icon = Icons.Rounded.GraphicEq,
                    tag = "home_maqamat_quick",
                    onClick = onOpenMaqamat,
                    modifier = Modifier.weight(1f)
                )
                FeaturedQuickPill(
                    label = "قصص السور",
                    icon = Icons.Rounded.AutoStories,
                    tag = "home_surah_stories_quick",
                    onClick = onOpenSurahStories,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Gold Section Divider
        item { GoldenSectionDivider() }

        // 4. Continue last Quran reading / listening
        item {
            val lastSurah = QuranMetadata.surahByNumber(prefs.lastQuranSurah)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, Gold500.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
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
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = Gold400
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "متابعة آخر قراءة",
                            style = MaterialTheme.typography.labelMedium,
                            color = Gold400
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
                        tint = Gold400.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Gold Section Divider before Daily Elements
        item { GoldenSectionDivider() }

        item {
            SectionBlockTitle(
                titleAr = "الورد اليومي المتجدد",
                subtitleAr = "آية اليوم • ذكر اليوم • المعلومة الإسلامية اليومية"
            )
        }

        // 5. Daily Element #1: آية اليوم
        item {
            val favKey = "verse:${dailyVerse.surahNumber}:${dailyVerse.ayahNumber}"
            val isFav = favorites.any { it.key == favKey }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.1.dp, Gold500.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .clickable { onContinueQuran(dailyVerse.surahNumber) },
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "آية اليوم • سورة ${dailyVerse.surahNameAr} (${QuranMetadata.toArabicDigits(dailyVerse.ayahNumber)})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Gold400,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            onToggleFavorite(favKey, "آية", "سورة ${dailyVerse.surahNameAr}", dailyVerse.textUthmani, "القرآن الكريم")
                        }) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "حفظ الآية",
                                tint = Gold400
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
                    IslamicStarDivider(color = Gold400)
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

        item { GoldenSectionDivider() }

        // 6. Daily Element #2: ذكر اليوم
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

        item { GoldenSectionDivider() }

        // 7. Daily Element #3: المعلومة الإسلامية اليومية
        item {
            val favKey = "fact:${dailyFact.id}"
            val isFav = favorites.any { it.key == favKey }
            DailyHighlightCard(
                badge = "المعلومة الإسلامية اليومية • ${dailyFact.categoryAr}",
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

        item { GoldenSectionDivider() }

        // 8. Daily Element #4: حديث اليوم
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

        item { GoldenSectionDivider() }

        // 9. Remaining 6 Daily Rotating Digest Elements
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Gold500.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "زاد اليوم المتجدد (٦ فقرات إضافية موثقة)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Gold400
                    )
                    HorizontalDivider(color = Gold500.copy(alpha = 0.4f), thickness = 0.8.dp)
                    CompactDigestRow("دعاء اليوم", dailyDigest.duaAr, dailyDigest.duaRefAr) { onNavigate(AppSection.ADHKAR) }
                    HorizontalDivider(color = Gold500.copy(alpha = 0.22f), thickness = 0.6.dp)
                    CompactDigestRow("فائدة اليوم", dailyDigest.benefitAr, "تدبّر وعمل") { onNavigate(AppSection.ENCYCLOPEDIA) }
                    HorizontalDivider(color = Gold500.copy(alpha = 0.22f), thickness = 0.6.dp)
                    CompactDigestRow("قصة اليوم • ${dailyDigest.shortStoryTitleAr}", dailyDigest.shortStoryBodyAr, dailyDigest.shortStoryRefAr) { onNavigate(AppSection.STORIES) }
                    HorizontalDivider(color = Gold500.copy(alpha = 0.22f), thickness = 0.6.dp)
                    CompactDigestRow("اسم الله اليوم • ${dailyDigest.nameAr}", dailyDigest.nameMeaningAr, "أسماء الله الحسنى") { onNavigate(AppSection.KNOWLEDGE) }
                    HorizontalDivider(color = Gold500.copy(alpha = 0.22f), thickness = 0.6.dp)
                    CompactDigestRow("سؤال اليوم: ${dailyDigest.questionAr}", dailyDigest.answerAr, "سؤال وجواب") { onNavigate(AppSection.ENCYCLOPEDIA) }
                    HorizontalDivider(color = Gold500.copy(alpha = 0.22f), thickness = 0.6.dp)
                    CompactDigestRow("تصحيح مفهوم اليوم: ${dailyDigest.misconceptionTitleAr}", dailyDigest.misconceptionCorrectionAr, "تصحيح المفاهيم") { onNavigate(AppSection.MISCONCEPTIONS) }
                }
            }
        }

        item { GoldenSectionDivider() }

        // 10. Optional Daily Reminder Toggle
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Gold500.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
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
                        tint = Gold400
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
private fun SectionBlockTitle(
    titleAr: String,
    subtitleAr: String
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)) {
        Text(
            text = titleAr,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Gold400
        )
        Text(
            text = subtitleAr,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HomeSectionTile(
    section: AppSection,
    isTemporarilyClosed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 0.9.dp,
                color = if (isTemporarilyClosed) Gold500.copy(alpha = 0.35f) else Gold500.copy(alpha = 0.28f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag("home_section_tile_${section.route}"),
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            if (isTemporarilyClosed) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Gold500.copy(alpha = 0.16f),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "مغلقة حاليًا",
                            tint = Gold400,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = "مغلقة",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = Gold400,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(0.8.dp, Gold400.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = section.icon,
                        contentDescription = section.titleAr,
                        tint = if (isTemporarilyClosed) Gold400.copy(alpha = 0.7f) else Gold400,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    text = section.titleAr,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun FeaturedQuickPill(
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(0.9.dp, Gold500.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = Gold400, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
            .border(1.dp, Gold500.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Gold500.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Gold400,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onToggleFav) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "حفظ",
                        tint = Gold400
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
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "المصدر: $source",
                style = MaterialTheme.typography.labelSmall,
                color = Gold400.copy(alpha = 0.85f)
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
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Gold400)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text("المصدر: $source", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
