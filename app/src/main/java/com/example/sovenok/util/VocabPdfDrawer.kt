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

    private enum class PageKind { TASK, ANSWERS }
    private data class VocabPage(val kind: PageKind, val words: List<VocabWord>, val index: Int, val total: Int)

    private fun buildPages(config: VocabConfig): List<VocabPage> {
        val words = VocabData.getSelectedAndShuffled(config)
        val perPage = config.wordsPerPage.count
        val chunks = words.chunked(perPage)
        val res = mutableListOf<VocabPage>()
        chunks.forEachIndexed { i, c -> res.add(VocabPage(PageKind.TASK, c, i + 1, chunks.size)) }
        if (config.printAnswers && config.sheetType == VocabSheetType.DICTATION) {
            chunks.forEachIndexed { i, c -> res.add(VocabPage(PageKind.ANSWERS, c, i + 1, chunks.size)) }
        }
        return res
    }

    private fun renderPage(canvas: Canvas, pg: VocabPage, config: VocabConfig) {
        when (pg.kind) {
            PageKind.TASK -> when (config.sheetType) {
                VocabSheetType.CARDS -> drawCards(canvas, pg.words, config, pg.index, pg.total)
                VocabSheetType.DICTATION -> drawDictation(canvas, pg.words, config, pg.index, pg.total)
                VocabSheetType.MEMORY -> drawMemory(canvas, pg.words, config, pg.index, pg.total)
                VocabSheetType.POSTER -> drawPoster(canvas, pg.words, config, pg.index, pg.total)
            }
            PageKind.ANSWERS -> drawDictationAnswers(canvas, pg.words, config, pg.index, pg.total)
        }
    }

    fun generatePreview(config: VocabConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        buildPages(config).forEach { pg ->
            val bmp = newBitmap(); val c = Canvas(bmp); c.drawColor(Color.WHITE)
            renderPage(c, pg, config); pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: VocabConfig, context: Context) {
        var pageNum = 1
        buildPages(config).forEach { pg ->
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(info); page.canvas.drawColor(Color.WHITE)
            renderPage(page.canvas, pg, config); document.finishPage(page)
        }
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp); c.drawColor(Color.WHITE); return bmp
    }

    // ---------- КАРТОЧКИ ----------
    private fun drawCards(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, page: Int, total: Int) {
        val margin = 30f
        drawHeader(canvas, margin, "Лист $page из $total", "Карточки для запоминания",
            "Прочитай слово. Запомни выделенные буквы. Карточки можно вырезать.", config)
        val cols = 2; val gap = 16f
        val left = margin; val right = PAGE_WIDTH - margin
        val colW = (right - left - (cols - 1) * gap) / cols
        val rows = (words.size + cols - 1) / cols
        val top = 130f; val bottom = PAGE_HEIGHT - 20f
        val rowH = (bottom - top - (rows - 1) * gap) / rows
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
            val cx = left + col * (colW + gap); val cy = top + row * (rowH + gap)
            canvas.drawRoundRect(RectF(cx, cy, cx + colW, cy + rowH), 8f, 8f, dashPaint)
            val centerX = cx + colW / 2f
            if (config.showImages && w.emoji != null) {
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
        val underlineOffset = marked.textSize * 0.18f
        parts.forEach { (text, isMarked) ->
            val p = if (isMarked) marked else normal
            canvas.drawText(text, x + p.measureText(text) / 2f, cy, p)
            if (isMarked) {
                val linePaint = Paint().apply { color = markedColor; strokeWidth = 2f }
                canvas.drawLine(x, cy + underlineOffset, x + p.measureText(text), cy + underlineOffset, linePaint)
            }
            x += p.measureText(text)
        }
    }

    // ---------- ДИКТАНТ (задание, скрин 1) ----------
    private fun drawDictation(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, page: Int, total: Int) {
        val margin = 40f
        drawHeader(canvas, margin, "Лист $page из $total", "Словарный диктант",
            "Впиши пропущенные буквы. Затем проверь написание по листу ответов.", config)
        drawDictationRows(canvas, words, config, margin, showAnswers = false)
    }

    // ---------- ДИКТАНТ (ответы, скрин 2) ----------
    private fun drawDictationAnswers(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, page: Int, total: Int) {
        val margin = 40f
        drawHeader(canvas, margin, "Ответы · лист $page из $total", "Ответы",
            "Проверь вставленные буквы. Порядок слов совпадает с листом задания.", config)
        drawDictationRows(canvas, words, config, margin, showAnswers = true)
    }

    private fun drawDictationRows(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, margin: Float, showAnswers: Boolean) {
        val left = margin; val right = PAGE_WIDTH - margin
        val top = 130f; val bottom = PAGE_HEIGHT - 20f
        val rowH = (bottom - top) / words.size
        val wordSize = (rowH * 0.40f).coerceIn(18f, 34f)
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = grayColor; typeface = sans }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = (rowH * 0.42f).coerceIn(16f, 30f); textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = wordSize; color = titleColor; typeface = sansBold }
        val markedPaint = Paint().apply { isAntiAlias = true; textSize = wordSize; color = markedColor; typeface = sansBold }
        val linePaint = Paint().apply { color = borderColor; strokeWidth = 1f }
        val underPaint = Paint().apply { color = markedColor; strokeWidth = 2f }
        val blankW = wordSize * 0.5f
        val gapLetter = wordSize * 0.10f
        val underlineOffset = wordSize * 0.18f

        words.forEachIndexed { i, w ->
            val cy = top + i * rowH + rowH / 2f
            val baseline = cy - (wordPaint.fontMetrics.ascent + wordPaint.fontMetrics.descent) / 2f
            canvas.drawText("${i + 1}", left + 6f, cy - (numPaint.fontMetrics.ascent + numPaint.fontMetrics.descent) / 2f, numPaint)
            if (config.showImages && w.emoji != null) {
                canvas.drawText(w.emoji, left + 52f, cy - (emojiPaint.fontMetrics.ascent + emojiPaint.fontMetrics.descent) / 2f, emojiPaint)
            }
            var x = left + 70f
            val blanks = if (showAnswers) w.markedIndices.toSet()
            else if (config.skipAllMarked) w.markedIndices.toSet()
            else w.markedIndices.take(1).toSet()
            val shown = if (showAnswers) w.markedIndices.toSet() else emptySet()
            w.word.forEachIndexed { ci, ch ->
                if (showAnswers) {
                    if (ci in shown) {
                        canvas.drawText("$ch", x, baseline, markedPaint)
                        canvas.drawLine(x, baseline + underlineOffset, x + markedPaint.measureText("$ch"), baseline + underlineOffset, underPaint)
                        x += markedPaint.measureText("$ch")
                    } else {
                        canvas.drawText("$ch", x, baseline, wordPaint)
                        x += wordPaint.measureText("$ch")
                    }
                } else {
                    if (ci in blanks) {
                        canvas.drawLine(x, baseline + underlineOffset, x + blankW, baseline + underlineOffset, underPaint)
                        x += blankW + gapLetter
                    } else {
                        canvas.drawText("$ch", x, baseline, wordPaint)
                        x += wordPaint.measureText("$ch")
                    }
                }
            }
            canvas.drawLine(left, top + (i + 1) * rowH - 4f, right, top + (i + 1) * rowH - 4f, linePaint)
        }
    }
    private fun drawMemory(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, page: Int, total: Int) {
        val margin = 40f
        drawHeader(canvas, margin, "Лист $page из $total", "Посмотри — закрой — напиши",
            "Прочитай слово. Закрой первую колонку, напиши по памяти и проверь. Повтори ещё раз.", config)

        val left = margin; val right = PAGE_WIDTH - margin
        val width = right - left
        val dividerX = left + width * 0.34f
        val checkCx = right - 14f
        val lineEnd = checkCx - 14f
        val lineArea = lineEnd - (dividerX + 20f)
        val gapL = 16f
        val lineW = (lineArea - gapL) / 2f
        val col2x1 = dividerX + 20f; val col2x2 = col2x1 + lineW
        val col3x1 = col2x2 + gapL; val col3x2 = col3x1 + lineW

        val top = 130f
        val headY = 152f
        val rowsTop = 168f
        val bottom = PAGE_HEIGHT - 20f
        val n = words.size
        val rowH = (bottom - rowsTop) / n

        val linePaint = Paint().apply { color = borderColor; strokeWidth = 1f }
        val writeLine = Paint().apply { color = Color.parseColor("#B0A890"); strokeWidth = 1.2f }
        val dashVert = Paint().apply { color = borderColor; strokeWidth = 1f; pathEffect = android.graphics.DashPathEffect(floatArrayOf(4f, 4f), 0f) }
        val headPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = titleColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = (rowH * 0.30f).coerceIn(16f, 26f); color = titleColor; typeface = sansBold }
        val markedPaint = Paint().apply { isAntiAlias = true; textSize = (rowH * 0.30f).coerceIn(16f, 26f); color = markedColor; typeface = sansBold }
        val checkPaint = Paint().apply { color = Color.parseColor("#7A9B76"); style = Paint.Style.STROKE; strokeWidth = 1.5f }

        canvas.drawText("Посмотри и закрой", (left + dividerX) / 2f, headY, headPaint)
        canvas.drawText("Напиши по памяти", (col2x1 + col2x2) / 2f, headY, headPaint)
        canvas.drawText("Ещё раз", (col3x1 + col3x2) / 2f, headY, headPaint)
        canvas.drawText("✓", checkCx, headY, headPaint)
        canvas.drawLine(left, rowsTop - 8f, right, rowsTop - 8f, linePaint)

        canvas.drawLine(dividerX, rowsTop - 8f, dividerX, bottom, dashVert)

        words.forEachIndexed { i, w ->
            val cy = rowsTop + i * rowH + rowH / 2f
            val baseline = cy - (wordPaint.fontMetrics.ascent + wordPaint.fontMetrics.descent) / 2f
            drawWordPartsLeft(canvas, w, left + 8f, baseline, wordPaint, markedPaint)
            val lineY = cy + rowH * 0.30f
            canvas.drawLine(col2x1, lineY, col2x2, lineY, writeLine)
            canvas.drawLine(col3x1, lineY, col3x2, lineY, writeLine)
            val s = 6f
            canvas.drawRect(checkCx - s, cy - s, checkCx + s, cy + s, checkPaint)
            canvas.drawLine(left, rowsTop + (i + 1) * rowH, right, rowsTop + (i + 1) * rowH, linePaint)
        }
    }

    private fun drawWordPartsLeft(canvas: Canvas, word: VocabWord, x0: Float, baseline: Float, normal: Paint, marked: Paint) {
        var x = x0
        val ul = marked.textSize * 0.18f
        word.displayParts.forEach { (text, isMarked) ->
            val p = if (isMarked) marked else normal
            canvas.drawText(text, x, baseline, p)
            if (isMarked) {
                val linePaint = Paint().apply { color = markedColor; strokeWidth = 2f }
                canvas.drawLine(x, baseline + ul, x + p.measureText(text), baseline + ul, linePaint)
            }
            x += p.measureText(text)
        }
    }

    // ---------- ПЛАКАТ ----------
    private fun drawPoster(canvas: Canvas, words: List<VocabWord>, config: VocabConfig, page: Int, total: Int) {
        val margin = 30f
        drawHeader(canvas, margin, "Лист $page из $total", "Слова для запоминания",
            "Прочитай слова. Обрати внимание на выделенные буквы.", config)
        val cols = if (config.wordsPerPage.count >= 12) 3 else 2
        val gap = 20f
        val left = margin; val right = PAGE_WIDTH - margin
        val colW = (right - left - (cols - 1) * gap) / cols
        val rows = (words.size + cols - 1) / cols
        val top = 130f; val bottom = PAGE_HEIGHT - 20f
        val rowH = (bottom - top - (rows - 1) * gap) / rows
        val wordSize = (colW * 0.155f).coerceIn(20f, 36f)
        val emojiSize = (rowH * 0.26f).coerceIn(28f, 52f)
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = wordSize; color = textColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val markedPaint = Paint().apply { isAntiAlias = true; textSize = wordSize; color = markedColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = emojiSize; textAlign = Paint.Align.CENTER }
        val linePaint = Paint().apply { color = borderColor; strokeWidth = 1f }

        words.forEachIndexed { i, w ->
            val col = i % cols; val row = i / cols
            val cx = left + col * (colW + gap)
            val cy = top + row * (rowH + gap)
            val centerX = cx + colW / 2f
            if (config.showImages && w.emoji != null) {
                canvas.drawText(w.emoji!!, centerX, cy + rowH * 0.34f, emojiPaint)
                drawWordParts(canvas, w, centerX, cy + rowH * 0.66f, wordPaint, markedPaint)
            } else {
                drawWordParts(canvas, w, centerX, cy + rowH * 0.5f, wordPaint, markedPaint)
            }
        }

        for (row in 0 until rows) {
            val lineY = top + (row + 1) * rowH + row * gap
            for (col in 0 until cols) {
                val cx = left + col * (colW + gap)
                canvas.drawLine(cx + 16f, lineY, cx + colW - 16f, lineY, linePaint)
            }
        }
    }

    private fun drawHeader(canvas: Canvas, margin: Float, chip: String, title: String, sub: String, config: VocabConfig) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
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
            val label = "Имя: "
            val valPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sansBold }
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
