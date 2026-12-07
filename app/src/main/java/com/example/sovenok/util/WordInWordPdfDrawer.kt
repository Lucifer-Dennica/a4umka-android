package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.WordInWordConfig
import com.example.sovenok.data.WordInWordData
import com.example.sovenok.data.WordPair

object WordInWordPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val GREEN = Color.parseColor("#33691E")
    private val BORDER_COLOR = Color.parseColor("#C8A97A")
    private val TILE_FILL = Color.parseColor("#FFFDF5")
    private val TILE_BORDER = Color.parseColor("#C8A97A")
    private val HIDDEN_FILL = Color.parseColor("#FFE0B2")
    private val HIDDEN_TEXT = Color.parseColor("#E65100")
    private val LETTER_TEXT = Color.parseColor("#212121")
    private val SHORT_WORD_COLOR = Color.parseColor("#1976D2")

    fun generatePreview(config: WordInWordConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val totalWords = config.pagesCount * config.wordCount
        val pairs = WordInWordData.getRandomPairs(totalWords)

        for (p in 0 until config.pagesCount) {
            val from = p * config.wordCount
            val to = minOf(from + config.wordCount, pairs.size)
            if (from >= to) break
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            drawPage(canvas, pairs.subList(from, to), p + 1, isAnswer = false)
            pages.add(bmp)
        }

        if (config.showAnswers) {
            for (p in 0 until config.pagesCount) {
                val from = p * config.wordCount
                val to = minOf(from + config.wordCount, pairs.size)
                if (from >= to) break
                val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                val ansCanvas = Canvas(ansBmp)
                ansCanvas.drawColor(Color.WHITE)
                drawPage(ansCanvas, pairs.subList(from, to), p + 1, isAnswer = true)
                pages.add(ansBmp)
            }
        }

        return pages
    }

    fun drawDocument(document: PdfDocument, config: WordInWordConfig, context: Context) {
        val totalWords = config.pagesCount * config.wordCount
        val pairs = WordInWordData.getRandomPairs(totalWords)
        var pageNum = 1

        for (p in 0 until config.pagesCount) {
            val from = p * config.wordCount
            val to = minOf(from + config.wordCount, pairs.size)
            if (from >= to) break
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawPage(page.canvas, pairs.subList(from, to), p + 1, isAnswer = false)
            document.finishPage(page)
        }

        if (config.showAnswers) {
            for (p in 0 until config.pagesCount) {
                val from = p * config.wordCount
                val to = minOf(from + config.wordCount, pairs.size)
                if (from >= to) break
                val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val ansPage = document.startPage(ansPageInfo)
                ansPage.canvas.drawColor(Color.WHITE)
                drawPage(ansPage.canvas, pairs.subList(from, to), p + 1, isAnswer = true)
                document.finishPage(ansPage)
            }
        }
    }

    private fun drawHeader(canvas: Canvas, isAnswer: Boolean) {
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

        val chipText = "Слово в слове"
        val chipW = headerPaint.measureText(chipText) + 24f
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, chipFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, pillBorder)
        canvas.drawText(chipText, PAGE_WIDTH / 2f, 39f, Paint(headerPaint).apply { textAlign = Paint.Align.CENTER })

        val rightLabel = if (isAnswer) "ответ" else "Время:"
        val rightW = if (isAnswer) 70f else 90f
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - rightW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - rightW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillBorder)
        canvas.drawText(rightLabel, PAGE_WIDTH - margin - rightW + 8f, 39f, headerPaint)
        if (!isAnswer) canvas.drawLine(PAGE_WIDTH - margin - rightW + 48f, 40f, PAGE_WIDTH - margin - 8f, 40f, linePaint)
    }

    private fun drawPage(canvas: Canvas, pairs: List<WordPair>, pageNum: Int, isAnswer: Boolean) {
        val margin = 40f
        drawHeader(canvas, isAnswer)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 36f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText(if (isAnswer) "Ответ" else "Найди слово в слове", PAGE_WIDTH / 2f, 88f, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText(if (isAnswer) "спрятанные слова выделены" else "найди и обведи спрятанное слово — подскажет картинка", PAGE_WIDTH / 2f, 110f, subPaint)

        val startX = margin + 160f
        val availRight = PAGE_WIDTH - margin - startX
        val startY = 140f
        val step = ((PAGE_HEIGHT - 50f - startY) / pairs.size).coerceIn(40f, 76f)

        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 28f }
        val shortWordPaint = Paint().apply { isAntiAlias = true; textSize = 18f; color = SHORT_WORD_COLOR; typeface = Typeface.DEFAULT_BOLD }
        val tileFill = Paint().apply { color = TILE_FILL; style = Paint.Style.FILL }
        val tileBorder = Paint().apply { color = TILE_BORDER; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val hiddenFill = Paint().apply { color = HIDDEN_FILL; style = Paint.Style.FILL }
        val hiddenBorder = Paint().apply { color = HIDDEN_TEXT; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val radius = 6f
        val boxSpacing = 4f

        for ((i, pair) in pairs.withIndex()) {
            val centerY = startY + i * step + step / 2f

            canvas.drawText(pair.emoji, margin + 10f, centerY + 10f, emojiPaint)
            canvas.drawText(pair.shortWord, margin + 50f, centerY + 6f, shortWordPaint)

            val n = pair.longWord.length
            val boxSize = minOf(32f, (availRight - (n - 1) * boxSpacing) / n)
            val letterTextSize = minOf(18f, boxSize * 0.6f)
            val letterPaint = Paint().apply {
                isAntiAlias = true
                this.textSize = letterTextSize
                color = LETTER_TEXT
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
            val hiddenLetter = Paint(letterPaint).apply { color = HIDDEN_TEXT }

            val shortStart = pair.longWord.indexOf(pair.shortWord)
            val shortEnd = if (shortStart >= 0) shortStart + pair.shortWord.length else -1

            for ((j, char) in pair.longWord.withIndex()) {
                val isHidden = isAnswer && j in shortStart until shortEnd
                val tileX = startX + j * (boxSize + boxSpacing)
                val rect = RectF(tileX, centerY - 16f, tileX + boxSize, centerY + 16f)
                canvas.drawRoundRect(rect, radius, radius, if (isHidden) hiddenFill else tileFill)
                canvas.drawRoundRect(rect, radius, radius, if (isHidden) hiddenBorder else tileBorder)
                canvas.drawText(char.toString(), tileX + boxSize / 2f, centerY + letterTextSize / 3f, if (isHidden) hiddenLetter else letterPaint)
            }
        }

        if (!isAnswer) {
            val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
            canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 12f, footerPaint)
        }
    }
}
