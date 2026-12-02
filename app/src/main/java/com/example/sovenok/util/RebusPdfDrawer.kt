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
            val pageWords = words.subList(p * perPage, minOf((p + 1) * perPage, words.size))
            drawMultiPage(canvas, config, pageWords, p * perPage + 1, context)
            pages.add(bmp)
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
        val perPage = config.wordsPerPage
        val totalPages = (words.size + perPage - 1) / perPage
        var pageNum = 1
        for (p in 0 until totalPages) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            val pageWords = words.subList(p * perPage, minOf((p + 1) * perPage, words.size))
            drawMultiPage(page.canvas, config, pageWords, p * perPage + 1, context)
            document.finishPage(page)
        }
        if (config.addAnswers) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawAnswersPage(page.canvas, config, words)
            document.finishPage(page)
        }
    }

    private fun drawMultiPage(canvas: Canvas, config: RebusConfig, words: List<String>, startNum: Int, context: Context) {
        val margin = 20f
        val linePaint = Paint().apply { color = Color.parseColor("#D0D0D0"); strokeWidth = 1.5f; style = Paint.Style.STROKE }
        when (config.wordsPerPage) {
            1 -> drawSingleRebus(canvas, config, words[0], margin, 0f, PAGE_WIDTH - margin * 2, PAGE_HEIGHT, 1f, startNum, context)
            2 -> {
                val halfH = PAGE_HEIGHT / 2f
                for (i in words.indices) {
                    val top = i * halfH
                    drawSingleRebus(canvas, config, words[i], margin, top + 10f, PAGE_WIDTH - margin * 2, halfH - 20f, 0.8f, startNum + i, context)
                    if (i < words.size - 1) canvas.drawLine(margin, top + halfH, PAGE_WIDTH - margin, top + halfH, linePaint)
                }
            }
            4 -> {
                val quarterH = PAGE_HEIGHT / 4f
                for (i in words.indices) {
                    val top = i * quarterH
                    drawSingleRebus(canvas, config, words[i], margin, top + 5f, PAGE_WIDTH - margin * 2, quarterH - 10f, 0.7f, startNum + i, context)
                    if (i < words.size - 1) canvas.drawLine(margin, top + quarterH, PAGE_WIDTH - margin, top + quarterH, linePaint)
                }
            }
        }
    }

    private fun drawSingleRebus(
        canvas: Canvas, config: RebusConfig, word: String,
        left: Float, top: Float, width: Float, height: Float,
        scale: Float, rebusNum: Int, context: Context
    ) {
        val centerX = left + width / 2f
        val textColor = if (config.isBlackAndWhite) Color.BLACK else Color.parseColor("#33691E")
        val rebuses = RebusData.getRebusWordsForWord(word)
        val showChrome = scale >= 0.8f

        if (showChrome) {
            val chipText = "Ребус $rebusNum · по первым буквам"
            val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.parseColor("#33691E"); typeface = Typeface.DEFAULT }
            val chipW = chipPaint.measureText(chipText) + 24f
            val chipRect = RectF(centerX - chipW / 2f, top + 18f, centerX + chipW / 2f, top + 38f)
            canvas.drawRoundRect(chipRect, 6f, 6f, Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL })
            canvas.drawRoundRect(chipRect, 6f, 6f, Paint().apply { color = Color.parseColor("#A5D6A7"); style = Paint.Style.STROKE; strokeWidth = 1f })
            canvas.drawText(chipText, centerX, top + 33f, chipPaint.apply { textAlign = Paint.Align.CENTER })
        }

        val titleSize = 30f * scale
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = titleSize; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText(config.title, centerX, top + (if (showChrome) 72f else 26f) * scale, titlePaint)

        if (showChrome) {
            val subPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
            canvas.drawText("Назови картинку и запиши первую букву. Читай по номерам.", centerX, top + 96f, subPaint)
            canvas.drawText("Буквы в рамке уже даны: перепиши их без изменений.", centerX, top + 111f, subPaint)
        }

        val cardW = 92f * scale
        val cardH = 138f * scale
        val gap = 10f * scale
        val cols = minOf(rebuses.size, config.cardsPerRow).coerceAtLeast(1)
        val rows = (rebuses.size + cols - 1) / cols
        val gridTop = top + (if (showChrome) 130f else 40f) * scale
        val cardBorderPaint = Paint().apply { color = if (config.isBlackAndWhite) Color.BLACK else Color.parseColor("#A5D6A7"); style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 10f * scale; color = Color.GRAY; typeface = Typeface.DEFAULT }
        val hintPaint = Paint().apply { isAntiAlias = true; textSize = 9f * scale; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        val letterBoxPaint = Paint().apply { color = Color.parseColor("#BDBDBD"); style = Paint.Style.STROKE; strokeWidth = 1.2f }

        for (i in rebuses.indices) {
            val r = i / cols
            val inRow = if (r == rows - 1) rebuses.size - r * cols else cols
            val col = i - r * cols
            val rowW = inRow * cardW + (inRow - 1) * gap
            val rowLeft = centerX - rowW / 2f
            val cardLeft = rowLeft + col * (cardW + gap)
            val cardTop = gridTop + r * (cardH + gap)
            canvas.drawRoundRect(RectF(cardLeft, cardTop, cardLeft + cardW, cardTop + cardH), 8f, 8f, cardBorderPaint)
            canvas.drawText("${i + 1}", cardLeft + 6f, cardTop + 16f * scale, numPaint)

            val rebus = rebuses[i]
            val cardCenterX = cardLeft + cardW / 2f

            if (rebus != null) {
                val bitmap = RebusData.loadBitmap(context, rebus.assetPath)
                val iconSize = cardW * 0.58f
                val iconTop = cardTop + 20f * scale
                if (bitmap != null) {
                    canvas.drawBitmap(bitmap, null,
                        RectF(cardCenterX - iconSize / 2f, iconTop, cardCenterX + iconSize / 2f, iconTop + iconSize), null)
                }
                // ★ подпись МЕЖДУ картинкой и квадратом (только для картинок-предметов)
                if (config.showHints && !rebus.isReadyLetter) {
                    val hintBaseline = iconTop + iconSize + 13f * scale
                    canvas.drawText(rebus.word.lowercase(), cardCenterX, hintBaseline, hintPaint)
                }
                // квадрат для буквы — только если НЕ готовая
                if (!rebus.isReadyLetter) {
                    val boxSize = 28f * scale
                    val boxTop = cardTop + cardH - boxSize - 10f * scale
                    canvas.drawRect(cardCenterX - boxSize / 2f, boxTop, cardCenterX + boxSize / 2f, boxTop + boxSize, letterBoxPaint)
                }
            } else {
                val letter = word.getOrNull(i)?.toString() ?: " "
                canvas.drawText(letter, cardCenterX, cardTop + cardH * 0.55f,
                    Paint().apply { isAntiAlias = true; textSize = 24f * scale; color = textColor; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER })
            }
        }

        val blockBottom = gridTop + rows * cardH + (rows - 1) * gap
        val ansTitlePaint = Paint().apply { isAntiAlias = true; textSize = 20f * scale; color = textColor; typeface = Typeface.create("cursive", Typeface.BOLD) }
        val ansY = blockBottom + 30f * scale
        canvas.drawText("Получилось слово:", left, ansY, ansTitlePaint)

        val underlinePaint = Paint().apply { color = Color.parseColor("#9E9E9E"); strokeWidth = 1.5f; style = Paint.Style.STROKE }
        val uw = 16f * scale; val ug = 5f * scale
        var ux = left + 4f
        val uy = ansY + 26f * scale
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
                } else line = test
            }
            if (line.isNotEmpty()) { canvas.drawText(line, margin + 20f, currentY, subPaint); currentY += 18f }
            currentY += 20f
        }
    }
}
