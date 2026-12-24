package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyWorshipEntity
import com.example.data.local.FavoriteEntity
import com.example.domain.EgyptCitiesData
import com.example.domain.ExpandedHadithCatalog
import com.example.domain.HadithScienceRecord
import com.example.domain.HadithSciencesData
import com.example.domain.IslamicWorshipAndHadithData
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QuizAndGuidanceData
import com.example.ui.components.SectionBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.ShareCardDialog
import com.example.ui.components.ShareCardRequest
import com.example.ui.components.WorshipStepDiagram
import com.example.ui.theme.AmiriFontFamily
import java.util.Locale

private val worshipSubTabs = listOf(
    "متابعة العبادة",
    "صلِّ صح والوضوء",
    "الصيام ورمضان",
    "حاسبة الزكاة",
    "الحج والعمرة",
    "دليل الجنائز"
)

@Composable
fun WorshipScreen(
    todayWorship: DailyWorshipEntity?,
    recentWorshipDays: List<DailyWorshipEntity> = emptyList(),
    selectedCityId: String = "cairo_cairo",
    onUpdateWorship: ((DailyWorshipEntity) -> DailyWorshipEntity) -> Unit,
    onDeleteWorshipDay: (String) -> Unit = {},
    onEnableRamadanReminder: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    var tabIdx by remember { mutableIntStateOf(0) }
    val record = todayWorship ?: DailyWorshipEntity(dateIso = PrayerTimeCalculator.currentCairoDateIso())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "العبادات",
            subtitleAr = "الصلاة، الوضوء، الصيام، الزكاة، الحج، الجنائز ومتابعة اليوم",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            worshipSubTabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = tabIdx == idx,
                    onClick = { tabIdx = idx },
                    label = { Text(label) }
                )
            }
        }

        when (tabIdx) {
            0 -> WorshipTrackerTab(record, recentWorshipDays, onUpdateWorship, onDeleteWorshipDay)
            1 -> SalahAndWuduTab()
            2 -> FastingAndRamadanTab(selectedCityId, record.fastingDone, onToggleFasting = {
                onUpdateWorship { d -> d.copy(fastingDone = it) }
            }, onEnableRamadanReminder = onEnableRamadanReminder)
            3 -> AdvancedZakatTab()
            4 -> HajjUmrahTab()
            5 -> FuneralGuideTab()
        }
    }
}

