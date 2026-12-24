package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.local.LibraryBookmarkEntity
import com.example.domain.IslamicKnowledgeData
import com.example.domain.KnowledgeArticle
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QuizAndGuidanceData
import com.example.domain.ReadableLibraryBook
import com.example.ui.components.SectionBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.ShareCardDialog
import com.example.ui.components.ShareCardRequest
import com.example.ui.theme.AmiriFontFamily

@Composable
fun KnowledgeScreen(
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit,
    onSpeakText: (String) -> Boolean = { false },
    onOpenQuiz: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var tabIdx by remember { mutableIntStateOf(0) } // 0 = Daily Facts, 1 = 99 Names of Allah
    var selectedCategory by remember { mutableStateOf("الكل") }
    var expandedName by remember { mutableStateOf<Int?>(null) }
    var shareRequest by remember { mutableStateOf<ShareCardRequest?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "معلومات إسلامية",
            subtitleAr = "المعلومات الموثقة المتجددة وأسماء الله الحسنى",
            onBack = onBack
        )

        TabRow(selectedTabIndex = tabIdx) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("معلومات يومية") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("أسماء الله الحسنى") })
        }

        when (tabIdx) {
            0 -> {
                val filtered = remember(selectedCategory) {
                    if (selectedCategory == "الكل") IslamicKnowledgeData.dailyFacts
                    else IslamicKnowledgeData.dailyFacts.filter { it.categoryAr == selectedCategory }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(IslamicKnowledgeData.factCategories) { cat ->
                        FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { fact ->
                        val favKey = "fact:${fact.id}"
                        val isFav = favorites.any { it.key == favKey }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(fact.categoryAr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                    IconButton(onClick = {
                                        onToggleFavorite(favKey, "معلومة", fact.titleAr, fact.explanationAr, fact.sourceAr)
                                    }) {
                                        Icon(if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = {
                                        shareRequest = ShareCardRequest(
                                            badgeAr = "معلومة يومية • ${fact.categoryAr}",
                                            mainTextAr = "${fact.titleAr}\n\n${fact.benefitAr}",
                                            sourceAr = fact.sourceAr
                                        )
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "بطاقة مشاركة")
                                    }
                                }
                                Text(fact.titleAr, style = MaterialTheme.typography.titleLarge)
                                Text(fact.explanationAr, style = MaterialTheme.typography.bodyMedium)
                                Text("الفائدة: ${fact.benefitAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Text("المصدر: ${fact.sourceAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(14.dp)) }
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("اضغط على أي اسم للشرح والأثر والنطق الصوتي", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                OutlinedButton(onClick = onOpenQuiz) { Text("اختبار الحفظ") }
                            }
                        }
                    }
                    items(IslamicKnowledgeData.asmaUlHusna, key = { it.number }) { name ->
                        val favKey = "name:${name.number}"
                        val isFav = favorites.any { it.key == favKey }
                        val expanded = expandedName == name.number
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedName = if (expanded) null else name.number }
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(name.number.toString(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = name.nameAr,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(name.meaningAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = {
                                        val ok = onSpeakText(name.nameAr)
                                        if (!ok) Toast.makeText(context, "النطق الصوتي العربي غير مثبت على هذا الجهاز.", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = "نطق الاسم")
                                    }
                                    IconButton(onClick = {
                                        onToggleFavorite(favKey, "أسماء الله", name.nameAr, name.meaningAr, "أسماء الله الحسنى")
                                    }) {
                                        Icon(if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { expandedName = if (expanded) null else name.number }) {
                                        Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = "تفاصيل")
                                    }
                                }
                                if (expanded) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("الشرح: ${name.meaningAr}، وهو من الأسماء الحسنى التي يُدعى بها الله تعالى وتُثمر في قلب المسلم تعظيمًا ورجاءً.", style = MaterialTheme.typography.bodyMedium)
                                    Text("الأثر الإيماني: استحضار هذا الاسم عند الدعاء والطاعة يزيد الطمأنينة واليقين بحكمة الله ورحمته.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    TextButton(onClick = {
                                        shareRequest = ShareCardRequest(
                                            badgeAr = "من أسماء الله الحسنى",
                                            mainTextAr = "${name.nameAr}\n\n${name.meaningAr}",
                                            sourceAr = "أسماء الله الحسنى • تطبيق رفيق الدين"
                                        )
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = null)
                                        Spacer(Modifier.padding(4.dp))
                                        Text("مشاركة بطاقة للاسم")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    shareRequest?.let { req ->
        ShareCardDialog(request = req, onDismiss = { shareRequest = null })
    }
}

@Composable
fun OccasionsScreen(onBack: (() -> Unit)? = null) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SectionHeaderRow(
            titleAr = "المناسبات الإسلامية",
            subtitleAr = "عدّ تنازلي هجري تقريبي (يثبت الهلال رسميًا بالرؤية)",
            onBack = onBack
        )
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(IslamicKnowledgeData.occasions, key = { it.id }) { occ ->
                val daysLeft = remember(occ) { PrayerTimeCalculator.daysUntilHijriDate(occ.hijriMonth, occ.hijriDay) }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(occ.nameAr, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            SectionBadge(text = if (daysLeft == 0) "اليوم" else "بعد ~$daysLeft يومًا")
                        }
                        Text(occ.descriptionAr, style = MaterialTheme.typography.bodyMedium)
                        Text("أعمال مستحبة: ${occ.recommendedActsAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun ArticleListSectionScreen(
    titleAr: String,
    subtitleAr: String,
    articles: List<KnowledgeArticle>,
    phase2NoteAr: String,
    onBack: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SectionHeaderRow(titleAr = titleAr, subtitleAr = subtitleAr, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(articles, key = { it.id }) { art ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(art.categoryAr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(art.titleAr, style = MaterialTheme.typography.titleLarge)
                        Text(art.summaryAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(art.contentAr, style = MaterialTheme.typography.bodyMedium)
                        Text("المصدر: ${art.sourceAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(phase2NoteAr, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(14.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun LibraryScreen(
    favorites: List<FavoriteEntity> = emptyList(),
    bookmarks: List<LibraryBookmarkEntity> = emptyList(),
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit = { _, _, _, _, _ -> },
    onSaveBookmark: (bookId: String, chapterIndex: Int) -> Unit = { _, _ -> },
    onDownloadBookPack: (ReadableLibraryBook) -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    var category by remember { mutableStateOf("الكل") }
    var search by remember { mutableStateOf("") }
    var readingBook by remember { mutableStateOf<ReadableLibraryBook?>(null) }

    val filtered = remember(category, search) {
        QuizAndGuidanceData.readableBooks.filter { b ->
            val okCat = category == "الكل" || b.categoryAr == category
            val q = search.trim()
            val okQ = q.isEmpty() || b.titleAr.contains(q) || b.authorAr.contains(q) ||
                b.summaryAr.contains(q) || b.chapters.any { it.first.contains(q) || it.second.contains(q) }
            okCat && okQ
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SectionHeaderRow(
            titleAr = "المكتبة الإسلامية",
            subtitleAr = "مقتطفات تراثية مفتوحة وقابلة للقراءة والحفظ دون انتهاك حقوق النشر",
            onBack = onBack
        )
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("ابحث باسم الكتاب أو داخل النصوص المتاحة...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuizAndGuidanceData.libraryCategories.forEach { cat ->
                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { book ->
                val isFav = favorites.any { it.key == "book:${book.id}" }
                val bm = bookmarks.firstOrNull { it.bookId == book.id }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionBadge(text = book.categoryAr)
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = {
                                onToggleFavorite("book:${book.id}", "كتاب", book.titleAr, book.summaryAr, book.authorAr)
                            }) {
                                Icon(if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "حفظ الكتاب", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onDownloadBookPack(book) }) {
                                Icon(Icons.Rounded.Download, contentDescription = "تنزيل نص الكتاب")
                            }
                        }
                        Text(book.titleAr, style = MaterialTheme.typography.titleLarge)
                        Text("تأليف: ${book.authorAr} • ${book.editionAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(book.summaryAr, style = MaterialTheme.typography.bodyMedium)
                        Text(book.licenseNoteAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(onClick = { readingBook = book }) {
                                Text(if (bm != null) "استكمال (فصل ${bm.lastChapterIndex + 1})" else "قراءة داخل التطبيق")
                            }
                            Text("${book.chapters.size} فصول", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    readingBook?.let { book ->
        val savedIdx = bookmarks.firstOrNull { it.bookId == book.id }?.lastChapterIndex?.coerceIn(0, book.chapters.lastIndex) ?: 0
        var chapterIdx by remember(book.id) { mutableIntStateOf(savedIdx) }
        val (chTitle, chBody) = book.chapters[chapterIdx]
        AlertDialog(
            onDismissRequest = { readingBook = null },
            title = { Text("${book.titleAr} — $chTitle") },
            text = {
                Column(
                    modifier = Modifier.height(340.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(chBody, fontFamily = AmiriFontFamily, fontSize = 20.sp, lineHeight = 32.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (chapterIdx > 0) {
                            OutlinedButton(onClick = {
                                chapterIdx--
                                onSaveBookmark(book.id, chapterIdx)
                            }) { Text("السابق") }
                        }
                        if (chapterIdx < book.chapters.lastIndex) {
                            Button(onClick = {
                                chapterIdx++
                                onSaveBookmark(book.id, chapterIdx)
                            }) { Text("التالي") }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveBookmark(book.id, chapterIdx)
                    readingBook = null
                }) { Text("حفظ الموضع وإغلاق") }
            }
        )
    }
}
