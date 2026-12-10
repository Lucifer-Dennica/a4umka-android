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
import com.example.sovenok.data.AnagramConfig
import com.example.sovenok.data.AnagramData
import com.example.sovenok.data.AnagramTask
import com.example.sovenok.data.AnagramType

object AnagramPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val GREEN = Color.parseColor("#33691E")
    private val TILE_FILL = Color.parseColor("#C8E6C9")
    private val TILE_BORDER = Color.parseColor("#81C784")
    private val TILE_TEXT = Color.parseColor("#2E7D32")
    private val ANSWER_COLOR = Color.parseColor("#E8912D")
    private val DASH_GRAY = Color.parseColor("#BDBDBD")
    private val DASH_ORANGE = Color.parseColor("#C8A97A")

    fun generatePreview(config: AnagramConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val totalTasks = config.pagesCount * config.wordsPerPage
        val tasks = AnagramData.generateTasks(config, totalTasks)

        for (p in 0 until config.pagesCount) {
            val from = p * config.wordsPerPage
            val to = minOf(from + config.wordsPerPage, tasks.size)
            if (from >= to) break
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            drawSheet(canvas, config, tasks.subList(from, to), p + 1, isAnswer = false)
            pages.add(bmp)
        }

        if (config.showAnswers) {
            for (p in 0 until config.pagesCount) {
                val from = p * config.wordsPerPage
                val to = minOf(from + config.wordsPerPage, tasks.size)
                if (from >= to) break
                val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                val ansCanvas = Canvas(ansBmp)
                ansCanvas.drawColor(Color.WHITE)
                drawSheet(ansCanvas, config, tasks.subList(from, to), p + 1, isAnswer = true)
                pages.add(ansBmp)
            }
        }

        return pages
    }

    fun drawDocument(document: PdfDocument, config: AnagramConfig, context: Context) {
        val totalTasks = config.pagesCount * config.wordsPerPage
        val tasks = AnagramData.generateTasks(config, totalTasks)

        var pageNum = 1
        for (p in 0 until config.pagesCount) {
            val from = p * config.wordsPerPage
            val to = minOf(from + config.wordsPerPage, tasks.size)
            if (from >= to) break
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawSheet(page.canvas, config, tasks.subList(from, to), p + 1, isAnswer = false)
            document.finishPage(page)
        }

        if (config.showAnswers) {
            for (p in 0 until config.pagesCount) {
                val from = p * config.wordsPerPage
                val to = minOf(from + config.wordsPerPage, tasks.size)
                if (from >= to) break
                val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val ansPage = document.startPage(ansPageInfo)
                ansPage.canvas.drawColor(Color.WHITE)
                drawSheet(ansPage.canvas, config, tasks.subList(from, to), p + 1, isAnswer = true)
                document.finishPage(ansPage)
            }
        }
    }

    private fun drawSheet(canvas: Canvas, config: AnagramConfig, tasks: List<AnagramTask>, pageNum: Int, isAnswer: Boolean) {
        val margin = 40f

        val pillBorder = Paint().apply { color = DASH_ORANGE; style = Paint.Style.STROKE; strokeWidth = 1f }
        val pillFill = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val chipFill = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        val dateW = 90f
        canvas.drawRoundRect(RectF(margin, 25f, margin + dateW, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(margin, 25f, margin + dateW, 45f), 8f, 8f, pillBorder)
        canvas.drawText("Дата:", margin + 8f, 39f, headerPaint)
        canvas.drawLine(margin + 42f, 40f, margin + dateW - 8f, 40f, linePaint)

        val typeStr = if (config.type == AnagramType.SYLLABLES) "Слоги" else "Буквы"
        val chipW = headerPaint.measureText(typeStr) + 24f
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, chipFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, pillBorder)
        canvas.drawText(typeStr, PAGE_WIDTH / 2f, 39f, Paint(headerPaint).apply { textAlign = Paint.Align.CENTER })

        val rightLabel = if (isAnswer) "ответ" else "Время:"
        val rightW = if (isAnswer) 70f else 90f
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - rightW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - rightW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillBorder)
        canvas.drawText(rightLabel, PAGE_WIDTH - margin - rightW + 8f, 39f, headerPaint)
        if (!isAnswer) canvas.drawLine(PAGE_WIDTH - margin - rightW + 48f, 40f, PAGE_WIDTH - margin - 8f, 40f, linePaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 36f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText(if (isAnswer) "Ответ" else "Анаграммы", PAGE_WIDTH / 2f, 88f, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        val subText = if (isAnswer) "для проверки"
        else "переставь ${if (config.type == AnagramType.SYLLABLES) "слоги" else "буквы"} и впиши слово — подскажет картинка"
        canvas.drawText(subText, PAGE_WIDTH / 2f, 110f, subPaint)

        val startY = 140f
        val step = ((PAGE_HEIGHT - 50f - startY) / tasks.size).coerceIn(40f, 76f)
        val avail = PAGE_WIDTH - margin * 2
        val boxH = 36f
        val radius = 8f

        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 28f; textAlign = Paint.Align.CENTER }
        val arrowPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = Color.parseColor("#9E9E9E") }

        for ((i, task) in tasks.withIndex()) {
            val centerY = startY + i * step + step / 2f
            val answerParts = if (config.type == AnagramType.SYLLABLES) task.word.syllables else task.word.letters

            fun rowWidth(size: Float): Float {
                val probe = Paint().apply { isAntiAlias = true; textSize = size; typeface = Typeface.DEFAULT_BOLD }
                val floorW = size * 1.9f
                val tilesW = task.shuffledParts.sumOf { (max(floorW, probe.measureText(it) + 18f)).toDouble() }.toFloat() + (task.shuffledParts.size - 1) * 5f
                val cellsW = answerParts.sumOf { (max(floorW, probe.measureText(it) + 18f)).toDouble() }.toFloat() + (answerParts.size - 1) * 5f
                return 40f + tilesW + 20f + cellsW
            }
            var partSize = 18f
            while (partSize > 11f && rowWidth(partSize) > avail) partSize -= 1f

            val partPaint = Paint().apply { isAntiAlias = true; textSize = partSize; color = TILE_TEXT; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
            val ansPaint = Paint().apply { isAntiAlias = true; textSize = partSize; color = ANSWER_COLOR; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
            val tileFill = Paint().apply { color = TILE_FILL; style = Paint.Style.FILL }
            val tileBorder = Paint().apply { color = TILE_BORDER; style = Paint.Style.STROKE; strokeWidth = 1.2f }
            val emptyDash = Paint().apply { color = DASH_GRAY; style = Paint.Style.STROKE; strokeWidth = 1.3f; pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f) }
            val ansDash = Paint().apply { color = DASH_ORANGE; style = Paint.Style.STROKE; strokeWidth = 1.3f; pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f) }

            val boxTop = centerY - boxH / 2f
            val floorW = partSize * 1.9f

            canvas.drawText(task.word.emoji, margin + 16f, centerY + 10f, emojiPaint)

            var x = margin + 40f
            for (part in task.shuffledParts) {
                val w = max(floorW, partPaint.measureText(part) + 18f)
                val rect = RectF(x, boxTop, x + w, boxTop + boxH)
                canvas.drawRoundRect(rect, radius, radius, tileFill)
                canvas.drawRoundRect(rect, radius, radius, tileBorder)
                canvas.drawText(part, x + w / 2f, centerY + partSize / 3f, partPaint)
                x += w + 5f
            }

            canvas.drawText("→", x + 4f, centerY + 6f, arrowPaint)
            x += 20f

            val dashPaint = if (isAnswer) ansDash else emptyDash
            for (part in answerParts) {
                val w = max(floorW, ansPaint.measureText(part) + 18f)
                val rect = RectF(x, boxTop, x + w, boxTop + boxH)
                canvas.drawRoundRect(rect, radius, radius, dashPaint)
                if (isAnswer) canvas.drawText(part, x + w / 2f, centerY + partSize / 3f, ansPaint)
                x += w + 5f
            }
        }

        if (!isAnswer) {
            val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
            canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 12f, footerPaint)
        }
    }

    private fun max(a: Float, b: Float) = if (a > b) a else b
}
