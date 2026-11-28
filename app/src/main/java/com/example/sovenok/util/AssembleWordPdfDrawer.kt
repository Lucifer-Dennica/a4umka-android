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
import kotlin.random.Random

object AssembleWordPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val VOWELS = setOf('а', 'е', 'ё', 'и', 'о', 'у', 'ы', 'э', 'ю', 'я')
    private val FIRST_STEP_VOWELS = setOf('а', 'о', 'у', 'ы', 'и')

    fun generatePreview(config: AssembleWordConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val words = AssembleWordData.getWordsForTask(config)
        // Страница 1 — задание
        var bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        var canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        drawMainPage(canvas, config, words)
        pages.add(bmp)
        // Страница 2 — ответы
        if (config.addAnswerSheet) {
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
        // Страница 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
        var page = document.startPage(pageInfo)
        page.canvas.drawColor(Color.WHITE)
        drawMainPage(page.canvas, config, words)
        document.finishPage(page)
        // Страница 2
        if (config.addAnswerSheet) {
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
            page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawAnswerSheet(page.canvas, config, words)
            document.finishPage(page)
        }
    }

    // Рисуем слог посимвольно: гласные красные, согласные синие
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

    // Измеряем ширину цветного слога
    private fun measureColoredSyllable(syllable: String, size: Float, paint: Paint, colorize: Boolean): Float {
        if (!colorize) return paint.measureText(syllable)
        var total = 0f
        val probe = Paint(paint).apply { textSize = size }
        for (char in syllable) {
            val charStr = char.toString()
            val isVowel = char.lowercaseChar() in VOWELS
            val p = if (isVowel) Color.parseColor("#D32F2F") else Color.parseColor("#1976D2")
            probe.color = p
            total += probe.measureText(charStr)
        }
        return total
    }

    private fun drawMainPage(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val margin = 40f
        val textColor = Color.parseColor("#33691E")

        // ШАПКА: Дата / Слов / Время
        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        val chipBorderPaint = Paint().apply { color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val chipFillPaint = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }

        // Дата
        canvas.drawRoundRect(RectF(margin, 25f, margin + 110f, 45f), 5f, 5f, chipBorderPaint)
        canvas.drawText("Дата:", margin + 8f, 39f, headerPaint)
        canvas.drawLine(margin + 42f, 38f, margin + 100f, 38f, linePaint)

        // Слов: N
        val countStr = "Слов: ${words.size}"
        val countWidth = headerPaint.measureText(countStr)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - countWidth / 2f - 12f, 25f, PAGE_WIDTH / 2f + countWidth / 2f + 12f, 45f), 5f, 5f, chipFillPaint)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - countWidth / 2f - 12f, 25f, PAGE_WIDTH / 2f + countWidth / 2f + 12f, 45f), 5f, 5f, chipBorderPaint)
        canvas.drawText(countStr, PAGE_WIDTH / 2f - countWidth / 2f, 39f, headerPaint)

        // Время
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 110f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, chipBorderPaint)
        canvas.drawText("Время:", PAGE_WIDTH - margin - 102f, 39f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - margin - 58f, 38f, PAGE_WIDTH - margin - 10f, 38f, linePaint)

        // ЗАГОЛОВОК
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Собери слово", PAGE_WIDTH / 2f, 90f, titlePaint)

        // Подзаголовок
        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        val subtitle = when (config.taskType) {
            AssembleTaskType.CONNECT -> "проведи линии от слога к слогу — получатся слова"
            AssembleTaskType.PICTURE -> "посмотри на картинку и впиши слоги в клеточки"
            AssembleTaskType.CARDS -> "вырежи карточки и собери из них слова"
        }
        canvas.drawText(subtitle, PAGE_WIDTH / 2f, 110f, subtitlePaint)

        when (config.taskType) {
            AssembleTaskType.CONNECT -> drawConnectTask(canvas, config, words)
            AssembleTaskType.PICTURE -> drawPictureTask(canvas, config, words)
            AssembleTaskType.CARDS -> drawCardsTask(canvas, config, words)
        }
    }

    private fun drawConnectTask(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val margin = 40f
        val startY = 170f
        val rowHeight = 75f
        val textPaint = Paint().apply { isAntiAlias = true; textSize = 22f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 18f; textAlign = Paint.Align.CENTER }

        // Цвет рамок — бежево-коричневый как на сайте
        val boxBorderPaint = Paint().apply { color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val dotPaint = Paint().apply { color = Color.parseColor("#8B7355"); style = Paint.Style.FILL }

        val leftX = PAGE_WIDTH / 2f - 90f
        val rightX = PAGE_WIDTH / 2f + 90f
        val boxW = 70f
        val boxH = 45f

        // Перемешиваем правую колонку
        val rightSyllables = words.map { it.syllables.drop(1).joinToString("") }.shuffled()

        for (i in words.indices) {
            val y = startY + i * rowHeight
            val leftSyl = words[i].syllables.first().uppercase()
            val rightSyl = rightSyllables[i].uppercase()

            // Эмодзи-подсказка слева (если включено)
            if (config.emojiHints) {
                canvas.drawText(words[i].emoji, margin + 10f, y + boxH / 2f + 6f, emojiPaint)
            }

            // Левая рамка
            val lRect = RectF(leftX - boxW / 2f, y, leftX + boxW / 2f, y + boxH)
            canvas.drawRoundRect(lRect, 6f, 6f, boxBorderPaint)
            drawColoredSyllable(canvas, leftX - measureColoredSyllable(leftSyl, 22f, textPaint, config.colorSyllables) / 2f, y + boxH / 2f + 7f, leftSyl, 22f, textPaint, config.colorSyllables)

            // Точки для соединения
            canvas.drawCircle(leftX + boxW / 2f + 15f, y + boxH / 2f, 3f, dotPaint)
            canvas.drawCircle(rightX - boxW / 2f - 15f, y + boxH / 2f, 3f, dotPaint)

            // Правая рамка
            val rRect = RectF(rightX - boxW / 2f, y, rightX + boxW / 2f, y + boxH)
            canvas.drawRoundRect(rRect, 6f, 6f, boxBorderPaint)
            drawColoredSyllable(canvas, rightX - measureColoredSyllable(rightSyl, 22f, textPaint, config.colorSyllables) / 2f, y + boxH / 2f + 7f, rightSyl, 22f, textPaint, config.colorSyllables)
        }
    }

    private fun drawPictureTask(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val margin = 40f
        val startY = 160f
        val rowHeight = 90f
        val emojiPaint = Paint().apply { textSize = 36f }
        val textPaint = Paint().apply { isAntiAlias = true; textSize = 20f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val boxPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f }
        for (i in words.indices) {
            if (i >= 7) break
            val word = words[i]
            val y = startY + i * rowHeight
            canvas.drawText(word.emoji, margin, y, emojiPaint)
            val shuffled = word.syllables.shuffled()
            var xOffset = margin + 50f
            for (syl in shuffled) {
                val sylText = syl.uppercase()
                val w = textPaint.measureText(sylText) + 20f
                val rect = RectF(xOffset, y - 25f, xOffset + w, y + 15f)
                canvas.drawRoundRect(rect, 5f, 5f, boxPaint)
                drawColoredSyllable(canvas, xOffset + 10f, y, sylText, 20f, textPaint, config.colorSyllables)
                xOffset += w + 10f
            }
            xOffset += 20f
            for (j in word.syllables.indices) {
                val cellRect = RectF(xOffset, y - 25f, xOffset + 30f, y + 15f)
                canvas.drawRect(cellRect, boxPaint)
                xOffset += 35f
            }
        }
    }

    private fun drawCardsTask(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val textPaint = Paint().apply { isAntiAlias = true; textSize = 36f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val boxPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val allSyllables = mutableListOf<String>()
        for (w in words) allSyllables.addAll(w.syllables)
        allSyllables.shuffle()
        val cols = 3
        val rows = 4
        val cardW = (PAGE_WIDTH - 80f) / cols
        val cardH = (PAGE_HEIGHT - 200f) / rows
        for (i in 0 until (cols * rows)) {
            if (i >= allSyllables.size) break
            val col = i % cols
            val row = i / cols
            val left = 40f + col * cardW
            val top = 160f + row * cardH
            canvas.drawRoundRect(RectF(left + 5f, top + 5f, left + cardW - 5f, top + cardH - 5f), 10f, 10f, boxPaint)
            val sylText = allSyllables[i].uppercase()
            drawColoredSyllable(canvas, left + cardW / 2f - textPaint.measureText(sylText) / 2f, top + cardH / 2f + 10f, sylText, 36f, textPaint, config.colorSyllables)
        }
    }

    private fun drawAnswerSheet(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val textColor = Color.parseColor("#33691E")

        // Заголовок "Ответ" рукописным шрифтом
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответ", PAGE_WIDTH / 2f, 80f, titlePaint)

        // Подзаголовок
        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("слова, которые должны получиться", PAGE_WIDTH / 2f, 105f, subtitlePaint)

        // Список ответов по центру
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 22f; textAlign = Paint.Align.CENTER }
        val sylPaint = Paint().apply { isAntiAlias = true; textSize = 20f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val arrowPaint = Paint().apply { isAntiAlias = true; textSize = 20f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 24f; color = textColor; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }

        val startY = 180f
        val rowHeight = 70f

        for (i in words.indices) {
            val word = words[i]
            val y = startY + i * rowHeight
            val fullWord = word.syllables.joinToString("-").uppercase()
            val joined = word.word.uppercase()

            // Эмодзи
            canvas.drawText(word.emoji, PAGE_WIDTH / 2f - 130f, y + 8f, emojiPaint)

            // Слоги с дефисом (цветные)
            val sylText = fullWord
            val sylWidth = measureColoredSyllable(sylText, 20f, sylPaint, config.colorSyllables)
            drawColoredSyllable(canvas, PAGE_WIDTH / 2f - 60f - sylWidth / 2f, y + 8f, sylText, 20f, sylPaint, config.colorSyllables)

            // Стрелка
            canvas.drawText("→", PAGE_WIDTH / 2f - 20f, y + 8f, arrowPaint)

            // Полное слово жирным
            canvas.drawText(joined, PAGE_WIDTH / 2f + 60f, y + 8f, wordPaint)
        }
    }
}
