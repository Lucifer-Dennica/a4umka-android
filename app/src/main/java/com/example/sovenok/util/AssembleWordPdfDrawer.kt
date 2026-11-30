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
        val words = AssembleWordData.getWordsForTask(config)
        var bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        var canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        drawMainPage(canvas, config, words)
        pages.add(bmp)
        if (config.addAnswerSheet && config.taskType != AssembleTaskType.CARDS) {
            bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            drawAnswerSheet(canvas, config, words)
            pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: AssembleWordConfig, context: Context) {
        var pageNum = 1
        val words = AssembleWordData.getWordsForTask(config)
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
        var page = document.startPage(pageInfo)
        page.canvas.drawColor(Color.WHITE)
        drawMainPage(page.canvas, config, words)
        document.finishPage(page)
        if (config.addAnswerSheet && config.taskType != AssembleTaskType.CARDS) {
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
            page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawAnswerSheet(page.canvas, config, words)
            document.finishPage(page)
        }
    }

    private fun drawColoredSyllable(canvas: Canvas, x: Float, y: Float, syllable: String, size: Float, paint: Paint, colorize: Boolean) {
        if (!colorize) {
            canvas.drawText(syllable, x, y, paint)
            return
        }
        val redPaint = Paint(paint).apply { color = Color.parseColor("#D32F2F"); textSize = size }
        val bluePaint = Paint(paint).apply { color = Color.parseColor("#1976D2"); textSize = size }
        val kerning = 1.5f
        var currentX = x
        for (char in syllable) {
            val charStr = char.toString()
            val isVowel = char.lowercaseChar() in VOWELS
            val p = if (isVowel) redPaint else bluePaint
            canvas.drawText(charStr, currentX, y, p)
            currentX += p.measureText(charStr) + kerning
            currentX += p.measureText(charStr)
        }
    }

    private fun measureColoredSyllable(syllable: String, size: Float, paint: Paint, colorize: Boolean): Float {
        if (!colorize) return paint.measureText(syllable)
        var total = 0f
        val kerning = 1.5f
        val probe = Paint(paint).apply { textSize = size }
        for (char in syllable) {
            val charStr = char.toString()
            val isVowel = char.lowercaseChar() in VOWELS
            probe.color = if (isVowel) Color.parseColor("#D32F2F") else Color.parseColor("#1976D2")
            total += probe.measureText(charStr) + kerning
            total += probe.measureText(charStr)
        }
        return total - kerning
        return total
    }

    // Сколько слов влезает на лист в режиме "по картинке" (с переносом слогов по 3 в ряд)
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

    private fun drawMainPage(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val margin = 40f
        val textColor = Color.parseColor("#33691E")

        // В режиме картинок подрезаем список слов, чтобы всё влезло на лист
        val displayWords = if (config.taskType == AssembleTaskType.PICTURE) fitPictureWords(words) else words

        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        val chipBorderPaint = Paint().apply { color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val chipFillPaint = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 110f, 45f), 5f, 5f, chipBorderPaint)
        canvas.drawText("Дата:", margin + 8f, 39f, headerPaint)
        canvas.drawLine(margin + 42f, 38f, margin + 100f, 38f, linePaint)

        val countStr = "Слов: ${displayWords.size}"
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
            AssembleTaskType.CARDS -> "вырежи карточки и собери из них слова"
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
        // Для 4 колонок рамки чуть уже, чтобы эмодзи слева влез
        val boxW = if (maxSyllables >= 4) 64f else 70f
        val colGap = if (maxSyllables >= 4) 40f else 60f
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
        // Первую колонку не перемешиваем, остальные перемешиваем
        for (i in 1 until columns.size) {
            columns[i].shuffle()
        }

        for (rowIdx in words.indices) {
            val y = startY + rowIdx * rowHeight

            // ★ Эмодзи-подсказка слева от строки
            if (config.emojiHints) {
                canvas.drawText(words[rowIdx].emoji, 18f, y + boxH / 2f + 6f, emojiPaint)
            }

            // Точки между колонками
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

            // Эмодзи — вертикально по центру группы
            canvas.drawText(word.emoji, margin + 12f, groupTop + groupH / 2f + 7f, emojiPaint)

            // Слоги вразброс, перенос по 3 в ряд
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

            // Стрелка + пунктирные клеточки — по вертикали центру группы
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
        // ★ УБРАН textAlign = Paint.Align.CENTER — он ломал посимвольную раскраску
        val textPaint = Paint().apply { isAntiAlias = true; textSize = 36f; typeface = Typeface.DEFAULT_BOLD }
        val boxPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val dashPaint = Paint().apply {
            isAntiAlias = true; color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1.5f
            pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
        }
        val innerPaint = Paint().apply {
            isAntiAlias = true; color = Color.parseColor("#E8E0D0"); style = Paint.Style.STROKE; strokeWidth = 2f
        }

        val allSyllables = mutableListOf<String>()
        for (w in words) allSyllables.addAll(w.syllables)
        allSyllables.shuffle()
        val cols = 3
        val rows = 4
        val cardW = (PAGE_WIDTH - 80f) / cols
        val cardH = (PAGE_HEIGHT - 200f) / rows
        val startY = 160f
        val totalH = rows * cardH

        val cols = 2
        val rows = 2
        val margin = 40f
        val gap = 30f
        val cardW = (PAGE_WIDTH - margin * 2 - gap) / cols
        val cardH = (PAGE_HEIGHT - 250f) / rows
        val top = 160f

        for (i in 0 until (cols * rows)) {
            if (i >= allSyllables.size) break
            val col = i % cols
            val row = i / cols
            val left = 40f + col * cardW
            val top = 160f + row * cardH
            val top = startY + row * cardH
            canvas.drawRoundRect(RectF(left + 5f, top + 5f, left + cardW - 5f, top + cardH - 5f), 10f, 10f, boxPaint)
            val left = margin + col * (cardW + gap)
            val t = top + row * (cardH + gap)
            canvas.drawRoundRect(RectF(left, t, left + cardW, t + cardH), 12f, 12f, dashPaint)
            canvas.drawRoundRect(RectF(left + 10f, t + 10f, left + cardW - 10f, t + cardH - 10f), 8f, 8f, innerPaint)
            val sylText = allSyllables[i].uppercase()
            // ★ центрируем по реальной ширине цветного слога
            val sylWidth = measureColoredSyllable(sylText, 36f, textPaint, config.colorSyllables)
            drawColoredSyllable(canvas, left + cardW / 2f - sylWidth / 2f, top + cardH / 2f + 10f, sylText, 36f, textPaint, config.colorSyllables)
        }   
            val sylWidth = measureColoredSyllable(sylText, 48f, textPaint, config.colorSyllables)
            drawColoredSyllable(canvas, left + cardW / 2f - sylWidth / 2f, t + cardH / 2f + 15f, sylText, 48f, textPaint, config.colorSyllables)
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val footerY = startY + totalH + 40f
        val footerY = PAGE_HEIGHT - 60f
        canvas.drawText("✂ Разрежь по пунктиру и собери слова:", PAGE_WIDTH / 2f, footerY, footerPaint)
        val wordsText = words.joinToString(" · ") { "${it.emoji} ${it.word.uppercase()}" }
        canvas.drawText(wordsText, PAGE_WIDTH / 2f, footerY + 20f, footerPaint)
    }

    // ★ ИСПРАВЛЕНО: все позиции вычисляются через val, никаких переназначений
    private fun drawAnswerSheet(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val textColor = Color.parseColor("#33691E")

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответ", PAGE_WIDTH / 2f, 80f, titlePaint)

        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("слова, которые должны получиться", PAGE_WIDTH / 2f, 105f, subtitlePaint)

        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 22f; textAlign = Paint.Align.CENTER }
        val sylPaint = Paint().apply { isAntiAlias = true; textSize = 20f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.LEFT }
        val arrowPaint = Paint().apply { isAntiAlias = true; textSize = 20f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 24f; color = textColor; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.LEFT }

        val startY = 180f
        val rowHeight = 80f
        val gap = 18f

        // ★ Колонки выравниваются по самым широким элементам
        val emojiColW = 28f
        val maxSylW = words.maxOf {
            measureColoredSyllable(it.syllables.joinToString("-").uppercase(), 20f, sylPaint, config.colorSyllables)
        }
        val maxWordW = words.maxOf { wordPaint.measureText(it.word.uppercase()) }
        val arrowW = arrowPaint.measureText("→")

        val totalW = emojiColW + gap + maxSylW + gap + arrowW + gap + maxWordW
        val startX = (PAGE_WIDTH - totalW) / 2f

        val sylColX = startX + emojiColW + gap
        val arrowX = sylColX + maxSylW + gap
        val wordColX = arrowX + arrowW + gap
        // ★ Все позиции вычисляются один раз через val
        val emojiX = startX + emojiColW / 2f
        val sylX = startX + emojiColW + gap
        val arrowX = sylX + maxSylW + gap + arrowW / 2f
        val wordX = sylX + maxSylW + gap + arrowW + gap

        for (i in words.indices) {
            val word = words[i]
            val y = startY + i * rowHeight
            val fullWord = word.syllables.joinToString("-").uppercase()
            val joined = word.word.uppercase()

            canvas.drawText(word.emoji, startX + emojiColW / 2f, y + 8f, emojiPaint)
            drawColoredSyllable(canvas, sylColX, y + 8f, fullWord, 20f, sylPaint, config.colorSyllables)
            canvas.drawText("→", arrowX + arrowW / 2f, y + 8f, arrowPaint)
            canvas.drawText(joined, wordColX, y + 8f, wordPaint)
            canvas.drawText(word.emoji, emojiX, y + 8f, emojiPaint)
            drawColoredSyllable(canvas, sylX, y + 8f, fullWord, 20f, sylPaint, config.colorSyllables)
            canvas.drawText("→", arrowX, y + 8f, arrowPaint)
            canvas.drawText(joined, wordX, y + 8f, wordPaint)
        }
    }
}
