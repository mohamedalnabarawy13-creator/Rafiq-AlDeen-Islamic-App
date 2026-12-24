package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Distinct, respectful, minimalist geometric posture/action diagrams for Salah & Wudu steps.
 * Rendered crisply via Compose Canvas matching the emerald & gold aesthetic.
 */
@Composable
fun WorshipStepDiagram(
    diagramType: String,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
            .border(1.dp, primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(52.dp)) {
            val w = size.width
            val h = size.height
            val stroke = 3.2.dp.toPx()

            when (diagramType) {
                "salah_stand" -> {
                    // Standing upright with raised hands (Takbir)
                    drawCircle(primary, radius = 5.5.dp.toPx(), center = Offset(w * 0.5f, h * 0.2f))
                    drawLine(primary, Offset(w * 0.5f, h * 0.32f), Offset(w * 0.5f, h * 0.65f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.25f, h * 0.28f), Offset(w * 0.35f, h * 0.42f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.75f, h * 0.28f), Offset(w * 0.65f, h * 0.42f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.5f, h * 0.65f), Offset(w * 0.42f, h * 0.92f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.5f, h * 0.65f), Offset(w * 0.58f, h * 0.92f), strokeWidth = stroke, cap = StrokeCap.Round)
                }
                "salah_recite" -> {
                    // Standing hands clasped calmly over chest
                    drawCircle(primary, radius = 5.5.dp.toPx(), center = Offset(w * 0.5f, h * 0.2f))
                    drawLine(primary, Offset(w * 0.5f, h * 0.32f), Offset(w * 0.5f, h * 0.65f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.35f, h * 0.45f), Offset(w * 0.65f, h * 0.45f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.5f, h * 0.65f), Offset(w * 0.43f, h * 0.92f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.5f, h * 0.65f), Offset(w * 0.57f, h * 0.92f), strokeWidth = stroke, cap = StrokeCap.Round)
                }
                "salah_ruku" -> {
                    // Bowed 90 degrees straight back
                    drawCircle(primary, radius = 5.dp.toPx(), center = Offset(w * 0.25f, h * 0.44f))
                    drawLine(primary, Offset(w * 0.35f, h * 0.45f), Offset(w * 0.68f, h * 0.45f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.42f, h * 0.45f), Offset(w * 0.45f, h * 0.72f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.68f, h * 0.45f), Offset(w * 0.68f, h * 0.9f), strokeWidth = stroke, cap = StrokeCap.Round)
                }
                "salah_rise" -> {
                    // Straight rising with upward indicator arrow
                    drawCircle(primary, radius = 5.5.dp.toPx(), center = Offset(w * 0.5f, h * 0.22f))
                    drawLine(primary, Offset(w * 0.5f, h * 0.34f), Offset(w * 0.5f, h * 0.68f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.5f, h * 0.68f), Offset(w * 0.43f, h * 0.92f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.5f, h * 0.68f), Offset(w * 0.57f, h * 0.92f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.82f, h * 0.55f), Offset(w * 0.82f, h * 0.25f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.76f, h * 0.33f), Offset(w * 0.82f, h * 0.25f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.88f, h * 0.33f), Offset(w * 0.82f, h * 0.25f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                "salah_sujud" -> {
                    // Ground line + prostration profile
                    drawLine(accent.copy(alpha = 0.5f), Offset(w * 0.08f, h * 0.84f), Offset(w * 0.92f, h * 0.84f), strokeWidth = 2.dp.toPx())
                    drawCircle(primary, radius = 4.8.dp.toPx(), center = Offset(w * 0.25f, h * 0.74f))
                    drawLine(primary, Offset(w * 0.33f, h * 0.71f), Offset(w * 0.62f, h * 0.46f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.62f, h * 0.46f), Offset(w * 0.72f, h * 0.78f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.72f, h * 0.78f), Offset(w * 0.88f, h * 0.78f), strokeWidth = stroke, cap = StrokeCap.Round)
                }
                "salah_sit", "salah_tashahhud" -> {
                    // Seated posture on floor line
                    drawLine(accent.copy(alpha = 0.5f), Offset(w * 0.08f, h * 0.84f), Offset(w * 0.92f, h * 0.84f), strokeWidth = 2.dp.toPx())
                    drawCircle(primary, radius = 5.dp.toPx(), center = Offset(w * 0.62f, h * 0.34f))
                    drawLine(primary, Offset(w * 0.62f, h * 0.44f), Offset(w * 0.62f, h * 0.76f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(primary, Offset(w * 0.62f, h * 0.76f), Offset(w * 0.26f, h * 0.76f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.52f, h * 0.56f), Offset(w * 0.32f, h * 0.64f), strokeWidth = stroke, cap = StrokeCap.Round)
                    if (diagramType == "salah_tashahhud") {
                        drawCircle(Color(0xFFD4AF37), radius = 3.5.dp.toPx(), center = Offset(w * 0.26f, h * 0.58f))
                    }
                }
                else -> {
                    // Clean water droplet + ripple geometric icon for Wudu steps
                    drawCircle(primary, radius = 12.dp.toPx(), center = Offset(w * 0.5f, h * 0.54f), style = Stroke(2.2.dp.toPx()))
                    drawCircle(Color(0xFFD4AF37), radius = 6.dp.toPx(), center = Offset(w * 0.5f, h * 0.54f))
                    val arcTop = when (diagramType) {
                        "wudu_hands" -> h * 0.22f
                        "wudu_face" -> h * 0.28f
                        "wudu_arms" -> h * 0.34f
                        "wudu_head" -> h * 0.18f
                        else -> h * 0.25f
                    }
                    drawLine(primary, Offset(w * 0.5f, arcTop), Offset(w * 0.5f, h * 0.38f), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        }
    }
}
