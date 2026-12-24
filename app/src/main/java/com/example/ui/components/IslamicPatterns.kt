package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Crisp geometric Rub el Hizb eight-pointed Islamic star divider drawn on Canvas.
 */
@Composable
fun IslamicStarDivider(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val gap = 20.dp.toPx()

        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset(0f, cy),
            end = Offset((cx - gap).coerceAtLeast(0f), cy),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = color.copy(alpha = 0.45f),
            start = Offset((cx + gap).coerceAtMost(size.width), cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.dp.toPx()
        )

        val outerR = 7.dp.toPx()
        val innerR = 3.6.dp.toPx()
        val path = Path()
        for (i in 0 until 16) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = i * PI / 8.0
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = color, style = Stroke(width = 1.3.dp.toPx()))
        drawCircle(color = color, radius = 1.6.dp.toPx(), center = Offset(cx, cy))
    }
}
