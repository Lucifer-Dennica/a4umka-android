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
        val perPage = config.wordsPerPage
        val totalPages = (words.size + perPage - 1) / perPage
        for (p in 0 until totalPages) {
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            val pageWords = words.subList(p * perPage, min((p + 1) * perPage, words.size))
            drawMultiPage(canvas, config, pageWords, p * perPage + 1, context, isAnswer = false)
            pages.add(bmp)
        }
        if (config.addAnswers) {
            for (p in 0 until totalPages) {
                val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                canvas.drawColor(Color.WHITE)
                val pageWords = words.subList(p * perPage, min((p + 1) * perPage, words.size))
                drawMultiPage(canvas, config, pageWords, p * perPage + 1, context, isAnswer = true)
                pages.add(bmp)
            }
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: RebusConfig, context: Context) {
        val words = RebusData.getParsedWords(config.wordsInput)
        if (words.isEmpty()) return
        val perPage = config.wordsPerPage
        val totalPages = (words.size + perPage - 1) / perPage
        var pageNum = 1
        for (p in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            val pageWords = words.subList(p * perPage, min((p + 1) * perPage, words.size))
            drawMultiPage(page.canvas, config, pageWords, p * perPage + 1, context, isAnswer = false)
            document.finishPage(page)
        }
        if (config.addAnswers) {
            for (p in 0 until totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val page = document.startPage(pageInfo)
                page.canvas.drawColor(Color.WHITE)
                val pageWords = words.subList(p * perPage, min((p + 1) * perPage, words.size))
                drawMultiPage(page.canvas, config, pageWords, p * perPage + 1, context, isAnswer = true)
                document.finishPage(page)
            }
        }
    }

    private fun drawMultiPage(
        canvas: Canvas,
        config: RebusConfig,
        words: List<String>,
        startNum: Int,
        context: Context,
        isAnswer: Boolean
    ) {
        val margin = 20f
        val linePaint = Paint().apply { color = Color.parseColor("#D0D0D0"); strokeWidth = 1.5f; style = Paint.Style.STROKE }
        when (config.wordsPerPage) {
            1 -> drawSingleRebus(canvas, config, words[0], margin, 0f, PAGE_WIDTH - margin * 2, PAGE_HEIGHT, 1f, startNum, context, isAnswer)
            2 -> {
                val halfH = PAGE_HEIGHT / 2f
                for (i in words.indices) {
                    val top = i * halfH
                    drawSingleRebus(canvas, config, words[i], margin, top + 10f, PAGE_WIDTH - margin * 2, halfH - 20f, 0.8f, startNum + i, context, isAnswer)
                    if (i < words.size - 1) canvas.drawLine(margin, top + halfH, PAGE_WIDTH - margin, top + halfH, linePaint)
                }
            }
            3 -> {
                val thirdH = PAGE_HEIGHT / 3f
                for (i in words.indices) {
                    val top = i * thirdH
                    drawSingleRebus(canvas, config, words[i], margin, top + 8f, PAGE_WIDTH - margin * 2, thirdH - 16f, 0.75f, startNum + i, context, isAnswer)
                    if (i < words.size - 1) canvas.drawLine(margin, top + thirdH, PAGE_WIDTH - margin, top + thirdH, linePaint)
                }
            }
           4 -> {
                val quarterH = PAGE_HEIGHT / 4f
                for (i in words.indices) {
                    val top = i * quarterH
                    drawSingleRebus(canvas, config, words[i], margin, top + 5f, PAGE_WIDTH - margin * 2, quarterH - 10f, 0.7f, startNum + i, context, isAnswer)
                    if (i < words.size - 1) canvas.drawLine(margin, top + quarterH, PAGE_WIDTH - margin, top + quarterH, linePaint)
                }
            }
        }
    }

    private fun drawSingleRebus(
        canvas: Canvas,
        config: RebusConfig,
        word: String,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        scale: Float,
        rebusNum: Int,
        context: Context,
        isAnswer: Boolean
    ) {
        val centerX = left + width / 2f
        val rebuses = RebusData.getRebusWordsForWord(word)
        val showChrome = scale >= 0.8f

        // Мягкое ограничение: cols уменьшается только если карточка реально не влезает
        val cols = minOf(rebuses.size, config.cardsPerRow).coerceAtLeast(1)

        // Рассчитываем cardW и, если она слишком узкая, уменьшаем cols
        val pad = 6f * scale
        val availW = width - pad * 2f
        var gap = 8f * scale
        var cardW = min(92f * scale, (availW - (cols - 1) * gap) / cols)
        // ★ если карточка уже 50pt — пробуем уменьшить cols
        var finalCols = cols
        if (cardW < 50f * scale) {
            finalCols = (availW / (50f * scale + gap)).toInt().coerceIn(1, cols)
            cardW = min(92f * scale, (availW - (finalCols - 1) * gap) / finalCols)
        }
        val rows = (rebuses.size + cols - 1) / cols

        val numPaint = Paint().apply { isAntiAlias = true; textSize = 9f * scale; color = Color.GRAY; typeface = Typeface.DEFAULT }
        val cardBorderPaint = Paint().apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val hintPaint = Paint().apply { isAntiAlias = true; textSize = 8f * scale; color = Color.BLACK; textAlign = Paint.Align.CENTER; isFakeBoldText = true }
        val letterBoxPaint = Paint().apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val boxLetterPaint = Paint().apply { isAntiAlias = true; textSize = 16f * scale; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }

        // ===== HEADER =====
        var cursorY = top
        if (showChrome) {
            val chipText = if (isAnswer) "Ребус $rebusNum · для взрослого" else "Ребус $rebusNum · по первым буквам"
            val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.parseColor("#33691E"); typeface = Typeface.DEFAULT }
            val chipW = chipPaint.measureText(chipText) + 24f
            val chipRect = RectF(centerX - chipW / 2f, cursorY + 18f, centerX + chipW / 2f, cursorY + 38f)
            canvas.drawRoundRect(chipRect, 6f, 6f, Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL })
            canvas.drawRoundRect(chipRect, 6f, 6f, Paint().apply { color = Color.parseColor("#A5D6A7"); style = Paint.Style.STROKE; strokeWidth = 1f })
            canvas.drawText(chipText, centerX, cursorY + 33f, chipPaint.apply { textAlign = Paint.Align.CENTER })
            cursorY += 44f
        }

        val titleText = if (isAnswer) "Ответ и подсказки" else config.title
        val titleSize = 30f * scale
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = titleSize; color = Color.parseColor("#33691E")
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText(titleText, centerX, cursorY + (if (showChrome) 28f else 24f) * scale, titlePaint)
        cursorY += (if (showChrome) 44f else 34f) * scale

        if (showChrome) {
            val subPaint = Paint().apply { isAntiAlias = true; textSize = 11f * scale; color = Color.GRAY; textAlign = Paint.Align.CENTER }
            canvas.drawText("Назови картинку и запиши первую букву. Читай по номерам.", centerX, cursorY + 12f * scale, subPaint)
            canvas.drawText("Буквы в рамке уже даны: перепиши их без изменений.", centerX, cursorY + 28f * scale, subPaint)
            cursorY += 40f * scale
        }

        val gridTop = cursorY + 10f * scale

        // ===== РАЗМЕР КАРТОЧЕК =====
        val pad = 6f * scale
       val availW = width - pad * 2f
        var gap = 8f * scale
        var cardW = min(92f * scale, (availW - (cols - 1) * gap) / cols)
        if (cardW < 40f * scale) { cardW = 40f * scale; gap = 4f * scale }
        val headerH = gridTop - top
        val footerH = 78f * scale
        val availH = height - headerH - footerH
        var cardH = min(138f * scale, cardW * 1.5f)
        if (rows > 0 && rows * cardH + (rows - 1) * gap > availH) {
            cardH = (availH - (rows - 1) * gap) / rows
            if (cardH < 40f * scale) cardH = 40f * scale
        }
        val gridH = rows * cardH + (rows - 1) * gap

        for (i in rebuses.indices) {
            val r = i / cols
            val inRow = if (r == rows - 1) rebuses.size - r * cols else cols
            val col = i - r * cols
            val rowW = inRow * cardW + (inRow - 1) * gap
            val rowLeft = centerX - rowW / 2f
            val cardLeft = rowLeft + col * (cardW + gap)
            val cardTop = gridTop + r * (cardH + gap)

            canvas.drawRoundRect(RectF(cardLeft, cardTop, cardLeft + cardW, cardTop + cardH), 8f, 8f, cardBorderPaint)
            canvas.drawText("${i + 1}", cardLeft + 6f, cardTop + 14f * scale, numPaint)

            val cardCenterX = cardLeft + cardW / 2f
            val rebus = rebuses[i]

            if (rebus != null) {
                val bitmap = RebusData.loadBitmap(context, rebus.assetPath)
                val iconSize = cardW * 0.56f
                val iconTop = cardTop + 18f * scale
                if (bitmap != null) {
                    canvas.drawBitmap(bitmap, null,
                        RectF(cardCenterX - iconSize / 2f, iconTop, cardCenterX + iconSize / 2f, iconTop + iconSize), null)
                }
                if (config.showHints && !rebus.isReadyLetter) {
                    // подпись всегда внутри карточки, не ниже её низа
                    val hintY = minOf(iconTop + iconSize + 12f * scale, cardTop + cardH - 10f * scale)
                    canvas.drawText(rebus.word.lowercase(), cardCenterX, hintY, hintPaint)
                }
                if (!rebus.isReadyLetter) {
                    val boxSize = min(28f * scale, cardH * 0.22f)
                    val boxTop = cardTop + cardH - boxSize - 8f * scale
                    canvas.drawRect(cardCenterX - boxSize / 2f, boxTop, cardCenterX + boxSize / 2f, boxTop + boxSize, letterBoxPaint)
                    if (isAnswer) {
                        val letter = word.getOrNull(i)?.toString() ?: ""
                        canvas.drawText(letter, cardCenterX, boxTop + boxSize / 2f - (boxLetterPaint.descent() + boxLetterPaint.ascent()) / 2f, boxLetterPaint)
                    }
                }
            } else {
                val letter = word.getOrNull(i)?.toString() ?: " "
                canvas.drawText(letter, cardCenterX, cardTop + cardH * 0.55f,
                    Paint().apply { isAntiAlias = true; textSize = 22f * scale; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER })
            }
        }

        // ===== FOOTER =====
        val footerTop = gridTop + gridH
        if (isAnswer) {
            val wordPaint = Paint().apply { isAntiAlias = true; textSize = 26f * scale; color = Color.parseColor("#33691E"); typeface = Typeface.DEFAULT_BOLD }
            canvas.drawText(word, left, footerTop + 34f * scale, wordPaint)
            val notePaint = Paint().apply { isAntiAlias = true; textSize = 10f * scale; color = Color.GRAY }
            val note = "Названия картинок задают точное чтение. Обсудите с ребёнком: какой звук слышится в начале и какая буква его обозначает?"
            val lines = wrapText(note, notePaint, width)
            var ny = footerTop + 56f * scale
            for (l in lines) { canvas.drawText(l, left, ny, notePaint); ny += 14f * scale }
        } else {
            val ansTitlePaint = Paint().apply { isAntiAlias = true; textSize = 20f * scale; color = Color.parseColor("#33691E"); typeface = Typeface.create("cursive", Typeface.BOLD) }
            val ansY = footerTop + 30f * scale
            canvas.drawText("Получилось слово:", left, ansY, ansTitlePaint)
            val underlinePaint = Paint().apply { color = Color.parseColor("#9E9E9E"); strokeWidth = 1.5f; style = Paint.Style.STROKE }
            val uw = 16f * scale; val ug = 5f * scale
            var ux = left + 4f
            val uy = ansY + 24f * scale
            for (ch in word) {
                if (ch == ' ') { ux += uw / 2f; continue }
                canvas.drawLine(ux, uy, ux + uw, uy, underlinePaint)
                ux += uw + ug
            }
            if (showChrome) {
                val notePaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.parseColor("#8D8D8D"); textAlign = Paint.Align.CENTER }
                canvas.drawText("Й, Ы, Ь и Ъ могут быть даны готовыми буквами. Ё не заменяем на Е.", centerX, PAGE_HEIGHT - 28f, notePaint)
            }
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
