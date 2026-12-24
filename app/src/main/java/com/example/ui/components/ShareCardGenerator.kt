package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

enum class ShareCardTheme(
    val labelAr: String,
    val bgTop: Int,
    val bgBottom: Int,
    val accentColor: Int,
    val textColor: Int,
    val mutedTextColor: Int
) {
    EMERALD_GOLD("زمردي وذهبي", 0xFF0B3B2E.toInt(), 0xFF041410.toInt(), 0xFFD4AF37.toInt(), 0xFFF7F2E4.toInt(), 0xFFC6D9D2.toInt()),
    IVORY_CLASSIC("عاجي هادئ", 0xFFFBF6E9.toInt(), 0xFFEDE5D2.toInt(), 0xFF8C6B16.toInt(), 0xFF14241F.toInt(), 0xFF4A5D56.toInt()),
    NIGHT_SERENE("ليل زمردي", 0xFF071E18.toInt(), 0xFF020C09.toInt(), 0xFFE2C35D.toInt(), 0xFFFFFFFF.toInt(), 0xFF9EC0B6.toInt())
}

enum class ShareCardSize(val labelAr: String, val width: Int, val height: Int) {
    SQUARE("مربّع 1:1", 1080, 1080),
    STORY("قصة 9:16", 1080, 1920),
    WIDE("عريض 16:9", 1280, 720)
}

object ShareCardGenerator {
    /**
     * Renders verified database text verbatim onto a crisp Bitmap using the bundled Amiri Arabic font.
     * Never invents, modifies, or randomly reshapes religious text.
     */
    fun renderCardBitmap(
        context: Context,
        badgeAr: String,
        mainTextAr: String,
        sourceAr: String,
        theme: ShareCardTheme,
        size: ShareCardSize
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, 0f, size.height.toFloat(),
                theme.bgTop, theme.bgBottom,
                android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.width.toFloat(), size.height.toFloat(), bgPaint)

        // Ornamental double gold frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = theme.accentColor
            strokeWidth = 4f
            alpha = 180
        }
        canvas.drawRoundRect(RectF(42f, 42f, size.width - 42f, size.height - 42f), 28f, 28f, framePaint)
        framePaint.strokeWidth = 1.5f
        framePaint.alpha = 110
        canvas.drawRoundRect(RectF(62f, 62f, size.width - 62f, size.height - 62f), 20f, 20f, framePaint)

        val amiri = runCatching { ResourcesCompat.getFont(context, R.font.amiri) }.getOrNull()
        val uiFont = runCatching { ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic) }.getOrNull()

        val innerWidth = (size.width - 180).coerceAtLeast(300)

        // Badge at top
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = if (size == ShareCardSize.WIDE) 30f else 36f
            typeface = uiFont
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(badgeAr, size.width / 2f, 155f, badgePaint)

        // Main exact text (wrapped via StaticLayout preserving full diacritics)
        val mainSize = when {
            mainTextAr.length > 260 -> if (size == ShareCardSize.WIDE) 34f else 40f
            mainTextAr.length > 140 -> if (size == ShareCardSize.WIDE) 40f else 50f
            else -> if (size == ShareCardSize.WIDE) 48f else 62f
        }
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.textColor
            textSize = mainSize
            typeface = amiri
        }
        val staticLayout = StaticLayout.Builder.obtain(
            mainTextAr, 0, mainTextAr.length, textPaint, innerWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.15f)
            .build()

        val contentY = ((size.height - staticLayout.height) / 2f).coerceAtLeast(210f)
        canvas.save()
        canvas.translate((size.width - innerWidth) / 2f, contentY)
        staticLayout.draw(canvas)
        canvas.restore()

        // Source & footer
        val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.mutedTextColor
            textSize = if (size == ShareCardSize.WIDE) 24f else 28f
            typeface = uiFont
            textAlign = Paint.Align.CENTER
        }
        val footerLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            strokeWidth = 2f
            alpha = 140
        }
        val srcY = size.height - 150f
        canvas.drawLine(size.width * 0.25f, srcY - 46f, size.width * 0.75f, srcY - 46f, footerLine)
        canvas.drawText(sourceAr.take(70), size.width / 2f, srcY, sourcePaint)

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = 24f
            typeface = uiFont
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("رفيق الدين الإسلامي", size.width / 2f, size.height - 96f, brandPaint)

        return bitmap
    }

    fun shareCard(
        context: Context,
        badgeAr: String,
        mainTextAr: String,
        sourceAr: String,
        theme: ShareCardTheme,
        size: ShareCardSize
    ): Result<Unit> = runCatching {
        val bitmap = renderCardBitmap(context, badgeAr, mainTextAr, sourceAr, theme, size)
        val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        val file = File(dir, "rafeeq_card_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$badgeAr\n$mainTextAr\n\nالمصدر: $sourceAr")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(sendIntent, "مشاركة البطاقة الإسلامية"))
    }
}
