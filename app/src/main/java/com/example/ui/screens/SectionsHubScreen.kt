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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AppSection
import com.example.ui.components.GoldenSectionDivider
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500

/**
 * Organized directory of all 15 approved primary sections of Rafeeq Al-Deen.
 */
@Composable
fun SectionsHubScreen(
    onOpenSection: (AppSection) -> Unit,
    onOpenGlobalSearch: () -> Unit = {},
    onOpenQuiz: () -> Unit = {}
) {
    val allSections = AppSection.entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "جميع الأقسام الرئيسية",
            subtitleAr = "١٥ قسمًا منظّمًا تضم بداخلها كافة الأدوات والخدمات"
        )
        GoldenSectionDivider(modifier = Modifier.padding(horizontal = 16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AssistChip(
                onClick = onOpenGlobalSearch,
                label = { Text("البحث الشامل") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                modifier = Modifier.testTag("hub_open_search")
            )
            AssistChip(
                onClick = onOpenQuiz,
                label = { Text("الاختبارات والمسابقات") },
                leadingIcon = { Icon(Icons.Rounded.Quiz, contentDescription = null) },
                modifier = Modifier.testTag("hub_open_quiz")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(allSections, key = { it.route }) { section ->
                val isClosed = section == AppSection.STORIES
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, Gold500.copy(alpha = if (isClosed) 0.45f else 0.25f), RoundedCornerShape(18.dp))
                        .clickable { onOpenSection(section) }
                        .testTag("section_card_${section.route}"),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = section.icon,
                                contentDescription = section.titleAr,
                                tint = Gold400,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = section.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isClosed) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Gold500.copy(alpha = 0.16f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "مغلقة حاليًا",
                                                tint = Gold400,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "مغلقة حاليًا",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Gold400,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (isClosed) "مغلقة مؤقتًا لمراجعة المحتوى وترتيبه" else section.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (isClosed) Icons.Rounded.Lock else Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = if (isClosed) "مغلقة حاليًا" else "فتح",
                            tint = Gold400.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}
