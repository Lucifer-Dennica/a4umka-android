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

    /** mirrorAnswers=true → лист ответов = лист заданий (по 8). Иначе компактная упаковка по рядам. */
    private fun buildAnswerPages(problems: List<MathProblem>, problemsPerPage: Int, mirror: Boolean): List<List<MathProblem>> {
        if (mirror) return problems.chunked(problemsPerPage)

        val cardHeight = 92f
        val gap = 10f
        val startY = 110f
        val availH = PAGE_HEIGHT - startY - 30f
        val rowsAvail = floor(availH / (cardHeight + gap)).toInt().coerceAtLeast(1)
        val perPage = rowsAvail * 2
        return problems.chunked(perPage)
    }

    /** Рисует формулу посимвольно (куски чёрные, операторы коричневые). Возвращает правый край. */
    private fun drawFormula(canvas: Canvas, formula: String, x: Float, y: Float, basePaint: Paint, maxWidth: Float): Float {
        // автоподбор размера под maxWidth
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
        canvas.drawText("Сложи слово", PAGE_WIDTH / 2f, 90f, titlePaint)
        val subPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("«+» — допиши буквы в конец, «−» — вычеркни их. Должно получиться настоящее слово!", PAGE_WIDTH / 2f, 110f, subPaint)

        val startY = 140f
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

            val cardRect = RectF(margin, top, margin + cardWidth, top + cardHeight)
            canvas.drawRoundRect(cardRect, 10f, 10f, cardBgPaint)
            canvas.drawRoundRect(cardRect, 10f, 10f, cardBorderPaint)

            canvas.drawCircle(margin + 20f, top + 25f, 12f, numCirclePaint)
            canvas.drawText("${i + 1}", margin + 20f, top + 30f, numPaint)

            // доступная ширина формулы: до эмодзи (если есть) либо до правого края карточки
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
        canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 20f, footerPaint)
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

        val cardWidth = (PAGE_WIDTH - margin * 2 - 10f) / 2f
        val cardHeight = 92f
        val gap = 10f
        val startY = 110f

        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val numCirclePaint = Paint().apply { color = Color.parseColor("#4CAF50"); style = Paint.Style.FILL }
        val emojiPaint = Paint().apply { textSize = 20f }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 18f; color = BLACK; typeface = Typeface.DEFAULT_BOLD }

        for (i in problems.indices) {
            val problem = problems[i]
            val col = i % 2
            val row = i / 2
            val left = margin + col * (cardWidth + gap)
            val top = startY + row * (cardHeight + gap)

            val cardRect = RectF(left, top, left + cardWidth, top + cardHeight)
            canvas.drawRoundRect(cardRect, 8f, 8f, cardBgPaint)
            canvas.drawRoundRect(cardRect, 8f, 8f, cardBorderPaint)

            canvas.drawCircle(left + 18f, top + 20f, 10f, numCirclePaint)
            canvas.drawText("${i + 1}", left + 18f, top + 24f, numPaint)
            canvas.drawText(problem.emoji, left + 35f, top + 25f, emojiPaint)

            // слово 18f, но если не влезает — уменьшаем (защита от вылезания)
            val wordMaxW = cardWidth - 70f
            var wSize = 18f
            while (wSize > 11f && wordPaint.measureText(problem.targetWord) > wordMaxW) {
                wSize -= 1f
                wordPaint.textSize = wSize
            }
            canvas.drawText(problem.targetWord, left + 60f, top + 25f, wordPaint)
            wordPaint.textSize = 18f

            val maxW = cardWidth - 20f
            val availableH = cardHeight - 45f - 8f
            var stepSize = 10f
            while (stepSize >= 7f) {
                val probe = Paint().apply { isAntiAlias = true; textSize = stepSize; typeface = Typeface.DEFAULT }
                val lines = countLines(problem.steps, probe, maxW)
                if (lines * (stepSize * 1.35f) <= availableH) break
                stepSize -= 1f
            }
            val stepPaint = Paint().apply { isAntiAlias = true; textSize = stepSize; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
            val lineH = stepSize * 1.35f
            var x = left + 10f
            var y = top + 45f
            var line = ""
            for (part in problem.steps) {
                val test = if (line.isEmpty()) part else "$line → $part"
                if (stepPaint.measureText(test) > maxW && line.isNotEmpty()) {
                    canvas.drawText(line, x, y, stepPaint)
                    y += lineH
                    line = part
                } else {
                    line = test
                }
            }
            if (line.isNotEmpty()) canvas.drawText(line, x, y, stepPaint)
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("ответы · стр. $pageNum из $totalPages", PAGE_WIDTH / 2f, PAGE_HEIGHT - 20f, footerPaint)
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
