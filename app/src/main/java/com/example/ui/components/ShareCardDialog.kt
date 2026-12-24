package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily

data class ShareCardRequest(
    val badgeAr: String,
    val mainTextAr: String,
    val sourceAr: String
)

@Composable
fun ShareCardDialog(
    request: ShareCardRequest,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var theme by remember { mutableStateOf(ShareCardTheme.EMERALD_GOLD) }
    var size by remember { mutableStateOf(ShareCardSize.SQUARE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تصميم بطاقة مشاركة موثّقة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Live faithful preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(theme.bgTop), Color(theme.bgBottom))))
                        .border(2.dp, Color(theme.accentColor).copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(request.badgeAr, style = MaterialTheme.typography.labelSmall, color = Color(theme.accentColor))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = request.mainTextAr,
                            fontFamily = AmiriFontFamily,
                            fontSize = 16.sp,
                            lineHeight = 25.sp,
                            color = Color(theme.textColor),
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(request.sourceAr, style = MaterialTheme.typography.labelSmall, color = Color(theme.mutedTextColor), maxLines = 1)
                    }
                }

                Text("التصميم:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShareCardTheme.entries.forEach { t ->
                        FilterChip(
                            selected = theme == t,
                            onClick = { theme = t },
                            label = { Text(t.labelAr, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("المقاس:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShareCardSize.entries.forEach { s ->
                        FilterChip(
                            selected = size == s,
                            onClick = { size = s },
                            label = { Text(s.labelAr, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text(
                    "يُدرج النص الديني كما هو حرفيًا من المصدر الموثوق دون توليد عشوائي.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val res = ShareCardGenerator.shareCard(
                    context,
                    request.badgeAr,
                    request.mainTextAr,
                    request.sourceAr,
                    theme,
                    size
                )
                if (res.isFailure) {
                    Toast.makeText(context, "تعذّر إنشاء البطاقة: ${res.exceptionOrNull()?.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
                onDismiss()
            }) {
                Text("إنشاء ومشاركة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
