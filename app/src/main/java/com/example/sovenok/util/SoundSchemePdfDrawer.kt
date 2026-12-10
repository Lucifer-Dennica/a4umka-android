package com.example.sovenok.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.Bitmap
import com.example.sovenok.data.SoundSchemeColors
import com.example.sovenok.data.SoundSchemeConfig
import com.example.sovenok.data.SoundSchemeData
import com.example.sovenok.data.SoundType
import com.example.sovenok.data.SoundWord

object SoundSchemePdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val GREEN = Color.parseColor("#33691E")
    private val BORDER_COLOR = Color.parseColor("#C8A97A")
    private val VOWEL = Color.parseColor("#E53935")
    private val HARD = Color.parseColor("#1E88E5")
    private val SOFT = Color.parseColor("#43A047")

    private fun colorFor(t: SoundType, colors: SoundSchemeColors): Int = when (t) {
        SoundType.VOWEL -> VOWEL
        SoundType.HARD -> HARD
        SoundType.SOFT -> if (colors == SoundSchemeColors.TWO) HARD else SOFT
    }

    fun generatePreview(config: SoundSchemeConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val words = SoundSchemeData.getWords(config, config.pagesCount * config.wordsCount)

        for (p in 0 until config.pagesCount) {
            val from = p * config.wordsCount
            val to = minOf(from + config.wordsCount, words.size)
            if (from >= to) break
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            drawTaskPage(canvas, config, words.subList(from, to), p + 1)
            pages.add(bmp)
        }

        if (config.showAnswers) {
            val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val ansCanvas = Canvas(ansBmp)
            ansCanvas.drawColor(Color.WHITE)
            drawAnswersPage(ansCanvas, config, words)
            pages.add(ansBmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: SoundSchemeConfig, context: Context) {
        val words = SoundSchemeData.getWords(config, config.pagesCount * config.wordsCount)
        var pageNum = 1

        for (p in 0 until config.pagesCount) {
            val from = p * config.wordsCount
            val to = minOf(from + config.wordsCount, words.size)
            if (from >= to) break
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawTaskPage(page.canvas, config, words.subList(from, to), p + 1)
            document.finishPage(page)
        }

        if (config.showAnswers) {
            val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
            val ansPage = document.startPage(ansPageInfo)
            ansPage.canvas.drawColor(Color.WHITE)
            drawAnswersPage(ansPage.canvas, config, words)
            document.finishPage(ansPage)
        }
    }

    private fun drawHeader(canvas: Canvas, wordCount: Int) {
        val margin = 40f
        val pillBorder = Paint().apply { color = BORDER_COLOR; style = Paint.Style.STROKE; strokeWidth = 1f }
        val pillFill = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val chipFill = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        val dateW = 90f
        canvas.drawRoundRect(RectF(margin, 25f, margin + dateW, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(margin, 25f, margin + dateW, 45f), 8f, 8f, pillBorder)
        canvas.drawText("Дата:", margin + 8f, 39f, headerPaint)
        canvas.drawLine(margin + 42f, 40f, margin + dateW - 8f, 40f, linePaint)

        val chipText = "Слов: $wordCount"
        val chipW = headerPaint.measureText(chipText) + 24f
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, chipFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, pillBorder)
        canvas.drawText(chipText, PAGE_WIDTH / 2f, 39f, Paint(headerPaint).apply { textAlign = Paint.Align.CENTER })

        val nameW = 90f
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - nameW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - nameW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillBorder)
        canvas.drawText("Имя:", PAGE_WIDTH - margin - nameW + 8f, 39f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - margin - nameW + 42f, 40f, PAGE_WIDTH - margin - 8f, 40f, linePaint)
    }

    private fun drawLegend(canvas: Canvas, config: SoundSchemeConfig, y: Float) {
        val squareSize = 13f
        val legendTextPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.DKGRAY }
        val items = mutableListOf<Triple<Int, String, Int>>() 
        items.add(Triple(VOWEL, "гласный", squareSize.toInt()))
        items.add(Triple(HARD, "твёрдый согласный", squareSize.toInt()))
        if (config.colors == SoundSchemeColors.THREE) items.add(Triple(SOFT, "мягкий согласный", squareSize.toInt()))

        val gap = 22f
        var totalW = 0f
        for ((_, label, _) in items) totalW += squareSize + 6f + legendTextPaint.measureText(label) + gap
        totalW -= gap
        var x = PAGE_WIDTH / 2f - totalW / 2f
        for ((color, label, _) in items) {
            canvas.drawRect(x, y - squareSize, x + squareSize, y, Paint().apply { this.color = color; style = Paint.Style.FILL })
            canvas.drawText(label, x + squareSize + 6f, y, legendTextPaint)
            x += squareSize + 6f + legendTextPaint.measureText(label) + gap
        }
    }

    private fun drawTaskPage(canvas: Canvas, config: SoundSchemeConfig, words: List<SoundWord>, pageNum: Int) {
        val margin = 40f
        drawHeader(canvas, words.size)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Звуковая схема слова", PAGE_WIDTH / 2f, 90f, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("раскрась схему: посчитай звуки и закрась клетки по цветам", PAGE_WIDTH / 2f, 110f, subPaint)

        drawLegend(canvas, config, 132f)

        val startY = 160f
        val rows = (words.size + 1) / 2
        val rowHeight = minOf(100f, (PAGE_HEIGHT - startY - 50f) / rows).coerceAtLeast(60f)
        val colWidth = (PAGE_WIDTH - margin * 2) / 2f

        val emojiPaint = Paint().apply { textSize = 30f; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 24f; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.LEFT }
        val boxPaint = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 1.5f; color = Color.GRAY }
        val fillPaint = Paint().apply { style = Paint.Style.FILL }
        val boxSize = 30f
        val boxSpacing = 5f

        for (i in words.indices) {
            val col = i % 2
            val row = i / 2
            val itemLeft = margin + col * colWidth
            val itemTop = startY + row * rowHeight
            val word = words[i]

            canvas.drawText(word.emoji, itemLeft + 18f, itemTop + 34f, emojiPaint)
            canvas.drawText(word.word, itemLeft + 44f, itemTop + 34f, wordPaint)

            var boxX = itemLeft + 44f
            val boxY = itemTop + 46f
            for (j in word.sounds.indices) {
                val rect = RectF(boxX, boxY, boxX + boxSize, boxY + boxSize)
                canvas.drawRoundRect(rect, 4f, 4f, boxPaint)
                boxX += boxSize + boxSpacing
            }
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 20f, footerPaint)
    }

    private fun drawAnswersPage(canvas: Canvas, config: SoundSchemeConfig, words: List<SoundWord>) {
        val margin = 40f
        drawHeader(canvas, words.size)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответы", PAGE_WIDTH / 2f, 90f, titlePaint)
        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("раскрашенные звуковые схемы", PAGE_WIDTH / 2f, 110f, subPaint)

        val startY = 140f
        val rowHeight = 26f
        val colWidth = (PAGE_WIDTH - margin * 2) / 2f
        val perCol = (words.size + 1) / 2
        val boxSize = 15f
        val boxSpacing = 2f

        val emojiPaint = Paint().apply { textSize = 14f; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.LEFT }
        val fillPaint = Paint().apply { style = Paint.Style.FILL }
        val borderPaint = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 0.6f; color = Color.LTGRAY }

        for ((k, word) in words.withIndex()) {
            val col = if (k < perCol) 0 else 1
            val row = if (k < perCol) k else k - perCol
            val x = margin + col * colWidth
            val y = startY + row * rowHeight

            canvas.drawText(word.emoji, x + 8f, y + 16f, emojiPaint)
            canvas.drawText(word.word, x + 22f, y + 16f, wordPaint)

            var boxX = x + 22f + wordPaint.measureText(word.word) + 6f
            for (s in word.sounds) {
                val rect = RectF(boxX, y + 4f, boxX + boxSize, y + 4f + boxSize)
                fillPaint.color = colorFor(s, config.colors)
                canvas.drawRoundRect(rect, 3f, 3f, fillPaint)
                canvas.drawRoundRect(rect, 3f, 3f, borderPaint)
                boxX += boxSize + boxSpacing
            }
        }
    }
}
