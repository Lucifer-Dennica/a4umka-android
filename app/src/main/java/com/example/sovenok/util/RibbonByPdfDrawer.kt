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
import kotlin.random.Random

object RibbonByPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val redColor = Color.parseColor("#E53935")
    private val blueColor = Color.parseColor("#1E88E5")
    private val greenColor = Color.parseColor("#43A047")
    private val whiteColor = Color.WHITE
    private val bothTopColor = Color.parseColor("#1E88E5")
    private val bothBottomColor = Color.parseColor("#E53935")

    fun generatePreview(config: RibbonByConfig, context: Context): List<Bitmap> {
        val bmp = Bitmap.createBitmap(
            (PAGE_WIDTH * 4).toInt(),
            (PAGE_HEIGHT * 4).toInt(),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bmp)
        canvas.scale(4f, 4f)
        drawPage(canvas, config)
        return listOf(bmp)
    }

    fun drawDocument(document: PdfDocument, config: RibbonByConfig, context: Context) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), 1).create()
        val page = document.startPage(pageInfo)
        drawPage(page.canvas, config)
        document.finishPage(page)
    }

    private fun drawPage(canvas: Canvas, config: RibbonByConfig) {
        val bgColor = when (config.bgColor) {
            RibbonBgByColor.WHITE -> Color.WHITE
            RibbonBgByColor.PEACH -> Color.parseColor("#FFF3E0")
        }
        canvas.drawColor(bgColor)

        val title = when (config.mode) {
            RibbonByMode.DESK -> "Стужка літар (настольная)"
            RibbonByMode.BOARD -> "Стужка літар (на дошку)"
            RibbonByMode.MISSING -> "Стужка літар з пропускамі"
            RibbonByMode.COLORING -> "Стужка літар (расфарбоўка)"
        }
        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 22f; color = Color.DKGRAY
            typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, PAGE_WIDTH / 2f, 40f, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 12f; color = Color.GRAY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC); textAlign = Paint.Align.CENTER
        }
        val sub = when (config.mode) {
            RibbonByMode.DESK -> "чырвоныя — галосныя, сінія — цвёрдыя зычныя, зялёныя — мяккія"
            RibbonByMode.BOARD -> "вялікі фармат для класнай дошкі"
            RibbonByMode.MISSING -> "ўпішы прапушчаныя літары"
            RibbonByMode.COLORING -> "расфарбуй літары па колерах"
        }
        canvas.drawText(sub, PAGE_WIDTH / 2f, 58f, subPaint)

        val ribbonY = 90f
        val ribbonHeight = 110f
        val cellWidth = 36f
        val gap = 4f

        val allLetters = buildRibbon(config)
        val totalWidth = allLetters.size * (cellWidth + gap) - gap
        val startX = (PAGE_WIDTH - totalWidth) / 2f

        when (config.mode) {
            RibbonByMode.DESK, RibbonByMode.BOARD -> drawFullRibbon(canvas, allLetters, startX, ribbonY, cellWidth, ribbonHeight, gap, config)
            RibbonByMode.MISSING -> drawMissingRibbon(canvas, allLetters, startX, ribbonY, cellWidth, ribbonHeight, gap, config)
            RibbonByMode.COLORING -> drawColoringRibbon(canvas, allLetters, startX, ribbonY, cellWidth, ribbonHeight, gap, config)
        }

        drawLegend(canvas, ribbonY + ribbonHeight + 30f)
    }

    private fun buildRibbon(config: RibbonByConfig): List<RibbonByLetter> {
        val rnd = Random(config.seed)
        val vowels = (RibbonByData.topVowels + RibbonByData.bottomVowels).shuffled(rnd)
        val consonants = (RibbonByData.topConsonants + RibbonByData.bottomConsonants).shuffled(rnd)
        val signs = RibbonByData.signs.shuffled(rnd)

        val count = when (config.missingCount) {
            MissingByCount.EIGHT -> 8
            MissingByCount.SIXTEEN -> 16
            MissingByCount.ALL -> 33
        }

        val pool = (vowels + consonants + signs).shuffled(rnd).take(count.coerceAtMost(33))
        return when (config.case) {
            RibbonByCase.BOTH -> pool
            RibbonByCase.UPPERCASE -> pool.map { RibbonByLetter(it.char[0].toString(), it.color) }
            RibbonByCase.LOWERCASE -> pool.map { RibbonByLetter(it.char[1].toString(), it.color) }
        }
    }

    private fun drawFullRibbon(
        canvas: Canvas, letters: List<RibbonByLetter>, startX: Float, y: Float,
        cellW: Float, cellH: Float, gap: Float, config: RibbonByConfig
    ) {
        val fontSize = cellH * 0.55f
        val paint = Paint().apply {
            isAntiAlias = true; textSize = fontSize
            typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        }

        letters.forEachIndexed { i, letter ->
            val x = startX + i * (cellW + gap)
            val rect = RectF(x, y, x + cellW, y + cellH)
            val fillColor = getFillColor(letter.color)
            canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = fillColor; style = Paint.Style.FILL })
            canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f })

            paint.color = if (letter.color == RibbonByColor.WHITE) Color.GRAY else Color.WHITE
            val text = when (config.case) {
                RibbonByCase.BOTH -> letter.char
                else -> letter.char
            }
            val fm = paint.fontMetrics
            canvas.drawText(text, x + cellW / 2f, y + cellH / 2f - (fm.ascent + fm.descent) / 2f, paint)
        }
    }

    private fun drawMissingRibbon(
        canvas: Canvas, letters: List<RibbonByLetter>, startX: Float, y: Float,
        cellW: Float, cellH: Float, gap: Float, config: RibbonByConfig
    ) {
        val rnd = Random(config.seed + 1)
        val missingIndices = letters.indices.toList().shuffled(rnd).take(letters.size / 3).toSet()

        val fontSize = cellH * 0.55f
        val paint = Paint().apply {
            isAntiAlias = true; textSize = fontSize
            typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        }

        letters.forEachIndexed { i, letter ->
            val x = startX + i * (cellW + gap)
            val rect = RectF(x, y, x + cellW, y + cellH)

            if (i in missingIndices) {
                canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
                canvas.drawRoundRect(rect, 6f, 6f, Paint().apply {
                    color = Color.GRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f
                    pathEffect = android.graphics.DashPathEffect(floatArrayOf(4f, 3f), 0f)
                })
                if (config.showAnswers) {
                    paint.color = getLetterColor(letter.color)
                    val fm = paint.fontMetrics
                    canvas.drawText(letter.char, x + cellW / 2f, y + cellH / 2f - (fm.ascent + fm.descent) / 2f, paint)
                }
            } else {
                val fillColor = getFillColor(letter.color)
                canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = fillColor; style = Paint.Style.FILL })
                canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f })
                paint.color = if (letter.color == RibbonByColor.WHITE) Color.GRAY else Color.WHITE
                val fm = paint.fontMetrics
                canvas.drawText(letter.char, x + cellW / 2f, y + cellH / 2f - (fm.ascent + fm.descent) / 2f, paint)
            }
        }

        if (config.showHint) {
            val hintPaint = Paint().apply {
                isAntiAlias = true; textSize = 11f; color = Color.GRAY
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC); textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Упішы літары ў пустых клетках", PAGE_WIDTH / 2f, y + cellH + 20f, hintPaint)
        }
    }

    private fun drawColoringRibbon(
        canvas: Canvas, letters: List<RibbonByLetter>, startX: Float, y: Float,
        cellW: Float, cellH: Float, gap: Float, config: RibbonByConfig
    ) {
        val fontSize = cellH * 0.55f
        val paint = Paint().apply {
            isAntiAlias = true; textSize = fontSize
            typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
            color = Color.DKGRAY
        }

        letters.forEachIndexed { i, letter ->
            val x = startX + i * (cellW + gap)
            val rect = RectF(x, y, x + cellW, y + cellH)
            canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
            canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f })

            val fm = paint.fontMetrics
            canvas.drawText(letter.char, x + cellW / 2f, y + cellH / 2f - (fm.ascent + fm.descent) / 2f, paint)
        }

        val hintPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Расфарбуй: чырвоны — галосныя, сіні — цвёрдыя зычныя, зялёны — мяккія", PAGE_WIDTH / 2f, y + cellH + 20f, hintPaint)
    }

    private fun drawLegend(canvas: Canvas, y: Float) {
        val paint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.DKGRAY }
        val items = listOf(
            "Галосныя" to redColor,
            "Цвёрдыя зычныя" to blueColor,
            "Мяккія зычныя" to greenColor,
            "Знакі" to Color.GRAY
        )
        var x = 30f
        items.forEach { (label, color) ->
            val rect = RectF(x, y, x + 14f, y + 14f)
            canvas.drawRoundRect(rect, 3f, 3f, Paint().apply { this.color = color; style = Paint.Style.FILL })
            canvas.drawText(label, x + 18f, y + 11f, paint)
            x += paint.measureText(label) + 32f
        }
    }

    private fun getFillColor(color: RibbonByColor): Int = when (color) {
        RibbonByColor.RED -> redColor
        RibbonByColor.BLUE -> blueColor
        RibbonByColor.GREEN -> greenColor
        RibbonByColor.BOTH -> bothTopColor
        RibbonByColor.WHITE -> whiteColor
    }

    private fun getLetterColor(color: RibbonByColor): Int = when (color) {
        RibbonByColor.RED -> redColor
        RibbonByColor.BLUE -> blueColor
        RibbonByColor.GREEN -> greenColor
        RibbonByColor.BOTH -> bothTopColor
        RibbonByColor.WHITE -> Color.GRAY
    }
}
