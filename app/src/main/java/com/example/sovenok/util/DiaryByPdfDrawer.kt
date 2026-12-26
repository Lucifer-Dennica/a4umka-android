package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.res.ResourcesCompat
import com.example.sovenok.R
import com.example.sovenok.data.DiaryByBook
import com.example.sovenok.data.DiaryByColor
import com.example.sovenok.data.DiaryByConfig
import com.example.sovenok.data.DiaryByFont
import com.example.sovenok.data.DiaryByPageType
import com.example.sovenok.data.DiaryByRuling

object DiaryByPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f
    private const val MARGIN = 40f
    private const val BOTTOM_LIMIT = PAGE_HEIGHT - 40f

    private var cachedCaveat: Typeface? = null

    private fun caveatTypeface(context: Context): Typeface {
        if (cachedCaveat == null) {
            cachedCaveat = try {
                ResourcesCompat.getFont(context, R.font.caveat)
            } catch (e: Exception) { null }
        }
        return cachedCaveat ?: Typeface.create(Typeface.DEFAULT_BOLD, Typeface.ITALIC)
    }

    private fun fontFor(context: Context, font: DiaryByFont): Typeface =
        if (font == DiaryByFont.CAVEAT) caveatTypeface(context) else Typeface.DEFAULT_BOLD

    private fun textSizeFor(font: DiaryByFont, baseSize: Float): Float =
        if (font == DiaryByFont.CAVEAT) baseSize * 1.2f else baseSize

    fun generatePreview(config: DiaryByConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val renderers = getPageRenderers(config, context)
        for (renderer in renderers) {
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(getBgColor(config.color))
            renderer(canvas)
            pages.add(bmp)
        }
        return if (pages.isEmpty()) {
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            pages.add(bmp)
            pages
        } else pages
    }

    fun drawDocument(document: PdfDocument, config: DiaryByConfig, context: Context) {
        val renderers = getPageRenderers(config, context)
        var pageNum = 1
        for (renderer in renderers) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(getBgColor(config.color))
            renderer(page.canvas)
            document.finishPage(page)
            pageNum++
        }
    }

    private fun getPageRenderers(config: DiaryByConfig, context: Context): List<(Canvas) -> Unit> {
        val renderers = mutableListOf<(Canvas) -> Unit>()
        val colors = getColors(config.color)
        val titleTF = fontFor(context, config.titleFont)
        val labelTF = fontFor(context, config.labelFont)
        val valueTF = fontFor(context, config.valueFont)

        if (config.includeTitlePage) {
            renderers.add { canvas -> drawTitlePage(canvas, config, colors, titleTF, labelTF, valueTF) }
        }
        for (i in 1..config.bookPagesCount) {
            val book = config.books.getOrElse(i - 1) { DiaryByBook() }
            if (config.pageType == DiaryByPageType.SCHOOL) {
                renderers.add { canvas -> drawSchoolBookPage(canvas, config, i, book, colors, titleTF, labelTF, valueTF) }
            } else {
                renderers.add { canvas -> drawPictureBookPage(canvas, config, i, book, colors, titleTF, labelTF, valueTF) }
            }
        }
        if (config.includeBookList) {
            renderers.add { canvas -> drawListPage(canvas, config, colors, titleTF) }
        }
        if (config.includeSpeedTest) {
            renderers.add { canvas -> drawSpeedTestPage(canvas, config, colors, titleTF) }
        }
        return renderers
    }

    private data class PageColors(
        val textColor: Int,
        val lineColor: Int,
        val headerBg: Int,
        val subtitleColor: Int
    )

    private fun getColors(color: DiaryByColor): PageColors = when (color) {
        DiaryByColor.GREEN -> PageColors(
            Color.parseColor("#1B5E20"), Color.parseColor("#8B7355"),
            Color.parseColor("#C8E6C9"), Color.parseColor("#8A8A8A"))
        DiaryByColor.ORANGE -> PageColors(
            Color.parseColor("#E65100"), Color.parseColor("#8B7355"),
            Color.parseColor("#FFE0B2"), Color.parseColor("#8A8A8A"))
        DiaryByColor.BLUE -> PageColors(
            Color.parseColor("#0D47A1"), Color.parseColor("#5C7A99"),
            Color.parseColor("#B3CDE0"), Color.parseColor("#8A8A8A"))
        DiaryByColor.PINK -> PageColors(
            Color.parseColor("#880E4F"), Color.parseColor("#8B7355"),
            Color.parseColor("#F8BBD0"), Color.parseColor("#8A8A8A"))
        DiaryByColor.BLACK_WHITE -> PageColors(
            Color.BLACK, Color.DKGRAY, Color.LTGRAY, Color.GRAY)
    }

    private fun getBgColor(color: DiaryByColor): Int = when (color) {
        DiaryByColor.PINK -> Color.parseColor("#FFF5F7")
        DiaryByColor.GREEN -> Color.parseColor("#F9FBF9")
        DiaryByColor.BLUE -> Color.parseColor("#F5F8FB")
        DiaryByColor.ORANGE -> Color.parseColor("#FFF9F0")
        DiaryByColor.BLACK_WHITE -> Color.WHITE
    }

    private fun drawTitlePage(
        canvas: Canvas, config: DiaryByConfig, colors: PageColors,
        titleTF: Typeface, labelTF: Typeface, valueTF: Typeface
    ) {
        val titlePaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(config.titleFont, 36f)
            this.color = colors.textColor
            typeface = titleTF
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Чытацкі дзённік", PAGE_WIDTH / 2f, 80f, titlePaint)

        val subtitlePaint = Paint().apply {
            isAntiAlias = true
            textSize = 14f
            this.color = colors.subtitleColor
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("мае кнігі за гэты год", PAGE_WIDTH / 2f, 105f, subtitlePaint)

        val rectTop = 200f
        val rectBottom = 620f
        val framePaint = Paint().apply {
            this.color = colors.lineColor
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
        }
        canvas.drawRoundRect(RectF(MARGIN, rectTop, PAGE_WIDTH - MARGIN, rectBottom), 15f, 15f, framePaint)

        val hintPaint = Paint().apply {
            isAntiAlias = true
            textSize = 14f
            this.color = colors.subtitleColor
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("нарысуй вокладку любімай кнігі", PAGE_WIDTH / 2f, rectBottom + 25f, hintPaint)

        val labelPaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(config.labelFont, 16f)
            this.color = colors.textColor
            typeface = labelTF
        }
        val valuePaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(config.valueFont, 18f)
            this.color = colors.textColor
            typeface = valueTF
        }
        val linePaint = Paint().apply {
            this.color = colors.lineColor
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        var currentY = rectBottom + 75f
        val valueX = MARGIN + 130f

        fun field(label: String, value: String) {
            canvas.drawText(label, MARGIN, currentY, labelPaint)
            if (value.isNotEmpty()) canvas.drawText(value, valueX, currentY, valuePaint)
            canvas.drawLine(valueX, currentY + 6f, PAGE_WIDTH - MARGIN, currentY + 6f, linePaint)
            currentY += 50f
        }
        field("Хто чытаў", config.childName)
        field("Клас", config.childGrade)
        field("Навучальны год", config.academicYear)
    }

    private fun drawSchoolBookPage(
        canvas: Canvas, config: DiaryByConfig, pageNum: Int, book: DiaryByBook,
        colors: PageColors, titleTF: Typeface, labelTF: Typeface, valueTF: Typeface
    ) {
        val titlePaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(config.titleFont, 32f)
            this.color = colors.textColor
            typeface = titleTF
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Прачытаная кніга", PAGE_WIDTH / 2f, 50f, titlePaint)

        val subtitlePaint = Paint().apply {
            isAntiAlias = true
            textSize = 13f
            this.color = colors.subtitleColor
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("старонка $pageNum", PAGE_WIDTH / 2f, 72f, subtitlePaint)

        var currentY = 100f
        val labelPaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(config.labelFont, 13f)
            this.color = colors.textColor
            typeface = labelTF
        }
        val valuePaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(config.valueFont, 15f)
            this.color = colors.textColor
            typeface = valueTF
        }
        val linePaint = Paint().apply {
            this.color = colors.lineColor
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        val labelGap = 8f
        val rowStep = 25f
        val fieldGap = 8f

        fun drawField(label: String, value: String, linesCount: Int = 1) {
            currentY += labelGap
            canvas.drawText(label, MARGIN, currentY, labelPaint)
            if (value.isNotBlank()) {
                canvas.drawText(value, MARGIN + 4f, currentY + rowStep - 4f, valuePaint)
            }
            val fieldTop = currentY
            val fieldHeight = linesCount * rowStep
            when (config.ruling) {
                DiaryByRuling.NONE -> { /* без ліній */ }
                else -> {
                    val step = if (config.ruling == DiaryByRuling.WIDE) 40f else rowStep
                    val n = (fieldHeight / step).toInt().coerceAtLeast(1)
                    for (i in 1..n) {
                        val y = fieldTop + fieldHeight * i / n
                        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                    }
                }
            }
            currentY = fieldTop + fieldHeight + fieldGap
        }

        if (config.showAuthor) drawField("Аўтар", book.author)
        if (config.showTitle) drawField("Назва", book.title)
        if (config.showGenre) drawField("Жанр", book.genre)
        if (config.showPages) drawField("Колькі старонак", book.pages)
        if (config.showDates) drawField("Пачаў(ла) / закончыў(ла)", book.dates)
        if (config.showCharacters) drawField("Галоўныя героі", book.characters, 1)
        if (config.showPlot) drawField("Пра што гэтая кніга", book.plot, 4)
        if (config.showMemorable) drawField("Што запомнілася больш за ўсё", book.memorable, 3)
        if (config.showLesson) drawField("Чаму навучыла гэтая кніга", book.lesson, 2)
        if (config.showNewWords) drawField("Новыя словы", book.newWords, 1)

        val ratingReserve = if (config.showRating) 64f else 0f
        val usableBottom = PAGE_HEIGHT - 40f - ratingReserve
        val boxTop = currentY + labelGap + 6f
        val drawingFits = config.showDrawing && boxTop + 55f <= usableBottom

        if (drawingFits) {
            canvas.drawText("Малюнак да кнігі", MARGIN, currentY + labelGap, labelPaint)
            val framePaint = Paint().apply {
                this.color = colors.lineColor
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
                pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
            }
            canvas.drawRoundRect(RectF(MARGIN, boxTop, PAGE_WIDTH - MARGIN, usableBottom), 10f, 10f, framePaint)
        } else {
            val areaTop = currentY + 10f
            val areaBottom = usableBottom
            when (config.ruling) {
                DiaryByRuling.NONE -> { /* пуста */ }
                else -> {
                    val step = if (config.ruling == DiaryByRuling.WIDE) 40f else rowStep
                    var y = areaTop
                    while (y + step <= areaBottom) {
                        y += step
                        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                    }
                }
            }
        }

        if (config.showRating) {
            val ratingLabelY = PAGE_HEIGHT - 40f - 44f
            canvas.drawText("Мая ацэнка", MARGIN, ratingLabelY, labelPaint)
            val starR = 13f
            val starStep = 38f
            val starCy = ratingLabelY + 8f + starR
            for (s in 0 until 5) {
                val starCx = MARGIN + starR + s * starStep
                if (s < book.rating) {
                    drawStarFilled(canvas, starCx, starCy, starR, colors.textColor)
                } else {
                    drawStarOutline(canvas, starCx, starCy, starR, colors.lineColor)
                }
            }
            val hintPaint = Paint().apply {
                isAntiAlias = true
                textSize = 10f
                this.color = colors.subtitleColor
            }
            canvas.drawText("расфарбуй зоркі — ад 1 да 5", MARGIN, starCy + starR + 12f, hintPaint)
        }
    }

    private fun drawStarOutline(canvas: Canvas, cx: Float, cy: Float, outerR: Float, paintColor: Int) {
        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            this.color = paintColor
        }
        canvas.drawPath(starPath(cx, cy, outerR), paint)
    }

    private fun drawStarFilled(canvas: Canvas, cx: Float, cy: Float, outerR: Float, paintColor: Int) {
        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.FILL
            this.color = paintColor
        }
        canvas.drawPath(starPath(cx, cy, outerR), paint)
    }

    private fun starPath(cx: Float, cy: Float, outerR: Float): Path {
        val path = Path()
        val innerR = outerR * 0.45f
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = Math.PI / 2 + i * Math.PI / 5
            val x = cx + (r * Math.cos(angle)).toFloat()
            val y = cy - (r * Math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    private fun drawPictureBookPage(
        canvas: Canvas, config: DiaryByConfig, pageNum: Int, book: DiaryByBook,
        colors: PageColors, titleTF: Typeface, labelTF: Typeface, valueTF: Typeface
    ) {
        val titlePaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(config.titleFont, 32f)
            this.color = colors.textColor
            typeface = titleTF
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Кніга, якую я прачытаў(ла)", PAGE_WIDTH / 2f, 50f, titlePaint)

        val subtitlePaint = Paint().apply {
            isAntiAlias = true
            textSize = 13f
            this.color = colors.subtitleColor
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("старонка $pageNum", PAGE_WIDTH / 2f, 75f, subtitlePaint)

        val labelPaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(config.labelFont, 14f)
            this.color = colors.textColor
            typeface = labelTF
        }
        val valuePaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(config.valueFont, 16f)
            this.color = colors.textColor
            typeface = valueTF
        }
        val linePaint = Paint().apply {
            this.color = colors.lineColor
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val framePaint = Paint().apply {
            this.color = colors.lineColor
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
        }

        var currentY = 110f

        canvas.drawText("Кніга называецца", MARGIN, currentY, labelPaint)
        currentY += 18f
        if (book.title.isNotBlank()) {
            canvas.drawText(book.title, MARGIN + 4f, currentY + 14f, valuePaint)
        }
        canvas.drawLine(MARGIN, currentY + 20f, PAGE_WIDTH - MARGIN, currentY + 20f, linePaint)
        currentY += 40f

        canvas.drawText("Намалюй, што запомнілася", MARGIN, currentY, labelPaint)
        currentY += 10f
        val drawingTop = currentY
        val drawingBottom = drawingTop + 300f
        canvas.drawRoundRect(RectF(MARGIN, drawingTop, PAGE_WIDTH - MARGIN, drawingBottom), 10f, 10f, framePaint)
        currentY = drawingBottom + 20f

        canvas.drawText("Пра што кніга", MARGIN, currentY, labelPaint)
        currentY += 18f
        if (book.plot.isNotBlank()) {
            canvas.drawText(book.plot, MARGIN + 4f, currentY + 14f, valuePaint)
        }
        val plotLinesCount = when (config.ruling) {
            DiaryByRuling.WIDE -> 5
            DiaryByRuling.NONE -> 0
            else -> 7
        }
        val plotLineStep = 28f
        for (i in 0 until plotLinesCount) {
            currentY += plotLineStep
            canvas.drawLine(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY, linePaint)
        }
        currentY += 30f

        canvas.drawText("Спадобілася кніга? Абвядзі адказ", MARGIN, currentY, labelPaint)
        currentY += 30f
        val smileyR = 22f
        val smileyStep = 70f
        val smileyCy = currentY + smileyR
        val smileyCx1 = MARGIN + smileyR + 10f
        val smileyCx2 = smileyCx1 + smileyStep
        val smileyCx3 = smileyCx2 + smileyStep
        drawSmiley(canvas, smileyCx1, smileyCy, smileyR, colors.lineColor, SmileyType.HAPPY)
        drawSmiley(canvas, smileyCx2, smileyCy, smileyR, colors.lineColor, SmileyType.NEUTRAL)
        drawSmiley(canvas, smileyCx3, smileyCy, smileyR, colors.lineColor, SmileyType.SAD)
    }

    private enum class SmileyType { HAPPY, NEUTRAL, SAD }

    private fun drawSmiley(canvas: Canvas, cx: Float, cy: Float, r: Float, paintColor: Int, type: SmileyType) {
        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            this.color = paintColor
        }
        canvas.drawCircle(cx, cy, r, paint)
        val eyeR = r * 0.12f
        val eyeY = cy - r * 0.25f
        val eyeOffsetX = r * 0.35f
        canvas.drawCircle(cx - eyeOffsetX, eyeY, eyeR, paint)
        canvas.drawCircle(cx + eyeOffsetX, eyeY, eyeR, paint)
        when (type) {
            SmileyType.HAPPY -> {
                val mouthRect = RectF(cx - r * 0.45f, cy + r * 0.05f, cx + r * 0.45f, cy + r * 0.55f)
                canvas.drawArc(mouthRect, 0f, 180f, false, paint)
            }
            SmileyType.SAD -> {
                val mouthRect = RectF(cx - r * 0.45f, cy + r * 0.25f, cx + r * 0.45f, cy + r * 0.75f)
                canvas.drawArc(mouthRect, 180f, 180f, false, paint)
            }
            SmileyType.NEUTRAL -> {
                canvas.drawLine(cx - r * 0.4f, cy + r * 0.35f, cx + r * 0.4f, cy + r * 0.35f, paint)
            }
        }
    }

    private fun drawTable(
        canvas: Canvas, title: String, subtitle: String,
        headers: List<String>, colWidths: List<Float>, rowsIn: Int,
        colors: PageColors, titleTF: Typeface, titleFont: DiaryByFont, withNumbers: Boolean,
        filledRows: List<FilledTableRow> = emptyList()
    ) {
        val rows = rowsIn.coerceAtLeast(1)
        val titlePaint = Paint().apply {
            isAntiAlias = true
            textSize = textSizeFor(titleFont, 32f)
            this.color = colors.textColor
            typeface = titleTF
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, PAGE_WIDTH / 2f, 50f, titlePaint)

        val subtitlePaint = Paint().apply {
            isAntiAlias = true
            textSize = 13f
            this.color = colors.subtitleColor
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(subtitle, PAGE_WIDTH / 2f, 72f, subtitlePaint)

        val tableTop = 100f
        val headerHeight = 34f
        val tableBottom = BOTTOM_LIMIT
        val rowHeight = (tableBottom - tableTop - headerHeight) / rows
        val available = PAGE_WIDTH - MARGIN * 2
        val sum = colWidths.sum()
        val widths = colWidths.map { it / sum * available }
        val xs = mutableListOf(MARGIN)
        for (w in widths) xs.add(xs.last() + w)

        val headerBgPaint = Paint().apply {
            isAntiAlias = true
            this.color = colors.headerBg
            style = Paint.Style.FILL
        }
        canvas.drawRect(RectF(MARGIN, tableTop, PAGE_WIDTH - MARGIN, tableTop + headerHeight), headerBgPaint)

        val linePaint = Paint().apply {
            isAntiAlias = true
            this.color = colors.lineColor
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        for (r in 0..rows) {
            val y = tableTop + headerHeight + r * rowHeight
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
        }
        canvas.drawLine(MARGIN, tableTop, PAGE_WIDTH - MARGIN, tableTop, linePaint)
        for (x in xs) {
            canvas.drawLine(x, tableTop, x, tableBottom, linePaint)
        }
        canvas.drawRect(RectF(MARGIN, tableTop, PAGE_WIDTH - MARGIN, tableBottom), linePaint)

        val headerTextPaint = Paint().apply {
            isAntiAlias = true
            textSize = 11f
            this.color = colors.textColor
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        headers.forEachIndexed { i, headerText ->
            val lines = headerText.split("\n")
            val cx = xs[i] + widths[i] / 2f
            val lineHeight = 12f
            val startY = tableTop + headerHeight / 2f - (lines.size - 1) * lineHeight / 2f + 4f
            lines.forEachIndexed { idx, lineText ->
                canvas.drawText(lineText, cx, startY + idx * lineHeight, headerTextPaint)
            }
        }

        val cellTextPaint = Paint().apply {
            isAntiAlias = true
            textSize = 12f
            this.color = colors.textColor
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.LEFT
        }
        val cellCenterPaint = Paint().apply {
            isAntiAlias = true
            textSize = 12f
            this.color = colors.textColor
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }
        for (r in 0 until rows) {
            val y = tableTop + headerHeight + r * rowHeight + rowHeight / 2f + 4f
            val filled = filledRows.getOrNull(r)
            if (withNumbers) {
                canvas.drawText("${r + 1}", xs[0] + widths[0] / 2f, y, cellCenterPaint)
            }
            if (filled != null) {
                filled.cells.forEachIndexed { col, text ->
                    val cx = xs[col] + 4f
                    canvas.drawText(text, cx, y, cellTextPaint)
                }
            }
        }
    }

    data class FilledTableRow(val cells: List<String>)

    private fun drawListPage(canvas: Canvas, config: DiaryByConfig, colors: PageColors, titleTF: Typeface) {
        val filledRows = mutableListOf<FilledTableRow>()
        for (book in config.books) {
            if (book.isEmpty()) continue
            val authorTitle = when {
                book.author.isNotBlank() && book.title.isNotBlank() -> "${book.author}, ${book.title}"
                book.author.isNotBlank() -> book.author
                book.title.isNotBlank() -> book.title
                else -> ""
            }
            val cells = listOf(
                "",
                book.dates,
                authorTitle,
                book.pages,
                buildStarsString(book.rating)
            )
            filledRows.add(FilledTableRow(cells))
        }
        drawTable(
            canvas,
            title = "Спіс прачытанага",
            subtitle = "мае кнігі за гэты год",
            headers = listOf("№", "Дата", "Аўтар і назва", "Стар.", "Ацэнка", "Подпіс\nдарослага"),
            colWidths = listOf(28f, 75f, 205f, 45f, 55f, 107f),
            rowsIn = config.listRowsCount,
            colors = colors,
            titleTF = titleTF,
            titleFont = config.titleFont,
            withNumbers = true,
            filledRows = filledRows
        )
    }

    private fun buildStarsString(rating: Int): String {
        if (rating <= 0) return ""
        return "★".repeat(rating) + "☆".repeat(5 - rating)
    }

    private fun drawSpeedTestPage(canvas: Canvas, config: DiaryByConfig, colors: PageColors, titleTF: Typeface) {
        drawTable(
            canvas,
            title = "Тэхніка чытання",
            subtitle = "колькі слоў у хвіліну атрымліваецца сёння",
            headers = listOf("Дата", "Што чытаў(ла)", "слоў у хвіліну", "Адметка\nдарослага"),
            colWidths = listOf(80f, 230f, 100f, 105f),
            rowsIn = 12,
            colors = colors,
            titleTF = titleTF,
            titleFont = config.titleFont,
            withNumbers = false
        )
    }
}
