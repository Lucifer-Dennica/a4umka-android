package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.*

object PrepositionPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f
    private const val ANSWERS_PER_PAGE = 56

    private val bitmapCache = mutableMapOf<String, Bitmap?>()
    fun clearCache() { bitmapCache.clear() }

    fun generatePreview(config: PrepositionConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val tasks = PrepositionData.generateTasks(config)
        val numTaskPages = (tasks.size + config.tasksCount - 1) / config.tasksCount

        for (p in 0 until numTaskPages) {
            val from = p * config.tasksCount
            val to = minOf(from + config.tasksCount, tasks.size)
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            drawMainPage(canvas, config, tasks.subList(from, to), from, context, p + 1)
            pages.add(bmp)
        }

        if (config.showAnswers) {
            for (chunk in tasks.chunked(ANSWERS_PER_PAGE)) {
                val startIdx = tasks.indexOf(chunk.first())
                val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                val ansCanvas = Canvas(ansBmp)
                ansCanvas.drawColor(Color.WHITE)
                drawAnswersPage(ansCanvas, chunk, startIdx)
                pages.add(ansBmp)
            }
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: PrepositionConfig, context: Context) {
        val tasks = PrepositionData.generateTasks(config)
        val numTaskPages = (tasks.size + config.tasksCount - 1) / config.tasksCount
        var pageNum = 1

        for (p in 0 until numTaskPages) {
            val from = p * config.tasksCount
            val to = minOf(from + config.tasksCount, tasks.size)
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawMainPage(page.canvas, config, tasks.subList(from, to), from, context, p + 1)
            document.finishPage(page)
        }

        if (config.showAnswers) {
            for (chunk in tasks.chunked(ANSWERS_PER_PAGE)) {
                val startIdx = tasks.indexOf(chunk.first())
                val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val ansPage = document.startPage(ansPageInfo)
                ansPage.canvas.drawColor(Color.WHITE)
                drawAnswersPage(ansPage.canvas, chunk, startIdx)
                document.finishPage(ansPage)
            }
        }
    }

    private fun drawMainPage(
        canvas: Canvas, config: PrepositionConfig, tasks: List<PrepositionTask>,
        globalStart: Int, context: Context, pageNum: Int
    ) {
        val margin = 40f
        val textColor = Color.parseColor("#33691E")

        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        canvas.drawText("Имя:", margin, 40f, headerPaint)
        canvas.drawLine(margin + 30f, 42f, margin + 150f, 42f, linePaint)
        canvas.drawText("Дата:", PAGE_WIDTH - 140f, 40f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - 100f, 42f, PAGE_WIDTH - margin, 42f, linePaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Предлоги в картинках", PAGE_WIDTH / 2f, 90f, titlePaint)

        val subPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        val subText = when (config.taskType) {
            PrepositionTaskType.FIND_WORD -> "посмотри на картинку и обведи верные слова"
            PrepositionTaskType.FIND_PICTURE -> "прочитай текст и обведи подходящую картинку"
            PrepositionTaskType.DRAW_SELF -> "прочитай задание и нарисуй предмет сам"
        }
        canvas.drawText(subText, PAGE_WIDTH / 2f, 110f, subPaint)

        val instrTop = 122f
        val instrBottom = 168f
        val instrRect = RectF(margin + 16f, instrTop, PAGE_WIDTH - margin - 16f, instrBottom)
        canvas.drawRoundRect(instrRect, 10f, 10f, Paint().apply { color = Color.parseColor("#F1F8E9"); style = Paint.Style.FILL })
        canvas.drawRoundRect(instrRect, 10f, 10f, Paint().apply {
            color = Color.parseColor("#A5D6A7"); style = Paint.Style.STROKE; strokeWidth = 1.5f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(6f, 4f), 0f)
        })
        val instrLines: List<List<Pair<String, Boolean>>> = when (config.taskType) {
            PrepositionTaskType.FIND_WORD -> listOf(
                listOf("Посмотри, где стоит предмет, и " to false, "обведи подходящие слова" to true, "." to false),
                listOf("Слово-подсказка одно." to false)
            )
            PrepositionTaskType.FIND_PICTURE -> listOf(
                listOf("Прочитай текст и " to false, "обведи подходящую картинку" to true, "." to false)
            )
            PrepositionTaskType.DRAW_SELF -> listOf(
                listOf("Прочитай задание и " to false, "нарисуй предмет сам" to true, "." to false)
            )
        }
        val instrCx = PAGE_WIDTH / 2f
        if (instrLines.size == 2) {
            drawRichCentered(canvas, instrLines[0], instrCx, instrTop + 20f, 11f, Color.parseColor("#37474F"), textColor)
            drawRichCentered(canvas, instrLines[1], instrCx, instrTop + 36f, 11f, Color.parseColor("#37474F"), textColor)
        } else {
            drawRichCentered(canvas, instrLines[0], instrCx, instrTop + 28f, 11f, Color.parseColor("#37474F"), textColor)
        }

        val cols = if (tasks.size > 6) 3 else 2
        val rows = (tasks.size + cols - 1) / cols
        val tableTop = 178f
        val availableHeight = PAGE_HEIGHT - tableTop - 60f
        val cellWidth = (PAGE_WIDTH - margin * 2) / cols
        val cellHeight = availableHeight / rows
        val isSmall = cols == 3

        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val numCirclePaint = Paint().apply { color = textColor; style = Paint.Style.FILL }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }

        for (i in tasks.indices) {
            val col = i % cols
            val row = i / cols
            val left = margin + col * cellWidth + 5f
            val top = tableTop + row * cellHeight + 5f
            val right = left + cellWidth - 10f
            val bottom = top + cellHeight - 10f
            val task = tasks[i]
            val globalNum = globalStart + i + 1

            canvas.drawRoundRect(RectF(left, top, right, bottom), 10f, 10f, cardBgPaint)
            canvas.drawRoundRect(RectF(left, top, right, bottom), 10f, 10f, cardBorderPaint)
            canvas.drawCircle(left + 20f, top + 20f, 12f, numCirclePaint)
            canvas.drawText("$globalNum", left + 20f, top + 25f, numPaint)

            val cx = left + (right - left) / 2f

            when (config.taskType) {
                PrepositionTaskType.FIND_WORD -> {
                    val qPaint = Paint().apply { isAntiAlias = true; textSize = if (isSmall) 12f else 16f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
                    val optionTextSize = if (isSmall) 9f else 12f
                    val optionPaint = Paint().apply { isAntiAlias = true; textSize = optionTextSize; color = Color.BLACK; textAlign = Paint.Align.CENTER }
                    val bubblePaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
                    val bubbleBorder = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f }
                    val gap = 6f
                    val boxHeight = if (isSmall) 15f else 20f
                    val availW = right - left - 12f

                    val widths = task.options.map { optionPaint.measureText(it) + 14f }
                    val rowList = mutableListOf<List<Int>>()
                    var rIdx = 0
                    while (rIdx < widths.size) {
                        var rowW = widths[rIdx]; var j = rIdx
                        while (j + 1 < widths.size && rowW + gap + widths[j + 1] <= availW) { j++; rowW += gap + widths[j] }
                        rowList.add((rIdx..j).toList()); rIdx = j + 1
                    }

                    val optionBlockH = rowList.size * (boxHeight + 4f) - 4f
                    val optionTop = bottom - optionBlockH - 8f
                    val questionY = optionTop - 10f

                    val imgTop = top + 22f
                    val imgBottom = questionY - 16f
                    val imgCy = (imgTop + imgBottom) / 2f
                    val maxImg = minOf(imgBottom - imgTop, (right - left) - 16f).coerceAtLeast(30f)
                    drawAssetImage(canvas, context, task.scene.folderName, task.preposition.fileName, cx, imgCy, maxImg, maxImg)

                    canvas.drawText(task.question, cx, questionY, qPaint)

                    var oy = optionTop
                    for (row in rowList) {
                        val rowW = row.sumOf { widths[it].toDouble() }.toFloat() + gap * (row.size - 1)
                        var x = cx - rowW / 2f
                        for (k in row) {
                            val w = widths[k]
                            val rect = RectF(x, oy, x + w, oy + boxHeight)
                            canvas.drawRoundRect(rect, boxHeight / 2f, boxHeight / 2f, bubblePaint)
                            canvas.drawRoundRect(rect, boxHeight / 2f, boxHeight / 2f, bubbleBorder)
                            val textY = oy + boxHeight / 2f - ((optionPaint.descent() + optionPaint.ascent()) / 2f)
                            canvas.drawText(task.options[k], x + w / 2f, textY, optionPaint)
                            x += w + gap
                        }
                        oy += boxHeight + 4f
                    }
                }
                PrepositionTaskType.FIND_PICTURE -> {
                    val qPaint = Paint().apply { isAntiAlias = true; textSize = if (isSmall) 11f else 14f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
                    canvas.drawText(task.correctAnswer.replaceFirstChar { it.uppercase() }, cx, top + 40f, qPaint)
                    val spacing = (right - left - 10f) / 3f
                    val startX = left + 5f + spacing / 2f
                    val choices = listOf(task.preposition) + task.wrongPrepositions
                    val shuffledChoices = choices.shuffled()
                    for (j in 0 until 3) {
                        val x = startX + j * spacing
                        val rectH = if (isSmall) 45f else 60f
                        val rect = RectF(x - (spacing / 2f - 2f), top + 55f, x + (spacing / 2f - 2f), top + 55f + rectH)
                        canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
                        canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f })
                        drawAssetImage(canvas, context, task.scene.folderName, shuffledChoices[j].fileName, x, top + 55f + rectH / 2f, if (isSmall) 40f else 55f, if (isSmall) 40f else 55f)
                    }
                }
                PrepositionTaskType.DRAW_SELF -> {
                    val qPaint = Paint().apply { isAntiAlias = true; textSize = if (isSmall) 11f else 13f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
                    canvas.drawText("Нарисуй ${task.scene.targetName} ${task.correctAnswer}", cx, top + 40f, qPaint)
                    val drawRect = RectF(left + 10f, top + 55f, right - 10f, bottom - 10f)
                    val dashPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f; pathEffect = android.graphics.DashPathEffect(floatArrayOf(5f, 5f), 0f) }
                    canvas.drawRoundRect(drawRect, 8f, 8f, dashPaint)
                }
            }
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 20f, footerPaint)
    }

    private fun drawRichCentered(canvas: Canvas, segments: List<Pair<String, Boolean>>, cx: Float, y: Float, size: Float, normalColor: Int, boldColor: Int) {
        val normal = Paint().apply { isAntiAlias = true; textSize = size; typeface = Typeface.DEFAULT; color = normalColor }
        val bold = Paint().apply { isAntiAlias = true; textSize = size; typeface = Typeface.DEFAULT_BOLD; color = boldColor }
        var total = 0f
        for ((s, b) in segments) total += (if (b) bold else normal).measureText(s)
        var x = cx - total / 2f
        for ((s, b) in segments) {
            val p = if (b) bold else normal
            canvas.drawText(s, x, y, p)
            x += p.measureText(s)
        }
    }

    private fun drawAssetImage(canvas: Canvas, context: Context, folder: String, fileName: String, cx: Float, cy: Float, maxWidth: Float, maxHeight: Float) {
        val assetPath = "prepositions/$folder/$fileName.png"
        var bitmap = bitmapCache[assetPath]
        if (bitmap == null && !bitmapCache.containsKey(assetPath)) {
            bitmap = try { context.assets.open(assetPath).use { BitmapFactory.decodeStream(it) } } catch (e: Exception) { null }
            bitmapCache[assetPath] = bitmap
        }
        if (bitmap != null) {
            val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
            var drawW = maxWidth
            var drawH = maxWidth / ratio
            if (drawH > maxHeight) { drawH = maxHeight; drawW = maxHeight * ratio }
            val rect = RectF(cx - drawW / 2f, cy - drawH / 2f, cx + drawW / 2f, cy + drawH / 2f)
            canvas.drawBitmap(bitmap, null, rect, Paint().apply { isFilterBitmap = true; isAntiAlias = true })
        } else {
            val errorPaint = Paint().apply { color = Color.RED; style = Paint.Style.STROKE; strokeWidth = 2f }
            val rect = RectF(cx - maxWidth / 2f, cy - maxHeight / 2f, cx + maxWidth / 2f, cy + maxHeight / 2f)
            canvas.drawRect(rect, errorPaint)
            val textPaint = Paint().apply { color = Color.RED; textSize = 8f; textAlign = Paint.Align.CENTER }
            canvas.drawText("Нет картинки:", cx, cy - 5f, textPaint)
            canvas.drawText("$folder/$fileName", cx, cy + 5f, textPaint)
        }
    }

    private fun drawAnswersPage(canvas: Canvas, tasks: List<PrepositionTask>, startIdx: Int) {
        val textColor = Color.parseColor("#33691E")
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 30f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответы", PAGE_WIDTH / 2f, 90f, titlePaint)
        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("верные слова", PAGE_WIDTH / 2f, 110f, subPaint)

        val ansPaint = Paint().apply { isAntiAlias = true; textSize = 13f; color = textColor; typeface = Typeface.DEFAULT_BOLD }
        val colW = (PAGE_WIDTH - 80f) / 2f
        val rowH = 24f
        val startY = 150f
        val perCol = (tasks.size + 1) / 2
        for ((k, task) in tasks.withIndex()) {
            val globalNum = startIdx + k + 1
            val col = if (k < perCol) 0 else 1
            val rowInCol = if (k < perCol) k else k - perCol
            val x = 40f + col * colW
            val y = startY + rowInCol * rowH
            canvas.drawText("$globalNum.  ${task.correctAnswer}", x, y, ansPaint)
        }
    }
}
