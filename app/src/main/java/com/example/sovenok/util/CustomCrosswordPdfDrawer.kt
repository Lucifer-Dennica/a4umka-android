package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.CrosswordGrid
import com.example.sovenok.data.CrosswordMode
import com.example.sovenok.data.CustomCrosswordConfig
import com.example.sovenok.data.CustomCrosswordData
import com.example.sovenok.data.CustomWordPair
import com.example.sovenok.data.PlacedWord

object CustomCrosswordPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val GREEN = Color.parseColor("#33691E")
    private val CLUE_FILL = Color.parseColor("#F2E4C6")
    private val CLUE_BORDER = Color.parseColor("#C8A97A")
    private val CLUE_TEXT = Color.parseColor("#6D4C41")
    private val ARROW_COLOR = Color.parseColor("#8D6E63")
    private val NUM_COLOR = Color.parseColor("#D32F2F")

    private data class ClueCell(val num: Int, val across: Boolean, val question: String)

    fun generatePreview(config: CustomCrosswordConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val pairs = CustomCrosswordData.parseInput(config.wordsInput)
        if (pairs.isEmpty()) return pages

        val grid = CustomCrosswordData.generateGrid(pairs, config.seed)
        val scale = 2f
        val pw = (PAGE_WIDTH * scale).toInt()
        val ph = (PAGE_HEIGHT * scale).toInt()

        val bmp = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.scale(scale, scale)
        canvas.drawColor(Color.WHITE)
        drawPage(canvas, grid, pairs, config, isAnswers = false)
        pages.add(bmp)

        if (config.showAnswers) {
            val ansBmp = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
            val ansCanvas = Canvas(ansBmp)
            ansCanvas.scale(scale, scale)
            ansCanvas.drawColor(Color.WHITE)
            drawPage(ansCanvas, grid, pairs, config, isAnswers = true)
            pages.add(ansBmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: CustomCrosswordConfig, context: Context) {
        val pairs = CustomCrosswordData.parseInput(config.wordsInput)
        if (pairs.isEmpty()) return
        val grid = CustomCrosswordData.generateGrid(pairs, config.seed)

        var pageNum = 1
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
        val page = document.startPage(pageInfo)
        page.canvas.drawColor(Color.WHITE)
        drawPage(page.canvas, grid, pairs, config, isAnswers = false)
        document.finishPage(page)

        if (config.showAnswers) {
            val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
            val ansPage = document.startPage(ansPageInfo)
            ansPage.canvas.drawColor(Color.WHITE)
            drawPage(ansPage.canvas, grid, pairs, config, isAnswers = true)
            document.finishPage(ansPage)
        }
    }

    private fun questionFor(word: PlacedWord, pairs: List<CustomWordPair>): String =
        pairs.find { it.word == word.word }?.question ?: ""

    private fun buildClues(grid: CrosswordGrid, pairs: List<CustomWordPair>): Pair<Map<Pair<Int, Int>, ClueCell>, List<PlacedWord>> {
        val clues = mutableMapOf<Pair<Int, Int>, ClueCell>()
        val noClue = mutableListOf<PlacedWord>()
        for (w in grid.words) {
            val hx = if (w.isAcross) w.x - 1 else w.x
            val hy = if (w.isAcross) w.y else w.y - 1
            val key = Pair(hx, hy)
            if (!grid.cells.containsKey(key) && !clues.containsKey(key)) {
                clues[key] = ClueCell(w.num, w.isAcross, questionFor(w, pairs))
            } else {
                noClue.add(w)
            }
        }
        return Pair(clues, noClue)
    }

    private fun wrapText(text: String, paint: Paint, maxW: Float, maxLines: Int): List<String>? {
        val words = text.split(" ").filter { it.isNotBlank() }
        if (words.isEmpty()) return null
        val lines = mutableListOf<String>()
        val cur = StringBuilder()
        for (w in words) {
            val add = if (cur.isEmpty()) w else " $w"
            if (paint.measureText(cur.toString() + add) <= maxW || cur.isEmpty()) {
                cur.append(add)
            } else {
                lines.add(cur.toString())
                cur.clear(); cur.append(w)
                if (lines.size >= maxLines) return null
            }
        }
        lines.add(cur.toString())
        return if (lines.size <= maxLines) lines else null
    }

    private fun truncate(text: String, paint: Paint, maxW: Float): String {
        if (paint.measureText(text) <= maxW) return text
        var s = text
        while (s.isNotEmpty() && paint.measureText(s + "…") > maxW) s = s.dropLast(1)
        return s + "…"
    }    
    
    private fun drawPage(canvas: Canvas, grid: CrosswordGrid, pairs: List<CustomWordPair>, config: CustomCrosswordConfig, isAnswers: Boolean) {
        val isScan = config.mode == CrosswordMode.SCANWORD
        val (clues, noClue) = if (isScan) buildClues(grid, pairs) else Pair(emptyMap(), emptyList())

        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        canvas.drawText("Дата:", 40f, 40f, headerPaint)
        canvas.drawLine(70f, 42f, 140f, 42f, linePaint)

        val modeStr = if (isScan) "Сканворд" else "Кроссворд"
        val rectPaint = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - 40f, 25f, PAGE_WIDTH / 2f + 40f, 45f), 5f, 5f, rectPaint)
        val centerTextPaint = Paint(headerPaint).apply { textAlign = Paint.Align.CENTER; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD }
        canvas.drawText(modeStr, PAGE_WIDTH / 2f, 40f, centerTextPaint)

        canvas.drawText("Имя:", PAGE_WIDTH - 120f, 40f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - 85f, 42f, PAGE_WIDTH - 40f, 42f, linePaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 30f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        val titleText = if (isAnswers) "Ответ" else config.title
        canvas.drawText(titleText, PAGE_WIDTH / 2f, 90f, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 12f; color = Color.GRAY
            textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        val subText = when {
            isAnswers -> "так выглядит заполненная сетка"
            isScan -> "впиши ответы по стрелкам от вопросов"
            else -> "разгадай вопросы и впиши слова в клетки"
        }
        canvas.drawText(subText, PAGE_WIDTH / 2f, 110f, subPaint)

        val xs = grid.cells.keys.map { it.first } + clues.keys.map { it.first }
        val ys = grid.cells.keys.map { it.second } + clues.keys.map { it.second }
        if (xs.isEmpty() || ys.isEmpty()) return
        val minX = xs.min(); val maxX = xs.max()
        val minY = ys.min(); val maxY = ys.max()
        val cols = maxX - minX + 1
        val rows = maxY - minY + 1

        val cellSize = minOf(if (isScan) 38f else 24f, 440f / rows, (PAGE_WIDTH - 80f) / cols).coerceAtLeast(20f)
        val gridWidth = cols * cellSize
        val gridHeight = rows * cellSize
        val gridStartX = (PAGE_WIDTH - gridWidth) / 2f
        val gridStartY = 140f

        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val borderPaint = Paint().apply { color = Color.GRAY; strokeWidth = 1.5f; style = Paint.Style.STROKE }
        val clueFillPaint = Paint().apply { color = CLUE_FILL; style = Paint.Style.FILL }
        val clueBorderPaint = Paint().apply { color = CLUE_BORDER; strokeWidth = 1.5f; style = Paint.Style.STROKE }
        val letterPaint = Paint().apply { isAntiAlias = true; textSize = cellSize * 0.6f; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 8f; color = NUM_COLOR; typeface = Typeface.DEFAULT_BOLD }
        val arrowPaint = Paint().apply { isAntiAlias = true; textSize = (cellSize * 0.28f).coerceIn(7f, 11f); color = ARROW_COLOR; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }

        for ((pos, char) in grid.cells) {
            val cx = gridStartX + (pos.first - minX) * cellSize
            val cy = gridStartY + (pos.second - minY) * cellSize
            canvas.drawRect(cx, cy, cx + cellSize, cy + cellSize, boxPaint)
            canvas.drawRect(cx, cy, cx + cellSize, cy + cellSize, borderPaint)
            if (isAnswers) canvas.drawText(char.toString(), cx + cellSize / 2f, cy + cellSize * 0.72f, letterPaint)
        }

        if (isScan) {
            val arrowH = arrowPaint.textSize
            val pad = 3f
            for ((pos, clue) in clues) {
                val cx = gridStartX + (pos.first - minX) * cellSize
                val cy = gridStartY + (pos.second - minY) * cellSize
                canvas.drawRect(cx, cy, cx + cellSize, cy + cellSize, clueFillPaint)
                canvas.drawRect(cx, cy, cx + cellSize, cy + cellSize, clueBorderPaint)

                val clueTextPaint = Paint().apply { isAntiAlias = true; color = CLUE_TEXT; typeface = Typeface.DEFAULT; textAlign = Paint.Align.CENTER }
                val availH = cellSize - arrowH - pad * 2f
                val availW = cellSize - 4f

                // безопасный перенос: пустой вопрос -> пустой список, никаких !!
                val q = clue.question.trim()
                var lines: List<String> = emptyList()
                if (q.isNotEmpty()) {
                    var tSize = (cellSize * 0.30f).coerceIn(7f, 10f)
                    var lineH = tSize * 1.12f
                    while (tSize >= 6.5f) {
                        clueTextPaint.textSize = tSize
                        lineH = tSize * 1.12f
                        val maxLines = (availH / lineH).toInt().coerceAtLeast(1)
                        val candidate = wrapText(q, clueTextPaint, availW, maxLines)
                        if (candidate != null) { lines = candidate; break }
                        tSize -= 0.5f
                    }
                    if (lines.isEmpty()) {
                        // не влезло ни при каком шрифте -> берём maxLines+1 и обрезаем сверху
                        clueTextPaint.textSize = 6.5f
                        lineH = 6.5f * 1.12f
                        val maxLines = (availH / lineH).toInt().coerceAtLeast(1)
                        val big = wrapText(q, clueTextPaint, availW, maxLines + 4)
                        lines = (big ?: listOf(truncate(q, clueTextPaint, availW))).take(maxLines)
                    }
                }

                val lineH = clueTextPaint.textSize * 1.12f
                val blockH = lines.size * lineH
                var ty = cy + pad + clueTextPaint.textSize
                for (l in lines) {
                    canvas.drawText(l, cx + cellSize / 2f, ty, clueTextPaint)
                    ty += lineH
                }
                canvas.drawText(if (clue.across) "→" else "↓", cx + cellSize / 2f, cy + cellSize - pad - 1f, arrowPaint)
            }

            for (w in noClue) {
                val cx = gridStartX + (w.x - minX) * cellSize
                val cy = gridStartY + (w.y - minY) * cellSize
                canvas.drawText(if (w.isAcross) "→" else "↓", cx + cellSize - 10f, cy + cellSize - 2f, arrowPaint)
            }
        } else {
            for (word in grid.words) {
                val cx = gridStartX + (word.x - minX) * cellSize
                val cy = gridStartY + (word.y - minY) * cellSize
                canvas.drawText(word.num.toString(), cx + 2f, cy + 10f, numPaint)
            }

            val clueStartY = gridStartY + gridHeight + 30f
            val clueTitlePaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD }
            canvas.drawText("По горизонтали →", 40f, clueStartY, clueTitlePaint)
            canvas.drawText("По вертикали ↓", PAGE_WIDTH / 2f + 20f, clueStartY, clueTitlePaint)

            val cluePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.BLACK }
            var acrossY = clueStartY + 20f
            var downY = clueStartY + 20f
            for (word in grid.words) {
                val question = questionFor(word, pairs)
                if (word.isAcross) {
                    canvas.drawText("${word.num}. $question", 40f, acrossY, cluePaint)
                    acrossY += 18f
                } else {
                    canvas.drawText("${word.num}. $question", PAGE_WIDTH / 2f + 20f, downY, cluePaint)
                    downY += 18f
                }
            }
        }
    }
}