@Composable
private fun WorshipTrackerTab(
    record: DailyWorshipEntity,
    recentDays: List<DailyWorshipEntity>,
    onUpdateWorship: ((DailyWorshipEntity) -> DailyWorshipEntity) -> Unit,
    onDeleteDay: (String) -> Unit
) {
    var viewRange by remember { mutableIntStateOf(0) } // 0=يوم, 1=أسبوع, 2=شهر
    var noteDraft by remember(record.goodDeedsNote) { mutableStateOf(record.goodDeedsNote) }

    val itemsList = listOf(
        Triple("صلاة الفجر", record.fajrDone) { v: Boolean -> onUpdateWorship { it.copy(fajrDone = v) } },
        Triple("صلاة الظهر", record.dhuhrDone) { v: Boolean -> onUpdateWorship { it.copy(dhuhrDone = v) } },
        Triple("صلاة العصر", record.asrDone) { v: Boolean -> onUpdateWorship { it.copy(asrDone = v) } },
        Triple("صلاة المغرب", record.maghribDone) { v: Boolean -> onUpdateWorship { it.copy(maghribDone = v) } },
        Triple("صلاة العشاء", record.ishaDone) { v: Boolean -> onUpdateWorship { it.copy(ishaDone = v) } },
        Triple("السنن الرواتب", record.sunnahDone) { v: Boolean -> onUpdateWorship { it.copy(sunnahDone = v) } },
        Triple("أذكار الصباح", record.morningAdhkarDone) { v: Boolean -> onUpdateWorship { it.copy(morningAdhkarDone = v) } },
        Triple("أذكار المساء", record.eveningAdhkarDone) { v: Boolean -> onUpdateWorship { it.copy(eveningAdhkarDone = v) } },
        Triple("صدقة اليوم", record.sadaqahDone) { v: Boolean -> onUpdateWorship { it.copy(sadaqahDone = v) } },
        Triple("صيام (فرض أو نافلة)", record.fastingDone) { v: Boolean -> onUpdateWorship { it.copy(fastingDone = v) } },
        Triple("قيام الليل / وتر", record.qiyamDone) { v: Boolean -> onUpdateWorship { it.copy(qiyamDone = v) } }
    )
    val completed = itemsList.count { it.second }
    val filteredHistory = when (viewRange) {
        1 -> recentDays.take(7)
        2 -> recentDays.take(30)
        else -> recentDays.take(1)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("إنجاز عبادات اليوم: $completed من ${itemsList.size}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("متابعة اختيارية محلية بالكامل لتعزيز الاستمرارية بهدوء دون أي حكم أو تقييم.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        items(itemsList) { (label, checked, onChange) ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = checked, onCheckedChange = onChange)
                    Spacer(Modifier.width(6.dp))
                    Text(label, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("صفحات القرآن المقروءة اليوم: ${record.quranPagesRead}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onUpdateWorship { it.copy(quranPagesRead = (it.quranPagesRead - 1).coerceAtLeast(0)) } }) { Text("- 1") }
                        OutlinedButton(onClick = { onUpdateWorship { it.copy(quranPagesRead = it.quranPagesRead + 1) } }) { Text("+ 1") }
                        OutlinedButton(onClick = { onUpdateWorship { it.copy(quranPagesRead = it.quranPagesRead + 4) } }) { Text("+ 4 صفحات") }
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        label = { Text("ملاحظة عن عمل خير أو دعاء اليوم (اختياري)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 2
                    )
                    OutlinedButton(onClick = { onUpdateWorship { it.copy(goodDeedsNote = noteDraft.trim()) } }) {
                        Text("حفظ الملاحظة")
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = viewRange == 0, onClick = { viewRange = 0 }, label = { Text("اليوم") })
                FilterChip(selected = viewRange == 1, onClick = { viewRange = 1 }, label = { Text("آخر 7 أيام") })
                FilterChip(selected = viewRange == 2, onClick = { viewRange = 2 }, label = { Text("آخر 30 يومًا") })
            }
        }
        items(filteredHistory, key = { it.dateIso }) { day ->
            val pDone = listOf(day.fajrDone, day.dhuhrDone, day.asrDone, day.maghribDone, day.ishaDone).count { it }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(day.dateIso, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "الصلوات: $pDone/5 • القرآن: ${day.quranPagesRead} صفحة" +
                                (if (day.fastingDone) " • صيام" else "") +
                                (if (day.sadaqahDone) " • صدقة" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (day.goodDeedsNote.isNotBlank()) {
                            Text("«${day.goodDeedsNote}»", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    IconButton(onClick = { onDeleteDay(day.dateIso) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف السجل")
                    }
                }
            }
        }
    }
}

@Composable
private fun SalahAndWuduTab() {
    var mode by remember { mutableIntStateOf(0) } // 0 = صلِّ صح, 1 = الوضوء, 2 = الغسل والتيمم والطهارة
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("صلِّ صح") })
                FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("الوضوء") })
                FilterChip(selected = mode == 2, onClick = { mode = 2 }, label = { Text("الغسل والتيمم") })
            }
        }
        when (mode) {
            0 -> items(QuizAndGuidanceData.salahSteps, key = { "s_${it.stepNumber}" }) { step ->
                DetailedWorshipStepCard(step)
            }
            1 -> items(QuizAndGuidanceData.wuduSteps, key = { "w_${it.stepNumber}" }) { step ->
                DetailedWorshipStepCard(step)
            }
            else -> items(IslamicWorshipAndHadithData.worshipGuides, key = { it.id }) { guide ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SectionBadge(text = guide.categoryAr)
                        Text(guide.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(guide.contentAr, style = MaterialTheme.typography.bodyMedium)
                        Text("المصدر: ${guide.sourceAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailedWorshipStepCard(step: com.example.domain.DetailedStepGuide) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            WorshipStepDiagram(diagramType = step.diagramType)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${step.stepNumber}. ${step.titleAr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(step.actionAr, style = MaterialTheme.typography.bodyMedium)
                if (step.spokenAr != "—") {
                    Text("ما يُقال: ${step.spokenAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Text("خطأ شائع يُجتنب: ${step.mistakeAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun FastingAndRamadanTab(
    selectedCityId: String,
    fastingToday: Boolean,
    onToggleFasting: (Boolean) -> Unit,
    onEnableRamadanReminder: () -> Unit
) {
    val city = remember(selectedCityId) { EgyptCitiesData.findById(selectedCityId) }
    val hijriYear = remember { PrayerTimeCalculator.currentHijriDate().year }
    val schedule = remember(city, hijriYear) { PrayerTimeCalculator.buildRamadanSchedule(city, hijriYear) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("إمساكية رمضان $hijriYear هـ — ${city.nameAr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("حساب فلكي محلي (الهيئة المصرية)؛ الإمساك قبل الفجر بـ 10 دقائق، ويثبت دخول الشهر رسميًا بالرؤية.", style = MaterialTheme.typography.bodySmall)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Checkbox(checked = fastingToday, onCheckedChange = onToggleFasting)
                        Text("صائم اليوم", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.weight(1f))
                        OutlinedButton(onClick = onEnableRamadanReminder) { Text("تذكير السحور") }
                    }
                }
            }
        }
        items(QuizAndGuidanceData.fastingGuideSections.indices.toList(), key = { "fg_$it" }) { idx ->
            val (title, body) = QuizAndGuidanceData.fastingGuideSections[idx]
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(body, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Text("جدول الـ 30 يومًا (إمساك • فجر • مغرب)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        items(schedule, key = { it.ramadanDay }) { row ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${row.ramadanDay} رمضان (${row.gregorianLabel})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text("إمساك ${row.imsakDisplayAr}", style = MaterialTheme.typography.bodySmall)
                    Text("فجر ${row.fajrDisplayAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Text("مغرب ${row.maghribDisplayAr}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun AdvancedZakatTab() {
    var cashInput by remember { mutableStateOf("") }
    var savingsInput by remember { mutableStateOf("") }
    var gold24Grams by remember { mutableStateOf("") }
    var gold21Grams by remember { mutableStateOf("") }
    var silverGrams by remember { mutableStateOf("") }
    var tradeGoodsInput by remember { mutableStateOf("") }
    var goldPricePerGram by remember { mutableStateOf("4000") }
    var silverPricePerGram by remember { mutableStateOf("50") }
    var useSilverNisab by remember { mutableStateOf(false) }

    val goldPrice = goldPricePerGram.toDoubleOrNull() ?: 4000.0
    val silverPrice = silverPricePerGram.toDoubleOrNull() ?: 50.0
    val totalCash = (cashInput.toDoubleOrNull() ?: 0.0) + (savingsInput.toDoubleOrNull() ?: 0.0)
    val goldValue = ((gold24Grams.toDoubleOrNull() ?: 0.0) * goldPrice) +
        ((gold21Grams.toDoubleOrNull() ?: 0.0) * (goldPrice * 21.0 / 24.0))
    val silverValue = (silverGrams.toDoubleOrNull() ?: 0.0) * silverPrice
    val tradeValue = tradeGoodsInput.toDoubleOrNull() ?: 0.0
    val totalZakatable = totalCash + goldValue + silverValue + tradeValue

    val nisabValue = if (useSilverNisab) 595.0 * silverPrice else 85.0 * goldPrice
    val dueZakat = if (totalZakatable >= nisabValue && nisabValue > 0) totalZakatable * 0.025 else 0.0

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "تنبيه علمي: هذه الحاسبة إرشادية لحساب زكاة المال (2.5% بعد بلوغ النصاب ومرور حول هجري كامل) وليست بديلًا عن استشارة دار الإفتاء المصرية في المسائل المركّبة.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !useSilverNisab, onClick = { useSilverNisab = false }, label = { Text("نصاب الذهب (85 جم)") })
                FilterChip(selected = useSilverNisab, onClick = { useSilverNisab = true }, label = { Text("نصاب الفضة (595 جم)") })
            }
        }
        item {
            OutlinedTextField(
                value = goldPricePerGram,
                onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) goldPricePerGram = it },
                label = { Text("سعر جرام الذهب عيار 24 اليوم (ج.م) — إدخال يدوي") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = silverPricePerGram,
                onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) silverPricePerGram = it },
                label = { Text("سعر جرام الفضة اليوم (ج.م) — إدخال يدوي") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = cashInput,
                onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) cashInput = it },
                label = { Text("النقد المتاح (ج.م)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = savingsInput,
                onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) savingsInput = it },
                label = { Text("المدخرات البنكية (ج.م)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = gold24Grams,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) gold24Grams = it },
                    label = { Text("ذهب عيار 24 (جم)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = gold21Grams,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) gold21Grams = it },
                    label = { Text("ذهب عيار 21 (جم)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = silverGrams,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) silverGrams = it },
                    label = { Text("فضة (جم)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = tradeGoodsInput,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) tradeGoodsInput = it },
                    label = { Text("عروض تجارة (ج.م)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("الطريقة: ${if (useSilverNisab) "نصاب الفضة 595 جم" else "نصاب الذهب 85 جم عيار 24"}", style = MaterialTheme.typography.bodySmall)
                    Text("قيمة النصاب: ${String.format(Locale.US, "%,.0f", nisabValue)} ج.م", style = MaterialTheme.typography.bodyMedium)
                    Text("إجمالي الوعاء الزكوي: ${String.format(Locale.US, "%,.0f", totalZakatable)} ج.م", style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    if (dueZakat > 0) {
                        Text(
                            "الزكاة الواجبة (2.5%): ${String.format(Locale.US, "%,.2f", dueZakat)} ج.م",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            "لم يبلغ الإجمالي النصاب بعد، فلا زكاة واجبة (ويُستحب التطوع بالصدقة).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "مصدر الأسعار: يُدخل المستخدم سعر الذهب/الفضة يدويًا حسب السوق المحلي يوم الحساب.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HajjUmrahTab() {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(QuizAndGuidanceData.hajjSteps.indices.toList(), key = { "hj_$it" }) { idx ->
            val (title, body) = QuizAndGuidanceData.hajjSteps[idx]
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(body, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun FuneralGuideTab() {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(QuizAndGuidanceData.funeralGuideSections.indices.toList(), key = { "fn_$it" }) { idx ->
            val (title, body) = QuizAndGuidanceData.funeralGuideSections[idx]
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(body, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun HadithScreen(
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    var tabIdx by remember { mutableIntStateOf(0) } // 0 = 16-Category Catalog, 1 = Hadith Sciences, 2 = Core Hadiths
    var selectedCatalogCat by remember { mutableStateOf("الكل") }
    var selectedSourceBook by remember { mutableStateOf("الكل") }
    var selectedGrade by remember { mutableStateOf("الكل") }
    var topic by remember { mutableStateOf("الكل") }
    var search by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var showMethodology by remember { mutableStateOf(false) }
    var shareRequest by remember { mutableStateOf<ShareCardRequest?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "الحديث وعلومه",
            subtitleAr = "١٦ بابًا موثقًا (${ExpandedHadithCatalog.allHadiths.size} حديث) • الكتب الستة والموطأ والمسند",
            onBack = onBack
        )

        TabRow(selectedTabIndex = tabIdx) {
            listOf("الأبواب (${ExpandedHadithCatalog.allHadiths.size})", "علوم الحديث", "المختارات").forEachIndexed { idx, label ->
                Tab(
                    selected = tabIdx == idx,
                    onClick = { tabIdx = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("ابحث بالنص أو الموضوع أو الراوي أو المصدر أو الدرجة...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        if (tabIdx == 0) {
            val filteredCat = remember(selectedCatalogCat, search) {
                ExpandedHadithCatalog.filterBy(selectedCatalogCat, search)
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ExpandedHadithCatalog.categories) { cat ->
                    val cnt = ExpandedHadithCatalog.countInCategory(cat)
                    FilterChip(
                        selected = selectedCatalogCat == cat,
                        onClick = { selectedCatalogCat = cat },
                        label = { Text("$cat ($cnt)") }
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val countNow = ExpandedHadithCatalog.countInCategory(selectedCatalogCat)
                    Text(
                        text = "المعروض فعليًا: $countNow حديث صحيح/حسن موثق في هذا الباب (لا تُضاف أحاديث مكررة أو مختلقة لرفع العدد).",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(filteredCat, key = { it.id }) { h ->
                    val favKey = "ehadith:${h.id}"
                    val isFav = favorites.any { it.key == favKey }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SectionBadge(text = "${h.categoryAr} • ${h.gradeAr}")
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = {
                                    onToggleFavorite(favKey, "حديث", h.topicAr, h.textAr, "${h.sourceBookAr} ${h.referenceNumberAr}")
                                }) {
                                    Icon(
                                        if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "حفظ الحديث",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    shareRequest = ShareCardRequest(
                                        badgeAr = "${h.categoryAr} • ${h.gradeAr}",
                                        mainTextAr = "«${h.textAr}»",
                                        sourceAr = "${h.narratorAr} • ${h.referenceNumberAr}"
                                    )
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة الحديث")
                                }
                            }
                            Text(h.topicAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "«${h.textAr}»",
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 35.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "الراوي: ${h.narratorAr} | ${h.sourceBookAr} (${h.referenceNumberAr})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("الشرح: ${h.explanationAr}", style = MaterialTheme.typography.bodyMedium)
                            if (h.benefitsAr.isNotEmpty()) {
                                Text("الفوائد العملية:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                h.benefitsAr.forEach { b -> Text("• $b", style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        } else if (tabIdx == 1) {
            val filteredSci = remember(selectedSourceBook, selectedGrade, search) {
                val q = search.trim()
                HadithSciencesData.records.filter { r ->
                    val okBook = selectedSourceBook == "الكل" || r.sourceBookAr == selectedSourceBook
                    val okGrade = selectedGrade == "الكل" || r.gradeCategoryAr == selectedGrade
                    val okQ = q.isEmpty() ||
                        r.textAr.contains(q) ||
                        r.topicAr.contains(q) ||
                        r.narratorAr.contains(q) ||
                        r.sourceBookAr.contains(q) ||
                        r.gradeCategoryAr.contains(q) ||
                        r.explanationAr.contains(q)
                    okBook && okGrade && okQ
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HadithSciencesData.sourceBookFilters) { b ->
                    FilterChip(selected = selectedSourceBook == b, onClick = { selectedSourceBook = b }, label = { Text(b) })
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HadithSciencesData.gradeFilters) { g ->
                    FilterChip(selected = selectedGrade == g, onClick = { selectedGrade = g }, label = { Text(g) })
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMethodology = !showMethodology }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "منهج التمييز بين درجات الحديث (الصحيح والحسن والضعيف والموضوع)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    if (showMethodology) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (showMethodology) "طي المنهج" else "عرض المنهج"
                                )
                            }
                            if (showMethodology) {
                                Spacer(Modifier.height(6.dp))
                                Text(HadithSciencesData.methodologyGuideAr, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                items(filteredSci, key = { it.id }) { h ->
                    HadithScienceCard(
                        record = h,
                        expanded = expandedId == h.id,
                        isFavorite = favorites.any { it.key == "hs:${h.id}" },
                        onToggleExpand = { expandedId = if (expandedId == h.id) null else h.id },
                        onToggleFavorite = {
                            onToggleFavorite("hs:${h.id}", "حديث", h.topicAr, h.textAr, "${h.sourceBookAr} — ${h.referenceNumberAr}")
                        },
                        onShare = {
                            shareRequest = ShareCardRequest(
                                badgeAr = "${h.topicAr} • ${h.gradeCategoryAr}",
                                mainTextAr = "«${h.textAr}»",
                                sourceAr = "${h.narratorAr} • ${h.referenceNumberAr}"
                            )
                        }
                    )
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        } else {
            val filtered = remember(topic, search) {
                IslamicWorshipAndHadithData.hadiths.filter { h ->
                    val matchTopic = topic == "الكل" || h.topicAr == topic
                    val matchSearch = search.isBlank() ||
                        h.textAr.contains(search.trim()) ||
                        h.topicAr.contains(search.trim()) ||
                        h.explanationAr.contains(search.trim())
                    matchTopic && matchSearch
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(IslamicWorshipAndHadithData.hadithTopics) { t ->
                    FilterChip(selected = topic == t, onClick = { topic = t }, label = { Text(t) })
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { h ->
                    val favKey = "hadith:${h.id}"
                    val isFav = favorites.any { it.key == favKey }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SectionBadge(text = "${h.topicAr} • ${h.gradeAr}")
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = {
                                    onToggleFavorite(favKey, "حديث", h.topicAr, h.textAr, "${h.sourceAr} (${h.hadithNumber})")
                                }) {
                                    Icon(if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = {
                                    shareRequest = ShareCardRequest(
                                        badgeAr = "حديث شريف • ${h.gradeAr}",
                                        mainTextAr = "«${h.textAr}»",
                                        sourceAr = "${h.narratorAr} • ${h.sourceAr} (${h.hadithNumber})"
                                    )
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "بطاقة مشاركة")
                                }
                            }
                            Text(
                                text = "«${h.textAr}»",
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 34.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text("الراوي: ${h.narratorAr}  |  ${h.sourceAr} (رقم ${h.hadithNumber})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(2.dp))
                            Text("الشرح: ${h.explanationAr}", style = MaterialTheme.typography.bodyMedium)
                            Text("الفوائد العملية:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            h.benefitsAr.forEach { b ->
                                Text("• $b", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }

    shareRequest?.let { req ->
        ShareCardDialog(request = req, onDismiss = { shareRequest = null })
    }
}

@Composable
private fun HadithScienceCard(
    record: HadithScienceRecord,
    expanded: Boolean,
    isFavorite: Boolean,
    onToggleExpand: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    val isWeakWarning = record.gradeCategoryAr.contains("ضعيف")
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isWeakWarning) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isWeakWarning) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onToggleExpand)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionBadge(text = "${record.topicAr} • ${record.gradeCategoryAr}")
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onToggleFavorite) {
                    Icon(if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, contentDescription = "بطاقة مشاركة")
                }
                IconButton(onClick = onToggleExpand) {
                    Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = if (expanded) "طي" else "توسيع")
                }
            }
            if (isWeakWarning) {
                Text(
                    "تنبيه علمي مهم: يُعرض هذا المثال للتحذير والتمييز العلمي فقط ولا يُنسب جزمًا للنبي ﷺ.",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                text = "«${record.textAr}»",
                fontFamily = AmiriFontFamily,
                fontSize = 19.sp,
                lineHeight = 32.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "الراوي: ${record.narratorAr} • ${record.sourceBookAr} (${record.referenceNumberAr})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            if (expanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("التخريج والمصادر:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(record.takhrijAr, style = MaterialTheme.typography.bodySmall)
                Text("أقوال العلماء في الدرجة:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(record.scholarGradingNotesAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (record.vocabularyAr.isNotEmpty()) {
                    Text("غريب الحديث ومفرداته:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    record.vocabularyAr.forEach { (w, m) ->
                        Text("• $w: $m", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("الشرح:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(record.explanationAr, style = MaterialTheme.typography.bodyMedium)
                if (record.benefitsAr.isNotEmpty()) {
                    Text("الفوائد العلمية والعملية:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    record.benefitsAr.forEach { b ->
                        Text("• $b", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text(
                    "آخر مراجعة: ${record.lastReviewedDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

