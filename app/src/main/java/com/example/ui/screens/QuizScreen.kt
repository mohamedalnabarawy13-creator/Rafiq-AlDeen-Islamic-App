package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.QuizAttemptEntity
import com.example.domain.QuizAndGuidanceData
import com.example.ui.components.SectionHeaderRow

/**
 * Interactive Islamic Knowledge Quiz with explanations, authentic sources,
 * difficulty selector, retake, and local attempt history — zero forced XP, stars, or levels.
 */
@Composable
fun QuizScreen(
    attempts: List<QuizAttemptEntity>,
    onSaveAttempt: (category: String, difficulty: String, correct: Int, total: Int) -> Unit,
    onBack: (() -> Unit)? = null
) {
    var category by remember { mutableStateOf("الكل") }
    var difficulty by remember { mutableStateOf("الكل") }
    var started by remember { mutableStateOf(false) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val pool = remember(category, difficulty) {
        QuizAndGuidanceData.quizQuestions.filter { q ->
            (category == "الكل" || q.categoryAr == category) &&
                (difficulty == "الكل" || q.difficultyAr == difficulty)
        }.ifEmpty { QuizAndGuidanceData.quizQuestions }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SectionHeaderRow(
            titleAr = "الاختبارات والمسابقات",
            subtitleAr = "أسئلة موثقة بالشروح والمصادر للمراجعة والتعلم الهادئ",
            onBack = onBack
        )

        if (!started) {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text("التصنيف", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(QuizAndGuidanceData.quizCategories) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                }
                item {
                    Text("مستوى الصعوبة", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuizAndGuidanceData.quizDifficulties.forEach { d ->
                            FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d) })
                        }
                    }
                }
                item {
                    Button(
                        onClick = {
                            currentIdx = 0
                            selectedOption = null
                            correctCount = 0
                            finished = false
                            started = true
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("start_quiz_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("بدء الاختبار (${pool.size} سؤال)")
                    }
                }
                if (attempts.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text("سجل المحاولات السابقة (محفوظ محليًا)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    items(attempts.take(8), key = { it.id }) { a ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${a.categoryAr} • ${a.difficultyAr}", style = MaterialTheme.typography.bodyMedium)
                                Text("${a.correctCount} / ${a.totalCount}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        } else if (finished) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("اكتمل الاختبار", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "أجبت بشكل صحيح على $correctCount من ${pool.size} سؤال.",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "الهدف من الاختبارات هو تثبيت العلم النافع بهدوء دون نقاط إجبارية أو منافسة شكلية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                currentIdx = 0
                                selectedOption = null
                                correctCount = 0
                                finished = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("إعادة الاختبار") }
                        OutlinedButton(
                            onClick = { started = false },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("تغيير التصنيف") }
                    }
                }
            }
        } else {
            val q = pool[currentIdx]
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        "سؤال ${currentIdx + 1} من ${pool.size} • ${q.categoryAr} (${q.difficultyAr})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(q.questionAr, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                }
                items(q.optionsAr.indices.toList()) { idx ->
                    val isPicked = selectedOption == idx
                    val isCorrect = idx == q.correctIndex
                    val showFeedback = selectedOption != null
                    val bg = when {
                        showFeedback && isCorrect -> MaterialTheme.colorScheme.primaryContainer
                        showFeedback && isPicked && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .clickable(enabled = selectedOption == null) {
                                selectedOption = idx
                                if (idx == q.correctIndex) correctCount++
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = bg
                    ) {
                        Text(q.optionsAr[idx], modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
                if (selectedOption != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    if (selectedOption == q.correctIndex) "إجابة صحيحة" else "الإجابة الصحيحة: ${q.optionsAr[q.correctIndex]}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(q.explanationAr, style = MaterialTheme.typography.bodyMedium)
                                Text("المصدر: ${q.sourceAr}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (currentIdx < pool.lastIndex) {
                                    currentIdx++
                                    selectedOption = null
                                } else {
                                    onSaveAttempt(category, difficulty, correctCount, pool.size)
                                    finished = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text(if (currentIdx < pool.lastIndex) "السؤال التالي" else "عرض النتيجة")
                        }
                    }
                }
            }
        }
    }
}
