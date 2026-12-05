package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.ProverbAge
import com.example.sovenok.data.ProverbConfig
import com.example.sovenok.data.ProverbData
import com.example.sovenok.data.ProverbSortType
import com.example.sovenok.data.ProverbTask
import kotlin.math.ceil
import kotlin.math.max

object ProverbPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val GREEN = Color.parseColor("#33691E")
    private val SYLL_COLOR = Color.BLACK
    private val BORDER_COLOR = Color.parseColor("#C8A97A")
    private val CELL_FILL = Color.parseColor("#FFFDF5")

    fun generatePreview(config: ProverbConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val tasksPerPage = 2
        val totalTasks = config.pagesCount * tasksPerPage

        val tasks = mutableListOf<ProverbTask>()
        var attempts = 0
        while (tasks.size < totalTasks && attempts < 200) {
            val task = ProverbData.generateTask(config)
            if (task != null && (config.useCustom || tasks.none { it.phrase == task.phrase })) {
                tasks.add(task)
            }
            attempts++
        }

        val actualPages = ceil(tasks.size / tasksPerPage.toFloat()).toInt()
        for (p in 0 until actualPages) {
            val from = p * tasksPerPage
            val to = minOf((p + 1) * tasksPerPage, tasks.size)
            if (from >= to) break
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            val pageTasks = tasks.subList(from, to)
            drawPage(canvas, config, pageTasks, p + 1, p * tasksPerPage + 1)
            pages.add(bmp)
        }

        val answerPages = tasks.chunked(12)
        for ((idx, pageTasks) in answerPages.withIndex()) {
            val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val ansCanvas = Canvas(ansBmp)
            ansCanvas.drawColor(Color.WHITE)
            drawAnswersPage(ansCanvas, config, pageTasks, idx * 12 + 1, answerPages.size)
            pages.add(ansBmp)
        }

        return pages
    }

    fun drawDocument(document: PdfDocument, config: ProverbConfig, context: Context) {
        val tasksPerPage = 2
        val totalTasks = config.pagesCount * tasksPerPage
        val tasks = mutableListOf<ProverbTask>()
        var attempts = 0
        while (tasks.size < totalTasks && attempts < 200) {
            val task = ProverbData.generateTask(config)
            if (task != null && (config.useCustom || tasks.none { it.phrase == task.phrase })) {
                tasks.add(task)
            }
            attempts++
        }

        var pageNum = 1
        val actualPages = ceil(tasks.size / tasksPerPage.toFloat()).toInt()
        for (p in 0 until actualPages) {
            val from = p * tasksPerPage
            val to = minOf((p + 1) * tasksPerPage, tasks.size)
            if (from >= to) break
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            val pageTasks = tasks.subList(from, to)
            drawPage(page.canvas, config, pageTasks, p + 1, p * tasksPerPage + 1)
            document.finishPage(page)
            pageNum++
        }

        val answerPages = tasks.chunked(12)
        for ((idx, pageTasks) in answerPages.withIndex()) {
            val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val ansPage = document.startPage(ansPageInfo)
            ansPage.canvas.drawColor(Color.WHITE)
            drawAnswersPage(ansPage.canvas, config, pageTasks, idx * 12 + 1, answerPages.size)
            document.finishPage(ansPage)
        }
    }

    private fun drawHeader(canvas: Canvas, config: ProverbConfig) {
        val margin = 40f
        val pillBorder = Paint().apply { color = BORDER_COLOR; style = Paint.Style.STROKE; strokeWidth = 1f }
        val pillFill = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val chipFill = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        val nameText = "Имя:"
        val nameW = headerPaint.measureText(nameText) + 70f
        canvas.drawRoundRect(RectF(margin, 25f, margin + nameW, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(margin, 25f, margin + nameW, 45f), 8f, 8f, pillBorder)
        canvas.drawText(nameText, margin + 8f, 39f, headerPaint)
        canvas.drawLine(margin + 42f, 40f, margin + nameW - 8f, 40f, linePaint)

        val ageStr = if (config.age == ProverbAge.AGE_5_6) "5–6 лет" else "6–7 лет"
        val chipText = "📚 $ageStr"
        val chipW = headerPaint.measureText(chipText) + 24f
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, chipFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, pillBorder)
        canvas.drawText(chipText, PAGE_WIDTH / 2f, 39f, Paint(headerPaint).apply { textAlign = Paint.Align.CENTER })

        val dateW = 90f
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - dateW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - dateW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillBorder)
        canvas.drawText("Дата:", PAGE_WIDTH - margin - dateW + 8f, 39f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - margin - dateW + 42f, 40f, PAGE_WIDTH - margin - 8f, 40f, linePaint)
    }

    private fun drawPage(canvas: Canvas, config: ProverbConfig, tasks: List<ProverbTask>, pageNum: Int, startNumber: Int) {
        val margin = 40f
        drawHeader(canvas, config)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Расставь по порядку", PAGE_WIDTH / 2f, 82f, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("Если всё верно, из слогов сложится пословица или скороговорка", PAGE_WIDTH / 2f, 102f, subPaint)

        val cardHeight = 330f
        val gap = 16f
        var currentY = 120f

        for ((index, task) in tasks.withIndex()) {
            drawTask(canvas, task, startNumber + index, currentY, margin, PAGE_WIDTH - margin * 2, cardHeight)
            currentY += cardHeight + gap
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 12f, footerPaint)
    }

    private fun drawTask(canvas: Canvas, task: ProverbTask, taskNum: Int, top: Float, left: Float, width: Float, height: Float) {
        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.parseColor("#E0E0E0"); style = Paint.Style.STROKE; strokeWidth = 1f }

        val taskRect = RectF(left, top, left + width, top + height)
        canvas.drawRoundRect(taskRect, 14f, 14f, cardBgPaint)
        canvas.drawRoundRect(taskRect, 14f, 14f, cardBorderPaint)

        val numPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val numCirclePaint = Paint().apply { color = Color.parseColor("#4CAF50"); style = Paint.Style.FILL }
        canvas.drawCircle(left + 22f, top + 28f, 12f, numCirclePaint)
        canvas.drawText("$taskNum", left + 22f, top + 33f, numPaint)

        val instPaint = Paint().apply { isAntiAlias = true; textSize = 13f; color = Color.parseColor("#424242"); typeface = Typeface.DEFAULT_BOLD }
        canvas.drawText(task.instruction, left + 44f, top + 33f, instPaint)

        val bottom = top + height
        val readY = bottom - 16f
        val cellW = 36f
        val cellH = 26f
        val cellGap = 5f
        val wordGap = 10f
        val cellRowGap = 6f
        val maxPerRow = 10
        val cellRows = ceil(task.cards.size / maxPerRow.toFloat()).toInt().coerceAtLeast(1)
        val cellBlockH = cellRows * cellH + (cellRows - 1) * cellRowGap
        val cellY = readY - 24f - cellBlockH
        val hintY = cellY - 10f
        val tilesBottom = cellY - 26f
        val tilesTop = top + 52f

        val hintPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("Выпиши слоги по порядку в клеточки:", left + 20f, hintY, hintPaint)

        val readPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.DKGRAY }
        canvas.drawText("Прочитай, что получилось:", left + 20f, readY, readPaint)
        canvas.drawLine(left + 180f, readY, left + width - 20f, readY, Paint().apply { color = Color.GRAY; strokeWidth = 1f })

        val headFill = when (task.type) {
            ProverbSortType.NUMBERS -> Color.parseColor("#5B8DEF")
            ProverbSortType.MONTHS -> Color.parseColor("#E8912D")
            ProverbSortType.DAYS -> Color.parseColor("#5BA85B")
            ProverbSortType.LETTERS -> Color.parseColor("#9C6ADE")
        }
        val headBorder = when (task.type) {
            ProverbSortType.NUMBERS -> Color.parseColor("#A8C4F0")
            ProverbSortType.MONTHS -> Color.parseColor("#F2C089")
            ProverbSortType.DAYS -> Color.parseColor("#A8D0A8")
            ProverbSortType.LETTERS -> Color.parseColor("#C5A8F0")
        }

        val namePaint = Paint().apply { isAntiAlias = true; textSize = 8.5f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val syllPaint = Paint().apply { isAntiAlias = true; textSize = 20f; color = SYLL_COLOR; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val tileBorder = Paint().apply { color = headBorder; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val tileFill = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }

        val headH = 22f
        val syllH = 36f
        val hGap = 7f
        val innerPad = 24f
        val startX = left + innerPad
        val maxX = left + width - innerPad

        data class Tile(val name: String, val syll: String, val w: Float)
        val tiles = task.cards.map { (name, syll) ->
            val w = max(40f, max(namePaint.measureText(name.lowercase()), syllPaint.measureText(syll))) + 18f
            Tile(name, syll, w)
        }
        val rows = mutableListOf<List<Tile>>()
        var curRow = mutableListOf<Tile>()
        var curW = 0f
        for (t in tiles) {
            val add = if (curRow.isEmpty()) t.w else t.w + hGap
            if (curW + add > maxX - startX && curRow.isNotEmpty()) {
                rows.add(curRow.toList()); curRow.clear(); curW = 0f
            }
            curW += if (curRow.isEmpty()) t.w else t.w + hGap
            curRow.add(t)
        }
        if (curRow.isNotEmpty()) rows.add(curRow.toList())

        val availTilesH = tilesBottom - tilesTop
        val cardH = headH + syllH
        val totalTilesH = rows.size * cardH + (rows.size - 1) * hGap
        val scale = if (totalTilesH > availTilesH && totalTilesH > 0) availTilesH / totalTilesH else 1f
        val headHDraw = headH * scale
        val syllHDraw = syllH * scale
        val cardHDraw = headHDraw + syllHDraw
        val vGapDraw = hGap * scale
        val radius = 8f

        val centerX = left + width / 2f
        var tilesY = tilesTop
        for (row in rows) {
            val rowW = row.sumOf { it.w.toDouble() }.toFloat() + hGap * (row.size - 1)
            var rowX = centerX - rowW / 2f
            for (t in row) {
                val fullRect = RectF(rowX, tilesY, rowX + t.w, tilesY + cardHDraw)
                canvas.drawRoundRect(fullRect, radius, radius, tileFill)
                val headRect = RectF(rowX, tilesY, rowX + t.w, tilesY + headHDraw)
                canvas.drawRoundRect(headRect, radius, radius, Paint().apply { color = headFill; style = Paint.Style.FILL })
                if (headHDraw > radius) {
                    canvas.drawRect(rowX, tilesY + headHDraw - radius, rowX + t.w, tilesY + headHDraw, Paint().apply { color = headFill; style = Paint.Style.FILL })
                }
                canvas.drawText(t.name.lowercase(), rowX + t.w / 2f, tilesY + headHDraw * 0.7f, namePaint)
                canvas.drawText(t.syll, rowX + t.w / 2f, tilesY + headHDraw + syllHDraw / 2f + 7f * scale, syllPaint)
                canvas.drawRoundRect(fullRect, radius, radius, tileBorder)
                rowX += t.w + hGap
            }
            tilesY += cardHDraw + vGapDraw
        }

        val cellRadius = 6f
        val cellFillPaint = Paint().apply { color = CELL_FILL; style = Paint.Style.FILL }
        val cellBorderPaint = Paint().apply { color = BORDER_COLOR; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val cellNumPaint = Paint().apply { isAntiAlias = true; textSize = 7f; color = Color.LTGRAY }
        var boxX = left + 20f
        var curCellY = cellY
        var col = 0
        for (i in task.cards.indices) {
            if (col >= maxPerRow) {
                col = 0; curCellY += cellH + cellRowGap; boxX = left + 20f
            }
            val rect = RectF(boxX, curCellY, boxX + cellW, curCellY + cellH)
            canvas.drawRoundRect(rect, cellRadius, cellRadius, cellFillPaint)
            canvas.drawRoundRect(rect, cellRadius, cellRadius, cellBorderPaint)
            canvas.drawText("${i + 1}", boxX + 3f, curCellY + 9f, cellNumPaint)
            boxX += cellW + cellGap
            col++
            if (task.wordBreaks.contains(i + 1) && i < task.cards.size - 1) {
                if (col >= maxPerRow) {
                    col = 0; curCellY += cellH + cellRowGap; boxX = left + 20f
                } else {
                    boxX += wordGap
                }
            }
        }
    }

    private fun drawAnswersPage(
        canvas: Canvas,
        config: ProverbConfig,
        tasks: List<ProverbTask>,
        startNumber: Int,
        totalPages: Int
    ) {
        val margin = 40f
        drawHeader(canvas, config)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответы", PAGE_WIDTH / 2f, 82f, titlePaint)
        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("для взрослого: фраза и порядок карточек", PAGE_WIDTH / 2f, 102f, subPaint)

        val cardWidth = PAGE_WIDTH - margin * 2
        val cardHeight = 50f
        val gap = 5f
        var currentY = 120f

        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.parseColor("#E0E0E0"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val numCirclePaint = Paint().apply { color = Color.parseColor("#4CAF50"); style = Paint.Style.FILL }
        val phrasePaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.parseColor("#212121"); typeface = Typeface.DEFAULT_BOLD }
        val orderPaint = Paint().apply { isAntiAlias = true; textSize = 7.5f; color = Color.GRAY; typeface = Typeface.DEFAULT }

        for ((i, task) in tasks.withIndex()) {
            val left = margin
            val top = currentY

            val cardRect = RectF(left, top, left + cardWidth, top + cardHeight)
            canvas.drawRoundRect(cardRect, 10f, 10f, cardBgPaint)
            canvas.drawRoundRect(cardRect, 10f, 10f, cardBorderPaint)

            val centerY = top + cardHeight / 2f
            canvas.drawCircle(left + 18f, centerY, 9f, numCirclePaint)
            val numFm = numPaint.fontMetrics
            canvas.drawText("${startNumber + i}", left + 18f, centerY - (numFm.ascent + numFm.descent) / 2f, numPaint)

            val textLeft = left + 36f
            canvas.drawText(task.phrase, textLeft, top + 18f, phrasePaint)

            val orderStr = task.correctSequence.joinToString(", ") { item ->
                val syll = task.cards.first { it.first == item }.second
                "${item.lowercase()} — $syll"
            }
            val maxW = cardWidth - 48f
            val lines = wrapText(orderStr, orderPaint, maxW)
            var y = top + 32f
            val lh = orderPaint.textSize * 1.25f
            for (l in lines) {
                canvas.drawText(l, textLeft, y, orderPaint)
                y += lh
            }

            currentY += cardHeight + gap
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("ответы · стр. $startNumber из $totalPages", PAGE_WIDTH / 2f, PAGE_HEIGHT - 12f, footerPaint)
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var line = ""
        for (w in words) {
            val test = if (line.isEmpty()) w else "$line $w"
            if (paint.measureText(test) > maxWidth && line.isNotEmpty()) {
                lines.add(line); line = w
            } else line = test
        }
        if (line.isNotEmpty()) lines.add(line)
        return lines
    }
}
