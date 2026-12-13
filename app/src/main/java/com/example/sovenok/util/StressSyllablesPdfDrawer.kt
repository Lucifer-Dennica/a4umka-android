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

object StressSyllablesPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val bgColor = Color.WHITE
    private val cardColor = Color.WHITE
    private val borderColor = Color.parseColor("#D4D4C8")
    private val textColor = Color.parseColor("#333333")
    private val numBgColor = Color.parseColor("#4A7A40")
    private val titleColor = Color.parseColor("#2E5C8A")
    private val stressColor = Color.parseColor("#D84315")
    private val circleColor = Color.parseColor("#999999")
    private val letterBorder = Color.parseColor("#C9C9BE")
    private val lightGreen = Color.parseColor("#C8E6C9")

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    private val vowels = "аеёиоуыэюяАЕЁИОУЫЭЮЯ"

    // Порядок листов: задание → ответ, а при экономии 2 задания → 1 ответ
    private fun buildPlan(config: StressSyllablesConfig): List<Pair<List<StressWord>, Boolean>> {
        val total = config.wordsCount * config.sheetsCount
        val words = StressSyllablesData.getRandomWords(total, config.randomSeed)
        val chunks = words.chunked(config.wordsCount)
        val plan = mutableListOf<Pair<List<StressWord>, Boolean>>()
        if (!config.showAnswers) {
            chunks.forEach { plan.add(it to false) }
        } else if (config.compactAnswers) {
            chunks.chunked(2).forEach { group ->
                group.forEach { plan.add(it to false) }
                plan.add(group.flatten() to true)
            }
        } else {
            chunks.forEach { chunk -> plan.add(chunk to false); plan.add(chunk to true) }
        }
        return plan
    }

    fun generatePreview(config: StressSyllablesConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        buildPlan(config).forEach { (chunk, isAns) ->
            val bmp = newBitmap()
            drawWorksheet(Canvas(bmp), chunk, isAnswer = isAns, compact = isAns && config.compactAnswers)
            pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: StressSyllablesConfig, context: Context) {
        var pageNum = 1
        buildPlan(config).forEach { (chunk, isAns) ->
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(info)
            page.canvas.drawColor(Color.WHITE)
            drawWorksheet(page.canvas, chunk, isAnswer = isAns, compact = isAns && config.compactAnswers)
            document.finishPage(page)
        }
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)
        return bmp
    }

    private fun drawWorksheet(canvas: Canvas, words: List<StressWord>, isAnswer: Boolean, compact: Boolean) {
        val margin = 40f
        drawHeader(canvas, margin, isAnswer, compact)

        val usableWidth = PAGE_WIDTH - margin * 2
        val startY = if (compact) 112f else 140f
        val rowH = if (compact) 32f else 58f
        val gap = if (compact) 2f else 8f
        val cell = if (compact) 22f else 30f
        val letterSize = if (compact) 13f else 19f
        val rightZone = 92f
        val interSyllableGap = if (compact) 11f else 16f

        val cardBg = Paint().apply { color = cardColor; style = Paint.Style.FILL }
        val cardBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val emojiPaint = Paint().apply { textSize = if (compact) 20f else 30f; textAlign = Paint.Align.CENTER }
        val letterPaint = Paint().apply { isAntiAlias = true; textSize = letterSize; color = textColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val cellBorder = Paint().apply { color = letterBorder; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val dividerPaint = Paint().apply { color = titleColor; style = Paint.Style.STROKE; strokeWidth = 2f }
        val stressPaint = Paint().apply { isAntiAlias = true; textSize = letterSize; color = stressColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val circlePaint = Paint().apply { color = circleColor; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val numTextPaint = Paint().apply { isAntiAlias = true; textSize = if (compact) 12f else 16f; color = numBgColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val labelTop = Paint().apply { isAntiAlias = true; textSize = if (compact) 9f else 11f; color = Color.GRAY; typeface = sans; textAlign = Paint.Align.CENTER }
        val labelSide = Paint().apply { isAntiAlias = true; textSize = if (compact) 9f else 11f; color = Color.GRAY; typeface = sans; textAlign = Paint.Align.RIGHT }

        words.forEachIndexed { index, word ->
            val left = margin
            val top = startY + index * (rowH + gap)
            val rect = RectF(left, top, left + usableWidth, top + rowH)
            canvas.drawRoundRect(rect, 10f, 10f, cardBg)
            canvas.drawRoundRect(rect, 10f, 10f, cardBorder)

            val centerY = top + rowH / 2f

            val emojiCx = left + 36f
            canvas.drawText(word.emoji, emojiCx, centerY + emojiPaint.textSize / 3f, emojiPaint)

            var x = left + 64f
            val cellY = centerY - cell / 2f
            val letterBaseline = if (isAnswer) centerY + letterSize / 3f + 3f else centerY + letterSize / 3f
            word.syllables.forEachIndexed { sIdx, syllable ->
                syllable.forEach { ch ->
                    val cr = RectF(x, cellY, x + cell, cellY + cell)
                    canvas.drawRoundRect(cr, 4f, 4f, cellBorder)
                    canvas.drawText(ch.toString(), x + cell / 2f, letterBaseline, letterPaint)
                    if (isAnswer && sIdx == word.stressedSyllable && ch in vowels) {
                        canvas.drawText("´", x + cell / 2f, cellY + 11f, stressPaint)
                    }
                    x += cell + 1f
                }
                if (sIdx < word.syllables.lastIndex) {
                    if (isAnswer) {
                        val midX = x + interSyllableGap / 2f
                        canvas.drawLine(midX, cellY + 3f, midX, cellY + cell - 3f, dividerPaint)
                    }
                    x += interSyllableGap
                }
            }

            val circleCx = left + usableWidth - rightZone / 2f
            val circleR = if (compact) 12f else 16f
            if (compact) {
                canvas.drawText("слогов", circleCx - circleR - 5f, centerY + labelSide.textSize / 3f, labelSide)
                val circleCy = centerY
                if (isAnswer) {
                    canvas.drawCircle(circleCx, circleCy, circleR, Paint().apply { color = lightGreen; style = Paint.Style.FILL })
                    canvas.drawCircle(circleCx, circleCy, circleR, Paint().apply { color = numBgColor; style = Paint.Style.STROKE; strokeWidth = 1f })
                    canvas.drawText("${word.syllablesCount}", circleCx, circleCy + circleR * 0.36f, numTextPaint)
                } else {
                    canvas.drawCircle(circleCx, circleCy, circleR, circlePaint)
                }
            } else {
                canvas.drawText("слогов", circleCx, top + 12f, labelTop)
                val circleCy = top + rowH / 2f + 6f
                if (isAnswer) {
                    canvas.drawCircle(circleCx, circleCy, circleR, Paint().apply { color = lightGreen; style = Paint.Style.FILL })
                    canvas.drawCircle(circleCx, circleCy, circleR, Paint().apply { color = numBgColor; style = Paint.Style.STROKE; strokeWidth = 1f })
                    canvas.drawText("${word.syllablesCount}", circleCx, circleCy + circleR * 0.36f, numTextPaint)
                } else {
                    canvas.drawCircle(circleCx, circleCy, circleR, circlePaint)
                }
            }
        }
    }

    private fun drawHeader(canvas: Canvas, margin: Float, isAnswer: Boolean, compact: Boolean) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Имя:", margin + 5f, 38f, labelPaint)
        canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)

        val centerBg = Paint().apply { color = lightGreen; style = Paint.Style.FILL }
        val chipText = if (isAnswer) "Ударение и слоги · ответ" else "Ударение и слоги"
        val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = sansBold }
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
        canvas.drawText(if (isAnswer) "Ответ" else "Ударение и слоги", PAGE_WIDTH / 2f, 78f, titlePaint)

        val subPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; typeface = sans; textAlign = Paint.Align.CENTER }
        val sub = if (isAnswer) "слоги разделены, ударение и число слогов проставлены" else "раздели на слоги, посчитай их и поставь ударение"
        canvas.drawText(sub, PAGE_WIDTH / 2f, 96f, subPaint)
    }
}
