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
 * Full-height double vertical antique-gold side frame matching the attached Al-Fatihah Mushaf reference.
 */
@Composable
fun MushafPageSideFrame(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val outerStroke = 1.4.dp.toPx()
        val innerStroke = 0.85.dp.toPx()
        val outerInset = 3.dp.toPx()
        val innerInset = 7.dp.toPx()

        // Left double vertical gold border
        drawLine(accentColor.copy(alpha = 0.85f), Offset(outerInset, 0f), Offset(outerInset, h), outerStroke)
        drawLine(accentColor.copy(alpha = 0.55f), Offset(innerInset, 0f), Offset(innerInset, h), innerStroke)

        // Right double vertical gold border
        drawLine(accentColor.copy(alpha = 0.85f), Offset(w - outerInset, 0f), Offset(w - outerInset, h), outerStroke)
        drawLine(accentColor.copy(alpha = 0.55f), Offset(w - innerInset, 0f), Offset(w - innerInset, h), innerStroke)
    }
}

/**
 * Ornate horizontal Surah header banner faithfully modeled after the attached Al-Fatihah reference:
 *  - Crisp antique-gold double horizontal bars top and bottom
 *  - Symmetrical curved gold brackets framing scrolling arabesque side medallions
 *  - Pure centered white Uthmani calligraphy ("سُورَةُ الْفَاتِحَةِ")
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
            .height(66.dp)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val thick = 1.8.dp.toPx()
            val thin = 0.9.dp.toPx()
            val goldBright = accentColor.copy(alpha = 0.92f)
            val goldSoft = accentColor.copy(alpha = 0.58f)

            // Outer gold horizontal rectangle framing the whole banner
            drawRect(
                color = goldBright,
                topLeft = Offset(1.dp.toPx(), 2.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 4.dp.toPx()),
                style = Stroke(thick)
            )
            // Inner gold border
            drawRect(
                color = goldSoft,
                topLeft = Offset(5.dp.toPx(), 6.dp.toPx()),
                size = Size(w - 10.dp.toPx(), h - 12.dp.toPx()),
                style = Stroke(thin)
            )

            // Left & right arabesque medallion wings
            val cy = h / 2f
            val leftCenter = w * 0.12f
            val rightCenter = w * 0.88f
            val rOuter = h * 0.34f
            val rInner = h * 0.19f

            listOf(leftCenter, rightCenter).forEachIndexed { idx, cx ->
                val dir = if (idx == 0) 1f else -1f
                // Side tinted gold panel behind filigree
                drawCircle(
                    color = accentColor.copy(alpha = 0.12f),
                    radius = rOuter,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = goldBright,
                    radius = rOuter,
                    center = Offset(cx, cy),
                    style = Stroke(thin)
                )
                // 8-petal islamic rosette
                val star = Path()
                val pts = 8
                for (i in 0 until pts * 2) {
                    val angle = (i * Math.PI / pts).toFloat()
                    val r = if (i % 2 == 0) rOuter * 0.92f else rInner
                    val px = cx + r * cos(angle)
                    val py = cy + r * sin(angle)
                    if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
                }
                star.close()
                drawPath(star, color = goldBright, style = Stroke(thin))
                drawCircle(color = goldBright, radius = 3.2.dp.toPx(), center = Offset(cx, cy))

                // Delicate scrolling vine curls inward toward center title
                val curl = Path().apply {
                    moveTo(cx + dir * rOuter, cy)
                    cubicTo(
                        cx + dir * (rOuter + 12.dp.toPx()), cy - h * 0.28f,
                        cx + dir * (rOuter + 26.dp.toPx()), cy - h * 0.16f,
                        cx + dir * (rOuter + 20.dp.toPx()), cy
                    )
                    cubicTo(
                        cx + dir * (rOuter + 26.dp.toPx()), cy + h * 0.16f,
                        cx + dir * (rOuter + 12.dp.toPx()), cy + h * 0.28f,
                        cx + dir * rOuter, cy
                    )
                }
                drawPath(curl, color = goldSoft, style = Stroke(thin))
            }

            // Inner pointed arch brackets flanking Surah name
            val halfTitleW = w * 0.27f
            listOf(w / 2f - halfTitleW, w / 2f + halfTitleW).forEachIndexed { idx, bx ->
                val dir = if (idx == 0) -1f else 1f
                val arch = Path().apply {
                    moveTo(bx, 6.dp.toPx())
                    quadraticTo(bx + dir * 16.dp.toPx(), cy, bx, h - 6.dp.toPx())
                }
                drawPath(arch, color = goldBright, style = Stroke(thick))
                drawCircle(color = goldBright, radius = 2.6.dp.toPx(), center = Offset(bx + dir * 8.dp.toPx(), cy))
            }
        }

        Text(
            text = "سُورَةُ $surahNameAr",
            fontFamily = AmiriFontFamily,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = inkColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * Ornate gold-outlined circular ayah-end rosette with crisp white Arabic-Indic numeral,
 * faithfully matching the attached Al-Fatihah reference image.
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
        modifier = modifier.size(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val rOuter = size.minDimension / 2f - 1.dp.toPx()
            val rInner = rOuter - 3.dp.toPx()

            // Outer scalloped 10-point gold rosette
            val star = Path()
            val pts = 10
            for (i in 0 until pts * 2) {
                val angle = (i * Math.PI / pts - Math.PI / 2.0).toFloat()
                val r = if (i % 2 == 0) rOuter else rInner
                val x = c.x + r * cos(angle)
                val y = c.y + r * sin(angle)
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            drawPath(star, color = accentColor.copy(alpha = 0.88f), style = Stroke(1.05.dp.toPx()))
            drawCircle(color = accentColor.copy(alpha = 0.14f), radius = rInner)
            drawCircle(color = accentColor.copy(alpha = 0.72f), radius = rInner - 0.8.dp.toPx(), style = Stroke(0.85.dp.toPx()))
        }
        Text(
            text = label,
            fontFamily = AmiriFontFamily,
            fontSize = when {
                ayahNumber >= 100 -> 8.5.sp
                ayahNumber >= 10 -> 10.sp
                else -> 11.5.sp
            },
            fontWeight = FontWeight.Bold,
            color = inkColor,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Subtle gold-framed bottom pill displaying page number and Hizb quarter:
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
            .width(164.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = accentColor.copy(alpha = 0.08f),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            drawRoundRect(
                color = accentColor.copy(alpha = 0.72f),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(h / 2f, h / 2f),
                style = Stroke(1.05.dp.toPx())
            )
            val divX = w * 0.36f
            drawLine(
                color = accentColor.copy(alpha = 0.6f),
                start = Offset(divX, 5.dp.toPx()),
                end = Offset(divX, h - 5.dp.toPx()),
                strokeWidth = 0.9.dp.toPx()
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
                color = inkColor.copy(alpha = 0.94f),
                modifier = Modifier.width(38.dp),
                textAlign = TextAlign.Center
            )
            Text(
                text = hizbLabel,
                fontFamily = AmiriFontFamily,
                fontSize = 11.sp,
                color = accentColor.copy(alpha = 0.92f),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
