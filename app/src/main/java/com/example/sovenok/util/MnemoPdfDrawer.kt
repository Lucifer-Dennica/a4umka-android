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

object MnemoPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val bgColor = Color.WHITE
    private val cardColor = Color.WHITE
    private val borderColor = Color.parseColor("#D4D4C8")
    private val dashedColor = Color.parseColor("#7A8A6A")
    private val textColor = Color.parseColor("#333333")
    private val numBgColor = Color.parseColor("#4A7A40")
    private val highlightColor = Color.parseColor("#D84315")
    private val titleColor = Color.parseColor("#2E5C8A")
    private val grayColor = Color.GRAY
    private val answerLineColor = Color.parseColor("#E0E0E0")

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    fun generatePreview(config: MnemoConfig, context: Context): List<Bitmap> {
        return renderPages(config, context)
    }

    fun drawDocument(document: PdfDocument, config: MnemoConfig, context: Context) {
        var pageNum = 1
        val resolver = resolveText(config)

        when (config.mode) {
            MnemoMode.READY_TABLE -> {
                if (config.multiSelectMode && config.selectedTextIds.isNotEmpty()) {
                    config.selectedTextIds.forEach { id ->
                        MnemoData.getTextById(id)?.let { text ->
                            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                            val page = document.startPage(pageInfo)
                            page.canvas.drawColor(Color.WHITE)
                            drawReadyTable(page.canvas, text, config.showText, context)
                            document.finishPage(page)
                        }
                    }
                } else {
                    resolver?.let { text ->
                        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                        val page = document.startPage(pageInfo)
                        page.canvas.drawColor(Color.WHITE)
                        drawReadyTable(page.canvas, text, config.showText, context)
                        document.finishPage(page)
                    }
                }
            }
            MnemoMode.DRAW_YOURSELF -> {
                if (config.multiSelectMode && config.selectedTextIds.isNotEmpty()) {
                    config.selectedTextIds.forEach { id ->
                        MnemoData.getTextById(id)?.let { text ->
                            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                            val page = document.startPage(pageInfo)
                            page.canvas.drawColor(Color.WHITE)
                            drawDrawYourself(page.canvas, text, config.showText, context)
                            document.finishPage(page)
                        }
                    }
                } else {
                    resolver?.let { text ->
                        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                        val page = document.startPage(pageInfo)
                        page.canvas.drawColor(Color.WHITE)
                        drawDrawYourself(page.canvas, text, config.showText, context)
                        document.finishPage(page)
                    }
                }
            }
            MnemoMode.DESCRIPTIVE_STORY -> {
                val schemes = resolveSchemes(config)
                schemes.chunked(2).forEach { pair ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                    val page = document.startPage(pageInfo)
                    page.canvas.drawColor(Color.WHITE)
                    drawDescriptivePair(page.canvas, pair)
                    document.finishPage(page)
                }
            }
        }
    }

    private fun renderPages(config: MnemoConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val resolver = resolveText(config)

        when (config.mode) {
            MnemoMode.READY_TABLE -> {
                if (config.multiSelectMode && config.selectedTextIds.isNotEmpty()) {
                    config.selectedTextIds.forEach { id ->
                        MnemoData.getTextById(id)?.let { text ->
                            val bmp = newBitmap()
                            val canvas = android.graphics.Canvas(bmp)
                            drawReadyTable(canvas, text, config.showText, context)
                            pages.add(bmp)
                        }
                    }
                } else {
                    resolver?.let { t ->
                        val bmp = newBitmap()
                        val canvas = android.graphics.Canvas(bmp)
                        drawReadyTable(canvas, t, config.showText, context)
                        pages.add(bmp)
                    }
                }
            }
            MnemoMode.DRAW_YOURSELF -> {
                if (config.multiSelectMode && config.selectedTextIds.isNotEmpty()) {
                    config.selectedTextIds.forEach { id ->
                        MnemoData.getTextById(id)?.let { text ->
                            val bmp = newBitmap()
                            val canvas = android.graphics.Canvas(bmp)
                            drawDrawYourself(canvas, text, config.showText, context)
                            pages.add(bmp)
                        }
                    }
                } else {
                    resolver?.let { t ->
                        val bmp = newBitmap()
                        val canvas = android.graphics.Canvas(bmp)
                        drawDrawYourself(canvas, t, config.showText, context)
                        pages.add(bmp)
                    }
                }
            }
            MnemoMode.DESCRIPTIVE_STORY -> {
                val schemes = resolveSchemes(config)
                schemes.chunked(2).forEach { pair ->
                    val bmp = newBitmap()
                    val canvas = android.graphics.Canvas(bmp)
                    drawDescriptivePair(canvas, pair)
                    pages.add(bmp)
                }
            }
        }
        return pages
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(bmp)
        c.drawColor(Color.WHITE)
        return bmp
    }

    private fun resolveText(config: MnemoConfig): MnemoText? {
        config.selectedText?.let { return it }
        return MnemoData.getRandomText(config.theme)
    }

    private fun resolveSchemes(config: MnemoConfig): List<DescriptiveScheme> {
        if (config.multiSelectSchemes && config.selectedSchemeIds.isNotEmpty()) {
            return config.selectedSchemeIds.mapNotNull { id -> MnemoData.getSchemeById(id) }
        }
        val chosen = mutableListOf<DescriptiveScheme>()
        config.selectedSchemeId?.let { id -> MnemoData.getSchemeById(id)?.let { chosen.add(it) } }
        config.selectedSchemeId2?.let { id ->
            if (id != config.selectedSchemeId) MnemoData.getSchemeById(id)?.let { chosen.add(it) }
        }
        if (chosen.isNotEmpty()) return chosen
        val needed = (config.descriptiveSheetsCount.coerceIn(1, 5)) * 2
        val fromCategory = MnemoData.getSchemesByCategory(config.descriptiveCategory)
        val random = kotlin.random.Random(config.randomSeed)
        return if (fromCategory.size >= needed) {
            fromCategory.shuffled(random).take(needed)
        } else {
            fromCategory
        }
    }

    // ===== Готовая мнемотаблица =====
    private fun drawReadyTable(canvas: android.graphics.Canvas, text: MnemoText, showText: Boolean, context: Context) {
        val margin = 40f
        drawHeader(canvas, margin, text)

        val usableWidth = PAGE_WIDTH - margin * 2
        val cols = when (text.cellsCount) { 4 -> 2; 6 -> 3; 9 -> 3; else -> 3 }
        val rows = (text.cellsCount + cols - 1) / cols
        val gap = 12f
        val gridTop = 145f
        val bottomMargin = 30f

        val textCardH = if (showText) textCardHeight(text, usableWidth) else 0f
        val textGap = if (showText) 14f else 0f

        val availableHeight = PAGE_HEIGHT - gridTop - bottomMargin - textCardH - textGap
        val cellW = (usableWidth - gap * (cols - 1)) / cols
        val cellH = (availableHeight - gap * (rows - 1)) / rows
        val gridHeight = rows * cellH + (rows - 1) * gap

        val instrPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = grayColor; typeface = sans; textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Посмотри на картинки по порядку и расскажи ${typeToWord(text.type).lowercase()}",
            PAGE_WIDTH / 2f, gridTop - 10f, instrPaint
        )

        val cardBg = Paint().apply { color = cardColor; style = Paint.Style.FILL }
        val cardBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val numBg = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numText = Paint().apply { isAntiAlias = true; textSize = 13f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val emojiPaint = Paint().apply { textSize = minOf(cellW, cellH) * 0.45f; textAlign = Paint.Align.CENTER }

        for (i in text.lines.indices) {
            val line = text.lines[i]
            val col = i % cols
            val row = i / cols
            val left = margin + col * (cellW + gap)
            val top = gridTop + row * (cellH + gap)
            val rect = RectF(left, top, left + cellW, top + cellH)

            canvas.drawRoundRect(rect, 14f, 14f, cardBg)
            canvas.drawRoundRect(rect, 14f, 14f, cardBorder)

            canvas.drawCircle(left + 18f, top + 18f, 12f, numBg)
            canvas.drawText("${i + 1}", left + 18f, top + 23f, numText)

            drawCellContent(canvas, text.id, i, line.emoji, left, top, cellW, cellH, emojiPaint, context)
        }

        if (showText) {
            val textTop = gridTop + gridHeight + textGap
            drawTextCard(canvas, text, margin, textTop, usableWidth, textCardH)
        }
    }

    // ===== Нарисуй сам =====
    private fun drawDrawYourself(canvas: android.graphics.Canvas, text: MnemoText, showText: Boolean, context: Context) {
        val margin = 40f
        drawHeader(canvas, margin, text)

        val usableWidth = PAGE_WIDTH - margin * 2
        val cols = when (text.cellsCount) { 4 -> 2; 6 -> 3; 9 -> 3; else -> 3 }
        val rows = (text.cellsCount + cols - 1) / cols
        val gap = 12f
        val gridTop = 145f
        val bottomMargin = 30f

        val textCardH = if (showText) textCardHeight(text, usableWidth) else 0f
        val textGap = if (showText) 14f else 0f

        val availableHeight = PAGE_HEIGHT - gridTop - bottomMargin - textCardH - textGap
        val cellW = (usableWidth - gap * (cols - 1)) / cols
        val cellH = (availableHeight - gap * (rows - 1)) / rows
        val gridHeight = rows * cellH + (rows - 1) * gap

        val instrPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = grayColor; typeface = sans; textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Нарисуй в каждой клеточке свою картинку-подсказку к строчке",
            PAGE_WIDTH / 2f, gridTop - 10f, instrPaint
        )

        val cardBg = Paint().apply { color = cardColor; style = Paint.Style.FILL }
        val dashedBorder = Paint().apply {
            color = dashedColor; style = Paint.Style.STROKE; strokeWidth = 1.5f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(6f, 4f), 0f)
        }
        val numBg = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numText = Paint().apply { isAntiAlias = true; textSize = 13f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val emojiPaint = Paint().apply { textSize = minOf(cellW, cellH) * 0.45f; textAlign = Paint.Align.CENTER }

        for (i in text.lines.indices) {
            val col = i % cols
            val row = i / cols
            val left = margin + col * (cellW + gap)
            val top = gridTop + row * (cellH + gap)
            val rect = RectF(left, top, left + cellW, top + cellH)

            canvas.drawRoundRect(rect, 12f, 12f, cardBg)
            canvas.drawRoundRect(rect, 12f, 12f, dashedBorder)

            canvas.drawCircle(left + 18f, top + 18f, 12f, numBg)
            canvas.drawText("${i + 1}", left + 18f, top + 23f, numText)

            drawCellContent(canvas, text.id, i, "", left, top, cellW, cellH, emojiPaint, context)
        }

        if (showText) {
            val textTop = gridTop + gridHeight + textGap
            drawTextCard(canvas, text, margin, textTop, usableWidth, textCardH)
        }
    }

    // ===== Рисование содержимого клетки (картинка или эмодзи) =====
    private fun drawCellContent(
        canvas: android.graphics.Canvas,
        textId: String,
        lineIndex: Int,
        emoji: String,
        left: Float, top: Float, cellW: Float, cellH: Float,
        emojiPaint: Paint,
        context: Context
    ) {
        val v = CustomImagesRepository.getValue(context, textId, lineIndex)
        if (v == "") return // скрыто — пустая клетка
        if (v != null) {
            val bmp = CustomImagesRepository.loadBitmap(context, v)
            if (bmp != null) {
                val pad = 10f
                val boxW = cellW - pad * 2f
                val boxH = cellH - pad * 2f
                val scale = minOf(boxW / bmp.width, boxH / bmp.height)
                val w = bmp.width * scale
                val h = bmp.height * scale
                val dx = left + (cellW - w) / 2f
                val dy = top + (cellH - h) / 2f
                val src = android.graphics.Rect(0, 0, bmp.width, bmp.height)
                val dst = RectF(dx, dy, dx + w, dy + h)
                canvas.drawBitmap(bmp, src, dst, Paint().apply { isFilterBitmap = true; isAntiAlias = true })
                bmp.recycle()
                return
            }
        }
        if (emoji.isNotEmpty()) {
            val cx = left + cellW / 2f
            val cy = top + cellH / 2f + emojiPaint.textSize / 3f
            canvas.drawText(emoji, cx, cy, emojiPaint)
        }
    }

    // ===== Word wrap helpers =====
    private fun wrapText(s: String, paint: Paint, maxWidth: Float): List<String> {
        val words = s.split(" ")
        val res = mutableListOf<String>()
        var cur = ""
        for (w in words) {
            val test = if (cur.isEmpty()) w else "$cur $w"
            if (paint.measureText(test) <= maxWidth || cur.isEmpty()) cur = test
            else { res.add(cur); cur = w }
        }
        if (cur.isNotEmpty()) res.add(cur)
        return res
    }

    private fun textCardHeight(text: MnemoText, width: Float): Float {
        val colW = (width - 20f - 12f) / 2f
        val paint = Paint().apply { isAntiAlias = true; textSize = 12.5f; typeface = sans }
        val rowsInCol = (text.lines.size + 1) / 2
        var c0 = 0; var c1 = 0
        for (i in text.lines.indices) {
            val n = wrapText(text.lines[i].text, paint, colW - 22f).size
            if (i < rowsInCol) c0 += n else c1 += n
        }
        return 14f + maxOf(c0, c1) * 22f + 12f
    }

    private fun drawTextCard(canvas: android.graphics.Canvas, text: MnemoText, left: Float, top: Float, width: Float, height: Float) {
        val bg = Paint().apply { color = cardColor; style = Paint.Style.FILL }
        val border = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        canvas.drawRoundRect(RectF(left, top, left + width, top + height), 12f, 12f, bg)
        canvas.drawRoundRect(RectF(left, top, left + width, top + height), 12f, 12f, border)

        val lines = text.lines
        val rowsInCol = (lines.size + 1) / 2
        val colW = (width - 20f - 12f) / 2f
        val lineH = 22f
        val numBg = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numText = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val lineText = Paint().apply { isAntiAlias = true; textSize = 12.5f; color = textColor; typeface = sans }

        var y0 = top + 28f
        var y1 = top + 28f
        for (i in lines.indices) {
            val col = if (i < rowsInCol) 0 else 1
            val x = left + 10f + col * (colW + 12f)
            val y = if (col == 0) y0 else y1
            val wrapped = wrapText(lines[i].text, lineText, colW - 22f)
            canvas.drawCircle(x + 8f, y - 4f, 8f, numBg)
            canvas.drawText("${i + 1}", x + 8f, y - 1f, numText)
            wrapped.forEachIndexed { wi, w -> canvas.drawText(w, x + 22f, y + wi * lineH, lineText) }
            if (col == 0) y0 += wrapped.size * lineH else y1 += wrapped.size * lineH
        }
    }

    // ===== Описательный рассказ =====
    private fun drawDescriptivePair(canvas: android.graphics.Canvas, schemes: List<DescriptiveScheme>) {
        val margin = 40f
        val usableWidth = PAGE_WIDTH - margin * 2
        val gap = 16f
        val blockHeight = (PAGE_HEIGHT - margin * 2 - gap) / 2

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 24f; color = titleColor; typeface = cursive
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Расскажи по схеме", PAGE_WIDTH / 2f, 40f, titlePaint)
        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Расскажи о предмете по плану — отвечай полным предложением", PAGE_WIDTH / 2f, 56f, subPaint)

        val topStart = 75f
        schemes.forEachIndexed { index, scheme ->
            val top = topStart + index * (blockHeight + gap)
            drawDescriptiveBlock(canvas, scheme, margin, top, usableWidth, blockHeight)
        }
    }

    private fun drawDescriptiveBlock(
        canvas: android.graphics.Canvas,
        scheme: DescriptiveScheme,
        x: Float, y: Float, width: Float, height: Float
    ) {
        val cardBg = Paint().apply { color = cardColor; style = Paint.Style.FILL }
        val cardBorder = Paint().apply {
            color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.5f
        }
        val rect = RectF(x, y, x + width, y + height)
        canvas.drawRoundRect(rect, 12f, 12f, cardBg)
        canvas.drawRoundRect(rect, 12f, 12f, cardBorder)

        val emojiColWidth = 120f
        val emojiCx = x + emojiColWidth / 2f
        val emojiCy = y + height / 2f - 18f

        val emojiPaint = Paint().apply {
            textSize = 80f; textAlign = Paint.Align.CENTER
        }
        canvas.drawText(scheme.emoji, emojiCx, emojiCy + emojiPaint.textSize / 3f, emojiPaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 13f; color = Color.WHITE; typeface = sansBold
            textAlign = Paint.Align.CENTER
        }
        val titleBgPaint = Paint().apply {
            color = numBgColor; style = Paint.Style.FILL
        }

        val maxTitleW = emojiColWidth - 10f
        val words = scheme.title.split(" ")
        val titleLines = mutableListOf<String>()
        if (words.size == 1 || titlePaint.measureText(scheme.title) <= maxTitleW - 16f) {
            titleLines.add(scheme.title)
        } else {
            var cur = ""
            for (w in words) {
                val test = if (cur.isEmpty()) w else "$cur $w"
                if (titlePaint.measureText(test) <= maxTitleW - 16f || cur.isEmpty()) cur = test
                else { titleLines.add(cur); cur = w }
            }
            if (cur.isNotEmpty()) titleLines.add(cur)
        }

        val lineH = 16f
        val titleW = minOf(titleLines.maxOf { titlePaint.measureText(it) } + 24f, emojiColWidth - 4f)
        val titleBlockH = if (titleLines.size == 1) 22f else titleLines.size * lineH + 10f
        val titleTop = y + height - titleBlockH - 12f
        val titleRect = RectF(emojiCx - titleW / 2f, titleTop, emojiCx + titleW / 2f, titleTop + titleBlockH)
        canvas.drawRoundRect(titleRect, 10f, 10f, titleBgPaint)
        titleLines.forEachIndexed { li, l ->
            val ty = if (titleLines.size == 1) titleTop + titleBlockH / 2f + 5f else titleTop + 14f + li * lineH
            canvas.drawText(l, emojiCx, ty, titlePaint)
        }

        val textLeft = x + emojiColWidth + 4f
        val textWidth = width - emojiColWidth - 14f
        val qCols = 3
        val qRows = 2
        val qGapX = 6f
        val qGapY = 6f
        val qCellW = (textWidth - qGapX * (qCols - 1)) / qCols
        val qCellH = (height - 16f - qGapY * (qRows - 1)) / qRows

        val plan = MnemoData.getQuestionsForCategory(scheme.category)
        val questionIcons = plan.icons
        val questions = plan.questions

        val qCardBg = Paint().apply {
            color = Color.parseColor("#FAFAF5"); style = Paint.Style.FILL
        }
        val qCardBorder = Paint().apply {
            color = Color.parseColor("#D0D0C8"); style = Paint.Style.STROKE; strokeWidth = 1f
        }
        val iconPaint = Paint().apply {
            textSize = 56f; textAlign = Paint.Align.CENTER
        }
        val numBg = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numText = Paint().apply {
            isAntiAlias = true; textSize = 10f; color = Color.WHITE
            typeface = sansBold; textAlign = Paint.Align.CENTER
        }
        val questionPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold
            textAlign = Paint.Align.CENTER
        }
        val answerLine = Paint().apply {
            color = answerLineColor; strokeWidth = 1f
        }

        for (i in 0 until 6) {
            val col = i % qCols
            val row = i / qCols
            val cellX = textLeft + col * (qCellW + qGapX)
            val cellY = y + 8f + row * (qCellH + qGapY)

            val qRect = RectF(cellX, cellY, cellX + qCellW, cellY + qCellH)
            canvas.drawRoundRect(qRect, 8f, 8f, qCardBg)
            canvas.drawRoundRect(qRect, 8f, 8f, qCardBorder)

            val centerX = cellX + qCellW / 2f
            val centerY = cellY + qCellH / 2f

            val iconY = centerY + iconPaint.textSize / 3f
            canvas.drawText(questionIcons[i], centerX, iconY, iconPaint)

            val nCx = cellX + 12f
            val nCy = cellY + 14f
            canvas.drawCircle(nCx, nCy, 7f, numBg)
            canvas.drawText("${i + 1}", nCx, nCy + 3f, numText)

            val qText = questions[i]
            val maxWidth = qCellW - 8f
            if (questionPaint.measureText(qText) > maxWidth) {
                val w = qText.split(" ")
                var line1 = ""
                var line2 = ""
                for (ww in w) {
                    if (questionPaint.measureText("$line1 $ww".trim()) <= maxWidth) {
                        line1 = "$line1 $ww".trim()
                    } else {
                        line2 = "$line2 $ww".trim()
                    }
                }
                canvas.drawText(line1, centerX, iconY + 28f, questionPaint)
                canvas.drawText(line2, centerX, iconY + 40f, questionPaint)
                canvas.drawLine(cellX + 6f, cellY + qCellH - 8f, cellX + qCellW - 6f, cellY + qCellH - 8f, answerLine)
            } else {
                canvas.drawText(qText, centerX, iconY + 28f, questionPaint)
                canvas.drawLine(cellX + 6f, cellY + qCellH - 8f, cellX + qCellW - 6f, cellY + qCellH - 8f, answerLine)
            }
        }
    }

    // ===== Header =====
    private fun drawHeader(canvas: android.graphics.Canvas, margin: Float, text: MnemoText) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply {
            color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f
        }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxBorder)

        val labelPaint = Paint().apply {
            isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans
        }
        canvas.drawText("Имя:", margin + 5f, 38f, labelPaint)
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)

        val centerBg = Paint().apply {
            color = Color.parseColor("#FFF3E0"); style = Paint.Style.FILL
        }
        val centerRect = RectF(PAGE_WIDTH / 2f - 80f, 25f, PAGE_WIDTH / 2f + 80f, 45f)
        canvas.drawRoundRect(centerRect, 5f, 5f, centerBg)
        val centerText = Paint().apply {
            isAntiAlias = true; textSize = 10f; color = highlightColor; typeface = sansBold
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Мнемотаблица · ${typeToWord(text.type)}",
            PAGE_WIDTH / 2f, 38f, centerText
        )

        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Дата:", PAGE_WIDTH - margin - 115f, 38f, labelPaint)
        canvas.drawLine(PAGE_WIDTH - margin - 85f, 40f, PAGE_WIDTH - margin - 10f, 40f, linePaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 26f; color = titleColor; typeface = cursive
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(text.title, PAGE_WIDTH / 2f, 85f, titlePaint)

        val agePaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = grayColor; typeface = sans
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "${text.age.title} · ${text.cellsCount} клеток · тема: ${text.theme.title}",
            PAGE_WIDTH / 2f, 105f, agePaint
        )
    }

    private fun drawTextBlock(
        canvas: android.graphics.Canvas,
        text: MnemoText,
        x: Float, y: Float, width: Float
    ) {
        val labelPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = grayColor; typeface = sansBold
        }
        canvas.drawText("Текст для взрослого:", x, y, labelPaint)

        val linePaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = textColor; typeface = sans
        }
        val numBg = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numText = Paint().apply {
            isAntiAlias = true; textSize = 9f; color = Color.WHITE
            typeface = sansBold; textAlign = Paint.Align.CENTER
        }

        var cy = y + 20f
        text.lines.forEachIndexed { index, line ->
            val nCx = x + 7f
            canvas.drawCircle(nCx, cy - 3f, 8f, numBg)
            canvas.drawText("${index + 1}", nCx, cy - 1f, numText)
            canvas.drawText(line.text, x + 22f, cy, linePaint)
            cy += 17f
        }
    }

    private fun typeToWord(type: MnemoType): String {
        return when (type) {
            MnemoType.POEM -> "Стих"
            MnemoType.TALE -> "Сказка"
            MnemoType.STORY -> "Рассказ"
            MnemoType.POTESHKA -> "Потешка"
            MnemoType.DESCRIPTIVE -> "Описательный рассказ"
        }
    }
}
