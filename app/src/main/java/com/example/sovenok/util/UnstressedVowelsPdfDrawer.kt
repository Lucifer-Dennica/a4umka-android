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

object UnstressedVowelsPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val bgColor = Color.WHITE
    private val cardColor = Color.WHITE
    private val borderColor = Color.parseColor("#CCCCCC")
    private val textColor = Color.parseColor("#333333")
    private val numBgColor = Color.parseColor("#4A7A40")
    private val titleColor = Color.parseColor("#4A7A40")
    private val answerColor = Color.parseColor("#D32F2F")
    private val checkWordColor = Color.parseColor("#1976D2")
    private val ruleBorderColor = Color.parseColor("#B5B5A8")
    private val lineColor = Color.parseColor("#CCCCCC")
    private val cellFill = Color.parseColor("#FBF7EE")
    private val cellBorder = Color.parseColor("#C9B896")

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    private fun buildPages(config: UnstressedVowelsConfig): List<Triple<List<UnstressedWord>, Boolean, Int>> {
        val list = mutableListOf<Triple<List<UnstressedWord>, Boolean, Int>>()
        for (i in 0 until config.sheetsCount) {
            val words = UnstressedVowelsData.getRandomWords(config.wordsCount, config.groups, config.randomSeed + i)
            list.add(Triple(words, false, i + 1))
            if (config.showAnswers) {
                list.add(Triple(words, true, i + 1))
            }
        }
        return list
    }

    fun generatePreview(config: UnstressedVowelsConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        buildPages(config).forEach { (words, isAns, sheetNum) ->
            val bmp = newBitmap()
            drawWorksheet(Canvas(bmp), words, config, isAns, sheetNum)
            pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: UnstressedVowelsConfig, context: Context) {
        var pageNum = 1
        buildPages(config).forEach { (words, isAns, sheetNum) ->
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(info)
            page.canvas.drawColor(Color.WHITE)
            drawWorksheet(page.canvas, words, config, isAns, sheetNum)
            document.finishPage(page)
        }
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)
        return bmp
    }

    private fun drawWorksheet(canvas: Canvas, words: List<UnstressedWord>, config: UnstressedVowelsConfig, isAnswer: Boolean, sheetNumber: Int) {
        val margin = 40f
        drawHeader(canvas, margin, isAnswer, sheetNumber)

        val usableWidth = PAGE_WIDTH - margin * 2
        val bottomMargin = 30f
        var cardTop = 120f

        if (!isAnswer) {
            drawRuleBox(canvas, margin, 108f, usableWidth)
            cardTop = 170f
        }

        val cardBottom = PAGE_HEIGHT - bottomMargin - 20f
        drawOuterCard(canvas, margin, cardTop, usableWidth, cardBottom - cardTop)

        val cols = 2
        val innerPadX = 16f
        val innerPadTop = 14f
        val innerPadBottom = 12f
        val colGap = 22f
        val colW = (usableWidth - innerPadX * 2 - colGap) / cols
        val rows = (words.size + cols - 1) / cols
        val availH = (cardBottom - cardTop) - innerPadTop - innerPadBottom
        val rowH = (availH / rows).coerceAtLeast(24f).coerceAtMost(46f)
        val gridTop = cardTop + innerPadTop

        val numBgPaint = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numCircleText = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val linePaint = Paint().apply { color = lineColor; strokeWidth = 1f }

        words.forEachIndexed { index, word ->
            val col = index % cols
            val row = index / cols
            val left = margin + innerPadX + col * (colW + colGap)
            val top = gridTop + row * rowH
            val centerY = top + rowH / 2f

            canvas.drawCircle(left + 10f, centerY, 9f, numBgPaint)
            canvas.drawText("${index + 1}", left + 10f, centerY + 3.3f, numCircleText)

            val wordX = left + 26f
            val wordSize = if (rowH < 32f) 14f else 16f
            val cellSize = wordSize
            val baselineY = centerY + wordSize / 3f
            val wordPaint = Paint().apply { isAntiAlias = true; textSize = wordSize; color = textColor; typeface = sansBold; textAlign = Paint.Align.LEFT }
            val answerPaint = Paint(wordPaint).apply { color = answerColor; textAlign = Paint.Align.CENTER }
            val endX = drawWordWithGap(canvas, word, wordX, baselineY, wordPaint, answerPaint, cellSize, isAnswer)

            val lineY = top + rowH - 4f
            canvas.drawLine(wordX, lineY, left + colW, lineY, linePaint)

            if (isAnswer && config.taskType == VowelTaskType.INSERT_AND_CHECK) {
                val dashPaint = Paint().apply { isAntiAlias = true; textSize = wordSize; color = textColor; typeface = sansBold; textAlign = Paint.Align.LEFT }
                val dash = " — "
                canvas.drawText(dash, endX + 2f, baselineY, dashPaint)
                val checkPaint = Paint().apply { isAntiAlias = true; textSize = wordSize - 1f; color = checkWordColor; typeface = sans; textAlign = Paint.Align.LEFT }
                canvas.drawText(word.checkWord, endX + 2f + dashPaint.measureText(dash), baselineY, checkPaint)
            }
        }

        drawSheetLabel(canvas, sheetNumber, isAnswer)
    }

    private fun drawSheetLabel(canvas: Canvas, sheetNumber: Int, isAnswer: Boolean) {
        val labelPaint = Paint().apply {
            isAntiAlias = true; textSize = 10f; color = Color.GRAY; typeface = sans; textAlign = Paint.Align.CENTER
        }
        val text = "Лист $sheetNumber${if (isAnswer) " · Ответы" else ""}"
        canvas.drawText(text, PAGE_WIDTH / 2f, PAGE_HEIGHT - 15f, labelPaint)
    }

    private fun drawOuterCard(canvas: Canvas, x: Float, y: Float, width: Float, height: Float) {
        val bg = Paint().apply { color = cardColor; style = Paint.Style.FILL }
        val border = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val rect = RectF(x, y, x + width, y + height)
        canvas.drawRoundRect(rect, 12f, 12f, bg)
        canvas.drawRoundRect(rect, 12f, 12f, border)
    }

    private fun drawWordWithGap(
        canvas: Canvas,
        word: UnstressedWord,
        x: Float, baseline: Float,
        wordPaint: Paint, answerPaint: Paint,
        cellSize: Float,
        isAnswer: Boolean
    ): Float {
        val fullWord = word.word
        var currentX = x
        val cellW = cellSize * 1.35f
        val cellH = cellSize * 1.5f
        val letterCenter = baseline - cellSize * 0.36f
        val cellTop = letterCenter - cellH / 2f
        val gap = 5f

        val cellPaint = Paint().apply { color = cellFill; style = Paint.Style.FILL }
        val cellBorderPaint = Paint().apply {
            color = cellBorder; style = Paint.Style.STROKE; strokeWidth = 1.2f
        }
        val answerLetterPaint = Paint(answerPaint).apply { textAlign = Paint.Align.LEFT }
        val underlinePaint = Paint().apply {
            isAntiAlias = true; color = answerColor; style = Paint.Style.STROKE; strokeWidth = 1.3f
        }

        for (i in fullWord.indices) {
            val ch = fullWord[i]
            if (i == word.missingIndex) {
                if (isAnswer) {
                    val w = answerLetterPaint.measureText(ch.toString())
                    canvas.drawText(ch.toString(), currentX, baseline, answerLetterPaint)
                    canvas.drawLine(currentX, baseline + 2.5f, currentX + w, baseline + 2.5f, underlinePaint)
                    currentX += w + 1.5f
                } else {
                    currentX += gap
                    val cr = RectF(currentX, cellTop, currentX + cellW, cellTop + cellH)
                    canvas.drawRoundRect(cr, 4f, 4f, cellPaint)
                    canvas.drawRoundRect(cr, 4f, 4f, cellBorderPaint)
                    currentX += cellW + gap
                }
            } else {
                canvas.drawText(ch.toString(), currentX, baseline, wordPaint)
                currentX += wordPaint.measureText(ch.toString())
            }
        }
        return currentX
    }

    private fun drawRuleBox(canvas: Canvas, x: Float, y: Float, width: Float) {
        val border = Paint().apply {
            color = ruleBorderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(5f, 4f), 0f)
        }
        val rect = RectF(x, y, x + width, y + 50f)
        canvas.drawRoundRect(rect, 8f, 8f, border)

        val normal = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
        val bold = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sansBold }

        drawRichLine(canvas, x + 12f, y + 20f, listOf(
            "Чтобы проверить безударную гласную в корне, " to false,
            "измени слово" to true,
            " или " to false,
            "подбери однокоренное" to true,
            ", чтобы" to false
        ), normal, bold)

        drawRichLine(canvas, x + 12f, y + 38f, listOf(
            "эта гласная стала " to false,
            "ударной" to true,
            ": вода — воды, леса — лес." to false
        ), normal, bold)
    }

    private fun drawRichLine(
        canvas: Canvas, x: Float, y: Float,
        parts: List<Pair<String, Boolean>>,
        normal: Paint, bold: Paint
    ) {
        var cx = x
        for ((text, isBold) in parts) {
            val p = if (isBold) bold else normal
            canvas.drawText(text, cx, y, p)
            cx += p.measureText(text)
        }
    }

    private fun drawHeader(canvas: Canvas, margin: Float, isAnswer: Boolean, sheetNumber: Int) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Имя:", margin + 5f, 38f, labelPaint)
        canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)

        val centerBg = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val chipText = if (isAnswer) "Ответы" else "Безударные гласные"
        val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = numBgColor; typeface = sansBold }
        val chipW = chipPaint.measureText(chipText) + 24f
        val centerRect = RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f)
        canvas.drawRoundRect(centerRect, 5f, 5f, centerBg)
        canvas.drawRoundRect(centerRect, 5f, 5f, boxBorder)
        canvas.drawText(chipText, PAGE_WIDTH / 2f, 38f, Paint(chipPaint).apply { textAlign = Paint.Align.CENTER })

        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Дата:", PAGE_WIDTH - margin - 115f, 38f, labelPaint)
        canvas.drawLine(PAGE_WIDTH - margin - 85f, 40f, PAGE_WIDTH - margin - 10f, 40f, linePaint)

        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 26f; color = titleColor; typeface = cursive; textAlign = Paint.Align.CENTER }
        canvas.drawText(if (isAnswer) "Ответы" else "Безударные гласные", PAGE_WIDTH / 2f, 78f, titlePaint)

        val subPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        canvas.drawText(if (isAnswer) "для взрослого" else "вставь пропущенную безударную гласную", PAGE_WIDTH / 2f, 94f, subPaint)
    }
}
