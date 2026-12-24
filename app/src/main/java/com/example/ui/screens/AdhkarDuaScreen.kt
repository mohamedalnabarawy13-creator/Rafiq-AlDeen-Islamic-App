package com.example.ui.screens

import android.view.HapticFeedbackConstants
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.local.TasbihCounterEntity
import com.example.domain.AiResponseState
import com.example.domain.ExpandedDuaCatalog
import com.example.domain.IslamicWorshipAndHadithData
import com.example.ui.components.ErrorBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.sharePlainText
import com.example.ui.theme.AmiriFontFamily

@Composable
fun AdhkarDuaScreen(
    favorites: List<FavoriteEntity>,
    tasbihCounters: List<TasbihCounterEntity>,
    duaAiState: AiResponseState,
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit,
    onIncrementTasbih: (TasbihCounterEntity) -> Unit,
    onResetTasbih: (TasbihCounterEntity) -> Unit,
    onAddCustomTasbih: (String, Int) -> Unit,
    onFindDua: (String) -> Unit,
    onFindMoreDuas: (need: String, previousText: String) -> Unit = { need, _ -> onFindDua(need) },
    onSpeakText: (String) -> Boolean = { false },
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val view = LocalView.current
    var tabIdx by remember { mutableIntStateOf(0) } // 0 = Adhkar, 1 = Tasbih, 2 = Dua by Need
    var selectedCategory by remember { mutableStateOf("الكل") }
    var selectedTasbihId by remember { mutableStateOf("t1") }
    var selectedNeedCategory by remember { mutableStateOf("الكل") }
    var maathurFilter by remember { mutableStateOf<Boolean?>(null) } // null = all, true = maathur, false = general
    var duaSearchQuery by remember { mutableStateOf("") }
    var showAddTasbih by remember { mutableStateOf(false) }
    var needQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "الأذكار والدعاء",
            subtitleAr = "الأذكار المأثورة والسبحة الإلكترونية والدعاء حسب حاجتك (١٦ بابًا)",
            onBack = onBack
        )

        TabRow(selectedTabIndex = tabIdx) {
            listOf("الأذكار والأدعية", "السبحة", "حسب حاجتك").forEachIndexed { i, title ->
                Tab(
                    selected = tabIdx == i,
                    onClick = { tabIdx = i },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        when (tabIdx) {
            0 -> {
                val filtered = remember(selectedCategory) {
                    if (selectedCategory == "الكل") IslamicWorshipAndHadithData.adhkarList
                    else IslamicWorshipAndHadithData.adhkarList.filter { it.categoryAr == selectedCategory }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(IslamicWorshipAndHadithData.adhkarCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        val favKey = "dhikr:${item.id}"
                        val isFav = favorites.any { it.key == favKey }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (item.isPropheticMaathur) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Text(
                                            text = if (item.isPropheticMaathur) "مأثور موثق • ${item.repeatCount}×" else "دعاء عام • غير منسوب للنبي ﷺ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.isPropheticMaathur) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.weight(1f))
                                    IconButton(onClick = {
                                        val ok = onSpeakText(item.textAr)
                                        if (!ok) Toast.makeText(context, "الصوت الاصطناعي العربي غير متاح على هذا الجهاز", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = "قراءة بصوت اصطناعي")
                                    }
                                    IconButton(onClick = {
                                        onToggleFavorite(favKey, "ذكر", item.titleAr, item.textAr, item.sourceAr)
                                    }) {
                                        Icon(if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = {
                                        sharePlainText(context, item.titleAr, "${item.textAr}\n\nالمصدر: ${item.sourceAr}")
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                                    }
                                }
                                Text(item.titleAr, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = item.textAr,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 36.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (item.virtueAr.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("الفضل: ${item.virtueAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("المصدر: ${item.sourceAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(14.dp)) }
                }
            }

            1 -> {
                val activeCounter = tasbihCounters.firstOrNull { it.id == selectedTasbihId } ?: tasbihCounters.firstOrNull()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(tasbihCounters, key = { it.id }) { c ->
                            FilterChip(
                                selected = activeCounter?.id == c.id,
                                onClick = { selectedTasbihId = c.id },
                                label = { Text(c.labelAr, maxLines = 1) }
                            )
                        }
                        item {
                            IconButton(onClick = { showAddTasbih = true }) {
                                Icon(Icons.Rounded.Add, contentDescription = "إضافة ذكر جديد")
                            }
                        }
                    }

                    Spacer(Modifier.weight(0.5f))
                    if (activeCounter != null) {
                        Text(
                            text = activeCounter.labelAr,
                            fontFamily = AmiriFontFamily,
                            fontSize = 26.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(20.dp))

                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                .clickable {
                                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                    onIncrementTasbih(activeCounter)
                                }
                                .testTag("tasbih_tap_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = activeCounter.count.toString(),
                                    fontSize = 58.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "من ${activeCounter.target}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = "إجمالي التسابيح المحفوظة لهذا الذكر: ${activeCounter.totalLifetime}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(onClick = { onResetTasbih(activeCounter) }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("تصفير العداد الحالي")
                        }
                    }
                    Spacer(Modifier.weight(1f))
                }
            }

            else -> {
                val needDuas = remember(selectedNeedCategory, maathurFilter, duaSearchQuery) {
                    ExpandedDuaCatalog.filterBy(selectedNeedCategory, maathurFilter, duaSearchQuery)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "تصفّح مكتبة الدعاء (${ExpandedDuaCatalog.allDuas.size} دعاء موثّق ومصنّف في ١٦ بابًا دون إنترنت)، أو اكتب مشكلتك بالفصحى أو المصرية ليقترح لك المساعد الذكي أدعية مأثورة وعامة مع فصل صريح بينهما.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = needQuery,
                            onValueChange = { needQuery = it },
                            label = { Text("ما الذي تحتاجه أو يشغلك؟ (خدمة ذكية متصلة)") },
                            placeholder = { Text("مثال: زعلان ومخنوق، أو قلقان قبل الامتحان") },
                            minLines = 2,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dua_need_input")
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onFindDua(needQuery) },
                            enabled = needQuery.trim().isNotEmpty() && duaAiState !is AiResponseState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("dua_need_submit"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("اقترح لي الأدعية المناسبة")
                        }
                    }

                    when (duaAiState) {
                        is AiResponseState.Loading -> item {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(10.dp))
                                Text("جارٍ البحث في المكتبة المحلية واختيار الأدعية المناسبة...")
                            }
                        }
                        is AiResponseState.Streaming -> item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            ) {
                                Text(duaAiState.text, style = MaterialTheme.typography.bodyMedium, lineHeight = 26.sp, modifier = Modifier.padding(14.dp))
                            }
                        }
                        is AiResponseState.Success -> item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(duaAiState.text, style = MaterialTheme.typography.bodyMedium, lineHeight = 26.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            val ok = onSpeakText(duaAiState.text)
                                            if (!ok) Toast.makeText(context, "الصوت الاصطناعي العربي غير متاح", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                            Spacer(Modifier.width(4.dp))
                                            Text("استماع (اصطناعي)")
                                        }
                                        OutlinedButton(onClick = {
                                            sharePlainText(context, "أدعية مناسبة", duaAiState.text)
                                        }) {
                                            Icon(Icons.Rounded.Share, contentDescription = null)
                                            Spacer(Modifier.width(4.dp))
                                            Text("مشاركة")
                                        }
                                    }
                                    Button(
                                        onClick = { onFindMoreDuas(needQuery, duaAiState.text) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("عرض المزيد من الأدعية")
                                    }
                                }
                            }
                        }
                        is AiResponseState.Error -> item {
                            ErrorBanner(messageAr = duaAiState.messageAr, onRetry = { onFindDua(needQuery) })
                        }
                        AiResponseState.Idle -> Unit
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "مكتبة الدعاء حسب الحاجة (١٦ مجالًا • ${ExpandedDuaCatalog.allDuas.size} دعاء دون إنترنت)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = duaSearchQuery,
                            onValueChange = { duaSearchQuery = it },
                            placeholder = { Text("ابحث داخل الأدعية والمصادر...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = maathurFilter == null, onClick = { maathurFilter = null }, label = { Text("الكل") })
                            FilterChip(selected = maathurFilter == true, onClick = { maathurFilter = true }, label = { Text("مأثور موثق") })
                            FilterChip(selected = maathurFilter == false, onClick = { maathurFilter = false }, label = { Text("دعاء عام") })
                        }
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ExpandedDuaCatalog.categories) { cat ->
                                val cnt = ExpandedDuaCatalog.countInCategory(cat)
                                FilterChip(
                                    selected = selectedNeedCategory == cat,
                                    onClick = { selectedNeedCategory = cat },
                                    label = { Text("$cat ($cnt)") }
                                )
                            }
                        }
                    }

                    items(needDuas, key = { it.id }) { dua ->
                        val favKey = "dua_cat:${dua.id}"
                        val isFav = favorites.any { it.key == favKey }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (dua.isMaathur) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Text(
                                            text = if (dua.isMaathur) "${dua.needCategoryAr} • مأثور موثق" else "${dua.needCategoryAr} • دعاء عام",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (dua.isMaathur) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.weight(1f))
                                    IconButton(onClick = {
                                        val ok = onSpeakText(dua.textAr)
                                        if (!ok) Toast.makeText(context, "الصوت الاصطناعي العربي غير متاح", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = "قراءة بصوت اصطناعي")
                                    }
                                    IconButton(onClick = {
                                        onToggleFavorite(favKey, "دعاء", dua.titleAr, dua.textAr, dua.sourceAr)
                                    }) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "حفظ الدعاء",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = {
                                        sharePlainText(context, dua.titleAr, "${dua.textAr}\n\nالمصدر: ${dua.sourceAr}")
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة الدعاء")
                                    }
                                }
                                Text(dua.titleAr, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = dua.textAr,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 35.sp
                                )
                                if (dua.explanationAr.isNotBlank()) {
                                    Text(dua.explanationAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Text("المصدر: ${dua.sourceAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(14.dp)) }
                }
            }
        }
    }

    if (showAddTasbih) {
        var newLabel by remember { mutableStateOf("") }
        var newTarget by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = { showAddTasbih = false },
            title = { Text("إضافة ذكر للسبحة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newLabel, onValueChange = { newLabel = it }, label = { Text("نص الذكر") })
                    OutlinedTextField(value = newTarget, onValueChange = { if (it.all { c -> c.isDigit() }) newTarget = it }, label = { Text("الهدف (مثال: 33 أو 100)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddCustomTasbih(newLabel, newTarget.toIntOrNull() ?: 33)
                    showAddTasbih = false
                }) { Text("إضافة") }
            },
            dismissButton = { TextButton(onClick = { showAddTasbih = false }) { Text("إلغاء") } }
        )
    }
}
