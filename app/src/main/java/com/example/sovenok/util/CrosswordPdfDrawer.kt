package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.CrosswordConfig
import com.example.sovenok.data.CrosswordData
import com.example.sovenok.data.CrosswordGrid

object CrosswordPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val GREEN = Color.parseColor("#33691E")
    private val BORDER_COLOR = Color.parseColor("#C8A97A")
    private val NUM_COLOR = Color.parseColor("#D32F2F")
    private val CLUE_LINE = Color.parseColor("#81C784")

    fun generatePreview(config: CrosswordConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val grid1 = CrosswordData.generateGrid(config.difficulty)
        val grid2 = if (config.perPage == 2) CrosswordData.generateGrid(config.difficulty) else null
        val twoFit = config.perPage == 2 && grid2 != null && fitsTwo(grid1, grid2)

        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        drawSheet(canvas, grid1, grid2, twoFit, config, isAnswer = false)
        pages.add(bmp)

        if (config.showAnswers) {
            val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val ansCanvas = Canvas(ansBmp)
            ansCanvas.drawColor(Color.WHITE)
            drawSheet(ansCanvas, grid1, grid2, twoFit, config, isAnswer = true)
            pages.add(ansBmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: CrosswordConfig, context: Context) {
        val grid1 = CrosswordData.generateGrid(config.difficulty)
        val grid2 = if (config.perPage == 2) CrosswordData.generateGrid(config.difficulty) else null
        val twoFit = config.perPage == 2 && grid2 != null && fitsTwo(grid1, grid2)

        var pageNum = 1
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
        val page = document.startPage(pageInfo)
        page.canvas.drawColor(Color.WHITE)
        drawSheet(page.canvas, grid1, grid2, twoFit, config, isAnswer = false)
        document.finishPage(page)

        if (config.showAnswers) {
            val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
            val ansPage = document.startPage(ansPageInfo)
            ansPage.canvas.drawColor(Color.WHITE)
            drawSheet(ansPage.canvas, grid1, grid2, twoFit, config, isAnswer = true)
            document.finishPage(ansPage)
        }
    }

    private fun fitsTwo(g1: CrosswordGrid, g2: CrosswordGrid): Boolean {
        val h1 = blockHeight(g1, 22f)
        val h2 = blockHeight(g2, 22f)
        return (h1 + h2) <= (PAGE_HEIGHT - 40f)
    }

    private fun blockHeight(grid: CrosswordGrid, cell: Float): Float {
        val (cols, rows) = CrosswordData.measureGrid(grid)
        val across = grid.words.count { it.isAcross }
        val down = grid.words.count { !it.isAcross }
        val cluesH = 30f + maxOf(across, down) * 18f
        return 50f + rows * cell + 20f + cluesH
    }

    private fun drawSheet(canvas: Canvas, grid1: CrosswordGrid, grid2: CrosswordGrid?, twoFit: Boolean, config: CrosswordConfig, isAnswer: Boolean) {
        if (isAnswer) {
            drawAnswerBlock(canvas, grid1, 0f, PAGE_HEIGHT)
            grid2?.let { drawAnswerBlock(canvas, it, PAGE_HEIGHT / 2f, PAGE_HEIGHT / 2f) }
            return
        }

        drawHeader(canvas, grid1.words.size)

        if (twoFit && grid2 != null) {
            drawCrossword(canvas, grid1, 0f, PAGE_HEIGHT / 2f, config, isAnswer = false)
            drawCrossword(canvas, grid2, PAGE_HEIGHT / 2f, PAGE_HEIGHT / 2f, config, isAnswer = false)
        } else {
            drawCrossword(canvas, grid1, 0f, PAGE_HEIGHT, config, isAnswer = false)
        }
    }

    private fun drawHeader(canvas: Canvas, wordCount: Int) {
        val margin = 40f
        val pillBorder = Paint().apply { color = BORDER_COLOR; style = Paint.Style.STROKE; strokeWidth = 1f }
        val pillFill = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val chipFill = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        val dateW = 90f
        canvas.drawRoundRect(RectF(margin, 25f, margin + dateW, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(margin, 25f, margin + dateW, 45f), 8f, 8f, pillBorder)
        canvas.drawText("Дата:", margin + 8f, 39f, headerPaint)
        canvas.drawLine(margin + 42f, 40f, margin + dateW - 8f, 40f, linePaint)

        val chipText = "Слов: $wordCount"
        val chipW = headerPaint.measureText(chipText) + 24f
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, chipFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, pillBorder)
        canvas.drawText(chipText, PAGE_WIDTH / 2f, 39f, Paint(headerPaint).apply { textAlign = Paint.Align.CENTER })

        val nameW = 90f
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - nameW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - nameW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillBorder)
        canvas.drawText("Имя:", PAGE_WIDTH - margin - nameW + 8f, 39f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - margin - nameW + 42f, 40f, PAGE_WIDTH - margin - 8f, 40f, linePaint)
    }

    private fun drawCrossword(canvas: Canvas, grid: CrosswordGrid, topOffset: Float, availableHeight: Float, config: CrosswordConfig, isAnswer: Boolean) {
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 26f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        val titleY = topOffset + 58f
        canvas.drawText("Кроссворд по картинкам", PAGE_WIDTH / 2f, titleY, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("разгадай картинку и впиши слово по клеточкам", PAGE_WIDTH / 2f, titleY + 18f, subPaint)

        val (cols, rows) = CrosswordData.measureGrid(grid)
        val minX = grid.cells.keys.minOfOrNull { it.first } ?: 0
        val minY = grid.cells.keys.minOfOrNull { it.second } ?: 0

        val across = grid.words.count { it.isAcross }
        val down = grid.words.count { !it.isAcross }
        val cluesH = 30f + maxOf(across, down) * 18f
        val gridArea = availableHeight - 90f - cluesH - 20f
        val cellSize = minOf(24f, gridArea / rows, (PAGE_WIDTH - 100f) / cols).coerceAtLeast(14f)

        val gridWidth = cols * cellSize
        val gridHeight = rows * cellSize
        val gridStartX = (PAGE_WIDTH - gridWidth) / 2f
        val gridStartY = titleY + 30f

        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val linePaint = Paint().apply { color = Color.GRAY; strokeWidth = 1.2f; style = Paint.Style.STROKE }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 7f; color = NUM_COLOR; typeface = Typeface.DEFAULT_BOLD }
        val letterPaint = Paint().apply { isAntiAlias = true; textSize = cellSize * 0.6f; color = GREEN; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }

        for ((pos, char) in grid.cells) {
            val cx = gridStartX + (pos.first - minX) * cellSize
            val cy = gridStartY + (pos.second - minY) * cellSize
            canvas.drawRect(cx, cy, cx + cellSize, cy + cellSize, boxPaint)
            canvas.drawRect(cx, cy, cx + cellSize, cy + cellSize, linePaint)
            if (isAnswer) canvas.drawText(char.toString(), cx + cellSize / 2f, cy + cellSize * 0.72f, letterPaint)
        }
        for (word in grid.words) {
            val cx = gridStartX + (word.x - minX) * cellSize
            val cy = gridStartY + (word.y - minY) * cellSize
            canvas.drawText(word.num.toString(), cx + 2f, cy + 9f, numPaint)
        }

        // Вопросы + линии-разделители
        val clueStartY = gridStartY + gridHeight + 22f
        val colLeftX = 40f
        val colRightX = PAGE_WIDTH / 2f + 20f
        val clueTitlePaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = GREEN; typeface = Typeface.DEFAULT_BOLD }
        val rulePaint = Paint().apply { color = CLUE_LINE; strokeWidth = 1.2f }

        canvas.drawText("По горизонтали →", colLeftX, clueStartY, clueTitlePaint)
        canvas.drawLine(colLeftX, clueStartY + 6f, PAGE_WIDTH / 2f - 20f, clueStartY + 6f, rulePaint)
        canvas.drawText("По вертикали ↓", colRightX, clueStartY, clueTitlePaint)
        canvas.drawLine(colRightX, clueStartY + 6f, PAGE_WIDTH - 40f, clueStartY + 6f, rulePaint)

        val numCluePaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = NUM_COLOR; typeface = Typeface.DEFAULT_BOLD }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 16f }
        val wordCluePaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = GREEN; typeface = Typeface.DEFAULT_BOLD }

        var acrossY = clueStartY + 26f
        var downY = clueStartY + 26f
        for (word in grid.words) {
            if (word.isAcross) {
                canvas.drawText("${word.num}.", colLeftX, acrossY, numCluePaint)
                canvas.drawText(word.emoji, colLeftX + 22f, acrossY, emojiPaint)
                if (config.showWordsInClues) canvas.drawText(word.word, colLeftX + 44f, acrossY, wordCluePaint)
                acrossY += 18f
            } else {
                canvas.drawText("${word.num}.", colRightX, downY, numCluePaint)
                canvas.drawText(word.emoji, colRightX + 22f, downY, emojiPaint)
                if (config.showWordsInClues) canvas.drawText(word.word, colRightX + 44f, downY, wordCluePaint)
                downY += 18f
            }
        }
    }

    private fun drawAnswerBlock(canvas: Canvas, grid: CrosswordGrid, topOffset: Float, availableHeight: Float) {
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 26f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        val titleY = topOffset + 58f
        canvas.drawText("Ответ", PAGE_WIDTH / 2f, titleY, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("так выглядит заполненная сетка", PAGE_WIDTH / 2f, titleY + 18f, subPaint)

        val (cols, rows) = CrosswordData.measureGrid(grid)
        val minX = grid.cells.keys.minOfOrNull { it.first } ?: 0
        val minY = grid.cells.keys.minOfOrNull { it.second } ?: 0
        val cellSize = minOf(24f, (availableHeight - 110f) / rows, (PAGE_WIDTH - 100f) / cols).coerceAtLeast(14f)

        val gridWidth = cols * cellSize
        val gridStartX = (PAGE_WIDTH - gridWidth) / 2f
        val gridStartY = titleY + 30f

        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val linePaint = Paint().apply { color = Color.GRAY; strokeWidth = 1.2f; style = Paint.Style.STROKE }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 7f; color = NUM_COLOR; typeface = Typeface.DEFAULT_BOLD }
        val letterPaint = Paint().apply { isAntiAlias = true; textSize = cellSize * 0.6f; color = GREEN; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }

        for ((pos, char) in grid.cells) {
            val cx = gridStartX + (pos.first - minX) * cellSize
            val cy = gridStartY + (pos.second - minY) * cellSize
            canvas.drawRect(cx, cy, cx + cellSize, cy + cellSize, boxPaint)
            canvas.drawRect(cx, cy, cx + cellSize, cy + cellSize, linePaint)
            canvas.drawText(char.toString(), cx + cellSize / 2f, cy + cellSize * 0.72f, letterPaint)
        }
        for (word in grid.words) {
            val cx = gridStartX + (word.x - minX) * cellSize
            val cy = gridStartY + (word.y - minY) * cellSize
            canvas.drawText(word.num.toString(), cx + 2f, cy + 9f, numPaint)
        }
    }
}
