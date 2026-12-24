package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.QuranMetadata
import com.example.ui.theme.AmiriFontFamily
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ornate horizontal Surah header banner inspired by classic Madinah Mushaf & Ayah app.
 * Pure Compose Canvas vector filigree — scales crisply on every screen density and theme.
 */
@Composable
fun MushafSurahBanner(
    surahNameAr: String,
    inkColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val strokeThin = 1.dp.toPx()
            val strokeMed = 1.4.dp.toPx()
            val frameColor = accentColor.copy(alpha = 0.62f)
            val detailColor = accentColor.copy(alpha = 0.38f)

            // Outer double border
            drawRoundRect(
                color = frameColor,
                topLeft = Offset(2.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 4.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(strokeMed)
            )
            drawRoundRect(
                color = detailColor,
                topLeft = Offset(6.dp.toPx(), 4.dp.toPx()),
                size = Size(w - 12.dp.toPx(), h - 8.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(strokeThin)
            )

            // Side 8-point rosettes & geometric vine strokes (left & right wings)
            val rosettePositions = listOf(w * 0.14f, w * 0.86f)
            rosettePositions.forEach { cx ->
                val cy = h / 2f
                val rOuter = h * 0.32f
                val rInner = h * 0.17f
                drawCircle(color = detailColor, radius = rOuter, center = Offset(cx, cy), style = Stroke(strokeThin))
                val path = Path()
                val pts = 8
                for (i in 0 until pts * 2) {
                    val rad = (i * Math.PI / pts).toFloat()
                    val r = if (i % 2 == 0) rOuter else rInner
                    val px = cx + r * cos(rad)
                    val py = cy + r * sin(rad)
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = frameColor.copy(alpha = 0.45f), style = Stroke(strokeThin))
                drawCircle(color = frameColor, radius = 3.dp.toPx(), center = Offset(cx, cy))
            }

            // Inner arch brackets framing the Surah title
            val titleHalfW = w * 0.24f
            listOf(w / 2f - titleHalfW, w / 2f + titleHalfW).forEachIndexed { idx, bx ->
                val dir = if (idx == 0) -1f else 1f
                val bracket = Path().apply {
                    moveTo(bx, 4.dp.toPx())
                    quadraticTo(bx + dir * 14.dp.toPx(), h / 2f, bx, h - 4.dp.toPx())
                }
                drawPath(bracket, color = frameColor, style = Stroke(strokeMed))
            }

            // Subtle side horizontal ornament lines
            drawLine(detailColor, Offset(14.dp.toPx(), h / 2f), Offset(w * 0.08f, h / 2f), strokeThin)
            drawLine(detailColor, Offset(w * 0.92f, h / 2f), Offset(w - 14.dp.toPx(), h / 2f), strokeThin)
        }

        Text(
            text = "سُورَةُ $surahNameAr",
            fontFamily = AmiriFontFamily,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = inkColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * Ornate circular ayah-end rosette containing the Arabic-Indic ayah numeral.
 */
@Composable
fun MushafAyahMarker(
    ayahNumber: Int,
    inkColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val label = QuranMetadata.toArabicDigits(ayahNumber)
    Box(
        modifier = modifier.size(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val rOuter = size.minDimension / 2f - 1.5.dp.toPx()
            val rInner = rOuter - 2.6.dp.toPx()

            // Outer scalloped 8-point ring
            val star = Path()
            val pts = 8
            for (i in 0 until pts * 2) {
                val angle = (i * Math.PI / pts - Math.PI / 2.0).toFloat()
                val r = if (i % 2 == 0) rOuter else rInner
                val x = c.x + r * cos(angle)
                val y = c.y + r * sin(angle)
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            drawPath(star, color = accentColor.copy(alpha = 0.72f), style = Stroke(1.dp.toPx()))
            drawCircle(color = accentColor.copy(alpha = 0.16f), radius = rInner)
            drawCircle(color = accentColor.copy(alpha = 0.55f), radius = rInner, style = Stroke(0.75.dp.toPx()))
        }
        Text(
            text = label,
            fontFamily = AmiriFontFamily,
            fontSize = if (ayahNumber >= 100) 8.5.sp else 10.sp,
            fontWeight = FontWeight.Bold,
            color = inkColor,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Bottom-left ornate pill badge matching the Ayah Mushaf footer:
 * e.g.  [ ١/٤ الحزب ٥٤ | ٥٣٤ ]
 */
@Composable
fun MushafFooterPill(
    hizbQuarter: Int,
    pageNumber: Int,
    inkColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val hizbLabel = QuranMetadata.formatHizbQuarterLabel(hizbQuarter)
    val pageLabel = QuranMetadata.toArabicDigits(pageNumber)

    Box(
        modifier = modifier
            .height(28.dp)
            .width(156.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = accentColor.copy(alpha = 0.10f),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            drawRoundRect(
                color = accentColor.copy(alpha = 0.55f),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(h / 2f, h / 2f),
                style = Stroke(1.dp.toPx())
            )
            // Vertical divider between Hizb and Page
            val divX = w * 0.36f
            drawLine(
                color = accentColor.copy(alpha = 0.45f),
                start = Offset(divX, 5.dp.toPx()),
                end = Offset(divX, h - 5.dp.toPx()),
                strokeWidth = 0.8.dp.toPx()
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = pageLabel,
                fontFamily = AmiriFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = inkColor.copy(alpha = 0.9f),
                modifier = Modifier.width(38.dp),
                textAlign = TextAlign.Center
            )
            Text(
                text = hizbLabel,
                fontFamily = AmiriFontFamily,
                fontSize = 11.sp,
                color = inkColor.copy(alpha = 0.82f),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
