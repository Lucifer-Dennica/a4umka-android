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
import kotlin.math.ceil

object AssembleWordPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val VOWELS = setOf('а', 'е', 'ё', 'и', 'о', 'у', 'ы', 'э', 'ю', 'я')

    fun generatePreview(config: AssembleWordConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val wantAnswers = config.addAnswerSheet && config.taskType != AssembleTaskType.CARDS
        for (s in 0 until config.sheetCount) {
            val words = AssembleWordData.getWordsForTask(config, s)
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            drawMainPage(canvas, config, words, s, config.sheetCount)
            pages.add(bmp)
            if (wantAnswers && !config.compactAnswers) {
                for (chunk in answerChunks(words, false)) {
                    val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                    val ansCanvas = Canvas(ansBmp)
                    ansCanvas.drawColor(Color.WHITE)
                    drawAnswerSheet(ansCanvas, config, chunk, compact = false)
                    pages.add(ansBmp)
                }
            }
        }
        if (wantAnswers && config.compactAnswers) {
            val allWords = (0 until config.sheetCount)
                .flatMap { AssembleWordData.getWordsForTask(config, it) }
                .distinctBy { it.word }
            for (chunk in answerChunks(allWords, true)) {
                val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                val ansCanvas = Canvas(ansBmp)
                ansCanvas.drawColor(Color.WHITE)
                drawAnswerSheet(ansCanvas, config, chunk, compact = true)
                pages.add(ansBmp)
            }
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: AssembleWordConfig, context: Context) {
        var pageNum = 1
        val wantAnswers = config.addAnswerSheet && config.taskType != AssembleTaskType.CARDS
        for (s in 0 until config.sheetCount) {
            val words = AssembleWordData.getWordsForTask(config, s)
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawMainPage(page.canvas, config, words, s, config.sheetCount)
            document.finishPage(page)
            if (wantAnswers && !config.compactAnswers) {
                for (chunk in answerChunks(words, false)) {
                    val ansInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                    val ansPage = document.startPage(ansInfo)
                    ansPage.canvas.drawColor(Color.WHITE)
                    drawAnswerSheet(ansPage.canvas, config, chunk, compact = false)
                    document.finishPage(ansPage)
                }
            }
        }
        if (wantAnswers && config.compactAnswers) {
            val allWords = (0 until config.sheetCount)
                .flatMap { AssembleWordData.getWordsForTask(config, it) }
                .distinctBy { it.word }
            for (chunk in answerChunks(allWords, true)) {
                val ansInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val ansPage = document.startPage(ansInfo)
                ansPage.canvas.drawColor(Color.WHITE)
                drawAnswerSheet(ansPage.canvas, config, chunk, compact = true)
                document.finishPage(ansPage)
            }
        }
    }

    private fun drawColoredSyllable(canvas: Canvas, x: Float, y: Float, syllable: String, size: Float, paint: Paint, colorize: Boolean) {
        if (!colorize) {
            canvas.drawText(syllable, x, y, paint)
            return
        }
        val redPaint = Paint(paint).apply { color = Color.parseColor("#D32F2F"); textSize = size }
        val bluePaint = Paint(paint).apply { color = Color.parseColor("#1976D2"); textSize = size }
        var currentX = x
        for (char in syllable) {
            val charStr = char.toString()
            val isVowel = char.lowercaseChar() in VOWELS
            val p = if (isVowel) redPaint else bluePaint
            canvas.drawText(charStr, currentX, y, p)
            currentX += p.measureText(charStr)
        }
    }

    private fun measureColoredSyllable(syllable: String, size: Float, paint: Paint, colorize: Boolean): Float {
        if (!colorize) return paint.measureText(syllable)
        var total = 0f
        val probe = Paint(paint).apply { textSize = size }
        for (char in syllable) {
            val charStr = char.toString()
            val isVowel = char.lowercaseChar() in VOWELS
            probe.color = if (isVowel) Color.parseColor("#D32F2F") else Color.parseColor("#1976D2")
            total += probe.measureText(charStr)
        }
        return total
    }

    private fun fitPictureWords(words: List<WordItem>): List<WordItem> {
        val boxH = 45f
        val rowGap = 16f
        val groupGap = 34f
        val startY = 160f
        val bottomLimit = PAGE_HEIGHT - 50f
        var y = startY
        val result = mutableListOf<WordItem>()
        for (w in words) {
            val rows = ceil(w.syllables.size / 3f).toInt()
            val h = rows * boxH + (rows - 1) * rowGap
            if (y + h > bottomLimit) break
            result.add(w)
            y += h + groupGap
        }
        return result
    }

    private fun drawMainPage(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>, sheetIndex: Int = 0, totalSheets: Int = 1) {
        val margin = 40f
        val textColor = Color.parseColor("#33691E")
        val displayWords = if (config.taskType == AssembleTaskType.PICTURE) fitPictureWords(words) else words

        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        val chipBorderPaint = Paint().apply { color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val chipFillPaint = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 110f, 45f), 5f, 5f, chipBorderPaint)
        canvas.drawText("Дата:", margin + 8f, 39f, headerPaint)
        canvas.drawLine(margin + 42f, 38f, margin + 100f, 38f, linePaint)

        val countStr = if (totalSheets > 1) "Лист ${sheetIndex + 1}/$totalSheets" else "Слов: ${displayWords.size}"
        val countWidth = headerPaint.measureText(countStr)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - countWidth / 2f - 12f, 25f, PAGE_WIDTH / 2f + countWidth / 2f + 12f, 45f), 5f, 5f, chipFillPaint)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - countWidth / 2f - 12f, 25f, PAGE_WIDTH / 2f + countWidth / 2f + 12f, 45f), 5f, 5f, chipBorderPaint)
        canvas.drawText(countStr, PAGE_WIDTH / 2f - countWidth / 2f, 39f, headerPaint)

        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 110f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, chipBorderPaint)
        canvas.drawText("Время:", PAGE_WIDTH - margin - 102f, 39f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - margin - 58f, 38f, PAGE_WIDTH - margin - 10f, 38f, linePaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Собери слово", PAGE_WIDTH / 2f, 90f, titlePaint)

        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        val subtitle = when (config.taskType) {
            AssembleTaskType.CONNECT -> "проведи линии от слога к слогу — получатся слова"
            AssembleTaskType.PICTURE -> "посмотри на картинку, расставь слоги и впиши слово в клеточки"
            AssembleTaskType.CARDS -> "разрежь карточки по пунктиру и собери из них слова"
        }
        canvas.drawText(subtitle, PAGE_WIDTH / 2f, 110f, subtitlePaint)

        when (config.taskType) {
            AssembleTaskType.CONNECT -> drawConnectTask(canvas, config, displayWords)
            AssembleTaskType.PICTURE -> drawPictureTask(canvas, config, displayWords)
            AssembleTaskType.CARDS -> drawCardsTask(canvas, config, displayWords)
        }
    }

    private fun drawConnectTask(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val startY = 170f
        val rowHeight = 75f
        val textPaint = Paint().apply { isAntiAlias = true; textSize = 22f; typeface = Typeface.DEFAULT_BOLD }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 18f }
        val boxBorderPaint = Paint().apply { color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val dotPaint = Paint().apply { color = Color.parseColor("#8B7355"); style = Paint.Style.FILL }

        val maxSyllables = words.maxOfOrNull { it.syllables.size } ?: 2
        val colGap = if (maxSyllables >= 4) 30f else 50f
        val availW = PAGE_WIDTH - 90f - (if (config.emojiHints) 30f else 0f)
        val boxW = ((availW - (maxSyllables - 1) * colGap) / maxSyllables).coerceIn(40f, 70f)
        val boxH = 45f

        val totalWidth = maxSyllables * boxW + (maxSyllables - 1) * colGap
        val startX = (PAGE_WIDTH - totalWidth) / 2f
        val colCenters = (0 until maxSyllables).map { i ->
            startX + i * (boxW + colGap) + boxW / 2f
        }

        val columns = (0 until maxSyllables).map { colIdx ->
            words.map { word ->
                if (colIdx < word.syllables.size) word.syllables[colIdx].uppercase() else ""
            }.toMutableList()
        }
        for (i in 1 until columns.size) {
            columns[i].shuffle()
        }

        for (rowIdx in words.indices) {
            val y = startY + rowIdx * rowHeight

            if (config.emojiHints) {
                canvas.drawText(words[rowIdx].emoji, 18f, y + boxH / 2f + 6f, emojiPaint)
            }

            for (c in 0 until maxSyllables - 1) {
                val midX = (colCenters[c] + colCenters[c + 1]) / 2f
                canvas.drawCircle(midX - 15f, y + boxH / 2f, 3f, dotPaint)
                canvas.drawCircle(midX + 15f, y + boxH / 2f, 3f, dotPaint)
            }

            for (c in 0 until maxSyllables) {
                val cx = colCenters[c]
                val syl = columns[c][rowIdx]
                if (syl.isNotEmpty()) {
                    val rect = RectF(cx - boxW / 2f, y, cx + boxW / 2f, y + boxH)
                    canvas.drawRoundRect(rect, 6f, 6f, boxBorderPaint)
                    val sylWidth = measureColoredSyllable(syl, 22f, textPaint, config.colorSyllables)
                    drawColoredSyllable(canvas, cx - sylWidth / 2f, y + boxH / 2f + 7f, syl, 22f, textPaint, config.colorSyllables)
                }
            }
        }
    }

    private fun drawPictureTask(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val margin = 40f
        val startY = 160f
        val boxW = 70f
        val boxH = 45f
        val boxGap = 14f
        val rowGap = 16f
        val groupGap = 34f
        val cellSize = 34f
        val cellGap = 8f

        val textPaint = Paint().apply { isAntiAlias = true; textSize = 22f; typeface = Typeface.DEFAULT_BOLD }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 20f }
        val boxBorderPaint = Paint().apply { color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val arrowPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = Color.DKGRAY }
        val dashPaint = Paint().apply {
            isAntiAlias = true; color = Color.parseColor("#A9BFA9"); style = Paint.Style.STROKE; strokeWidth = 1.2f
            pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
        }

        var groupTop = startY
        for (word in words) {
            val syls = word.syllables.map { it.uppercase() }
            val n = syls.size
            val rows = ceil(n / 3f).toInt()
            val groupH = rows * boxH + (rows - 1) * rowGap
            val blockLeft = margin + 55f

            canvas.drawText(word.emoji, margin + 12f, groupTop + groupH / 2f + 7f, emojiPaint)

            val shuffled = syls.shuffled()
            for (i in shuffled.indices) {
                val r = i / 3
                val c = i % 3
                val x = blockLeft + c * (boxW + boxGap)
                val y = groupTop + r * (boxH + rowGap)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + boxH), 6f, 6f, boxBorderPaint)
                val sylWidth = measureColoredSyllable(shuffled[i], 22f, textPaint, config.colorSyllables)
                drawColoredSyllable(canvas, x + boxW / 2f - sylWidth / 2f, y + boxH / 2f + 7f, shuffled[i], 22f, textPaint, config.colorSyllables)
            }

            val midY = groupTop + groupH / 2f + 6f
            val arrowX = blockLeft + minOf(n, 3) * (boxW + boxGap) + 12f
            canvas.drawText("→", arrowX, midY, arrowPaint)

            var cx = arrowX + 26f
            val cellTop = groupTop + (groupH - cellSize) / 2f
            for (j in n - 1 downTo 0) {
                canvas.drawRoundRect(RectF(cx, cellTop, cx + cellSize, cellTop + cellSize), 3f, 3f, dashPaint)
                cx += cellSize + cellGap
            }

            groupTop += groupH + groupGap
        }
    }

    private fun drawCardsTask(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val margin = 40f
        val textSize = 32f
        val textPaint = Paint().apply { isAntiAlias = true; this.textSize = textSize; typeface = Typeface.DEFAULT_BOLD }
        val dashPaint = Paint().apply {
            isAntiAlias = true; color = Color.parseColor("#9AA8A0"); style = Paint.Style.STROKE; strokeWidth = 1.2f
            pathEffect = DashPathEffect(floatArrayOf(6f, 4f), 0f)
        }

        val allSyllables = mutableListOf<String>()
        for (w in words) allSyllables.addAll(w.syllables)
        allSyllables.shuffle()

        val cols = 4
        val cellW = (PAGE_WIDTH - margin * 2) / cols
        val cellH = 80f
        val rows = ceil(allSyllables.size / cols.toFloat()).toInt().coerceAtMost(4)

        val footerPaint = Paint().apply { isAntiAlias = true; this.textSize = 13f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val prefix = "✂ Разрежь по пунктиру и собери слова: "
        val list = words.joinToString(" · ") { "${it.emoji} ${it.word.uppercase()}" }
        val footerY = PAGE_HEIGHT - 70f

        val gridTop = 160f + ((footerY - 110f) - 160f - rows * cellH) / 2f

        for (i in allSyllables.indices) {
            if (i >= cols * rows) break
            val row = i / cols
            val inRow = if (row == rows - 1) allSyllables.size - row * cols else cols
            val col = i - row * cols
            val rowWidth = inRow * cellW
            val rowLeft = (PAGE_WIDTH - rowWidth) / 2f
            val left = rowLeft + col * cellW
            val t = gridTop + row * cellH
            canvas.drawRect(RectF(left, t, left + cellW, t + cellH), dashPaint)
            val sylText = allSyllables[i].uppercase()
            val sylWidth = measureColoredSyllable(sylText, textSize, textPaint, config.colorSyllables)
            drawColoredSyllable(canvas, left + cellW / 2f - sylWidth / 2f, t + cellH / 2f + textSize / 3f, sylText, textSize, textPaint, config.colorSyllables)
        }

        val full = prefix + list
        if (footerPaint.measureText(full) <= PAGE_WIDTH - margin * 2) {
            canvas.drawText(full, PAGE_WIDTH / 2f, footerY, footerPaint)
        } else {
            canvas.drawText(prefix, PAGE_WIDTH / 2f, footerY - 10f, footerPaint)
            canvas.drawText(list, PAGE_WIDTH / 2f, footerY + 10f, footerPaint)
        }
    }

    private fun drawAnswerSheet(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>, compact: Boolean = false) {
        if (words.isEmpty()) return
        val margin = if (compact) 24f else 40f
        val textColor = Color.parseColor("#33691E")

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = if (compact) 26f else 32f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответы", PAGE_WIDTH / 2f, 80f, titlePaint)

        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText(if (compact) "все слова на одном листе" else "слова, которые должны получиться", PAGE_WIDTH / 2f, 105f, subtitlePaint)

        val cols = if (compact) 2 else 1
        val colGap = 24f
        var emojiSize = if (compact) 16f else 22f
        var sylSize = if (compact) 14f else 20f
        var arrowSize = if (compact) 16f else 20f
        var wordSize = if (compact) 18f else 24f
        val rowHeight = if (compact) 46f else 80f
        val startY = if (compact) 140f else 180f
        val gap = if (compact) 10f else 18f
        val emojiColW = if (compact) 20f else 28f

        val emojiPaint = Paint().apply { isAntiAlias = true; textAlign = Paint.Align.CENTER }
        val sylPaint = Paint().apply { isAntiAlias = true; typeface = Typeface.DEFAULT_BOLD }
        val arrowPaint = Paint().apply { isAntiAlias = true; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; color = textColor; typeface = Typeface.DEFAULT_BOLD }

        emojiPaint.textSize = emojiSize
        sylPaint.textSize = sylSize
        arrowPaint.textSize = arrowSize
        wordPaint.textSize = wordSize

        val half = ceil(words.size / cols.toFloat()).toInt()
        val slice0 = words.subList(0, minOf(half, words.size))
        val slice1 = if (cols == 2) words.subList(minOf(half, words.size), words.size) else emptyList()

        var w0 = answerColWidth(slice0, sylSize, wordSize, arrowSize, emojiColW, gap, config.colorSyllables, sylPaint, wordPaint, arrowPaint)
        var w1 = answerColWidth(slice1, sylSize, wordSize, arrowSize, emojiColW, gap, config.colorSyllables, sylPaint, wordPaint, arrowPaint)
        if (cols == 2) {
            val need = margin * 2 + w0 + colGap + w1
            if (need > PAGE_WIDTH) {
                val scale = (PAGE_WIDTH - margin * 2 - colGap) / (w0 + w1)
                emojiSize *= scale; sylSize *= scale; arrowSize *= scale; wordSize *= scale
                emojiPaint.textSize = emojiSize; sylPaint.textSize = sylSize
                arrowPaint.textSize = arrowSize; wordPaint.textSize = wordSize
                w0 = answerColWidth(slice0, sylSize, wordSize, arrowSize, emojiColW, gap, config.colorSyllables, sylPaint, wordPaint, arrowPaint)
                w1 = answerColWidth(slice1, sylSize, wordSize, arrowSize, emojiColW, gap, config.colorSyllables, sylPaint, wordPaint, arrowPaint)
            }
        }

        val leftXs = if (cols == 1) listOf((PAGE_WIDTH - w0) / 2f)
        else listOf(margin, margin + w0 + colGap)

        val slices = listOf(slice0, slice1)
        for (col in 0 until cols) {
            val slice = slices[col]
            if (slice.isEmpty()) continue
            val startX = leftXs[col]
            val emojiX = startX + emojiColW / 2f
            val sylX = startX + emojiColW + gap
            val maxSylW = slice.maxOf {
                measureColoredSyllable(it.syllables.joinToString("-").uppercase(), sylSize, sylPaint, config.colorSyllables)
            }
            val arrowW = arrowPaint.measureText("→")
            val arrowX = sylX + maxSylW + gap + arrowW / 2f
            val wordX = sylX + maxSylW + gap + arrowW + gap
            for (i in slice.indices) {
                val word = slice[i]
                val y = startY + i * rowHeight
                val fullWord = word.syllables.joinToString("-").uppercase()
                val joined = word.word.uppercase()
                canvas.drawText(word.emoji, emojiX, y + 8f, emojiPaint)
                drawColoredSyllable(canvas, sylX, y + 8f, fullWord, sylSize, sylPaint, config.colorSyllables)
                canvas.drawText("→", arrowX, y + 8f, arrowPaint)
                canvas.drawText(joined, wordX, y + 8f, wordPaint)
            }
        }
    }

    private fun answerColWidth(
        slice: List<WordItem>, sylSize: Float, wordSize: Float, arrowSize: Float,
        emojiColW: Float, gap: Float, colorize: Boolean,
        sylPaint: Paint, wordPaint: Paint, arrowPaint: Paint
    ): Float {
        if (slice.isEmpty()) return 0f
        val maxSylW = slice.maxOf {
            measureColoredSyllable(it.syllables.joinToString("-").uppercase(), sylSize, sylPaint, colorize)
        }
        val maxWordW = slice.maxOf { wordPaint.measureText(it.word.uppercase()) }
        val arrowW = arrowPaint.measureText("→")
        return emojiColW + gap + maxSylW + gap + arrowW + gap + maxWordW
    }

    private fun answerChunks(words: List<WordItem>, compact: Boolean): List<List<WordItem>> {
        if (!compact) return listOf(words)
        val rowsPerCol = 14
        val perSheet = rowsPerCol * 2
        if (words.size <= perSheet) return listOf(words)
        return words.chunked(perSheet)
    }
}
