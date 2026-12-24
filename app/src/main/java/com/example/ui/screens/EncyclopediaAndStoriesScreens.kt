package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoriteEntity
import com.example.domain.ContentVersionRegistry
import com.example.domain.EncyclopediaData
import com.example.domain.EncyclopediaDossier
import com.example.domain.EncyclopediaEntry
import com.example.domain.GlobalEncyclopedia25Data
import com.example.domain.IslamicLearningData
import com.example.domain.LearningLesson
import com.example.domain.ProphetsAndCompanionsData
import com.example.domain.StoryEntry
import com.example.ui.components.SectionBadge
import com.example.ui.components.ShareCardDialog
import com.example.ui.components.ShareCardRequest
import com.example.ui.theme.AmiriFontFamily

@Composable
fun EncyclopediaFullScreen(
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit,
    onBack: () -> Unit,
    initialBranch: String = "الكل"
) {
    val startLegacy = initialBranch == "تصحيح المفاهيم"
    var activeTab by remember { mutableIntStateOf(if (startLegacy) 2 else 0) } // 0 = 25-Domain Dossiers, 1 = Learning Track, 2 = Detailed Branches / Misconceptions
    var selectedDomain by remember { mutableStateOf("الكل") }
    var selectedBranch by remember { mutableStateOf(initialBranch) }
    var search by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var shareRequest by remember { mutableStateOf<ShareCardRequest?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("encyclopedia_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (initialBranch == "تصحيح المفاهيم") "تصحيح المفاهيم" else "الموسوعة الإسلامية العالمية",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "25 بابًا معرفيًا متعدد المصادر • الإصدار ${ContentVersionRegistry.CURRENT_VERSION} • مراجعة ${ContentVersionRegistry.LAST_REVIEW_DATE}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        TabRow(selectedTabIndex = activeTab) {
            listOf("ملفات (25 بابًا)", "التعلم المنظّم", "مقالات إضافية").forEachIndexed { idx, label ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        when (activeTab) {
            0 -> {
                val filteredDossiers = remember(selectedDomain, search) {
                    val q = search.trim()
                    GlobalEncyclopedia25Data.dossiers.filter { d ->
                        val okDomain = selectedDomain == "الكل" || d.branchAr == selectedDomain
                        val okQ = q.isEmpty() ||
                            d.titleAr.contains(q) ||
                            d.branchAr.contains(q) ||
                            d.definitionAr.contains(q) ||
                            d.quranEvidenceAr.contains(q) ||
                            d.sunnahEvidenceAr.contains(q) ||
                            d.fiqhDifferencesAr.any { it.schoolOrScholarAr.contains(q) || it.opinionAr.contains(q) }
                        okDomain && okQ
                    }
                }
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth().testTag("encyclopedia_search"),
                    placeholder = { Text("ابحث في الـ 25 بابًا والمذاهب والأدلة...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlobalEncyclopedia25Data.all25Domains.forEach { domain ->
                        FilterChip(
                            selected = selectedDomain == domain,
                            onClick = { selectedDomain = domain },
                            label = { Text(domain) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredDossiers, key = { it.id }) { dossier ->
                        val isFav = favorites.any { it.key == "dos:${dossier.id}" }
                        val expanded = expandedId == dossier.id
                        EncyclopediaDossierCard(
                            dossier = dossier,
                            expanded = expanded,
                            isFavorite = isFav,
                            onToggleExpand = { expandedId = if (expanded) null else dossier.id },
                            onToggleFavorite = {
                                onToggleFavorite(
                                    "dos:${dossier.id}",
                                    "الموسوعة",
                                    dossier.titleAr,
                                    dossier.definitionAr,
                                    dossier.sources.firstOrNull()?.sourceNameAr ?: "الموسوعة v${dossier.version}"
                                )
                            },
                            onShare = {
                                shareRequest = ShareCardRequest(
                                    badgeAr = dossier.branchAr,
                                    mainTextAr = "${dossier.titleAr}\n\n${dossier.definitionAr}",
                                    sourceAr = dossier.sources.firstOrNull()?.sourceNameAr ?: "الموسوعة الإسلامية"
                                )
                            },
                            onOpenRelatedDossier = { relId ->
                                selectedDomain = "الكل"
                                search = ""
                                expandedId = relId
                            }
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "مسار علمي هادئ ومرتب مع مسرد للمصطلحات وأسئلة مراجعة وربط مباشر بملفات الموسوعة — دون نقاط أو مستويات إجبارية.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    items(IslamicLearningData.lessons, key = { it.id }) { lesson ->
                        LearningLessonCard(
                            lesson = lesson,
                            expanded = expandedId == lesson.id,
                            onToggleExpand = { expandedId = if (expandedId == lesson.id) null else lesson.id },
                            onOpenLinkedDossier = { dId ->
                                activeTab = 0
                                selectedDomain = "الكل"
                                expandedId = dId
                            }
                        )
                    }
                }
            }

            else -> {
                val filtered = remember(selectedBranch, search) {
                    EncyclopediaData.entries.filter { entry ->
                        val matchesBranch = selectedBranch == "الكل" || entry.branchAr == selectedBranch
                        val q = search.trim()
                        val matchesSearch = q.isEmpty() ||
                            entry.titleAr.contains(q) ||
                            entry.branchAr.contains(q) ||
                            entry.introAr.contains(q) ||
                            entry.subSections.any { it.headingAr.contains(q) || it.bodyAr.contains(q) }
                        matchesBranch && matchesSearch
                    }
                }
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("ابحث في المقالات التفصيلية...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EncyclopediaData.branches.forEach { branch ->
                        FilterChip(
                            selected = selectedBranch == branch,
                            onClick = { selectedBranch = branch },
                            label = { Text(branch) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        val isFav = favorites.any { it.key == "enc:${entry.id}" }
                        val expanded = expandedId == entry.id
                        EncyclopediaEntryCard(
                            entry = entry,
                            expanded = expanded,
                            isFavorite = isFav,
                            onToggleExpand = { expandedId = if (expanded) null else entry.id },
                            onToggleFavorite = {
                                onToggleFavorite("enc:${entry.id}", "الموسوعة", entry.titleAr, entry.introAr, entry.sourceAr)
                            },
                            onShare = {
                                shareRequest = ShareCardRequest(
                                    badgeAr = entry.branchAr,
                                    mainTextAr = "${entry.titleAr}\n\n${entry.introAr}",
                                    sourceAr = entry.sourceAr
                                )
                            }
                        )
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
private fun EncyclopediaDossierCard(
    dossier: EncyclopediaDossier,
    expanded: Boolean,
    isFavorite: Boolean,
    onToggleExpand: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onOpenRelatedDossier: (String) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionBadge(text = "${dossier.domainNumber}. ${dossier.branchAr}")
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "حفظ في المفضلة",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة بطاقة")
                    }
                    IconButton(onClick = onToggleExpand) {
                        Icon(
                            if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "طي" else "توسيع"
                        )
                    }
                }
            }
            Text(dossier.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(dossier.definitionAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (expanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                if (dossier.statusInIslamAr.isNotBlank()) {
                    Text("المكانة والحكم في الإسلام", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(dossier.statusInIslamAr, style = MaterialTheme.typography.bodyMedium)
                }
                if (dossier.quranEvidenceAr.isNotBlank() || dossier.sunnahEvidenceAr.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("الأدلة من القرآن والسنة", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            if (dossier.quranEvidenceAr.isNotBlank()) {
                                Text(dossier.quranEvidenceAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.bodyLarge)
                            }
                            if (dossier.sunnahEvidenceAr.isNotBlank()) {
                                Text(dossier.sunnahEvidenceAr, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (dossier.conditionsAr.isNotEmpty()) {
                    DossierBulletBlock("الشروط", dossier.conditionsAr)
                }
                if (dossier.pillarsAr.isNotEmpty()) {
                    DossierBulletBlock("الأركان", dossier.pillarsAr)
                }
                if (dossier.obligationsAr.isNotEmpty()) {
                    DossierBulletBlock("الواجبات", dossier.obligationsAr)
                }
                if (dossier.sunanAr.isNotEmpty()) {
                    DossierBulletBlock("السنن والمستحبات", dossier.sunanAr)
                }
                if (dossier.invalidatorsAr.isNotEmpty()) {
                    DossierBulletBlock("المبطلات والنواقض", dossier.invalidatorsAr)
                }
                dossier.rulingsAndDetailsAr.forEach { sub ->
                    Text(sub.headingAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(sub.bodyAr, style = MaterialTheme.typography.bodyMedium)
                }
                if (dossier.commonMistakesAr.isNotEmpty()) {
                    DossierBulletBlock("أخطاء شائعة يُنبّه عليها", dossier.commonMistakesAr)
                }
                if (dossier.fiqhDifferencesAr.isNotEmpty()) {
                    Text("مقارنة الأقوال والمذاهب الفقهية (منسوبة لمصادرها)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    dossier.fiqhDifferencesAr.forEach { op ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(op.schoolOrScholarAr, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(op.opinionAr, style = MaterialTheme.typography.bodySmall)
                                Text("الدليل: ${op.evidenceAr} • المصدر: ${op.sourceAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                if (dossier.faqsAr.isNotEmpty()) {
                    Text("أسئلة متكررة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    dossier.faqsAr.forEach { (q, a) ->
                        Text("؟ $q", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(a, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (dossier.benefitsAr.isNotEmpty()) {
                    DossierBulletBlock("الفوائد والثمار العملية", dossier.benefitsAr)
                }
                if (dossier.sources.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("المصادر والتوثيق", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    dossier.sources.forEach { src ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "• ${src.sourceNameAr}${if (src.authorAr.isNotBlank()) " — ${src.authorAr}" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                val meta = listOf(src.volumeAndPageAr, src.referenceNumberAr, src.hadithGradeAr, src.verificationStatusAr)
                                    .filter { it.isNotBlank() }.joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (src.url.startsWith("https://")) {
                                IconButton(onClick = { runCatching { uriHandler.openUri(src.url) } }) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = "فتح المصدر", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
                if (dossier.relatedDossierIds.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        dossier.relatedDossierIds.forEach { relId ->
                            val rel = GlobalEncyclopedia25Data.dossiers.firstOrNull { it.id == relId }
                            if (rel != null) {
                                OutlinedButton(onClick = { onOpenRelatedDossier(rel.id) }) {
                                    Text("ملف مرتبط: ${rel.branchAr}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
                Text(
                    "الإصدار ${dossier.version} • آخر مراجعة: ${dossier.lastReviewedDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DossierBulletBlock(heading: String, itemsList: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(heading, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        itemsList.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun LearningLessonCard(
    lesson: LearningLesson,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenLinkedDossier: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionBadge(text = "${lesson.orderNumber}. ${lesson.trackAr} • ${lesson.levelAr}")
                Spacer(Modifier.weight(1f))
                Icon(
                    if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "طي الدرس" else "عرض الدرس"
                )
            }
            Text(lesson.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(lesson.summaryAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (expanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(lesson.contentAr, style = MaterialTheme.typography.bodyMedium)
                if (lesson.glossary.isNotEmpty()) {
                    Text("مسرد المصطلحات:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    lesson.glossary.forEach { term ->
                        Text("• ${term.termAr}: ${term.definitionAr} (${term.sourceAr})", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (lesson.reviewQuestions.isNotEmpty()) {
                    Text("أسئلة المراجعة والفهم:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    lesson.reviewQuestions.forEach { (q, a) ->
                        Text("؟ $q — الإجابة: $a", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("المرجع: ${lesson.sourceAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                lesson.linkedDossierId?.let { dId ->
                    OutlinedButton(onClick = { onOpenLinkedDossier(dId) }) {
                        Text("فتح ملف الموسوعة المرتبط")
                    }
                }
            }
        }
    }
}

@Composable
private fun EncyclopediaEntryCard(
    entry: EncyclopediaEntry,
    expanded: Boolean,
    isFavorite: Boolean,
    onToggleExpand: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionBadge(text = entry.branchAr)
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "حفظ في المفضلة",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة بطاقة")
                    }
                    IconButton(onClick = onToggleExpand) {
                        Icon(
                            if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "طي" else "توسيع"
                        )
                    }
                }
            }
            Text(entry.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(entry.introAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (expanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                entry.subSections.forEach { sub ->
                    Text(sub.headingAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(sub.bodyAr, style = MaterialTheme.typography.bodyMedium)
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("الدليل", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(entry.evidenceAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(4.dp))
                        Text("المصدر: ${entry.sourceAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (entry.benefitsAr.isNotEmpty()) {
                    Text("الفوائد العملية", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    entry.benefitsAr.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                }
                if (entry.relatedQuestionsAr.isNotEmpty()) {
                    Text("أسئلة مرتبطة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    entry.relatedQuestionsAr.forEach { Text("؟ $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                }
            }
        }
    }
}

@Composable
fun StoriesFullScreen(
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("الكل") }
    var search by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var shareRequest by remember { mutableStateOf<ShareCardRequest?>(null) }

    val filtered = remember(selectedCategory, search) {
        ProphetsAndCompanionsData.stories.filter { st ->
            val okCat = selectedCategory == "الكل" || st.categoryAr == selectedCategory
            val q = search.trim()
            val okQ = q.isEmpty() || st.titleAr.contains(q) || st.summaryAr.contains(q) || st.timelineEventsAr.any { it.contains(q) }
            okCat && okQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("stories_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("قصص الأنبياء والسيرة والصحابة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("روايات موثقة بترتيب الأحداث وتمييز الصحيح من الضعيف", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().testTag("stories_search"),
            placeholder = { Text("ابحث عن نبي أو صحابي أو غزوة...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProphetsAndCompanionsData.categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { story ->
                val isFav = favorites.any { it.key == "story:${story.id}" }
                val expanded = expandedId == story.id
                StoryEntryCard(
                    story = story,
                    expanded = expanded,
                    isFavorite = isFav,
                    onToggleExpand = { expandedId = if (expanded) null else story.id },
                    onToggleFavorite = {
                        onToggleFavorite("story:${story.id}", "قصص وسيرة", story.titleAr, story.summaryAr, story.authenticityNoteAr)
                    },
                    onShare = {
                        shareRequest = ShareCardRequest(
                            badgeAr = story.categoryAr,
                            mainTextAr = "${story.titleAr}\n\n${story.summaryAr}",
                            sourceAr = story.relatedVersesAr
                        )
                    }
                )
            }
        }
    }

    shareRequest?.let { req ->
        ShareCardDialog(request = req, onDismiss = { shareRequest = null })
    }
}

@Composable
private fun StoryEntryCard(
    story: StoryEntry,
    expanded: Boolean,
    isFavorite: Boolean,
    onToggleExpand: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionBadge(text = story.categoryAr)
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "حفظ القصة",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة بطاقة")
                    }
                    IconButton(onClick = onToggleExpand) {
                        Icon(
                            if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "طي" else "عرض التفاصيل"
                        )
                    }
                }
            }
            Text(story.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(story.summaryAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (expanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text("تسلسل الأحداث", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                story.timelineEventsAr.forEachIndexed { idx, ev ->
                    Text("${idx + 1}. $ev", style = MaterialTheme.typography.bodyMedium)
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("الآيات والشواهد", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(story.relatedVersesAr, fontFamily = AmiriFontFamily, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Text("الدروس المستفادة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                story.lessonsAr.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        story.authenticityNoteAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
