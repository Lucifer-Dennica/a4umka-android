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

object PartOfSpeechPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val cardColor = Color.WHITE
    private val borderColor = Color.parseColor("#D4D4C8")
    private val textColor = Color.parseColor("#333333")
    private val numBgColor = Color.parseColor("#4A7A40")
    private val titleColor = Color.parseColor("#4A7A40")
    private val ruleBorderColor = Color.parseColor("#B5B5A8")
    private val grayColor = Color.GRAY

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    fun generatePreview(config: PartOfSpeechConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        buildPages(config).forEach { (items, isAns, n) ->
            val bmp = newBitmap()
            drawWorksheet(Canvas(bmp), items, config, isAns, n)
            pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: PartOfSpeechConfig, context: Context) {
        var pageNum = 1
        buildPages(config).forEach { (items, isAns, n) ->
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(info)
            page.canvas.drawColor(Color.WHITE)
            drawWorksheet(page.canvas, items, config, isAns, n)
            document.finishPage(page)
        }
    }

    private fun buildPages(config: PartOfSpeechConfig): List<Triple<List<Any>, Boolean, Int>> {
        val list = mutableListOf<Triple<List<Any>, Boolean, Int>>()
        for (i in 0 until config.sheetsCount) {
            val items = buildItems(config.copy(randomSeed = config.randomSeed + i))
            list.add(Triple(items, false, i + 1))
            if (config.showAnswers) list.add(Triple(items, true, i + 1))
        }
        return list
    }

    private fun buildItems(config: PartOfSpeechConfig): List<Any> {
        return when (config.taskType) {
            PartOfSpeechTaskType.IDENTIFY -> PartOfSpeechData.getRandomWords(config.tasksCount, config.randomSeed)
            PartOfSpeechTaskType.DISTRIBUTE -> PartOfSpeechData.getRandomTriples(config.tasksCount, config.randomSeed)
            PartOfSpeechTaskType.IN_SENTENCE -> PartOfSpeechData.getRandomSentences(config.tasksCount, config.randomSeed)
            PartOfSpeechTaskType.MIXED -> PartOfSpeechData.getRandomMixed(config.tasksCount, config.randomSeed)
        }
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp); c.drawColor(Color.WHITE); return bmp
    }

    private fun fitSize(text: String, start: Float, maxWidth: Float): Float {
        var size = start
        val p = Paint().apply { typeface = sansBold }
        while (size > 11f) {
            p.textSize = size
            if (p.measureText(text) <= maxWidth) break
            size -= 0.5f
        }
        return size
    }

    private fun drawWorksheet(canvas: Canvas, items: List<Any>, config: PartOfSpeechConfig, isAnswer: Boolean, sheetNumber: Int) {
        val margin = 40f
        drawHeader(canvas, margin, isAnswer)

        val usableWidth = PAGE_WIDTH - margin * 2
        var cardTop = 120f
        if (!isAnswer && config.showMemo) {
            drawMemoBox(canvas, margin, 108f, usableWidth)
            cardTop = 182f
        }

        val cols = 2
        val colGap = 16f
        val colW = (usableWidth - colGap) / cols
        val rowGap = 10f
        val bottomLimit = PAGE_HEIGHT - 28f
        val rows = (items.size + cols - 1) / cols
        val availH = bottomLimit - cardTop
        val cardH = ((availH - rowGap * (rows - 1)) / rows).coerceAtLeast(70f).coerceAtMost(100f)

        val numBgPaint = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numCircleText = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val cardBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = textColor; typeface = sansBold }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sans }
        val answerPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = grayColor; typeface = sans }

        items.forEachIndexed { index, item ->
            val col = index % cols
            val row = index / cols
            val left = margin + col * (colW + colGap)
            val top = cardTop + row * (cardH + rowGap)

            val rect = RectF(left, top, left + colW, top + cardH)
            canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = cardColor; style = Paint.Style.FILL })
            canvas.drawRoundRect(rect, 8f, 8f, cardBorder)
            canvas.drawCircle(left + 20f, top + 16f, 9f, numBgPaint)
            canvas.drawText("${index + 1}", left + 20f, top + 19.3f, numCircleText)

            when (item) {
                is PartOfSpeechTriple -> {
                    val avail = colW - 48f
                    val ts = fitSize(item.title, 16f, avail)
                    val tp = Paint(wordPaint).apply { textSize = ts }
                    canvas.drawText(item.title, left + 36f, top + 35f, tp)
                    if (isAnswer) {
                        canvas.drawText("Существительное: ${item.noun.word}", left + 36f, top + 60f, answerPaint)
                        canvas.drawText("Прилагательное: ${item.adjective.word}", left + 36f, top + 72f, answerPaint)
                        canvas.drawText("Глагол: ${item.verb.word}", left + 36f, top + 84f, answerPaint)
                    } else {
                        canvas.drawText("Запиши в нужные группы:", left + 36f, top + 60f, labelPaint)
                        canvas.drawText("Сущ.: __________ Прил.: __________", left + 36f, top + 72f, labelPaint)
                        canvas.drawText("Гл.: __________", left + 36f, top + 84f, labelPaint)
                    }
                }
                is PartOfSpeechWord -> {
                    canvas.drawText(item.word, left + 36f, top + 35f, wordPaint)
                    if (isAnswer) {
                        canvas.drawText(item.answer, left + 36f, top + 52f, answerPaint)
                    } else {
                        canvas.drawText("Вопрос: __________", left + 36f, top + 52f, labelPaint)
                        canvas.drawText("Часть речи: __________", left + 36f, top + 67f, labelPaint)
                    }
                }
                is PartOfSpeechSentence -> {
                    val ts = fitSize(item.text, 16f, colW - 48f)
                    val tp = Paint(wordPaint).apply { textSize = ts }
                    canvas.drawText(item.text, left + 36f, top + 35f, tp)
                    if (isAnswer) {
                        item.answers.forEachIndexed { i, ans ->
                            canvas.drawText(ans, left + 36f, top + 60f + i * 12f, answerPaint)
                        }
                    } else {
                        canvas.drawText("Подпиши над словами: сущ., прил., гл.", left + 36f, top + 60f, labelPaint)
                    }
                }
            }
        }

        val footerLabelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans; textAlign = Paint.Align.CENTER }
        canvas.drawText("Лист $sheetNumber${if (isAnswer) " · Ответы" else ""}", PAGE_WIDTH / 2f, PAGE_HEIGHT - 12f, footerLabelPaint)
    }

    private fun drawMemoBox(canvas: Canvas, x: Float, y: Float, width: Float) {
        val border = Paint().apply { color = ruleBorderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val rect = RectF(x, y, x + width, y + 62f)
        canvas.drawRoundRect(rect, 8f, 8f, border)

        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sansBold }
        canvas.drawText("Памятка", x + 12f, y + 14f, titlePaint)

        val textPaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = textColor; typeface = sans }
        canvas.drawText("Сущ. — предмет: кто? что? Прил. — признак предмета: какой? какая? какое? какие? Гл. — действие: что делает?", x + 12f, y + 27f, textPaint)
        canvas.drawText("что делал? что сделает?", x + 12f, y + 38f, textPaint)
        canvas.drawText("Поставь вопрос к слову и проверь его значение. Части речи и члены предложения — разные понятия.", x + 12f, y + 49f, textPaint)
    }

    private fun drawHeader(canvas: Canvas, margin: Float, isAnswer: Boolean) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Имя:", margin + 5f, 38f, labelPaint)
        canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)

        val centerBg = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val chipText = "2–4 класс"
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
        canvas.drawText("Части речи", PAGE_WIDTH / 2f, 78f, titlePaint)

        val subPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        val sub = if (isAnswer) "Ответы — для взрослого" else "задавай вопросы и узнавай части речи"
        canvas.drawText(sub, PAGE_WIDTH / 2f, 94f, subPaint)
    }
}
