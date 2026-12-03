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
import kotlin.math.ceil
import kotlin.math.min

object RebusPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private const val MARGIN = 20f
    private const val CARD_W = 92f
    private const val CARD_H = 138f
    private const val GAP = 10f
    private const val FOOTER_H = 80f

    fun generatePreview(config: RebusConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val words = RebusData.getParsedWords(config.wordsInput)
        if (words.isEmpty()) return pages
        val pagesList = packWordsToPages(words, config.cardsPerRow)
        for ((idx, pageWords) in pagesList.withIndex()) {
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            drawPage(canvas, config, pageWords, idx + 1, context, isAnswer = false)
            pages.add(bmp)
        }
        if (config.addAnswers) {
            for ((idx, pageWords) in pagesList.withIndex()) {
                val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                canvas.drawColor(Color.WHITE)
                drawPage(canvas, config, pageWords, idx + 1, context, isAnswer = true)
                pages.add(bmp)
            }
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: RebusConfig, context: Context) {
        val words = RebusData.getParsedWords(config.wordsInput)
        if (words.isEmpty()) return
        val pagesList = packWordsToPages(words, config.cardsPerRow)
        var pageNum = 1
        for ((idx, pageWords) in pagesList.withIndex()) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawPage(page.canvas, config, pageWords, idx + 1, context, isAnswer = false)
            document.finishPage(page)
        }
        if (config.addAnswers) {
            for ((idx, pageWords) in pagesList.withIndex()) {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val page = document.startPage(pageInfo)
                page.canvas.drawColor(Color.WHITE)
                drawPage(page.canvas, config, pageWords, idx + 1, context, isAnswer = true)
                document.finishPage(page)
            }
        }
    }

    private fun packWordsToPages(words: List<String>, cardsPerRow: Int): List<List<String>> {
        val pages = mutableListOf<List<String>>()
        var currentPage = mutableListOf<String>()
        var usedHeight = 0f
        // при нескольких словах блок начинается после заголовка (~64) и до футера
        val availH = PAGE_HEIGHT - 64f - FOOTER_H
        for (word in words) {
            val rows = ceil(word.length.toFloat() / cardsPerRow).toInt().coerceAtLeast(1)
            val blockH = rows * CARD_H + (rows - 1) * GAP
            // + мини-заголовок (24) всегда при multi, + разделитель (10) для слов после первого, + отступ блока (70)
            val step = blockH + 70f + 24f + (if (currentPage.isEmpty()) 0f else 10f)
            if (usedHeight + step > availH && currentPage.isNotEmpty()) {
                pages.add(currentPage.toList())
                currentPage.clear()
                usedHeight = 0f
            }
            currentPage.add(word)
            usedHeight += step
        }
        if (currentPage.isNotEmpty()) pages.add(currentPage.toList())
        return pages
    }

    private fun drawPage(
        canvas: Canvas,
        config: RebusConfig,
        words: List<String>,
        pageNum: Int,
        context: Context,
        isAnswer: Boolean
    ) {
        val centerX = PAGE_WIDTH / 2f
        val rebusesPerWord = words.map { RebusData.getRebusWordsForWord(it) }

        val numPaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.GRAY; typeface = Typeface.DEFAULT }
        val cardBorderPaint = Paint().apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val hintPaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.BLACK; textAlign = Paint.Align.CENTER; isFakeBoldText = true }
        val letterBoxPaint = Paint().apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val boxLetterPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }

        var cursorY = MARGIN

        if (words.size == 1) {
            val chipText = if (isAnswer) "Ребус $pageNum · для взрослого" else "Ребус $pageNum · по первым буквам"
            val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.parseColor("#33691E"); typeface = Typeface.DEFAULT }
            val chipW = chipPaint.measureText(chipText) + 24f
            val chipRect = RectF(centerX - chipW / 2f, cursorY + 18f, centerX + chipW / 2f, cursorY + 38f)
            canvas.drawRoundRect(chipRect, 6f, 6f, Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL })
            canvas.drawRoundRect(chipRect, 6f, 6f, Paint().apply { color = Color.parseColor("#A5D6A7"); style = Paint.Style.STROKE; strokeWidth = 1f })
            canvas.drawText(chipText, centerX, cursorY + 33f, chipPaint.apply { textAlign = Paint.Align.CENTER })
            cursorY += 44f
        }

        val titleText = if (isAnswer) "Ответ и подсказки" else config.title
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 30f; color = Color.parseColor("#33691E")
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText(titleText, centerX, cursorY + 28f, titlePaint)
        cursorY += 44f

        if (words.size == 1 && !isAnswer) {
            val subPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
            canvas.drawText("Назови картинку и запиши первую букву. Читай по номерам.", centerX, cursorY + 12f, subPaint)
            canvas.drawText("Буквы в рамке уже даны: перепиши их без изменений.", centerX, cursorY + 28f, subPaint)
            cursorY += 40f
        }

        for ((wordIdx, word) in words.withIndex()) {
            val rebuses = rebusesPerWord[wordIdx]
            val cols = min(rebuses.size, config.cardsPerRow).coerceAtLeast(1)
            val rows = ceil(rebuses.size.toFloat() / cols).toInt().coerceAtLeast(1)
            val blockH = rows * CARD_H + (rows - 1) * GAP

            // разделитель между словами
            if (words.size > 1 && wordIdx > 0) {
                val sepPaint = Paint().apply { color = Color.parseColor("#D0D0D0"); strokeWidth = 1.5f; style = Paint.Style.STROKE }
                canvas.drawLine(MARGIN, cursorY - 15f, PAGE_WIDTH - MARGIN, cursorY - 15f, sepPaint)
                cursorY += 10f
            }

            // мини-заголовок для каждого слова при multi
            if (words.size > 1) {
                val miniTitlePaint = Paint().apply {
                    isAntiAlias = true; textSize = 18f; color = Color.parseColor("#33691E")
                    typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
                }
                canvas.drawText(config.title, centerX, cursorY + 14f, miniTitlePaint)
                cursorY += 24f
            }

            // ★ блок карточек стартует от ТЕКУЩЕГО cursorY, а не от фиксированного gridTop
            val blockTop = if (words.size == 1) cursorY + 10f else cursorY

            for (i in rebuses.indices) {
                val r = i / cols
                val inRow = if (r == rows - 1) rebuses.size - r * cols else cols
                val col = i - r * cols
                val curRowW = inRow * CARD_W + (inRow - 1) * GAP
                val curRowLeft = centerX - curRowW / 2f
                val cardLeft = curRowLeft + col * (CARD_W + GAP)
                val cardTop = blockTop + r * (CARD_H + GAP)

                canvas.drawRoundRect(RectF(cardLeft, cardTop, cardLeft + CARD_W, cardTop + CARD_H), 8f, 8f, cardBorderPaint)
                canvas.drawText("${i + 1}", cardLeft + 6f, cardTop + 14f, numPaint)

                val cardCenterX = cardLeft + CARD_W / 2f
                val rebus = rebuses[i]

                if (rebus != null) {
                    val bitmap = RebusData.loadBitmap(context, rebus.assetPath)
                    val iconSize = CARD_W * 0.56f
                    val iconTop = cardTop + 18f
                    if (bitmap != null) {
                        canvas.drawBitmap(bitmap, null,
                            RectF(cardCenterX - iconSize / 2f, iconTop, cardCenterX + iconSize / 2f, iconTop + iconSize), null)
                    }
                    if (config.showHints && !rebus.isReadyLetter) {
                        val hintY = minOf(iconTop + iconSize + 12f, cardTop + CARD_H - 28f)
                        canvas.drawText(rebus.word.lowercase(), cardCenterX, hintY, hintPaint)
                    }
                    if (!rebus.isReadyLetter) {
                        val boxSize = min(28f, CARD_H * 0.22f)
                        val boxTop = cardTop + CARD_H - boxSize - 8f
                        canvas.drawRect(cardCenterX - boxSize / 2f, boxTop, cardCenterX + boxSize / 2f, boxTop + boxSize, letterBoxPaint)
                        if (isAnswer) {
                            val letter = word.getOrNull(i)?.toString() ?: ""
                            canvas.drawText(letter, cardCenterX, boxTop + boxSize / 2f - (boxLetterPaint.descent() + boxLetterPaint.ascent()) / 2f, boxLetterPaint)
                        }
                    }
                } else {
                    val letter = word.getOrNull(i)?.toString() ?: " "
                    canvas.drawText(letter, cardCenterX, cardTop + CARD_H * 0.55f,
                        Paint().apply { isAntiAlias = true; textSize = 22f; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER })
                }
            }

            val footerTop = blockTop + blockH
            if (isAnswer) {
                val wordPaint = Paint().apply { isAntiAlias = true; textSize = 26f; color = Color.parseColor("#33691E"); typeface = Typeface.DEFAULT_BOLD }
                canvas.drawText(word, MARGIN, footerTop + 34f, wordPaint)
                val notePaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY }
                val note = "Названия картинок задают точное чтение. Обсудите с ребёнком: какой звук слышится в начале и какая буква его обозначает?"
                val lines = wrapText(note, notePaint, PAGE_WIDTH - MARGIN * 2f)
                var ny = footerTop + 56f
                for (l in lines) { canvas.drawText(l, MARGIN, ny, notePaint); ny += 14f }
            } else {
                val ansTitlePaint = Paint().apply { isAntiAlias = true; textSize = 20f; color = Color.parseColor("#33691E"); typeface = Typeface.create("cursive", Typeface.BOLD) }
                val ansY = footerTop + 30f
                canvas.drawText("Получилось слово:", MARGIN, ansY, ansTitlePaint)
                val underlinePaint = Paint().apply { color = Color.parseColor("#9E9E9E"); strokeWidth = 1.5f; style = Paint.Style.STROKE }
                val uw = 16f; val ug = 5f
                var ux = MARGIN + 4f
                val uy = ansY + 24f
                for (ch in word) {
                    if (ch == ' ') { ux += uw / 2f; continue }
                    canvas.drawLine(ux, uy, ux + uw, uy, underlinePaint)
                    ux += uw + ug
                }
            }

            cursorY = footerTop + 70f
        }

        if (words.size == 1 && !isAnswer) {
            val notePaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.parseColor("#8D8D8D"); textAlign = Paint.Align.CENTER }
            canvas.drawText("Й, Ы, Ь и Ъ могут быть даны готовыми буквами. Ё не заменяем на Е.", centerX, PAGE_HEIGHT - 28f, notePaint)
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var line = ""
        for (w in words) {
            val test = if (line.isEmpty()) w else "$line $w"
            if (paint.measureText(test) > maxWidth && line.isNotEmpty()) {
                lines.add(line); line = w
            } else line = test
        }
        if (line.isNotEmpty()) lines.add(line)
        return lines
    }
}
