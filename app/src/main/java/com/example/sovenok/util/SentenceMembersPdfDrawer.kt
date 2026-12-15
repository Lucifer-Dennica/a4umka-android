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

object SentenceMembersPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val cardColor = Color.WHITE
    private val borderColor = Color.parseColor("#D4D4C8")
    private val textColor = Color.parseColor("#333333")
    private val numBgColor = Color.parseColor("#4A7A40")
    private val titleColor = Color.parseColor("#4A7A40")
    private val ruleBgColor = Color.parseColor("#E8F5E9")
    private val ruleBorderColor = Color.parseColor("#81C784")
    private val underlineColor = Color.parseColor("#333333")
    private val grayColor = Color.GRAY

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    fun generatePreview(config: SentenceMembersConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        for (i in 0 until config.variantsCount) {
            val sentences = SentenceMembersData.getRandomSentences(config.tasksCount, config.randomSeed + i)
            val bmp1 = newBitmap()
            drawWorksheet(Canvas(bmp1), sentences, config, false, i + 1)
            pages.add(bmp1)
            if (config.showAnswers) {
                val bmp2 = newBitmap()
                drawWorksheet(Canvas(bmp2), sentences, config, true, i + 1)
                pages.add(bmp2)
            }
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: SentenceMembersConfig, context: Context) {
        var pageNum = 1
        for (i in 0 until config.variantsCount) {
            val sentences = SentenceMembersData.getRandomSentences(config.tasksCount, config.randomSeed + i)
            val info1 = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page1 = document.startPage(info1)
            page1.canvas.drawColor(Color.WHITE)
            drawWorksheet(page1.canvas, sentences, config, false, i + 1)
            document.finishPage(page1)
            if (config.showAnswers) {
                val info2 = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val page2 = document.startPage(info2)
                page2.canvas.drawColor(Color.WHITE)
                drawWorksheet(page2.canvas, sentences, config, true, i + 1)
                document.finishPage(page2)
            }
        }
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)
        return bmp
    }

    private fun drawWorksheet(canvas: Canvas, sentences: List<SentenceExample>, config: SentenceMembersConfig, isAnswer: Boolean, variantNumber: Int) {
        val margin = 40f
        drawHeader(canvas, margin, isAnswer, variantNumber, config.sheetLabel)

        val usableWidth = PAGE_WIDTH - margin * 2
        var cardTop = 120f

        drawRuleBox(canvas, margin, 108f, usableWidth)
        cardTop = 170f

        val bottomLimit = PAGE_HEIGHT - 30f
        val availH = bottomLimit - cardTop
        val taskGap = 24f
        val taskH = (availH - taskGap * (sentences.size - 1)) / sentences.size

        val numPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sans }
        val sentencePaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = textColor; typeface = sansBold }
        val answerPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sans }
        val underlinePaint = Paint().apply { color = underlineColor; strokeWidth = 1.5f }
        val doubleUnderlinePaint = Paint().apply { color = underlineColor; strokeWidth = 1.5f }
        val linePaint = Paint().apply { color = borderColor; strokeWidth = 1f }

        sentences.forEachIndexed { index, sentence ->
            val top = cardTop + index * (taskH + taskGap)
            val taskNum = index + 1

            canvas.drawText("$taskNum. Подчеркни главные члены", margin, top + 16f, numPaint)
            canvas.drawText(sentence.sentence, margin, top + 36f, sentencePaint)

            if (isAnswer) {
                val subjectStart = sentence.sentence.indexOf(sentence.subject)
                val predicateStart = sentence.sentence.indexOf(sentence.predicate)
                val subjectEnd = subjectStart + sentence.subject.length
                val predicateEnd = predicateStart + sentence.predicate.length

                val subjectX = margin + measureTextUpTo(sentence.sentence, subjectStart, sentencePaint)
                val subjectW = sentencePaint.measureText(sentence.subject)
                val predicateX = margin + measureTextUpTo(sentence.sentence, predicateStart, sentencePaint)
                val predicateW = sentencePaint.measureText(sentence.predicate)

                canvas.drawLine(subjectX, top + 40f, subjectX + subjectW, top + 40f, underlinePaint)
                canvas.drawLine(predicateX, top + 40f, predicateX + predicateW, top + 40f, doubleUnderlinePaint)
                canvas.drawLine(predicateX, top + 42f, predicateX + predicateW, top + 42f, doubleUnderlinePaint)

                canvas.drawText("Основа: ${sentence.base}", margin, top + 58f, answerPaint)
            } else {
                canvas.drawLine(margin, top + taskH - 10f, margin + usableWidth, top + taskH - 10f, linePaint)
            }
        }
    }

    private fun measureTextUpTo(text: String, upTo: Int, paint: Paint): Float {
        if (upTo <= 0) return 0f
        return paint.measureText(text.substring(0, upTo))
    }

    private fun drawRuleBox(canvas: Canvas, x: Float, y: Float, width: Float) {
        val bg = Paint().apply { color = ruleBgColor; style = Paint.Style.FILL }
        val border = Paint().apply { color = ruleBorderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val rect = RectF(x, y, x + width, y + 50f)
        canvas.drawRoundRect(rect, 8f, 8f, bg)
        canvas.drawRoundRect(rect, 8f, 8f, border)

        val textPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
        canvas.drawText("Сначала найди, о ком или о чём говорится. Затем задай вопрос: что делает?", x + 12f, y + 20f, textPaint)
        canvas.drawText("Подлежащее подчеркни одной чертой, сказуемое — двумя.", x + 12f, y + 36f, textPaint)
    }

    private fun drawHeader(canvas: Canvas, margin: Float, isAnswer: Boolean, variantNumber: Int, sheetLabel: String) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Дата:", margin + 5f, 38f, labelPaint)
        canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)

        val centerBg = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val chipText = if (isAnswer) "Вариант $variantNumber · ответы" else "Вариант $variantNumber"
        val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = numBgColor; typeface = sansBold }
        val chipW = chipPaint.measureText(chipText) + 24f
        val centerRect = RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f)
        canvas.drawRoundRect(centerRect, 5f, 5f, centerBg)
        canvas.drawRoundRect(centerRect, 5f, 5f, boxBorder)
        canvas.drawText(chipText, PAGE_WIDTH / 2f, 38f, Paint(chipPaint).apply { textAlign = Paint.Align.CENTER })

        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Имя:", PAGE_WIDTH - margin - 115f, 38f, labelPaint)
        canvas.drawLine(PAGE_WIDTH - margin - 85f, 40f, PAGE_WIDTH - margin - 10f, 40f, linePaint)

        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 26f; color = titleColor; typeface = cursive; textAlign = Paint.Align.CENTER }
        canvas.drawText(if (isAnswer) "Ответы взрослому" else "Члены предложения", PAGE_WIDTH / 2f, 78f, titlePaint)

        val subPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        canvas.drawText("Находим основу и связь слов · 2–4 класс", PAGE_WIDTH / 2f, 94f, subPaint)

        if (sheetLabel.isNotEmpty()) {
            val labelPaint2 = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans; textAlign = Paint.Align.CENTER }
            canvas.drawText(sheetLabel, PAGE_WIDTH / 2f, PAGE_HEIGHT - 15f, labelPaint2)
        }
    }
}
