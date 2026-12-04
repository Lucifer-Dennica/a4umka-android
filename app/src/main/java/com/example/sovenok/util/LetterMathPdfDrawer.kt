package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.LetterMathBg
import com.example.sovenok.data.LetterMathConfig
import com.example.sovenok.data.LetterMathData
import com.example.sovenok.data.LetterMathDifficulty
import com.example.sovenok.data.LetterMathHint
import com.example.sovenok.data.MathProblem
import kotlin.math.floor

object LetterMathPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val GREEN = Color.parseColor("#33691E")
    private val BLACK = Color.BLACK
    private val OPERATOR_COLOR = Color.parseColor("#C8A97A")
    private val CELL_FILL = Color.parseColor("#FFFDF5")
    private const val ANS_START_Y = 110f
    private const val ANS_CARD_H = 96f
    private const val ANS_GAP = 14f

    fun generatePreview(config: LetterMathConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val problemsPerPage = 8
        val totalProblems = config.pagesCount * problemsPerPage
        val problems = LetterMathData.generateProblems(config, totalProblems)

        for (p in 0 until config.pagesCount) {
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(if (config.background == LetterMathBg.PEACH) Color.parseColor("#FFF8E1") else Color.WHITE)
            val pageProblems = problems.subList(p * problemsPerPage, minOf((p + 1) * problemsPerPage, problems.size))
            drawPage(canvas, config, pageProblems, p + 1)
            pages.add(bmp)
        }

        val answerPages = buildAnswerPages(problems, problemsPerPage, config.mirrorAnswers)
        for ((idx, pageProblems) in answerPages.withIndex()) {
            val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val ansCanvas = Canvas(ansBmp)
            ansCanvas.drawColor(if (config.background == LetterMathBg.PEACH) Color.parseColor("#FFF8E1") else Color.WHITE)
            drawAnswersPage(ansCanvas, config, pageProblems, idx + 1, answerPages.size)
            pages.add(ansBmp)
        }

        return pages
    }

    fun drawDocument(document: PdfDocument, config: LetterMathConfig, context: Context) {
        val problemsPerPage = 8
        val totalProblems = config.pagesCount * problemsPerPage
        val problems = LetterMathData.generateProblems(config, totalProblems)
        var pageNum = 1

        for (p in 0 until config.pagesCount) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(if (config.background == LetterMathBg.PEACH) Color.parseColor("#FFF8E1") else Color.WHITE)
            val pageProblems = problems.subList(p * problemsPerPage, minOf((p + 1) * problemsPerPage, problems.size))
            drawPage(page.canvas, config, pageProblems, p + 1)
            document.finishPage(page)
        }

        val answerPages = buildAnswerPages(problems, problemsPerPage, config.mirrorAnswers)
        for ((idx, pageProblems) in answerPages.withIndex()) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(if (config.background == LetterMathBg.PEACH) Color.parseColor("#FFF8E1") else Color.WHITE)
            drawAnswersPage(page.canvas, config, pageProblems, idx + 1, answerPages.size)
            document.finishPage(page)
        }
    }

    private fun buildAnswerPages(problems: List<MathProblem>, problemsPerPage: Int, mirror: Boolean): List<List<MathProblem>> {
        if (mirror) return problems.chunked(problemsPerPage)

        val availH = PAGE_HEIGHT - ANS_START_Y - 30f
        val rowsAvail = floor(availH / (ANS_CARD_H + ANS_GAP)).toInt().coerceAtLeast(1)
        val perPage = rowsAvail * 2
        return problems.chunked(perPage)
    }

    private fun drawFormula(canvas: Canvas, formula: String, x: Float, y: Float, basePaint: Paint, maxWidth: Float): Float {
        var size = basePaint.textSize
        val probe = Paint(basePaint)
        while (size > 12f) {
            probe.textSize = size
            if (measureFormula(formula, probe) <= maxWidth) break
            size -= 1f
        }
        val letterPaint = Paint(basePaint).apply { color = BLACK; textSize = size }
        val opPaint = Paint(basePaint).apply { color = OPERATOR_COLOR; textSize = size }
        val spacePaint = Paint(basePaint).apply { textSize = size }
        var curX = x
        val tokens = formula.split(" ")
        for ((idx, token) in tokens.withIndex()) {
            if (idx > 0) curX += spacePaint.measureText(" ")
            val isOp = token == "+" || token == "−" || token == "="
            val paint = if (isOp) opPaint else letterPaint
            canvas.drawText(token, curX, y, paint)
            curX += paint.measureText(token)
        }
        return curX
    }

    private fun measureFormula(formula: String, paint: Paint): Float {
        val spaceW = paint.measureText(" ")
        val tokens = formula.split(" ")
        var total = 0f
        for ((idx, token) in tokens.withIndex()) {
            if (idx > 0) total += spaceW
            total += paint.measureText(token)
        }
        return total
    }

    private fun drawPage(canvas: Canvas, config: LetterMathConfig, problems: List<MathProblem>, pageNum: Int) {
        val margin = 40f

        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        canvas.drawText("Имя:", margin, 40f, headerPaint)
        canvas.drawLine(margin + 30f, 42f, margin + 100f, 42f, linePaint)

        val diffStr = when (config.difficulty) {
            LetterMathDifficulty.EASY -> "лёгкие"
            LetterMathDifficulty.MEDIUM -> "средние"
            LetterMathDifficulty.HARD -> "трудные"
        }
        val chipFill = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val chipBorder = Paint().apply { color = OPERATOR_COLOR; style = Paint.Style.STROKE; strokeWidth = 1f }
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - 40f, 25f, PAGE_WIDTH / 2f + 40f, 45f), 5f, 5f, chipFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - 40f, 25f, PAGE_WIDTH / 2f + 40f, 45f), 5f, 5f, chipBorder)
        val centerTextPaint = Paint(headerPaint).apply { textAlign = Paint.Align.CENTER; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD }
        canvas.drawText("✏️ $diffStr", PAGE_WIDTH / 2f, 40f, centerTextPaint)

        canvas.drawText("Дата:", PAGE_WIDTH - 120f, 40f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - 85f, 42f, PAGE_WIDTH - margin, 42f, linePaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Сложи слово", PAGE_WIDTH / 2f, 82f, titlePaint)
        val subPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("«+» — допиши буквы в конец, «−» — вычеркни их. Должно получиться настоящее слово!", PAGE_WIDTH / 2f, 102f, subPaint)

        val startY = 112f
        val cardHeight = 80f
        val cardSpacing = 8f
        val cardWidth = PAGE_WIDTH - margin * 2

        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f }
        val formulaPaint = Paint().apply { isAntiAlias = true; textSize = 20f; typeface = Typeface.DEFAULT_BOLD }
        val cellFillPaint = Paint().apply { color = CELL_FILL; style = Paint.Style.FILL }
        val cellBorderPaint = Paint().apply { color = OPERATOR_COLOR; style = Paint.Style.STROKE; strokeWidth = 1.3f }
        val draftLinePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f; pathEffect = android.graphics.DashPathEffect(floatArrayOf(4f, 4f), 0f) }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val numCirclePaint = Paint().apply { color = Color.parseColor("#4CAF50"); style = Paint.Style.FILL }
        val emojiPaint = Paint().apply { textSize = 24f }

        val cellW = 20f
        val cellH = 26f
        val cellGap = 4f
        val cellRadius = 5f

        for (i in problems.indices) {
            val problem = problems[i]
            val top = startY + i * (cardHeight + cardSpacing)
            val centerY = top + cardHeight / 2f

            val cardRect = RectF(margin, top, margin + cardWidth, top + cardHeight)
            canvas.drawRoundRect(cardRect, 14f, 14f, cardBgPaint)
            canvas.drawRoundRect(cardRect, 14f, 14f, cardBorderPaint)

            canvas.drawCircle(margin + 20f, centerY, 12f, numCirclePaint)
            canvas.drawText("${i + 1}", margin + 20f, centerY + 5f, numPaint)

            val formulaLeft = margin + 45f
            val rightLimit = if (config.hint == LetterMathHint.PICTURE) margin + cardWidth - 55f else margin + cardWidth - 15f
            drawFormula(canvas, problem.formula + " =", formulaLeft, top + 32f, formulaPaint, rightLimit - formulaLeft)

            if (config.hint == LetterMathHint.PICTURE) {
                canvas.drawText(problem.emoji, margin + cardWidth - 40f, top + 35f, emojiPaint)
            }

            var cellX = margin + 45f
            val cellY = top + 45f
            for (j in problem.targetWord.indices) {
                val rect = RectF(cellX, cellY, cellX + cellW, cellY + cellH)
                canvas.drawRoundRect(rect, cellRadius, cellRadius, cellFillPaint)
                canvas.drawRoundRect(rect, cellRadius, cellRadius, cellBorderPaint)
                cellX += cellW + cellGap
            }

            canvas.drawText("черновик", cellX + 10f, cellY + 16f, Paint().apply { textSize = 9f; color = Color.LTGRAY })
            canvas.drawLine(cellX + 60f, cellY + 19f, margin + cardWidth - 10f, cellY + 19f, draftLinePaint)
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 12f, footerPaint)
    }

    private fun drawAnswersPage(
        canvas: Canvas,
        config: LetterMathConfig,
        problems: List<MathProblem>,
        pageNum: Int,
        totalPages: Int
    ) {
        val margin = 40f

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответы", PAGE_WIDTH / 2f, 60f, titlePaint)
        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("для взрослого: слово и как оно получается по шагам", PAGE_WIDTH / 2f, 80f, subPaint)

        val cardWidth = (PAGE_WIDTH - margin * 2 - ANS_GAP) / 2f
        val cardHeight = ANS_CARD_H
        val gap = ANS_GAP
        val startY = ANS_START_Y

        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val numCirclePaint = Paint().apply { color = Color.parseColor("#4CAF50"); style = Paint.Style.FILL }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 22f; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 18f; color = BLACK; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }

        for (i in problems.indices) {
            val problem = problems[i]
            val col = i % 2
            val row = i / 2
            val left = margin + col * (cardWidth + gap)
            val top = startY + row * (cardHeight + gap)

            val cardRect = RectF(left, top, left + cardWidth, top + cardHeight)
            canvas.drawRoundRect(cardRect, 12f, 12f, cardBgPaint)
            canvas.drawRoundRect(cardRect, 12f, 12f, cardBorderPaint)

            val centerY = top + cardHeight / 2f
            canvas.drawCircle(left + 20f, centerY, 11f, numCirclePaint)
            val numFm = numPaint.fontMetrics
            canvas.drawText("${i + 1}", left + 20f, centerY - (numFm.ascent + numFm.descent) / 2f, numPaint)

            val contentLeft = left + 40f
            val contentRight = left + cardWidth - 12f
            val emojiW = 26f
            val stepsAreaLeft = contentLeft + emojiW
            val stepsCenterX = (stepsAreaLeft + contentRight) / 2f
            val wordCenterX = (contentLeft + contentRight) / 2f

            val wordMaxW = contentRight - contentLeft
            var wSize = 18f
            while (wSize > 11f) {
                wordPaint.textSize = wSize
                if (wordPaint.measureText(problem.targetWord) <= wordMaxW) break
                wSize -= 1f
            }
            canvas.drawText(problem.targetWord, wordCenterX, top + 24f, wordPaint)
            wordPaint.textSize = 18f

            val stepsTop = top + 40f
            val availableH = cardHeight - (stepsTop - top) - 6f
            val stepsMaxW = contentRight - stepsAreaLeft
            var stepSize = 9f
            var lines = 1
            while (stepSize >= 8f) {
                val probe = Paint().apply { isAntiAlias = true; textSize = stepSize; typeface = Typeface.DEFAULT }
                lines = wrapSteps(problem.steps, probe, stepsMaxW).size
                if (lines * (stepSize * 1.45f) <= availableH) break
                stepSize -= 0.5f
            }
            val stepPaint = Paint().apply { isAntiAlias = true; textSize = stepSize; color = Color.DKGRAY; typeface = Typeface.DEFAULT; textAlign = Paint.Align.CENTER }
            val lineH = stepSize * 1.45f
            val rows = wrapSteps(problem.steps, stepPaint, stepsMaxW)
            var y = stepsTop + stepSize
            for (l in rows) {
                canvas.drawText(l, stepsCenterX, y, stepPaint)
                y += lineH
            }

            val emojiFm = emojiPaint.fontMetrics
            canvas.drawText(problem.emoji, contentLeft + emojiW / 2f, centerY - (emojiFm.ascent + emojiFm.descent) / 2f, emojiPaint)
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("ответы · стр. $pageNum из $totalPages", PAGE_WIDTH / 2f, PAGE_HEIGHT - 20f, footerPaint)
    }

    private fun wrapSteps(parts: List<String>, paint: Paint, maxWidth: Float): List<String> {
        val lines = mutableListOf<String>()
        var line = ""
        for (part in parts) {
            val test = if (line.isEmpty()) part else "$line → $part"
            if (paint.measureText(test) > maxWidth && line.isNotEmpty()) {
                lines.add(line)
                line = part
            } else {
                line = test
            }
        }
        if (line.isNotEmpty()) lines.add(line)
        return lines
    }

    private fun countLines(parts: List<String>, paint: Paint, maxWidth: Float): Int {
        var lines = 1
        var line = ""
        for (part in parts) {
            val test = if (line.isEmpty()) part else "$line → $part"
            if (paint.measureText(test) > maxWidth && line.isNotEmpty()) {
                lines++
                line = part
            } else {
                line = test
            }
        }
        return lines
    }
}
