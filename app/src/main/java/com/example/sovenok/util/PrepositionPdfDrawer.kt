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
import kotlin.random.Random

object PrepositionPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f
    private const val ANSWERS_PER_PAGE_DEFAULT = 56
    private const val ANSWERS_PER_PAGE_DRAW = 18
    private const val ANSWERS_PER_PAGE_CONNECT = 36

    private val bitmapCache = mutableMapOf<String, Bitmap?>()
    fun clearCache() { bitmapCache.clear() }

    private fun answersPerPage(config: PrepositionConfig) = when (config.taskType) {
        PrepositionTaskType.DRAW_SELF -> ANSWERS_PER_PAGE_DRAW
        PrepositionTaskType.CONNECT -> ANSWERS_PER_PAGE_CONNECT
        else -> ANSWERS_PER_PAGE_DEFAULT
    }

    private fun lineOrder(n: Int, pageNum: Int): List<Int> =
        (0 until n).shuffled(Random(pageNum * 7919L + n * 131L + 17L))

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
            val cap = answersPerPage(config)
            for (chunk in tasks.chunked(cap)) {
                val startIdx = tasks.indexOf(chunk.first())
                val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
                val ansCanvas = Canvas(ansBmp)
                ansCanvas.drawColor(Color.WHITE)
                drawAnswersPage(ansCanvas, chunk, startIdx, config, context)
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
            val cap = answersPerPage(config)
            for (chunk in tasks.chunked(cap)) {
                val startIdx = tasks.indexOf(chunk.first())
                val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val ansPage = document.startPage(ansPageInfo)
                ansPage.canvas.drawColor(Color.WHITE)
                drawAnswersPage(ansPage.canvas, chunk, startIdx, config, context)
                document.finishPage(ansPage)
            }
        }
    }

    private fun shuffledChoices(task: PrepositionTask, num: Int): List<PrepositionEnum> {
        val seed = task.preposition.ordinal * 100000L + task.scene.ordinal * 1000L + num
        return (listOf(task.preposition) + task.wrongPrepositions).shuffled(Random(seed))
    }

    private fun correctLetter(task: PrepositionTask, num: Int): Char {
        val idx = shuffledChoices(task, num).indexOf(task.preposition)
        return 'А' + idx
    }

    private fun drawMainPage(
        canvas: Canvas, config: PrepositionConfig, tasks: List<PrepositionTask>,
        globalStart: Int, context: Context, pageNum: Int
    ) {
        val margin = 40f
        val textColor = Color.parseColor("#33691E")
        val isPicture = config.taskType == PrepositionTaskType.FIND_PICTURE
        val isDraw = config.taskType == PrepositionTaskType.DRAW_SELF
        val isConnect = config.taskType == PrepositionTaskType.CONNECT

        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        canvas.drawText("Имя:", margin, 40f, headerPaint)
        canvas.drawLine(margin + 30f, 42f, margin + 150f, 42f, linePaint)
        canvas.drawText("Дата:", PAGE_WIDTH - 140f, 40f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - 100f, 42f, PAGE_WIDTH - margin, 42f, linePaint)

        if (isPicture || isDraw || isConnect) {
            val chipText = when {
                isDraw -> "Нарисуй сам"
                isConnect -> "Соедини"
                else -> "Найди картинку"
            }
            val chipFill = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
            val chipBorder = Paint().apply { color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1f }
            val chipW = headerPaint.measureText(chipText) + 24f
            canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, chipFill)
            canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, chipBorder)
            canvas.drawText(chipText, PAGE_WIDTH / 2f, 39f, Paint(headerPaint).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD; color = Color.BLACK })
        }

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Предлоги в картинках", PAGE_WIDTH / 2f, 90f, titlePaint)

        val subPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        val subText = when (config.taskType) {
            PrepositionTaskType.FIND_WORD -> "посмотри на картинку и обведи верные слова"
            PrepositionTaskType.FIND_PICTURE -> "прочитай (или послушай) и обведи нужную картинку"
            PrepositionTaskType.DRAW_SELF -> "дорисуй предмет туда, куда просят"
            PrepositionTaskType.CONNECT -> "соедини картинку с подходящей строчкой"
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
                listOf("Над каждым рядом написано, где предмет. " to false, "Обведи ту картинку" to true, "," to false),
                listOf("которая подходит." to false)
            )
            PrepositionTaskType.DRAW_SELF -> listOf(
                listOf("Прочитай задание и " to false, "нарисуй предмет" to true, " там, где сказано." to false),
                listOf("Получится своя картинка." to false)
            )
            PrepositionTaskType.CONNECT -> listOf(
                listOf("Слева картинки, справа строчки. " to false, "Соедини линией" to true, " картинку и то," to false),
                listOf("что про неё написано." to false)
            )
        }
        val instrCx = PAGE_WIDTH / 2f
        if (instrLines.size == 2) {
            drawRichCentered(canvas, instrLines[0], instrCx, instrTop + 20f, 11f, Color.parseColor("#37474F"), textColor)
            drawRichCentered(canvas, instrLines[1], instrCx, instrTop + 36f, 11f, Color.parseColor("#37474F"), textColor)
        } else {
            drawRichCentered(canvas, instrLines[0], instrCx, instrTop + 28f, 11f, Color.parseColor("#37474F"), textColor)
        }

        val cols = when {
            isPicture -> 1
            isDraw || isConnect -> 2
            else -> if (tasks.size > 6) 3 else 2
        }
        val rows = (tasks.size + cols - 1) / cols
        val tableTop = 178f
        val availableHeight = PAGE_HEIGHT - tableTop - 60f
        val cellWidth = (PAGE_WIDTH - margin * 2) / cols
        val rawCellHeight = availableHeight / rows
        val cellHeight = if (isConnect) minOf(rawCellHeight, 130f) else rawCellHeight
        val gridTotalH = rows * cellHeight
        val gridOffsetY = if (isConnect) (availableHeight - gridTotalH) / 2f else 0f
        val isSmall = cols == 3

        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val numCirclePaint = Paint().apply { color = textColor; style = Paint.Style.FILL }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val dotPaint = Paint().apply { color = Color.parseColor("#43A047"); style = Paint.Style.FILL }

        if (isConnect) {
            val order = lineOrder(tasks.size, pageNum)
            val halfW = (PAGE_WIDTH - margin * 2 - 16f) / 2f
            for (i in tasks.indices) {
                val row = i / 2
                val col = i % 2
                val top = tableTop + gridOffsetY + row * cellHeight + 4f
                val bottom = top + cellHeight - 8f
                val cy = (top + bottom) / 2f

                if (col == 0) {
                    val left = margin + 5f
                    val right = left + halfW
                    canvas.drawRoundRect(RectF(left, top, right, bottom), 10f, 10f, cardBgPaint)
                    canvas.drawRoundRect(RectF(left, top, right, bottom), 10f, 10f, cardBorderPaint)
                    canvas.drawCircle(left + 20f, top + 20f, 12f, numCirclePaint)
                    canvas.drawText("${globalStart + i + 1}", left + 20f, top + 25f, numPaint)
                    val imgCy = (top + 34f + bottom) / 2f
                    val maxImg = minOf(halfW - 30f, bottom - top - 44f).coerceAtLeast(30f)
                    drawAssetImage(canvas, context, tasks[i].scene.folderName, tasks[i].preposition.fileName, left + halfW / 2f, imgCy, maxImg, maxImg)
                    canvas.drawCircle(right - 14f, cy, 6f, dotPaint)
                } else {
                    val rLeft = margin + halfW + 16f
                    val rRight = PAGE_WIDTH - margin - 5f
                    canvas.drawRoundRect(RectF(rLeft, top, rRight, bottom), 10f, 10f, cardBgPaint)
                    canvas.drawRoundRect(RectF(rLeft, top, rRight, bottom), 10f, 10f, cardBorderPaint)
                    canvas.drawCircle(rLeft + 14f, cy, 6f, dotPaint)
                    val txt = tasks[order[i]].correctAnswer.replaceFirstChar { it.uppercase() }
                    val textPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = Color.parseColor("#37474F"); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.LEFT }
                    canvas.drawText(txt, rLeft + 36f, cy + 6f, textPaint)
                }
            }
            val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
            canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 20f, footerPaint)
            return
        }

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
                    for (r in rowList) {
                        val rw = r.sumOf { widths[it].toDouble() }.toFloat() + gap * (r.size - 1)
                        var x = cx - rw / 2f
                        for (k in r) {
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
                    val headPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = Color.parseColor("#37474F"); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
                    canvas.drawText(task.correctAnswer.replaceFirstChar { it.uppercase() }, cx, top + 30f, headPaint)

                    val choices = shuffledChoices(task, globalNum)
                    val tilesTop = top + 42f
                    val tilesBottom = bottom - 10f
                    val tileH = tilesBottom - tilesTop
                    val gap = 8f
                    val tileW = (right - left - 16f - gap * 2f) / 3f
                    val letters = listOf('А', 'Б', 'В')
                    val letterPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.RIGHT }

                    for (j in 0 until 3) {
                        val tx = left + 8f + j * (tileW + gap)
                        val tileRect = RectF(tx, tilesTop, tx + tileW, tilesBottom)
                        canvas.drawRoundRect(tileRect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
                        canvas.drawRoundRect(tileRect, 8f, 8f, Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f })
                        val imgCy = (tilesTop + tilesBottom) / 2f
                        val maxImg = minOf(tileH - 14f, tileW - 14f).coerceAtLeast(20f)
                        drawAssetImage(canvas, context, task.scene.folderName, choices[j].fileName, tx + tileW / 2f, imgCy, maxImg, maxImg)
                        canvas.drawText(letters[j].toString(), tx + tileW - 4f, tilesBottom - 4f, letterPaint)
                    }
                }
                PrepositionTaskType.DRAW_SELF -> {
                    val headPaint = Paint().apply { isAntiAlias = true; textSize = 13f; color = Color.parseColor("#37474F"); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.LEFT }
                    val headText = "Нарисуй ${task.scene.targetName} ${task.correctAnswer}"
                    val headX = left + 38f
                    val headMaxW = right - 10f - headX
                    val lastBaseline = drawHeadingLeft(canvas, headText, headX, top + 25f, headPaint, headMaxW)

                    val zoneTop = (lastBaseline + 14f).coerceAtLeast(top + 42f)
                    val zoneBottom = bottom - 8f
                    val zoneRect = RectF(left + 10f, zoneTop, right - 10f, zoneBottom)
                    val dashPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f; pathEffect = android.graphics.DashPathEffect(floatArrayOf(5f, 5f), 0f) }
                    canvas.drawRoundRect(zoneRect, 8f, 8f, dashPaint)

                    val zoneH = zoneBottom - zoneTop
                    val imgW = (right - left) - 30f
                    val baseMaxH: Float
                    val imgCy: Float
                    when (task.preposition) {
                        PrepositionEnum.POD -> { baseMaxH = zoneH * 0.55f; imgCy = zoneTop + baseMaxH / 2f + 4f }
                        PrepositionEnum.NAD, PrepositionEnum.NA -> { baseMaxH = zoneH * 0.55f; imgCy = zoneBottom - baseMaxH / 2f - 4f }
                        else -> { baseMaxH = zoneH - 16f; imgCy = (zoneTop + zoneBottom) / 2f }
                    }
                    val maxImg = minOf(imgW, baseMaxH).coerceAtLeast(40f)
                    drawBaseImage(canvas, context, task.scene.baseFile, cx, imgCy, maxImg, maxImg)
                }
                else -> {}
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

    private fun drawHeadingLeft(canvas: Canvas, text: String, x: Float, y: Float, paint: Paint, maxW: Float): Float {
        if (paint.measureText(text) <= maxW) {
            canvas.drawText(text, x, y, paint)
            return y
        }
        val words = text.split(" ").filter { it.isNotBlank() }
        val lines = mutableListOf<String>()
        val cur = StringBuilder()
        for (w in words) {
            val add = if (cur.isEmpty()) w else " $w"
            if (paint.measureText(cur.toString() + add) <= maxW || cur.isEmpty()) cur.append(add)
            else { lines.add(cur.toString()); cur.clear(); cur.append(w) }
        }
        if (cur.isNotEmpty()) lines.add(cur.toString())
        val take = lines.take(2)
        var by = y
        for (l in take) { canvas.drawText(l, x, by, paint); by += 14f }
        return by - 14f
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

    private fun drawBaseImage(canvas: Canvas, context: Context, baseFile: String, cx: Float, cy: Float, maxWidth: Float, maxHeight: Float) {
        val assetPath = "prepositions/$baseFile.png"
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
        }
    }

    private fun drawAnswersPage(canvas: Canvas, tasks: List<PrepositionTask>, startIdx: Int, config: PrepositionConfig, context: Context) {
        val textColor = Color.parseColor("#33691E")
        val isPicture = config.taskType == PrepositionTaskType.FIND_PICTURE
        val isDraw = config.taskType == PrepositionTaskType.DRAW_SELF
        val isConnect = config.taskType == PrepositionTaskType.CONNECT

        if (isPicture || isDraw || isConnect) {
            val pillBorder = Paint().apply { color = Color.parseColor("#C8A97A"); style = Paint.Style.STROKE; strokeWidth = 1f }
            val pillFill = Paint().apply { color = Color.parseColor("#F1F8E9"); style = Paint.Style.FILL }
            val chipFill = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
            val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD }
            canvas.drawRoundRect(RectF(40f, 25f, 110f, 45f), 8f, 8f, pillFill)
            canvas.drawRoundRect(RectF(40f, 25f, 110f, 45f), 8f, 8f, pillBorder)
            canvas.drawText("Ответы", 75f, 39f, Paint(headerPaint).apply { textAlign = Paint.Align.CENTER })
            canvas.drawRoundRect(RectF(PAGE_WIDTH - 130f, 25f, PAGE_WIDTH - 40f, 45f), 8f, 8f, chipFill)
            canvas.drawRoundRect(RectF(PAGE_WIDTH - 130f, 25f, PAGE_WIDTH - 40f, 45f), 8f, 8f, pillBorder)
            canvas.drawText("для родителя", PAGE_WIDTH - 85f, 39f, Paint(headerPaint).apply { textAlign = Paint.Align.CENTER })
        }

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 30f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответы", PAGE_WIDTH / 2f, 90f, titlePaint)
        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        val subText = when {
            isDraw -> "как могло получиться"
            isConnect -> "какая строчка к какой картинке"
            isPicture -> "буква верной картинки"
            else -> "верные слова"
        }
        canvas.drawText(subText, PAGE_WIDTH / 2f, 112f, subPaint)

        if (isDraw) {
            val ansPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.parseColor("#37474F"); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
            val cols = 3
            val rows = (tasks.size + cols - 1) / cols
            val startY = 140f
            val cellW = (PAGE_WIDTH - 80f) / cols
            val fullH = (PAGE_HEIGHT - startY - 40f) / rows
            val cellH = minOf(130f, fullH)
            for ((k, task) in tasks.withIndex()) {
                val globalNum = startIdx + k + 1
                val col = k % cols
                val row = k / cols
                val cx = 40f + col * cellW + cellW / 2f
                val cellTop = startY + row * cellH
                val imgCy = cellTop + cellH * 0.42f
                val maxImg = minOf(cellW - 20f, cellH * 0.55f).coerceAtMost(50f)
                drawAssetImage(canvas, context, task.scene.folderName, task.preposition.fileName, cx, imgCy, maxImg, maxImg)
                canvas.drawText("$globalNum. ${task.scene.targetName} ${task.correctAnswer}", cx, cellTop + cellH - 6f, ansPaint)
            }
        } else if (isConnect) {
            val ansPaint = Paint().apply { isAntiAlias = true; textSize = 13f; color = textColor; typeface = Typeface.DEFAULT_BOLD }
            val colW = (PAGE_WIDTH - 80f) / 2f
            val rowH = 26f
            val startY = 150f
            val perCol = (tasks.size + 1) / 2
            val tc = config.tasksCount
            for ((k, _) in tasks.withIndex()) {
                val globalNum = startIdx + k + 1
                val taskPage = globalNum / tc 
                val posInPage = (globalNum - 1) % tc 
                val tasksOnThisPage = if (taskPage == (config.pagesCount * config.tasksCount - 1) / tc) {
                    val totalTasks = config.pagesCount * config.tasksCount
                    val remaining = totalTasks - taskPage * tc
                    minOf(tc, remaining)
                } else tc
                val order = lineOrder(tasksOnThisPage, taskPage + 1)
                val picInPage = if (posInPage < order.size) order[posInPage] + 1 else posInPage + 1

                val col = if (k < perCol) 0 else 1
                val rowInCol = if (k < perCol) k else k - perCol
                val x = 40f + col * colW
                val y = startY + rowInCol * rowH
                canvas.drawText("строчка $globalNum → картинка $picInPage", x, y, ansPaint)
            }
        } else {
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
                val body = if (isPicture) correctLetter(task, globalNum).toString() else task.correctAnswer
                canvas.drawText("$globalNum.  $body", x, y, ansPaint)
            }
        }
    }
}
