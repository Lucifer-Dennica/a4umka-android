package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.*

object MissingLetterPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val greenDark = Color.parseColor("#33691E")
    private val cellFill = Color.parseColor("#E8F5E9")
    private val cellBorder = Color.parseColor("#A5D6A7")
    private val gapBorder = Color.parseColor("#E57373")
    private val answerColor = Color.parseColor("#E65100")
    private val grayColor = Color.GRAY
    private val borderColor = Color.parseColor("#D4D4C8")

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    fun generatePreview(config: MissingLetterConfig, context: Context): List<Bitmap> {
        val sheets = MissingLetterData.buildSheets(config)
        val pages = mutableListOf<Bitmap>()
        sheets.forEachIndexed { i, sheet ->
            val bmp = newBitmap(); drawPage(Canvas(bmp), sheet, config, false, i + 1); pages.add(bmp)
            if (config.addAnswers) {
                val ab = newBitmap(); drawPage(Canvas(ab), sheet, config, true, i + 1); pages.add(ab)
            }
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: MissingLetterConfig, context: Context) {
        val sheets = MissingLetterData.buildSheets(config)
        var pageNum = 1
        sheets.forEachIndexed { i, sheet ->
            var info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            var page = document.startPage(info)
            page.canvas.drawColor(Color.WHITE)
            drawPage(page.canvas, sheet, config, false, i + 1)
            document.finishPage(page)
            if (config.addAnswers) {
                info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                page = document.startPage(info)
                page.canvas.drawColor(Color.WHITE)
                drawPage(page.canvas, sheet, config, true, i + 1)
                document.finishPage(page)
            }
        }
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp); c.drawColor(Color.WHITE); return bmp
    }

    private fun drawPage(canvas: Canvas, sheet: List<MissingLetterData.GapWord>, config: MissingLetterConfig, isAnswer: Boolean, sheetNum: Int) {
        val margin = 40f
        val chip = when (config.mode) {
            GapMode.VOWEL -> "Гласная"
            GapMode.ANY -> "Любая буква"
            GapMode.TWO -> "Два пропуска"
        }
        drawHeader(canvas, margin, chip, isAnswer)

        val title = if (isAnswer) "Ответ" else "Пропущенная буква"
        val sub = if (isAnswer) "для проверки" else when (config.mode) {
            GapMode.VOWEL -> "впиши пропущенную гласную — подскажет картинка"
            GapMode.ANY -> "впиши пропущенную букву — подскажет картинка"
            GapMode.TWO -> "впиши две пропущенные буквы — подскажет картинка"
        }
        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 28f; color = greenDark; typeface = cursive; textAlign = Paint.Align.CENTER }
        canvas.drawText(title, PAGE_WIDTH / 2f, 84f, titlePaint)
        val subPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        canvas.drawText(sub, PAGE_WIDTH / 2f, 102f, subPaint)

        val top = 140f; val bottom = PAGE_HEIGHT - 30f
        val n = sheet.size
        val rowH = (bottom - top) / n
        val cellSize = minOf(rowH * 0.62f, 48f)
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = cellSize * 0.8f; textAlign = Paint.Align.CENTER }
        val cellFillPaint = Paint().apply { color = cellFill; style = Paint.Style.FILL }
        val cellBorderPaint = Paint().apply { color = cellBorder; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val gapBorderPaint = Paint().apply { color = gapBorder; style = Paint.Style.STROKE; strokeWidth = 1.5f; pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f) }
        val letterPaint = Paint().apply { isAntiAlias = true; textSize = cellSize * 0.55f; color = greenDark; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val answerPaint = Paint(letterPaint).apply { color = answerColor }

        sheet.forEachIndexed { i, gw ->
            val cy = top + i * rowH + rowH / 2f
            canvas.drawText(gw.emoji, margin + 18f, cy + cellSize * 0.28f, emojiPaint)
            var x = margin + 50f
            gw.word.forEachIndexed { li, ch ->
                val rect = RectF(x, cy - cellSize / 2f, x + cellSize, cy + cellSize / 2f)
                if (li in gw.gaps) {
                    canvas.drawRoundRect(rect, 6f, 6f, gapBorderPaint)
                    if (isAnswer) canvas.drawText(ch.toString(), x + cellSize / 2f, cy + cellSize * 0.2f, answerPaint)
                } else {
                    canvas.drawRoundRect(rect, 6f, 6f, cellFillPaint)
                    canvas.drawRoundRect(rect, 6f, 6f, cellBorderPaint)
                    canvas.drawText(ch.toString(), x + cellSize / 2f, cy + cellSize * 0.2f, letterPaint)
                }
                x += cellSize + 6f
            }
        }
    }

    private fun drawHeader(canvas: Canvas, margin: Float, chip: String, isAnswer: Boolean) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Дата:", margin + 5f, 38f, labelPaint)
        canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)

        val centerBg = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = greenDark; typeface = sansBold }
        val chipW = chipPaint.measureText(chip) + 24f
        val centerRect = RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f)
        canvas.drawRoundRect(centerRect, 5f, 5f, centerBg)
        canvas.drawRoundRect(centerRect, 5f, 5f, boxBorder)
        canvas.drawText(chip, PAGE_WIDTH / 2f, 38f, Paint(chipPaint).apply { textAlign = Paint.Align.CENTER })

        val rightRect = RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f)
        canvas.drawRoundRect(rightRect, 5f, 5f, boxPaint)
        canvas.drawRoundRect(rightRect, 5f, 5f, boxBorder)
        if (isAnswer) {
            val rp = Paint(labelPaint).apply { textAlign = Paint.Align.CENTER }
            canvas.drawText("ответ", (rightRect.left + rightRect.right) / 2f, 38f, rp)
        } else {
            canvas.drawText("Время:", PAGE_WIDTH - margin - 115f, 38f, labelPaint)
            canvas.drawLine(PAGE_WIDTH - margin - 85f, 40f, PAGE_WIDTH - margin - 10f, 40f, linePaint)
        }
    }
}
