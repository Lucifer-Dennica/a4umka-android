package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.RebusConfig
import com.example.sovenok.data.RebusData
import kotlin.math.min

object RebusPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    fun generatePreview(config: RebusConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val words = RebusData.getParsedWords(config.wordsInput)
        if (words.isEmpty()) return pages

        if (config.wordsPerPage == 0) {
            // Автоматический режим: считаем сколько влезет
            val cardsPerRow = config.cardsPerRow
            val cardWidth = 85f // ширина карточки как на сайте
            val cardHeight = 110f // высота карточки
            val gapX = 10f
            val gapY = 15f
            val margin = 30f
            val availableWidth = PAGE_WIDTH - margin * 2
            val maxCols = ((availableWidth + gapX) / (cardWidth + gapX)).toInt().coerceAtMost(cardsPerRow)
            val headerHeight = 150f
            val footerHeight = 100f
            val availableHeight = PAGE_HEIGHT - headerHeight - footerHeight
            val maxRows = ((availableHeight + gapY) / (cardHeight + gapY)).toInt()
            val cardsPerPage = maxCols * maxRows
            val totalPages = (words.size + cardsPerPage - 1) / cardsPerPage

            for (p in 0 until totalPages) {
                val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                canvas.drawColor(Color.WHITE)
                val pageWords = words.subList(p * cardsPerPage, min((p + 1) * cardsPerPage, words.size))
                drawAutoPage(canvas, config, pageWords, maxCols, cardWidth, cardHeight, gapX, gapY, margin, headerHeight)
                pages.add(bmp)
            }
        } else {
            // Фиксированный режим (1/2/4 на лист)
            val perPage = config.wordsPerPage
            val totalPages = (words.size + perPage - 1) / perPage
            for (p in 0 until totalPages) {
                val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                canvas.drawColor(Color.WHITE)
                val pageWords = words.subList(p * perPage, min((p + 1) * perPage, words.size))
                drawMultiPage(canvas, config, pageWords)
                pages.add(bmp)
            }
        }

        if (config.addAnswers) {
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            drawAnswersPage(canvas, config, words)
            pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: RebusConfig, context: Context) {
        val words = RebusData.getParsedWords(config.wordsInput)
        if (words.isEmpty()) return
        var pageNum = 1

        if (config.wordsPerPage == 0) {
            val cardsPerRow = config.cardsPerRow
            val cardWidth = 85f
            val cardHeight = 110f
            val gapX = 10f
            val gapY = 15f
            val margin = 30f
            val availableWidth = PAGE_WIDTH - margin * 2
            val maxCols = ((availableWidth + gapX) / (cardWidth + gapX)).toInt().coerceAtMost(cardsPerRow)
            val headerHeight = 150f
            val footerHeight = 100f
            val availableHeight = PAGE_HEIGHT - headerHeight - footerHeight
            val maxRows = ((availableHeight + gapY) / (cardHeight + gapY)).toInt()
            val cardsPerPage = maxCols * maxRows
            val totalPages = (words.size + cardsPerPage - 1) / cardsPerPage

            for (p in 0 until totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val page = document.startPage(pageInfo)
                page.canvas.drawColor(Color.WHITE)
                val pageWords = words.subList(p * cardsPerPage, min((p + 1) * cardsPerPage, words.size))
                drawAutoPage(page.canvas, config, pageWords, maxCols, cardWidth, cardHeight, gapX, gapY, margin, headerHeight)
                document.finishPage(page)
            }
        } else {
            val perPage = config.wordsPerPage
            val totalPages = (words.size + perPage - 1) / perPage
            for (p in 0 until totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val page = document.startPage(pageInfo)
                page.canvas.drawColor(Color.WHITE)
                val pageWords = words.subList(p * perPage, min((p + 1) * perPage, words.size))
                drawMultiPage(page.canvas, config, pageWords)
                document.finishPage(page)
            }
        }

        if (config.addAnswers) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawAnswersPage(page.canvas, config, words)
            document.finishPage(page)
        }
    }

    private fun drawAutoPage(
        canvas: Canvas,
        config: RebusConfig,
        words: List<String>,
        maxCols: Int,
        cardWidth: Float,
        cardHeight: Float,
        gapX: Float,
        gapY: Float,
        margin: Float,
        headerHeight: Float
    ) {
        val textColor = if (config.isBlackAndWhite) Color.BLACK else Color.parseColor("#33691E")

        // Заголовок
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Разгадай моё слово", PAGE_WIDTH / 2f, 60f, titlePaint)

        // Подзаголовок
        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("Назови картинку и запиши первую букву. Читай по номерам.", PAGE_WIDTH / 2f, 85f, subtitlePaint)
        canvas.drawText("Буквы в рамке уже даны: перепиши их без изменений.", PAGE_WIDTH / 2f, 102f, subtitlePaint)

        // Карточки
        val cardBorderPaint = Paint().apply {
            color = if (config.isBlackAndWhite) Color.BLACK else Color.parseColor("#A5D6A7")
            style = Paint.Style.STROKE; strokeWidth = 1.5f
        }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.GRAY; typeface = Typeface.DEFAULT }
        val emojiPaint = Paint().apply { textSize = 40f; textAlign = Paint.Align.CENTER }
        val hintPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        val letterBoxPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val readyLetterPaint = Paint().apply { isAntiAlias = true; textSize = 24f; color = textColor; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }

        var cardIndex = 0
        for (word in words) {
            val rebuses = RebusData.getRebusWordsForWord(word)
            for (i in rebuses.indices) {
                if (cardIndex >= maxCols * 10) break // ограничение на количество карточек
                val col = cardIndex % maxCols
                val row = cardIndex / maxCols
                val cardLeft = margin + col * (cardWidth + gapX)
                val cardTop = headerHeight + row * (cardHeight + gapY)

                // Рамка карточки
                canvas.drawRoundRect(RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight), 8f, 8f, cardBorderPaint)

                // Номер в углу
                canvas.drawText("${cardIndex + 1}", cardLeft + 6f, cardTop + 16f, numPaint)

                val centerX = cardLeft + cardWidth / 2f
                val rebus = rebuses[i]

                if (rebus != null) {
                    // Картинка (пока эмодзи)
                    canvas.drawText(rebus.emoji, centerX, cardTop + 50f, emojiPaint)
                    // Подпись
                    if (config.showHints) {
                        canvas.drawText(rebus.word.lowercase(), centerX, cardTop + 75f, hintPaint)
                    }
                } else {
                    // Готовая буква
                    val letter = word.getOrNull(i)?.toString() ?: " "
                    canvas.drawText(letter, centerX, cardTop + 60f, readyLetterPaint)
                    canvas.drawText("(готовая)", centerX, cardTop + 78f, Paint().apply { textSize = 8f; color = Color.GRAY; textAlign = Paint.Align.CENTER })
                }

                // Квадратик для буквы
                val boxSize = 28f
                val boxLeft = centerX - boxSize / 2f
                val boxTop = cardTop + cardHeight - boxSize - 10f
                canvas.drawRect(boxLeft, boxTop, boxLeft + boxSize, boxTop + boxSize, letterBoxPaint)

                cardIndex++
            }
        }

        // "Получилось слово:"
        val answerTitlePaint = Paint().apply {
            isAntiAlias = true; textSize = 20f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD)
        }
        val answerY = headerHeight + 10 * (cardHeight + gapY) + 20f
        canvas.drawText("Получилось слово:", margin, answerY, answerTitlePaint)

        // Подсказка про Й, Ы, Ъ, Ь
        val notePaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("Й, Ы, Ь и Ъ могут быть даны готовыми буквами. Ё не заменяем на Е.", PAGE_WIDTH / 2f, PAGE_HEIGHT - 30f, notePaint)
    }

    private fun drawMultiPage(canvas: Canvas, config: RebusConfig, words: List<String>) {
        val margin = 20f
        val linePaint = Paint().apply { color = Color.parseColor("#D0D0D0"); strokeWidth = 1.5f; style = Paint.Style.STROKE }
        when (config.wordsPerPage) {
            1 -> drawSingleRebus(canvas, config, words[0], margin, 0f, PAGE_WIDTH - margin * 2, PAGE_HEIGHT, 1f)
            2 -> {
                val halfH = PAGE_HEIGHT / 2f
                for (i in words.indices) {
                    val top = i * halfH
                    drawSingleRebus(canvas, config, words[i], margin, top + 10f, PAGE_WIDTH - margin * 2, halfH - 20f, 0.8f)
                    if (i < words.size - 1) canvas.drawLine(margin, top + halfH, PAGE_WIDTH - margin, top + halfH, linePaint)
                }
            }
            4 -> {
                val quarterH = PAGE_HEIGHT / 4f
                for (i in words.indices) {
                    val top = i * quarterH
                    drawSingleRebus(canvas, config, words[i], margin, top + 5f, PAGE_WIDTH - margin * 2, quarterH - 10f, 0.7f)
                    if (i < words.size - 1) canvas.drawLine(margin, top + quarterH, PAGE_WIDTH - margin, top + quarterH, linePaint)
                }
            }
        }
    }

    private fun drawSingleRebus(canvas: Canvas, config: RebusConfig, word: String, left: Float, top: Float, width: Float, height: Float, scale: Float) {
        val centerX = left + width / 2f
        val textColor = if (config.isBlackAndWhite) Color.BLACK else Color.parseColor("#33691E")
        val rebuses = RebusData.getRebusWordsForWord(word)
        val titleSize = 22f * scale
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = titleSize; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText(config.title, centerX, top + 20f * scale, titlePaint)
        val cols = config.cardsPerRow
        val totalCards = rebuses.size
        val rows = (totalCards + cols - 1) / cols
        val gridTop = top + 30f * scale
        val cellW = width / cols
        val cellH = min(80f * scale, (height * 0.6f) / rows.coerceAtLeast(1))
        val cardBorderPaint = Paint().apply { color = if (config.isBlackAndWhite) Color.BLACK else Color.parseColor("#A5D6A7"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 9f * scale; color = Color.GRAY; typeface = Typeface.DEFAULT }
        val emojiPaint = Paint().apply { textSize = cellH * 0.6f; textAlign = Paint.Align.CENTER }
        val letterBoxPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f }
        val hintPaint = Paint().apply { isAntiAlias = true; textSize = 8f * scale; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        val readyLetterPaint = Paint().apply { isAntiAlias = true; textSize = cellH * 0.5f; color = textColor; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        rebuses.forEachIndexed { i, rebus ->
            val col = i % cols
            val row = i / cols
            val cardLeft = left + col * cellW
            val cardTop = gridTop + row * cellH
            canvas.drawRoundRect(RectF(cardLeft + 2f, cardTop + 2f, cardLeft + cellW - 2f, cardTop + cellH - 2f), 4f, 4f, cardBorderPaint)
            canvas.drawText("${i + 1}", cardLeft + 4f, cardTop + 12f * scale, numPaint)
            val cardCenterX = cardLeft + cellW / 2f
            if (rebus != null) {
                canvas.drawText(rebus.emoji, cardCenterX, cardTop + cellH * 0.55f, emojiPaint)
                if (config.showHints) {
                    canvas.drawText(rebus.word.lowercase(), cardCenterX, cardTop + cellH * 0.85f, hintPaint)
                }
            } else {
                val letter = word.getOrNull(i)?.toString() ?: " "
                canvas.drawText(letter, cardCenterX, cardTop + cellH * 0.55f, readyLetterPaint)
            }
            val boxSize = cellW * 0.3f
            val boxLeft = cardCenterX - boxSize / 2f
            val boxTop = cardTop + cellH - boxSize - 2f
            canvas.drawRect(boxLeft, boxTop, boxLeft + boxSize, boxTop + boxSize, letterBoxPaint)
        }
        val answerY = gridTop + rows * cellH + 15f * scale
        val ansTitlePaint = Paint().apply { isAntiAlias = true; textSize = 14f * scale; color = textColor; typeface = Typeface.create("cursive", Typeface.BOLD) }
        canvas.drawText("Получилось слово:", left, answerY, ansTitlePaint)
        val boxY = answerY + 5f * scale
        val boxWidth = 18f * scale
        val boxSpacing = 3f * scale
        var currentX = left + 140f * scale
        for (i in word.indices) {
            val char = word[i]
            if (char == ' ') {
                currentX += boxWidth / 2f
                continue
            }
            canvas.drawRect(currentX, boxY, currentX + boxWidth, boxY + 20f * scale, letterBoxPaint)
            currentX += boxWidth + boxSpacing
        }
    }

    private fun drawAnswersPage(canvas: Canvas, config: RebusConfig, words: List<String>) {
        val margin = 40f
        var currentY = 80f
        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 28f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        canvas.drawText("Ответы для взрослого", PAGE_WIDTH / 2f, currentY, titlePaint)
        currentY += 50f
        val ansPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = Color.BLACK; typeface = Typeface.DEFAULT }
        val subPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.GRAY; typeface = Typeface.DEFAULT }
        for (word in words) {
            canvas.drawText(word, margin, currentY, ansPaint)
            currentY += 20f
            val ans = RebusData.getAnswersForWord(word)
            val wordsInAns = ans.split(" ")
            var line = ""
            for (w in wordsInAns) {
                val test = if (line.isEmpty()) w else "$line $w"
                if (subPaint.measureText(test) > PAGE_WIDTH - margin * 2) {
                    canvas.drawText(line, margin + 20f, currentY, subPaint)
                    currentY += 18f
                    line = w
                } else {
                    line = test
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line, margin + 20f, currentY, subPaint)
                currentY += 18f
            }
            currentY += 20f
        }
    }
}
