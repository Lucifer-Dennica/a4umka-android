package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.res.ResourcesCompat
import com.example.sovenok.R
import com.example.sovenok.data.*
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.sqrt

object AlphabetByPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f
    private const val PREVIEW_SCALE = 6

    fun getPreviewPages(config: AlphabetByConfig, context: Context): List<Bitmap> {
        val letters = AlphabetByData.getLettersByRangeWithPack(config.startLetterIndex, config.endLetterIndex, config.filter, config.iconPack, config.randomSeed)
        if (letters.isEmpty()) return emptyList()

        if (config.layoutType == AlphabetByLayoutType.FULL_PAGE_LETTER) {
            val firstLetter = letters.first()
            val bmp = Bitmap.createBitmap(
                (PAGE_WIDTH * PREVIEW_SCALE).toInt(),
                (PAGE_HEIGHT * PREVIEW_SCALE).toInt(),
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bmp)
            canvas.scale(PREVIEW_SCALE.toFloat(), PREVIEW_SCALE.toFloat())
            drawLayoutForLetter(canvas, config, firstLetter, context)
            return listOf(bmp)
        }

        val bmp = Bitmap.createBitmap(
            (PAGE_WIDTH * PREVIEW_SCALE).toInt(),
            (PAGE_HEIGHT * PREVIEW_SCALE).toInt(),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bmp)
        canvas.scale(PREVIEW_SCALE.toFloat(), PREVIEW_SCALE.toFloat())
        drawLayout(canvas, config, context)
        return listOf(bmp)
    }

    fun drawLayout(canvas: Canvas, config: AlphabetByConfig, context: Context) {
        val bgColor = when (config.color) {
            PosterByColor.WHITE -> Color.WHITE
            PosterByColor.GREEN -> Color.parseColor("#E8F5E9")
            PosterByColor.BLUE -> Color.parseColor("#E3F2FD")
            PosterByColor.PINK -> Color.parseColor("#FCE4EC")
            PosterByColor.ORANGE -> Color.parseColor("#FFF3E0")
            PosterByColor.BLACK_WHITE -> Color.WHITE
        }
        canvas.drawColor(bgColor)

        val isBW = config.color == PosterByColor.BLACK_WHITE
        val mainTextColor = if (isBW) Color.BLACK else Color.parseColor("#FF7043")

        val font = if (config.isCursive) {
            ResourcesCompat.getFont(context, R.font.caveat_regular) ?: Typeface.DEFAULT
        } else {
            Typeface.DEFAULT
        }

        val letters = AlphabetByData.getLettersByRangeWithPack(config.startLetterIndex, config.endLetterIndex, config.filter, config.iconPack, config.randomSeed)
        if (letters.isEmpty()) return

        when (config.layoutType) {
            AlphabetByLayoutType.POSTER -> drawPoster(canvas, config, letters, font, mainTextColor, isBW, context)
            AlphabetByLayoutType.FLASHCARDS -> drawFlashcards(canvas, config, letters, font, mainTextColor, isBW, context)
            AlphabetByLayoutType.COLORING -> drawColoring(canvas, config, letters, font, mainTextColor, isBW)
            AlphabetByLayoutType.FULL_PAGE_LETTER -> {
                drawFullPageLetter(canvas, config, letters.first(), font, mainTextColor, isBW, context)
            }
        }
    }

    fun drawLayoutForLetter(canvas: Canvas, config: AlphabetByConfig, letter: AlphabetByData.AlphabetByLetter, context: Context) {
        val bgColor = when (config.color) {
            PosterByColor.WHITE -> Color.WHITE
            PosterByColor.GREEN -> Color.parseColor("#E8F5E9")
            PosterByColor.BLUE -> Color.parseColor("#E3F2FD")
            PosterByColor.PINK -> Color.parseColor("#FCE4EC")
            PosterByColor.ORANGE -> Color.parseColor("#FFF3E0")
            PosterByColor.BLACK_WHITE -> Color.WHITE
        }
        canvas.drawColor(bgColor)

        val isBW = config.color == PosterByColor.BLACK_WHITE
        val mainTextColor = if (isBW) Color.BLACK else Color.parseColor("#FF7043")
        val font = if (config.isCursive) {
            ResourcesCompat.getFont(context, R.font.caveat_regular) ?: Typeface.DEFAULT
        } else {
            Typeface.DEFAULT
        }

        drawFullPageLetter(canvas, config, letter, font, mainTextColor, isBW, context)
    }

    private fun drawFullPageLetter(
        canvas: Canvas, config: AlphabetByConfig, item: AlphabetByData.AlphabetByLetter,
        font: Typeface, textColor: Int, isBW: Boolean, context: Context
    ) {
        val centerX = PAGE_WIDTH / 2f

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 28f; color = if (isBW) Color.BLACK else Color.DKGRAY
            typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Літара на ўвесь ліст", centerX, 60f, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 14f; color = Color.GRAY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("абвядзі, расфарбуй ці вырэж", centerX, 82f, subPaint)

        val bigLetter = when (config.case) {
            AlphabetByCase.UPPERCASE -> item.uppercase
            AlphabetByCase.LOWERCASE -> item.lowercase
            AlphabetByCase.BOTH -> item.uppercase
        }

        val letterPaint = Paint().apply {
            isAntiAlias = true
            textSize = 460f
            color = if (isBW) Color.BLACK else textColor
            typeface = font
            textAlign = Paint.Align.CENTER
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        val fontMetrics = letterPaint.fontMetrics
        val letterCenterY = 380f
        val baselineY = letterCenterY - (fontMetrics.ascent + fontMetrics.descent) / 2f
        canvas.drawText(bigLetter, centerX, baselineY, letterPaint)

        val bottomCenterY = 720f
        var sideOffset = 0f
        if (config.case == AlphabetByCase.BOTH) {
            val smallLetterPaint = Paint().apply {
                isAntiAlias = true; textSize = 60f
                color = if (isBW) Color.BLACK else textColor
                typeface = font; textAlign = Paint.Align.CENTER
                style = Paint.Style.FILL
            }
            canvas.drawText(item.lowercase, centerX - 110f, bottomCenterY + 20f, smallLetterPaint)
            sideOffset = 80f
        }

        var imageWidth = 0f
        if (config.showImage) {
            val picSize = 120f
            val bitmap = AlphabetByData.loadImageFromAssets(context, item.uppercase[0], config.iconPack, config.randomSeed)
            val picCenterX = if (config.case == AlphabetByCase.BOTH) centerX + sideOffset - 20f else centerX - 60f
            if (bitmap != null) {
                val rect = RectF(
                    picCenterX - picSize / 2f, bottomCenterY - picSize / 2f,
                    picCenterX + picSize / 2f, bottomCenterY + picSize / 2f
                )
                canvas.drawBitmap(bitmap, null, rect, null)
            } else {
                val picPaint = Paint().apply { color = if (isBW) Color.LTGRAY else Color.parseColor("#FFD4C2") }
                canvas.drawCircle(picCenterX, bottomCenterY, picSize / 2f, picPaint)
            }
            imageWidth = picSize
        }

        if (config.showWord) {
            val wordPaint = Paint().apply {
                isAntiAlias = true; textSize = 24f
                color = if (isBW) Color.BLACK else Color.DKGRAY
                typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
            }
            val wordX = if (config.case == AlphabetByCase.BOTH) centerX + sideOffset - 20f else centerX - 60f
            val finalWordX = if (config.showImage) wordX else centerX
            canvas.drawText(item.word.lowercase(), finalWordX, bottomCenterY + 100f, wordPaint)
        }
    }

    fun drawFullPageLetterDocument(document: PdfDocument, config: AlphabetByConfig, context: Context) {
        val letters = AlphabetByData.getLettersByRangeWithPack(config.startLetterIndex, config.endLetterIndex, config.filter, config.iconPack, config.randomSeed)
        if (letters.isEmpty()) return

        val isBW = config.color == PosterByColor.BLACK_WHITE
        val mainTextColor = if (isBW) Color.BLACK else Color.parseColor("#FF7043")
        val font = if (config.isCursive) {
            ResourcesCompat.getFont(context, R.font.caveat_regular) ?: Typeface.DEFAULT
        } else {
            Typeface.DEFAULT
        }

        var pageNum = 1
        for (letter in letters) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            drawFullPageLetter(page.canvas, config, letter, font, mainTextColor, isBW, context)
            document.finishPage(page)
        }
    }

    private fun drawPoster(canvas: Canvas, config: AlphabetByConfig, letters: List<AlphabetByData.AlphabetByLetter>, font: Typeface, textColor: Int, isBW: Boolean, context: Context) {
        val count = letters.size
        val cols = ceil(sqrt(count.toFloat())).toInt()
        val rows = ceil(count.toFloat() / cols).toInt()

        val margin = 40f
        val availableWidth = PAGE_WIDTH - margin * 2
        val availableHeight = PAGE_HEIGHT - margin * 2 - 60f
        val cellWidth = availableWidth / cols
        val cellHeight = availableHeight / rows

        drawTitle(canvas, "Алфавіт", font)

        val linePaint = Paint().apply {
            this.color = if (isBW) Color.BLACK else Color.LTGRAY
            this.strokeWidth = 1f
            this.style = Paint.Style.STROKE
        }

        letters.forEachIndexed { index, item ->
            val col = index % cols
            val row = index / cols
            val left = margin + col * cellWidth
            val top = margin + 60f + row * cellHeight

            canvas.drawRect(left, top, left + cellWidth, top + cellHeight, linePaint)
            drawCellContent(canvas, item, config, left, top, cellWidth, cellHeight, font, textColor, isBW, context)
        }
    }

    private fun drawFlashcards(canvas: Canvas, config: AlphabetByConfig, letters: List<AlphabetByData.AlphabetByLetter>, font: Typeface, textColor: Int, isBW: Boolean, context: Context) {
        val perPage = config.cardsPerPage
        val cols = if (perPage == 1) 1 else 2
        val rows = if (perPage == 1) 1 else perPage / 2

        val margin = 20f
        val cellWidth = (PAGE_WIDTH - margin * 2) / cols
        val cellHeight = (PAGE_HEIGHT - margin * 2) / rows

        val cutPaint = Paint().apply {
            this.color = Color.GRAY
            this.strokeWidth = 2f
            this.style = Paint.Style.STROKE
            this.pathEffect = DashPathEffect(floatArrayOf(15f, 15f), 0f)
        }

        letters.take(perPage).forEachIndexed { index, item ->
            val col = index % cols
            val row = index / cols
            val left = margin + col * cellWidth
            val top = margin + row * cellHeight

            canvas.drawRect(left, top, left + cellWidth, top + cellHeight, cutPaint)
            drawCellContent(canvas, item, config, left, top, cellWidth, cellHeight, font, textColor, isBW, context)
        }
    }

    private fun drawColoring(canvas: Canvas, config: AlphabetByConfig, letters: List<AlphabetByData.AlphabetByLetter>, font: Typeface, textColor: Int, isBW: Boolean) {
        val item = letters.firstOrNull() ?: return
        val margin = 40f

        drawTitle(canvas, "Расфарбоўка", font)

        val letterPaint = Paint().apply {
            this.isAntiAlias = true
            this.textSize = 300f
            this.color = textColor
            this.typeface = font
            this.textAlign = Paint.Align.CENTER
            this.style = Paint.Style.STROKE
            this.strokeWidth = 3f
        }

        val text = if (config.case == AlphabetByCase.LOWERCASE) item.lowercase else item.uppercase
        canvas.drawText(text, PAGE_WIDTH / 2f, 350f, letterPaint)

        val boxTop = 450f
        val boxBottom = 750f
        val boxLeft = 100f
        val boxRight = PAGE_WIDTH - 100f

        val boxPaint = Paint().apply {
            this.color = if (isBW) Color.BLACK else Color.GRAY
            this.style = Paint.Style.STROKE
            this.strokeWidth = 2f
            this.pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
        }
        canvas.drawRect(boxLeft, boxTop, boxRight, boxBottom, boxPaint)

        val hintPaint = Paint().apply {
            this.isAntiAlias = true
            this.textSize = 24f
            this.color = Color.GRAY
            this.textAlign = Paint.Align.CENTER
            this.typeface = Typeface.DEFAULT
        }
        canvas.drawText("Намалюй: ${item.word}", PAGE_WIDTH / 2f, boxTop - 20f, hintPaint)
    }

    private fun drawCellContent(
        canvas: Canvas, item: AlphabetByData.AlphabetByLetter, config: AlphabetByConfig,
        left: Float, top: Float, cellWidth: Float, cellHeight: Float,
        font: Typeface, textColor: Int, isBW: Boolean, context: Context
    ) {
        val centerX = left + cellWidth / 2f

        val letterSizeMultiplier = if (!config.showImage && !config.showWord) 0.6f else 0.4f

        val letterPaint = Paint().apply {
            this.isAntiAlias = true
            this.textSize = minOf(cellWidth, cellHeight) * letterSizeMultiplier
            this.color = if (isBW) Color.BLACK else textColor
            this.typeface = font
            this.textAlign = Paint.Align.CENTER
            this.style = Paint.Style.FILL
        }

        val text = when (config.case) {
            AlphabetByCase.UPPERCASE -> item.uppercase
            AlphabetByCase.LOWERCASE -> item.lowercase
            AlphabetByCase.BOTH -> "${item.uppercase} ${item.lowercase}"
        }

        val letterCenterY = if (!config.showImage && !config.showWord) {
            top + cellHeight / 2f
        } else {
            top + cellHeight * 0.26f
        }

        val fontMetrics = letterPaint.fontMetrics
        val baselineY = letterCenterY - (fontMetrics.ascent + fontMetrics.descent) / 2f
        canvas.drawText(text, centerX, baselineY, letterPaint)

        if (config.showImage || config.showWord) {
            val wordPaint = Paint().apply {
                this.isAntiAlias = true
                this.textSize = minOf(cellWidth, cellHeight) * (if (!config.showImage) 0.13f else 0.09f)
                this.color = Color.DKGRAY
                this.typeface = Typeface.DEFAULT
                this.textAlign = Paint.Align.CENTER
            }

            if (config.showImage) {
                val picSize = minOf(cellWidth, cellHeight) * 0.38f
                val picCenterY = top + cellHeight * 0.69f
                val bitmap = AlphabetByData.loadImageFromAssets(context, item.uppercase[0], config.iconPack, config.randomSeed)

                if (bitmap != null) {
                    val rect = RectF(centerX - picSize / 2f, picCenterY - picSize / 2f, centerX + picSize / 2f, picCenterY + picSize / 2f)
                    canvas.drawBitmap(bitmap, null, rect, null)
                } else {
                    val picPaint = Paint().apply { this.color = if (isBW) Color.LTGRAY else Color.parseColor("#FFD4C2") }
                    canvas.drawCircle(centerX, picCenterY, picSize / 2f, picPaint)
                }
            }

            if (config.showWord) {
                val wordY = top + cellHeight * 0.92f
                val wordWidth = wordPaint.measureText(item.word)
                val maxWidth = cellWidth * 0.85f
                if (wordWidth > maxWidth) {
                    wordPaint.textSize = wordPaint.textSize * (maxWidth / wordWidth)
                }
                canvas.drawText(item.word, centerX, wordY, wordPaint)
            }
        }
    }

    private fun drawTitle(canvas: Canvas, text: String, font: Typeface) {
        val titlePaint = Paint().apply {
            this.isAntiAlias = true
            this.textSize = 32f
            this.color = Color.DKGRAY
            this.typeface = font
            this.textAlign = Paint.Align.CENTER
        }
        canvas.drawText(text, PAGE_WIDTH / 2f, 60f, titlePaint)
    }
}
