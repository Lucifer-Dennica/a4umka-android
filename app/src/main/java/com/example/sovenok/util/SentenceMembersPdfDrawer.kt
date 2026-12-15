package com.example.sovenok.util

import kotlin.math.PI
import kotlin.math.sin
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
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

    private fun taskLabel(mode: SentenceTaskType): String = when (mode) {
        SentenceTaskType.SUBJECT_PREDICATE -> "Подчеркни главные члены"
        SentenceTaskType.ALL_MEMBERS -> "Разбери предложение"
        SentenceTaskType.FIND_BASE -> "Найди грамматическую основу"
    }

    private fun drawWorksheet(canvas: Canvas, sentences: List<SentenceExample>, config: SentenceMembersConfig, isAnswer: Boolean, variantNumber: Int) {
        val margin = 40f
        drawHeader(canvas, margin, isAnswer, variantNumber, config.sheetLabel)

        val usableWidth = PAGE_WIDTH - margin * 2
        var cardTop = 120f
        drawRuleBox(canvas, margin, 108f, usableWidth, config.taskType)
        cardTop = 170f

        val bottomLimit = PAGE_HEIGHT - 30f
        val availH = bottomLimit - cardTop
        val n = sentences.size
        val base = config.taskType == SentenceTaskType.FIND_BASE
        val taskGap = if (base) 10f else if (n <= 6) 24f else 12f
        val cap = if (base) 130f else 120f
        val taskH = minOf(cap, (availH - taskGap * (n - 1)) / n)

        val numPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sans }
        val sentencePaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = textColor; typeface = sansBold }
        val schemePaint = Paint().apply { isAntiAlias = true; textSize = 13f; color = textColor; typeface = sans }
        val answerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
        val greenPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = numBgColor; typeface = sans }
        val linePaint = Paint().apply { color = borderColor; strokeWidth = 1f }
        val underlinePaint = Paint().apply { color = underlineColor; strokeWidth = 1.0f; isAntiAlias = true }

        val all = config.taskType == SentenceTaskType.ALL_MEMBERS

        sentences.forEachIndexed { index, sentence ->
            val top = cardTop + index * (taskH + taskGap)
            val taskNum = index + 1

            canvas.drawText("$taskNum. ${taskLabel(config.taskType)}", margin, top + 16f, numPaint)
            canvas.drawText(sentence.sentence, margin, top + 36f, sentencePaint)

            if (base) {
                canvas.drawText(buildScheme(sentence), margin, top + 66f, schemePaint)
            }

            if (isAnswer) {
                if (all) {
                    drawAllMembersUnderlines(canvas, sentence, margin, top + 40f, sentencePaint, underlinePaint)
                    wrapExplanationText(canvas, margin, top + 56f, usableWidth, buildExplanation(sentence), answerPaint, 12f)
                } else {
                    drawSubjectPredicateUnderlines(canvas, sentence, margin, top + 40f, sentencePaint, underlinePaint)
                    if (base) {
                        canvas.drawText("Основа: ${sentence.base}", margin, top + 86f, greenPaint)
                    } else {
                        canvas.drawText("Основа: ${sentence.base}", margin, top + 58f, answerPaint)
                    }
                }
            } else {
                canvas.drawLine(margin, top + 2f, margin + usableWidth, top + 2f, linePaint)
            }
        }
    }

    private fun buildExplanation(s: SentenceExample): String {
        val sb = StringBuilder("Основа: ${s.base}. ")
        s.members.forEachIndexed { i, w ->
            if (i > 0) sb.append("; ")
            sb.append(w.text).append(" — ").append(w.type.label)
        }
        return sb.toString()
    }

    private fun buildScheme(s: SentenceExample): String =
        s.members.joinToString(" ") { w ->
            when (w.type) {
                MemberType.SUBJECT -> "______"
                MemberType.PREDICATE -> "======"
                else -> "."
            }
        }

    private fun drawSubjectPredicateUnderlines(canvas: Canvas, s: SentenceExample, margin: Float, y: Float, sp: Paint, up: Paint) {
        val subjectStart = s.sentence.indexOf(s.subject)
        val predicateStart = s.sentence.indexOf(s.predicate)
        if (subjectStart < 0 || predicateStart < 0) return
        val subjectX = margin + measureTextUpTo(s.sentence, subjectStart, sp)
        val subjectW = sp.measureText(s.subject)
        val predicateX = margin + measureTextUpTo(s.sentence, predicateStart, sp)
        val predicateW = sp.measureText(s.predicate)
        canvas.drawLine(subjectX, y, subjectX + subjectW, y, up)
        canvas.drawLine(predicateX, y, predicateX + predicateW, y, up)
        canvas.drawLine(predicateX, y + 3.5f, predicateX + predicateW, y + 3.5f, up)
    }

    private fun drawAllMembersUnderlines(canvas: Canvas, s: SentenceExample, margin: Float, y: Float, sp: Paint, up: Paint) {
        var searchFrom = 0
        for (w in s.members) {
            val start = s.sentence.indexOf(w.text, searchFrom)
            if (start < 0) continue
            searchFrom = start + w.text.length
            val x = margin + measureTextUpTo(s.sentence, start, sp)
            val width = sp.measureText(w.text)
            when (w.type) {
                MemberType.SUBJECT -> canvas.drawLine(x, y, x + width, y, up)
                MemberType.PREDICATE -> {
                    canvas.drawLine(x, y, x + width, y, up)
                    canvas.drawLine(x, y + 3.5f, x + width, y + 3.5f, up)
                }
                MemberType.DEFINITION -> drawWavy(canvas, x, y, width, up)
                MemberType.OBJECT -> {
                    val p = Paint(up).apply { pathEffect = android.graphics.DashPathEffect(floatArrayOf(4f, 2.5f), 0f) }
                    canvas.drawLine(x, y, x + width, y, p)
                }
                MemberType.ADVERBIAL -> {
                    val p = Paint(up).apply { pathEffect = android.graphics.DashPathEffect(floatArrayOf(7f, 2f, 1.5f, 2f), 0f) }
                    canvas.drawLine(x, y, x + width, y, p)
                }
            }
        }
    }

    private fun drawWavy(canvas: Canvas, x: Float, y: Float, width: Float, paint: Paint) {
        val strokePaint = Paint(paint).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            isAntiAlias = true
        }
        val wavelength = 9f
        val amp = 2.5f
        val path = Path()
        var px = x
        var first = true
        while (px < x + width) {
            val t = (px - x) / wavelength
            val yy = y - amp * sin(2.0 * PI * t).toFloat()
            if (first) { path.moveTo(px, yy); first = false } else path.lineTo(px, yy)
            px += 1f
        }
        val tf = width / wavelength
        path.lineTo(x + width, y - amp * sin(2.0 * PI * tf).toFloat())
        canvas.drawPath(path, strokePaint)
    }

    private fun measureTextUpTo(text: String, upTo: Int, paint: Paint): Float {
        if (upTo <= 0) return 0f
        return paint.measureText(text.substring(0, upTo))
    }

    private fun wrapExplanationText(canvas: Canvas, x: Float, y: Float, maxWidth: Float, text: String, paint: Paint, lineH: Float) {
        var lineX = x
        var lineY = y
        val spaceW = paint.measureText(" ")
        for (word in text.split(" ")) {
            if (word.isEmpty()) continue
            val w = paint.measureText(word)
            if (lineX > x && (lineX - x) + spaceW + w > maxWidth) {
                lineX = x; lineY += lineH
            } else if (lineX > x) {
                lineX += spaceW
            }
            canvas.drawText(word, lineX, lineY, paint)
            lineX += w
        }
    }

    private fun drawRuleBox(canvas: Canvas, x: Float, y: Float, width: Float, mode: SentenceTaskType) {
        val bg = Paint().apply { color = ruleBgColor; style = Paint.Style.FILL }
        val border = Paint().apply { color = ruleBorderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val rect = RectF(x, y, x + width, y + 50f)
        canvas.drawRoundRect(rect, 8f, 8f, bg)
        canvas.drawRoundRect(rect, 8f, 8f, border)

        val textPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
        if (mode == SentenceTaskType.ALL_MEMBERS) {
            canvas.drawText("Подлежащее — одна черта; сказуемое — две; определение — волнистая; дополнение — пунктир;", x + 12f, y + 20f, textPaint)
            canvas.drawText("обстоятельство — штрихпунктир. С предлогом член предложения подчёркивают целиком.", x + 12f, y + 36f, textPaint)
        } else {
            canvas.drawText("Сначала найди, о ком или о чём говорится. Затем задай вопрос: что делает?", x + 12f, y + 20f, textPaint)
            canvas.drawText("Подлежащее подчеркни одной чертой, сказуемое — двумя.", x + 12f, y + 36f, textPaint)
        }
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

        val sub = if (sheetLabel.isNotEmpty()) sheetLabel else "Находим основу и связь слов · 2–4 класс"
        val subPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        canvas.drawText(sub, PAGE_WIDTH / 2f, 94f, subPaint)
    }
}
