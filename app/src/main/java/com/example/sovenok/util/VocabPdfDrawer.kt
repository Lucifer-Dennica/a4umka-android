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

object VocabPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val borderColor = Color.parseColor("#D4D4C8")
    private val textColor = Color.parseColor("#333333")
    private val titleColor = Color.parseColor("#4A7A40")
    private val markedColor = Color.parseColor("#C62828")
    private val grayColor = Color.GRAY
    private val dashed = Color.parseColor("#C8A97A")

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    fun generatePreview(config: VocabConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val words = VocabData.getSelectedAndShuffled(config)
        val perPage = config.wordsPerPage.count
        val pagesCount = (words.size + perPage - 1) / perPage
        for (p in 0 until maxOf(1, pagesCount)) {
            val pageWords = words.drop(p * perPage).take(perPage)
            val bmp = newBitmap()
            val c = Canvas(bmp); c.drawColor(Color.WHITE)
            when (config.sheetType) {
                VocabSheetType.CARDS -> drawCards(c, pageWords, config, p + 1, pagesCount)
                VocabSheetType.DICTATION -> drawDictation(c, pageWords, config, p + 1, pagesCount)
                VocabSheetType.MEMORY -> drawMemory(c, pageWords, config, p + 1, pagesCount)
                VocabSheetType.POSTER -> drawPoster(c, pageWords, config, p + 1, pagesCount)
            }
            pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: VocabConfig, context: Context) {
        var pageNum = 1
        val words = VocabData.getSelectedAndShuffled(config)
        val perPage = config.wordsPerPage.count
        val pagesCount = (words.size + perPage - 1) / perPage
        for (p in 0 until maxOf(1, pagesCount)) {
            val pageWords = words.drop(p * perPage).take(perPage)
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(info)
            page.canvas.drawColor(Color.WHITE)
            when (config.sheetType) {
                VocabSheetType.CARDS -> drawCards(page.canvas, pageWords, config, p + 1, pagesCount)
                VocabSheetType.DICTATION -> drawDictation(page.canvas, pageWords, config, p + 1, pagesCount)
                VocabSheetType.MEMORY -> drawMemory(page.canvas, pageWords, config, p + 1, pagesCount)
                VocabSheetType.POSTER -> drawPoster(page.canvas, pageWords, config, p + 1, pagesCount)
            }
            document.finishPage(page)
        }
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp); c.drawColor(Color.WHITE); return bmp
    }

    private fun drawCards(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, page: Int, total: Int) {
        val margin = 30f
        drawHeader(canvas, margin, "Лист $page из $total", "Карточки для запоминания",
            "Прочитай слово. Запомни выделенные буквы. Карточки можно вырезать.", config)

        val cols = 2
        val gap = 16f
        val left = margin; val right = PAGE_WIDTH - margin
        val colW = (right - left - (cols - 1) * gap) / cols
        val rows = (words.size + cols - 1) / cols
        val top = 130f
        val bottom = PAGE_HEIGHT - 20f
        val rowH = (bottom - top - (rows - 1) * gap) / rows

        // динамические размеры шрифта от высоты карточки
        val wordSize = (rowH * 0.21f).coerceIn(18f, 36f)
        val emojiSize = (rowH * 0.30f).coerceIn(24f, 52f)
        val subSize = (rowH * 0.065f).coerceIn(8f, 11f)

        val dashPaint = Paint().apply { color = dashed; style = Paint.Style.STROKE; strokeWidth = 1.2f;
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(6f, 4f), 0f) }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = wordSize; color = textColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val markedPaint = Paint().apply { isAntiAlias = true; textSize = wordSize; color = markedColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val subPaint = Paint().apply { isAntiAlias = true; textSize = subSize; color = grayColor; typeface = sans; textAlign = Paint.Align.CENTER }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = emojiSize; textAlign = Paint.Align.CENTER }

        words.forEachIndexed { i, w ->
            val col = i % cols; val row = i / cols
            val cx = left + col * (colW + gap)
            val cy = top + row * (rowH + gap)
            val rect = RectF(cx, cy, cx + colW, cy + rowH)
            canvas.drawRoundRect(rect, 8f, 8f, dashPaint)

            val centerX = cx + colW / 2f

            if (config.showImages && w.emoji != null) {
                // эмодзи сверху, слово по центру, подпись снизу
                canvas.drawText(w.emoji, centerX, cy + rowH * 0.34f, emojiPaint)
                drawWordParts(canvas, w, centerX, cy + rowH * 0.66f, wordPaint, markedPaint)
                canvas.drawText("Запомни выделенные буквы", centerX, cy + rowH * 0.90f, subPaint)
            } else {
                drawWordParts(canvas, w, centerX, cy + rowH * 0.52f, wordPaint, markedPaint)
                canvas.drawText("Запомни выделенные буквы", centerX, cy + rowH * 0.82f, subPaint)
            }
        }
    }

    private fun drawWordParts(canvas: Canvas, word: VocabWord, cx: Float, cy: Float, normal: Paint, marked: Paint) {
        val parts = word.displayParts
        var totalW = 0f
        parts.forEach { (text, isMarked) -> totalW += (if (isMarked) marked else normal).measureText(text) }
        var x = cx - totalW / 2f
        val baseline = cy
        val underlineOffset = marked.textSize * 0.18f
        parts.forEach { (text, isMarked) ->
            val p = if (isMarked) marked else normal
            canvas.drawText(text, x + p.measureText(text) / 2f, baseline, p)
            if (isMarked) {
                val w = p.measureText(text)
                val linePaint = Paint().apply { color = markedColor; strokeWidth = 2f }
                canvas.drawLine(x, baseline + underlineOffset, x + w, baseline + underlineOffset, linePaint)
            }
            x += p.measureText(text)
        }
    }

    private fun drawDictation(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, page: Int, total: Int) {
        val margin = 40f
        drawHeader(canvas, margin, "Лист $page из $total", "Диктант с пропусками", "Впиши пропущенные буквы", config)
        val cols = 2
        val gap = 16f
        val left = margin; val right = PAGE_WIDTH - margin
        val colW = (right - left - (cols - 1) * gap) / cols
        val rows = (words.size + cols - 1) / cols
        val top = 130f
        val bottom = PAGE_HEIGHT - 20f
        val rowH = (bottom - top - (rows - 1) * gap) / rows
        val cardBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 22f; color = textColor; typeface = sansBold }
        val blankPaint = Paint().apply { isAntiAlias = true; textSize = 22f; color = markedColor; typeface = sansBold }

        words.forEachIndexed { i, w ->
            val col = i % cols; val row = i / cols
            val cx = left + col * (colW + gap)
            val cy = top + row * (rowH + gap)
            val rect = RectF(cx, cy, cx + colW, cy + rowH)
            canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
            canvas.drawRoundRect(rect, 8f, 8f, cardBorder)
            drawWordWithBlanks(canvas, w, cx + 16f, cy + rowH / 2f, wordPaint, blankPaint)
        }
    }

    private fun drawWordWithBlanks(canvas: Canvas, word: VocabWord, x: Float, cy: Float, normal: Paint, blank: Paint) {
        var cx = x
        word.word.forEachIndexed { i, ch ->
            val p = if (i in word.markedIndices) blank else normal
            canvas.drawText("$ch", cx + p.measureText("$ch") / 2f, cy, p)
            cx += p.measureText("$ch")
        }
    }

    private fun drawMemory(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, page: Int, total: Int) {
        drawCards(canvas, words, config, page, total) // та же структура что карточки
    }

    private fun drawPoster(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, page: Int, total: Int) {
        val margin = 30f
        drawHeader(canvas, margin, "Лист $page из $total", "Плакат-памятка", "Крупные слова для стены", config)
        val cols = 2
        val gap = 20f
        val left = margin; val right = PAGE_WIDTH - margin
        val colW = (right - left - (cols - 1) * gap) / cols
        val rows = (words.size + cols - 1) / cols
        val top = 130f
        val bottom = PAGE_HEIGHT - 20f
        val rowH = (bottom - top - (rows - 1) * gap) / rows
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 36f; color = textColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val markedPaint = Paint().apply { isAntiAlias = true; textSize = 36f; color = markedColor; typeface = sansBold; textAlign = Paint.Align.CENTER }

        words.forEachIndexed { i, w ->
            val col = i % cols; val row = i / cols
            val cx = left + col * (colW + gap)
            val cy = top + row * (rowH + gap)
            val centerX = cx + colW / 2f
            val centerY = cy + rowH / 2f
            drawWordParts(canvas, w, centerX, centerY, wordPaint, markedPaint)
        }
    }

    private fun drawHeader(canvas: Canvas, margin: Float, chip: String, title: String, sub: String, config: VocabConfig) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        // левый box: дата (если вкл) или название раздела
        val leftRect = RectF(margin, 25f, margin + 120f, 45f)
        canvas.drawRoundRect(leftRect, 5f, 5f, boxPaint)
        canvas.drawRoundRect(leftRect, 5f, 5f, boxBorder)
        if (config.showDate) {
            canvas.drawText("Дата:", margin + 5f, 38f, labelPaint)
            canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)
        } else {
            val namePaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans; textAlign = Paint.Align.CENTER }
            canvas.drawText("Словарные слова", margin + 60f, 38f, namePaint)
        }

        val centerBg = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = titleColor; typeface = sansBold }
        val chipW = chipPaint.measureText(chip) + 24f
        val centerRect = RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f)
        canvas.drawRoundRect(centerRect, 5f, 5f, centerBg)
        canvas.drawRoundRect(centerRect, 5f, 5f, boxBorder)
        canvas.drawText(chip, PAGE_WIDTH / 2f, 38f, Paint(chipPaint).apply { textAlign = Paint.Align.CENTER })

        val rightRect = RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f)
        canvas.drawRoundRect(rightRect, 5f, 5f, boxPaint)
        canvas.drawRoundRect(rightRect, 5f, 5f, boxBorder)
        if (config.nameOnSheet.isNotBlank()) {
            val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
            val valPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sansBold }
            val label = "Имя: "
            val totalW = labelPaint.measureText(label) + valPaint.measureText(config.nameOnSheet)
            val startX = (rightRect.left + rightRect.right) / 2f - totalW / 2f
            canvas.drawText(label, startX, 38f, labelPaint)
            canvas.drawText(config.nameOnSheet, startX + labelPaint.measureText(label), 38f, valPaint)
        } else {
            canvas.drawText("Имя:", PAGE_WIDTH - margin - 115f, 38f, labelPaint)
            canvas.drawLine(PAGE_WIDTH - margin - 85f, 40f, PAGE_WIDTH - margin - 10f, 40f, linePaint)
        }

        val finalTitle = if (config.title.isNotBlank()) config.title else title
        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 26f; color = titleColor; typeface = cursive; textAlign = Paint.Align.CENTER }
        canvas.drawText(finalTitle, PAGE_WIDTH / 2f, 78f, titlePaint)
        val subPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        canvas.drawText(sub, PAGE_WIDTH / 2f, 94f, subPaint)
    }
}
