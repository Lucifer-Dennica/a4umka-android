package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.*

object WordTransferPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val borderColor = Color.parseColor("#D4D4C8")
    private val textColor = Color.parseColor("#333333")
    private val numBgColor = Color.parseColor("#4A7A40")
    private val titleColor = Color.parseColor("#4A7A40")
    private val ruleBgColor = Color.parseColor("#E8F5E9")
    private val ruleBorderColor = Color.parseColor("#81C784")
    private val grayColor = Color.GRAY

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    fun generatePreview(config: WordTransferConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        for (i in 0 until config.variantsCount) {
            val prepared = WordTransferData.getPrepared(config.tasksCount, config.taskMode, config.exercise, config.randomSeed + i)
            val b1 = newBitmap(); drawWorksheet(Canvas(b1), prepared, config, false, i + 1); pages.add(b1)
            if (config.showAnswers) {
                val b2 = newBitmap(); drawWorksheet(Canvas(b2), prepared, config, true, i + 1); pages.add(b2)
            }
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: WordTransferConfig, context: Context) {
        var pageNum = 1
        for (i in 0 until config.variantsCount) {
            val prepared = WordTransferData.getPrepared(config.tasksCount, config.taskMode, config.exercise, config.randomSeed + i)
            val info1 = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val p1 = document.startPage(info1); p1.canvas.drawColor(Color.WHITE)
            drawWorksheet(p1.canvas, prepared, config, false, i + 1); document.finishPage(p1)
            if (config.showAnswers) {
                val info2 = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val p2 = document.startPage(info2); p2.canvas.drawColor(Color.WHITE)
                drawWorksheet(p2.canvas, prepared, config, true, i + 1); document.finishPage(p2)
            }
        }
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp); c.drawColor(Color.WHITE); return bmp
    }

    private fun taskLabel(canMode: Boolean, write: Boolean): String = when {
        canMode -> "Можно ли перенести это слово?"
        write -> "Запиши один допустимый перенос или «нельзяз»"
        else -> "Выбери правильный перенос"
    }

    private fun drawWorksheet(canvas: Canvas, prepared: List<PreparedTransfer>, config: WordTransferConfig, isAnswer: Boolean, variantNumber: Int) {
        val margin = 40f
        drawHeader(canvas, margin, isAnswer, variantNumber, config.sheetLabel)
        val usableWidth = PAGE_WIDTH - margin * 2
        drawRuleBox(canvas, margin, 108f, usableWidth)
        val cardTop = 166f

        val bottomLimit = PAGE_HEIGHT - 30f
        val availH = bottomLimit - cardTop
        val n = prepared.size
        val taskGap = if (n <= 6) 24f else 8f
        val taskH = minOf(120f, (availH - taskGap * (n - 1)) / n)

        val numPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sans }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = textColor; typeface = sansBold }
        val ansPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = numBgColor; typeface = sans }
        val optPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = textColor; typeface = sansBold }
        val linePaint = Paint().apply { color = borderColor; strokeWidth = 1f }

        val letters = "АБВГДЕ"
        val canMode = config.taskMode == WordTransferTaskMode.CAN_TRANSFER
        val write = config.exercise == WordTransferExercise.WRITE

        prepared.forEachIndexed { index, pt ->
            val it = pt.item
            val top = cardTop + index * (taskH + taskGap)
            val taskNum = index + 1

            canvas.drawText("$taskNum. ${taskLabel(canMode, write)}", margin, top + 16f, numPaint)
            canvas.drawText(it.word, margin, top + 36f, wordPaint)

            if (isAnswer) {
                val ansText = if (canMode) {
                    if (it.validTransfers.isNotEmpty()) "можно: " + it.validTransfers.joinToString("; ") else "Переносить нельзя"
                } else if (write) {
                    if (it.validTransfers.isNotEmpty()) it.validTransfers.joinToString("; ") else "Переносить нельзя"
                } else {
                    "Правильный ответ: ${letters.getOrElse(pt.correctIndex) { '?' }}) ${pt.options[pt.correctIndex]}"
                }
                canvas.drawText(ansText, margin, top + 54f, ansPaint)
            } else {
                canvas.drawLine(margin, top + 2f, margin + usableWidth, top + 2f, linePaint)
                if (!write) {
                    var cx = margin
                    pt.options.forEachIndexed { oi, opt ->
                        val txt = if (opt == "Переносить нельзя") "○ $opt" else "○ $opt"
                        canvas.drawText(txt, cx, top + 54f, optPaint)
                        cx += optPaint.measureText(txt) + 18f
                    }
                }
            }
        }
    }

    private fun drawRuleBox(canvas: Canvas, x: Float, y: Float, width: Float) {
        val bg = Paint().apply { color = ruleBgColor; style = Paint.Style.FILL }
        val border = Paint().apply { color = ruleBorderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val rect = RectF(x, y, x + width, y + 46f)
        canvas.drawRoundRect(rect, 8f, 8f, bg); canvas.drawRoundRect(rect, 8f, 8f, border)
        val textPaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = textColor; typeface = sans }
        canvas.drawText("Не оставляй и не переноси одну букву. В обеих частях нужна гласная. Не отрывай ь и ъ от предыдущей", x + 12f, y + 20f, textPaint)
        canvas.drawText("согласной, а й — от предыдущей гласной. Перенос — не всегда то же самое, что деление на слоги.", x + 12f, y + 36f, textPaint)
    }

    private fun drawHeader(canvas: Canvas, margin: Float, isAnswer: Boolean, variantNumber: Int, sheetLabel: String) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Дата:", margin + 5f, 38f, labelPaint)
        canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)

        val centerBg = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val chipText = if (isAnswer) "Вариант $variantNumber · ответы" else "Вариант $variantNumber"
        val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = numBgColor; typeface = sansBold }
        val chipW = chipPaint.measureText(chipText) + 24f
        val centerRect = RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f)
        canvas.drawRoundRect(centerRect, 5f, 5f, centerBg); canvas.drawRoundRect(centerRect, 5f, 5f, boxBorder)
        canvas.drawText(chipText, PAGE_WIDTH / 2f, 38f, Paint(chipPaint).apply { textAlign = Paint.Align.CENTER })

        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Имя:", PAGE_WIDTH - margin - 115f, 38f, labelPaint)
        canvas.drawLine(PAGE_WIDTH - margin - 85f, 40f, PAGE_WIDTH - margin - 10f, 40f, linePaint)

        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 26f; color = titleColor; typeface = cursive; textAlign = Paint.Align.CENTER }
        canvas.drawText(if (isAnswer) "Ответы взрослому" else "Перенос слов", PAGE_WIDTH / 2f, 78f, titlePaint)

        val sub = if (sheetLabel.isNotEmpty()) sheetLabel else "Учимся переносить слова со строки на строку · 1–2 класс"
        val subPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        canvas.drawText(sub, PAGE_WIDTH / 2f, 94f, subPaint)
    }
}
