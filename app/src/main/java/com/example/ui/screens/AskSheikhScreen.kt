package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.local.SheikhChatMessageEntity
import com.example.FirebaseInitStatus
import com.example.domain.AiResponseState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GoldenSectionDivider
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.sharePlainText

private val sheikhHeadingRegex = Regex("\\[(.*?)\\]")

@Composable
fun AskSheikhScreen(
    messages: List<SheikhChatMessageEntity>,
    aiState: AiResponseState,
    onSendQuestion: (String) -> Unit,
    onClearChat: () -> Unit,
    favorites: List<FavoriteEntity> = emptyList(),
    onToggleFavorite: (key: String, type: String, title: String, body: String, source: String) -> Unit = { _, _, _, _, _ -> },
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var lastFailedQuestion by remember { mutableStateOf<String?>(null) }
    var fontScaleSp by remember { mutableFloatStateOf(15.5f) }
    var showDiagnosticDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val starters = listOf(
        "هل الأغاني حرام؟ وما الخلاف المعتبر؟",
        "ما حكم جمع الصلاتين في السفر؟",
        "إزاي أخشع في الصلاة وأبطل سرحان؟",
        "ما الفرق بين الزكاة والصدقة بالأدلة؟",
        "هل يجوز صيام القضاء في الأيام البيض بنية واحدة؟"
    )

    LaunchedEffect(messages.size, aiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        SectionHeaderRow(
            titleAr = "اسأل الشيخ",
            subtitleAr = "مساعد إسلامي مرتبط بالموسوعة والمراجع والأدلة",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showDiagnosticDialog = true }, modifier = Modifier.testTag("sheikh_diagnostics_button")) {
                    Icon(Icons.Rounded.Info, contentDescription = "فحص حالة الاتصال والتهيئة", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(
                    onClick = {
                        fontScaleSp = when {
                            fontScaleSp < 17f -> 18f
                            fontScaleSp < 20f -> 21f
                            else -> 15.5f
                        }
                    }
                ) {
                    Icon(Icons.Rounded.FormatSize, contentDescription = "تغيير حجم الخط")
                }
                if (messages.isNotEmpty()) {
                    IconButton(onClick = {
                        lastFailedQuestion = null
                        onClearChat()
                        Toast.makeText(context, "بدأت محادثة جديدة", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Rounded.AddComment, contentDescription = "محادثة جديدة")
                    }
                    IconButton(onClick = {
                        lastFailedQuestion = null
                        onClearChat()
                    }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "مسح المحادثة")
                    }
                }
            }
        )

        // Honest scholarly + RAG grounding disclaimer
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        ) {
            Text(
                text = "تنبيه علمي (يتطلب إنترنت • مؤمّن عبر Firebase App Check): يبحث التطبيق أولًا في مراجع الموسوعة والحديث المحلية ثم يصوغ إجابة منظّمة (الإجابة المباشرة، الشرح، الأدلة، الخلاف المعتبر، المراجع). في الفتاوى الشخصية الحساسة راجع دار الإفتاء المصرية.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                lineHeight = 18.sp
            )
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty() && aiState !is AiResponseState.Loading && aiState !is AiResponseState.Streaming) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            "اكتب سؤالك بالفصحى أو باللهجة المصرية",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "يفهم السياق في الأسئلة المتتابعة — جرّب البدء بسؤال:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        starters.forEach { q ->
                            AssistChip(
                                onClick = {
                                    lastFailedQuestion = q
                                    onSendQuestion(q)
                                },
                                label = { Text(q, style = MaterialTheme.typography.bodySmall) }
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.Start else Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 4.dp else 18.dp,
                            bottomEnd = if (isUser) 18.dp else 4.dp
                        ),
                        color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .widthIn(max = if (isUser) 300.dp else 340.dp)
                            .border(
                                width = 1.dp,
                                color = if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (isUser) {
                                Text(
                                    text = msg.text,
                                    fontSize = fontScaleSp.sp,
                                    lineHeight = (fontScaleSp * 1.55f).sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                FormattedSheikhText(
                                    text = msg.text,
                                    fontSizeSp = fontScaleSp
                                )
                                val favKey = "sheikh:${msg.id}"
                                val isSaved = favorites.any { it.key == favKey }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = {
                                        val title = msg.text.lineSequence().firstOrNull { it.isNotBlank() }?.take(60) ?: "إجابة من اسأل الشيخ"
                                        onToggleFavorite(
                                            favKey,
                                            "إجابة الشيخ",
                                            title,
                                            msg.text,
                                            "اسأل الشيخ (مرتبط بالمراجع المحلية + Firebase AI Logic)"
                                        )
                                        Toast.makeText(
                                            context,
                                            if (isSaved) "أُزيلت من المفضلة" else "حُفظت في المفضلة",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }) {
                                        Icon(
                                            if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "حفظ الإجابة",
                                            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("إجابة", msg.text))
                                        Toast.makeText(context, "تم نسخ الإجابة", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ", modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = {
                                        sharePlainText(context, "إجابة من اسأل الشيخ", "${msg.text}\n\n— تطبيق رفيق الدين الإسلامي")
                                    }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة", modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (aiState is AiResponseState.Loading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("جارٍ البحث في المراجع المحلية وصياغة الإجابة...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (aiState is AiResponseState.Streaming) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            FormattedSheikhText(text = aiState.text, fontSizeSp = fontScaleSp)
                        }
                    }
                }
            }

            if (aiState is AiResponseState.Error) {
                item {
                    ErrorBanner(
                        messageAr = aiState.messageAr,
                        onRetry = {
                            val retryQ = lastFailedQuestion
                                ?: messages.lastOrNull { it.role == "user" }?.text
                            if (!retryQ.isNullOrBlank()) {
                                onSendQuestion(retryQ)
                            }
                        }
                    )
                }
            }
        }

        // Multi-turn follow-up quick actions when an answer is already present
        if (messages.any { it.role == "model" } && aiState !is AiResponseState.Loading && aiState !is AiResponseState.Streaming) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    listOf(
                        "اشرح لي بتفصيل أكثر",
                        "اذكر الأدلة والمصادر الموثوقة",
                        "وضّح الخلاف الفقهي المعتبر"
                    )
                ) { followUp ->
                    AssistChip(
                        onClick = {
                            lastFailedQuestion = followUp
                            onSendQuestion(followUp)
                        },
                        label = { Text(followUp, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        // Composer Row
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("اكتب سؤالك هنا أو استكمل النقاش...") },
                    maxLines = 4,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheikh_question_input")
                )
                Spacer(Modifier.width(8.dp))
                val busy = aiState is AiResponseState.Loading || aiState is AiResponseState.Streaming
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (busy || inputText.isBlank()) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary
                ) {
                    IconButton(
                        enabled = !busy && inputText.isNotBlank(),
                        onClick = {
                            val q = inputText.trim()
                            inputText = ""
                            lastFailedQuestion = q
                            onSendQuestion(q)
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("sheikh_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "إرسال السؤال",
                            tint = if (busy || inputText.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }

    if (showDiagnosticDialog) {
        val resOk = remember { FirebaseInitStatus.checkResourcesPresent(context) }
        val netOk = remember { FirebaseInitStatus.isNetworkConnected(context) }
        val initOk = FirebaseInitStatus.isInitialized
        val appCheckOk = FirebaseInitStatus.appCheckInstalled
        AlertDialog(
            onDismissRequest = { showDiagnosticDialog = false },
            title = { Text("تشخيص حالة «اسأل الشيخ»") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• موارد Firebase داخل النسخة: ${if (resOk) "متوفرة ✓" else "مفقودة ✗"}", style = MaterialTheme.typography.bodySmall)
                    Text("• تهيئة FirebaseApp: ${if (initOk) "مُهيّأة ✓" else "غير مهيّأة ✗"}", style = MaterialTheme.typography.bodySmall)
                    Text("• وضع الأمان (App Check): ${FirebaseInitStatus.appCheckModeAr()} (${if (appCheckOk) "مُثبّت ✓" else "غير مُثبّت"})", style = MaterialTheme.typography.bodySmall)
                    Text("• الاتصال بالإنترنت: ${if (netOk) "متصل ✓" else "غير متصل ✗"}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "• الخصوصية: لا يتم تخزين أو عرض أي مفتاح سري داخل التطبيق.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!initOk || !resOk) {
                        Text(
                            FirebaseInitStatus.diagnosticMessageAr ?: "تأكد من تضمين app/google-services.json عند البناء.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDiagnosticDialog = false }) { Text("إغلاق") }
            }
        )
    }
}

@Composable
private fun FormattedSheikhText(text: String, fontSizeSp: Float) {
    val headingColor = MaterialTheme.colorScheme.primary
    val bodyColor = MaterialTheme.colorScheme.onSurface
    val styled = remember(text, headingColor, bodyColor) {
        buildAnnotatedString {
            val lines = text.split('\n')
            lines.forEachIndexed { idx, line ->
                val trimmed = line.trim()
                if (sheikhHeadingRegex.matches(trimmed)) {
                    withStyle(
                        SpanStyle(
                            color = headingColor,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(trimmed.removePrefix("[").removeSuffix("]"))
                    }
                } else {
                    withStyle(SpanStyle(color = bodyColor)) {
                        append(line)
                    }
                }
                if (idx < lines.lastIndex) append('\n')
            }
        }
    }
    Text(
        text = styled,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * 1.65f).sp
    )
}
