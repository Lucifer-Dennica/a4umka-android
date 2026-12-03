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

object LetterMathPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val LETTER_COLOR = Color.parseColor("#33691E")   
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

        val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val ansCanvas = Canvas(ansBmp)
        ansCanvas.drawColor(if (config.background == LetterMathBg.PEACH) Color.parseColor("#FFF8E1") else Color.WHITE)
        drawAnswersPage(ansCanvas, config, problems)
        pages.add(ansBmp)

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

        val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
        val ansPage = document.startPage(ansPageInfo)
        ansPage.canvas.drawColor(if (config.background == LetterMathBg.PEACH) Color.parseColor("#FFF8E1") else Color.WHITE)
        drawAnswersPage(ansPage.canvas, config, problems)
        document.finishPage(ansPage)
    }

    private fun drawFormula(canvas: Canvas, formula: String, x: Float, y: Float, basePaint: Paint): Float {
        val letterPaint = Paint(basePaint).apply { color = LETTER_COLOR }
        val opPaint = Paint(basePaint).apply { color = OPERATOR_COLOR }
        val spacePaint = Paint(basePaint)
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

    private fun drawPage(canvas: Canvas, config: LetterMathConfig, problems: List<MathProblem>, pageNum: Int) {
        val margin = 40f

        // ШАПКА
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
        val chipBorder = Paint().apply { color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1f }
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - 40f, 25f, PAGE_WIDTH / 2f + 40f, 45f), 5f, 5f, chipFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - 40f, 25f, PAGE_WIDTH / 2f + 40f, 45f), 5f, 5f, chipBorder)
        val centerTextPaint = Paint(headerPaint).apply { textAlign = Paint.Align.CENTER; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD }
        canvas.drawText("✏️ $diffStr", PAGE_WIDTH / 2f, 40f, centerTextPaint)

        canvas.drawText("Дата:", PAGE_WIDTH - 120f, 40f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - 85f, 42f, PAGE_WIDTH - margin, 42f, linePaint)

        // ЗАГОЛОВОК
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = LETTER_COLOR
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Сложи слово", PAGE_WIDTH / 2f, 90f, titlePaint)
        val subPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("«+» — допиши буквы в конец, «−» — вычеркни их. Должно получиться настоящее слово!", PAGE_WIDTH / 2f, 110f, subPaint)

        // ЗАДАЧИ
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

        for (i in problems.indices) {
            val problem = problems[i]
            val top = startY + i * (cardHeight + cardSpacing)

            val cardRect = RectF(margin, top, margin + cardWidth, top + cardHeight)
            canvas.drawRoundRect(cardRect, 10f, 10f, cardBgPaint)
            canvas.drawRoundRect(cardRect, 10f, 10f, cardBorderPaint)

            canvas.drawCircle(margin + 20f, top + 25f, 12f, numCirclePaint)
            canvas.drawText("${i + 1}", margin + 20f, top + 30f, numPaint)

            drawFormula(canvas, problem.formula + " =", margin + 45f, top + 32f, formulaPaint)

            if (config.hint == LetterMathHint.PICTURE) {
                canvas.drawText(problem.emoji, margin + cardWidth - 40f, top + 35f, emojiPaint)
            }

            val cellSize = 22f
            val cellGap = 4f
            val cellRadius = 4f
            var cellX = margin + 45f
            val cellY = top + 45f
            for (j in problem.targetWord.indices) {
                val rect = RectF(cellX, cellY, cellX + cellSize, cellY + cellSize)
                canvas.drawRoundRect(rect, cellRadius, cellRadius, cellFillPaint)
                canvas.drawRoundRect(rect, cellRadius, cellRadius, cellBorderPaint)
                cellX += cellSize + cellGap
            }

            canvas.drawText("черновик", cellX + 10f, cellY + 15f, Paint().apply { textSize = 9f; color = Color.LTGRAY })
            canvas.drawLine(cellX + 60f, cellY + 18f, margin + cardWidth - 10f, cellY + 18f, draftLinePaint)
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 20f, footerPaint)
    }

    private fun drawAnswersPage(canvas: Canvas, config: LetterMathConfig, problems: List<MathProblem>) {
        val margin = 40f

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = LETTER_COLOR
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответы", PAGE_WIDTH / 2f, 60f, titlePaint)
        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("для взрослого: слово и как оно получается по шагам", PAGE_WIDTH / 2f, 80f, subPaint)

        val cardWidth = (PAGE_WIDTH - margin * 2 - 10f) / 2f
        val cardHeight = 70f
        val gap = 10f
        val startY = 110f

        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val numCirclePaint = Paint().apply { color = Color.parseColor("#4CAF50"); style = Paint.Style.FILL }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 18f; color = LETTER_COLOR; typeface = Typeface.DEFAULT_BOLD }
        val emojiPaint = Paint().apply { textSize = 20f }
        val stepPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }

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
            canvas.drawText(problem.targetWord, left + 60f, top + 25f, wordPaint)

            val maxW = cardWidth - 20f
            var x = left + 10f
            var y = top + 45f
            var line = ""
            for (part in problem.steps) {
                val test = if (line.isEmpty()) part else "$line → $part"
                if (stepPaint.measureText(test) > maxW && line.isNotEmpty()) {
                    canvas.drawText(line, x, y, stepPaint)
                    y += 14f
                    line = part
                } else {
                    line = test
                }
            }
            if (line.isNotEmpty()) canvas.drawText(line, x, y, stepPaint)
        }
    }
}
