package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.res.ResourcesCompat
import com.example.sovenok.R
import com.example.sovenok.data.*
import kotlin.random.Random

object RibbonByPdfDrawer {

    const val PAGE_WIDTH = 842f
    const val PAGE_HEIGHT = 595f
    private const val PREVIEW_SCALE = 3

    private val COL_RED = Color.parseColor("#E05A4E")
    private val COL_BLUE = Color.parseColor("#4A80D0")
    private val COL_GREEN = Color.parseColor("#43A047")
    private val COL_TITLE = Color.parseColor("#33691E")
    private val COL_SUB = Color.parseColor("#8A8A8A")
    private val COL_BORDER = Color.parseColor("#9AA0A6")
    private val COL_TEXT = Color.parseColor("#212121")
    private val PEACH_TOP = Color.parseColor("#FFF6E8")
    private val PEACH_BOTTOM = Color.parseColor("#EAF2E0")

    fun generatePreview(config: RibbonByConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()

        if (config.mode == RibbonByMode.BOARD) {
            val boardPages = getBoardPages()
            for ((index, page) in boardPages.withIndex()) {
                val bmp = newPreviewBitmap()
                val canvas = Canvas(bmp)
                canvas.scale(PREVIEW_SCALE.toFloat(), PREVIEW_SCALE.toFloat())
                drawBoardPage(canvas, config, page, index + 1, boardPages.size, context)
                pages.add(bmp)
            }
            return pages
        }

        val bmp = newPreviewBitmap()
        val canvas = Canvas(bmp)
        canvas.scale(PREVIEW_SCALE.toFloat(), PREVIEW_SCALE.toFloat())
        drawRibbon(canvas, config, context, isAnswerKey = false)
        pages.add(bmp)

        if (config.showAnswers && (config.mode == RibbonByMode.MISSING || config.mode == RibbonByMode.COLORING)) {
            val ansBmp = newPreviewBitmap()
            val ansCanvas = Canvas(ansBmp)
            ansCanvas.scale(PREVIEW_SCALE.toFloat(), PREVIEW_SCALE.toFloat())
            drawRibbon(ansCanvas, config, context, isAnswerKey = true)
            pages.add(ansBmp)
        }
        return pages
    }

    private fun newPreviewBitmap(): Bitmap = Bitmap.createBitmap(
        (PAGE_WIDTH * PREVIEW_SCALE).toInt(),
        (PAGE_HEIGHT * PREVIEW_SCALE).toInt(),
        Bitmap.Config.ARGB_8888
    )

    fun drawDocument(document: PdfDocument, config: RibbonByConfig, context: Context) {
        var pageNum = 1

        if (config.mode == RibbonByMode.BOARD) {
            val boardPages = getBoardPages()
            boardPages.forEachIndexed { index, page ->
                val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                val docPage = document.startPage(info)
                drawBoardPage(docPage.canvas, config, page, index + 1, boardPages.size, context)
                document.finishPage(docPage)
            }
            return
        }

        val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
        val page = document.startPage(info)
        drawRibbon(page.canvas, config, context, isAnswerKey = false)
        document.finishPage(page)

        if (config.showAnswers && (config.mode == RibbonByMode.MISSING || config.mode == RibbonByMode.COLORING)) {
            val ansInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val ansPage = document.startPage(ansInfo)
            drawRibbon(ansPage.canvas, config, context, isAnswerKey = true)
            document.finishPage(ansPage)
        }
    }

    fun drawRibbon(canvas: Canvas, config: RibbonByConfig, context: Context, isAnswerKey: Boolean = false) {
        drawBackground(canvas, config)
        val font = Typeface.DEFAULT
        val titleFont = ResourcesCompat.getFont(context, R.font.caveat_regular) ?: Typeface.DEFAULT

        if (config.mode == RibbonByMode.COLORING) {
            drawColoringPage(canvas, config, font, titleFont, isAnswerKey)
        } else {
            drawRibbonColored(canvas, config, font, titleFont, isAnswerKey)
        }
    }

    private fun drawBackground(canvas: Canvas, config: RibbonByConfig) {
        if (config.bgColor == RibbonBgByColor.PEACH) {
            canvas.drawRect(0f, 0f, PAGE_WIDTH, PAGE_HEIGHT, Paint().apply {
                shader = LinearGradient(0f, 0f, 0f, PAGE_HEIGHT, PEACH_TOP, PEACH_BOTTOM, Shader.TileMode.CLAMP)
            })
        } else {
            canvas.drawColor(Color.WHITE)
        }
    }

    private fun drawRibbonColored(canvas: Canvas, config: RibbonByConfig, font: Typeface, titleFont: Typeface, isAnswerKey: Boolean) {
        val isMissing = config.mode == RibbonByMode.MISSING

        if (isMissing) {
            drawHeaderBox(canvas, "Імя:", 40f, 26f, 175f, 56f)
            drawHeaderBox(canvas, "Дата:", PAGE_WIDTH - 175f, 26f, PAGE_WIDTH - 40f, 56f)
            drawBadge(canvas, if (isAnswerKey) "✅ Адказы" else "✏️ Упішы")
        }

        val title = when {
            isAnswerKey -> "Адказы"
            isMissing -> "Упішы прапушчаныя літары"
            else -> "Стужка літар"
        }
        val subtitle = when {
            isAnswerKey -> "стужка літар цалкам"
            isMissing -> "Упішы літары ў пустыя клеткі: колер клеткі і суседзі — падказка"
            else -> "галосныя і зычныя, звонкія і глухія, цвёрдыя і мяккія"
        }
        drawTitle(canvas, title, subtitle, titleFont)

        val missingSet = mutableSetOf<String>()
        if (isMissing && !isAnswerKey) {
            val allLetters = (RibbonByData.topVowels + RibbonByData.bottomVowels +
                RibbonByData.topConsonants + RibbonByData.bottomConsonants).map { it.char }
            val countToHide = when (config.missingCount) {
                MissingByCount.EIGHT -> 8
                MissingByCount.SIXTEEN -> 16
                MissingByCount.ALL -> allLetters.size
            }
            val random = Random(config.seed)
            missingSet.addAll(allLetters.shuffled(random).take(countToHide))
        }

        val cellW = 30f; val cellH = 44f; val gap = 3f
        val colW = cellW + gap; val rowH = cellH + gap
        val vowelStartX = 40f
        val consonantStartX = vowelStartX + 5 * colW + 26f
        val signX = PAGE_WIDTH - 40f - cellW
        val startY = 214f

        drawSectionLabel(canvas, "галосныя", vowelStartX, 5 * colW - gap, startY - 26f, startY - 14f, COL_RED)
        drawSectionLabel(canvas, "зычныя", consonantStartX, 14 * colW - gap, startY - 26f, startY - 14f, COL_BLUE)
        drawSectionLabel(canvas, "знакі", signX, cellW, startY - 26f, startY - 14f, Color.parseColor("#8D6E63"))

        val iconPaint = Paint().apply { isAntiAlias = true; textSize = 18f; textAlign = Paint.Align.CENTER }
        canvas.drawText("🔔", consonantStartX - 14f, startY + cellH / 2f + 6f, iconPaint)
        canvas.drawText("🎧", consonantStartX - 14f, startY + rowH + cellH / 2f + 6f, iconPaint)

        RibbonByData.topVowels.forEachIndexed { i, letter ->
            drawColoredCell(canvas, letter, config, vowelStartX + i * colW, startY, cellW, cellH, font, missing = letter.char in missingSet)
            drawColoredCell(canvas, RibbonByData.bottomVowels[i], config, vowelStartX + i * colW, startY + rowH, cellW, cellH, font, missing = RibbonByData.bottomVowels[i].char in missingSet)
        }
        RibbonByData.topConsonants.forEachIndexed { i, letter ->
            drawColoredCell(canvas, letter, config, consonantStartX + i * colW, startY, cellW, cellH, font, missing = letter.char in missingSet)
        }
        RibbonByData.bottomConsonants.forEachIndexed { i, letter ->
            drawColoredCell(canvas, letter, config, consonantStartX + (i + 6) * colW, startY + rowH, cellW, cellH, font, missing = letter.char in missingSet)
        }
        RibbonByData.signs.forEachIndexed { i, letter ->
            drawColoredCell(canvas, letter, config, signX, startY + i * rowH, cellW, cellH, font, missing = false)
        }

        var cardTop = 360f
        if (isMissing && !isAnswerKey && config.showHint && missingSet.isNotEmpty()) {
            drawLostLettersBox(canvas, 340f, missingSet, font)
            cardTop = 400f
        }
        drawLegendCard(canvas, cardTop, colored = true)
    }

    private fun drawColoringPage(canvas: Canvas, config: RibbonByConfig, font: Typeface, titleFont: Typeface, isAnswerKey: Boolean) {
        drawHeaderBox(canvas, "Імя:", 40f, 26f, 175f, 56f)
        drawHeaderBox(canvas, "Дата:", PAGE_WIDTH - 175f, 26f, PAGE_WIDTH - 40f, 56f)
        drawBadge(canvas, if (isAnswerKey) "✅ Адказы" else "🎨 Расфарбуй")

        val title = if (isAnswerKey) "Адказы" else "Расфарбуй стужку літар"
        val subtitle = if (isAnswerKey) "так выглядае расфарбаваная стужка літар"
        else "Галосныя — чырвоным, заўсёды цвёрдыя — сінім, заўсёды мяккія — зялёным, цвёрдыя або мяккія — напалам: сінім і зялёным"
        drawTitle(canvas, title, subtitle, titleFont)

        val cellW = 31f; val cellH = 44f; val gap = 3f
        val colW = cellW + gap; val rowH = cellH + gap
        val vowelStartX = 40f
        val consonantStartX = vowelStartX + 5 * colW + 26f
        val signX = PAGE_WIDTH - 40f - cellW
        val startY = 214f

        drawSectionLabel(canvas, "галосныя", vowelStartX, 5 * colW - gap, startY - 26f, startY - 14f, COL_RED)
        drawSectionLabel(canvas, "зычныя", consonantStartX, 15 * colW - gap, startY - 26f, startY - 14f, COL_BLUE)
        drawSectionLabel(canvas, "знакі", signX, cellW, startY - 26f, startY - 14f, Color.parseColor("#8D6E63"))

        val iconPaint = Paint().apply { isAntiAlias = true; textSize = 18f; textAlign = Paint.Align.CENTER }
        canvas.drawText("🔔", consonantStartX - 14f, startY + cellH / 2f + 6f, iconPaint)
        canvas.drawText("🎧", consonantStartX - 14f, startY + rowH + cellH / 2f + 6f, iconPaint)

        RibbonByData.topVowels.forEachIndexed { i, letter ->
            drawColoredCell(canvas, letter, config, vowelStartX + i * colW, startY, cellW, cellH, font, filled = isAnswerKey)
            drawColoredCell(canvas, RibbonByData.bottomVowels[i], config, vowelStartX + i * colW, startY + rowH, cellW, cellH, font, filled = isAnswerKey)
        }
        RibbonByData.topConsonants.forEachIndexed { i, letter ->
            drawColoredCell(canvas, letter, config, consonantStartX + i * colW, startY, cellW, cellH, font, filled = isAnswerKey)
        }
        RibbonByData.bottomConsonants.forEachIndexed { i, letter ->
            drawColoredCell(canvas, letter, config, consonantStartX + (i + 6) * colW, startY + rowH, cellW, cellH, font, filled = isAnswerKey)
        }
        RibbonByData.signs.forEachIndexed { i, letter ->
            drawColoredCell(canvas, letter, config, signX, startY + i * rowH, cellW, cellH, font, filled = isAnswerKey)
        }

        drawLegendCard(canvas, 352f, colored = isAnswerKey)
    }

    private fun drawColoredCell(
        canvas: Canvas, letter: RibbonByLetter, config: RibbonByConfig,
        x: Float, y: Float, w: Float, h: Float, font: Typeface,
        filled: Boolean = true, missing: Boolean = false,
        radius: Float = 10f, textRatio: Float = 0.45f
    ) {
        val rect = RectF(x, y, x + w, y + h)
        val fillColor = when (letter.color) {
            RibbonByColor.RED -> COL_RED
            RibbonByColor.BLUE -> COL_BLUE
            RibbonByColor.GREEN -> COL_GREEN
            else -> Color.WHITE
        }

        if (missing) {
            canvas.drawRoundRect(rect, radius, radius, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
            canvas.drawRoundRect(rect, radius, radius, Paint().apply {
                color = if (letter.color == RibbonByColor.BOTH) COL_BLUE else fillColor
                style = Paint.Style.STROKE; strokeWidth = 2f
                pathEffect = DashPathEffect(floatArrayOf(6f, 4f), 0f)
            })
            canvas.drawLine(x + w / 2f - 8f, y + h / 2f, x + w / 2f + 8f, y + h / 2f,
                Paint().apply { color = COL_BORDER; strokeWidth = 2f; isAntiAlias = true })
            return
        }

        if (filled) {
            when (letter.color) {
                RibbonByColor.BOTH -> {
                    canvas.drawRoundRect(rect, radius, radius, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
                    val clip = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
                    canvas.save(); canvas.clipPath(clip)
                    canvas.drawPath(Path().apply { moveTo(x, y); lineTo(x + w, y); lineTo(x, y + h); close() },
                        Paint().apply { color = COL_BLUE; style = Paint.Style.FILL })
                    canvas.drawPath(Path().apply { moveTo(x + w, y); lineTo(x + w, y + h); lineTo(x, y + h); close() },
                        Paint().apply { color = COL_GREEN; style = Paint.Style.FILL })
                    canvas.restore()
                }
                RibbonByColor.WHITE -> canvas.drawRoundRect(rect, radius, radius, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
                else -> canvas.drawRoundRect(rect, radius, radius, Paint().apply { color = fillColor; style = Paint.Style.FILL })
            }
        } else {
            canvas.drawRoundRect(rect, radius, radius, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        }

        canvas.drawRoundRect(rect, radius, radius, Paint().apply {
            color = if (filled && letter.color != RibbonByColor.WHITE) Color.argb(70, 0, 0, 0) else COL_BORDER
            style = Paint.Style.STROKE; strokeWidth = 1.5f
        })

        val text = when (config.case) {
            RibbonByCase.BOTH -> letter.char
            RibbonByCase.UPPERCASE -> letter.char.substring(0, 1)
            RibbonByCase.LOWERCASE -> letter.char.substring(letter.char.length - 1)
        }

        val wideLetters = setOf("Ж", "Ш", "Щ", "М", "Ы", "Ю", "ж", "ш", "щ", "м", "ы", "ю")
        val isWide = text.any { it.toString() in wideLetters }
        val adjustedRatio = if (isWide) textRatio * 0.85f else textRatio

        val textPaint = Paint().apply {
            isAntiAlias = true; textSize = h * adjustedRatio; typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
            color = if (filled && letter.color != RibbonByColor.WHITE) Color.WHITE else COL_TEXT
        }
        canvas.drawText(text, x + w / 2f, y + h / 2f - ((textPaint.descent() + textPaint.ascent()) / 2f), textPaint)
    }

    private fun drawTitle(canvas: Canvas, title: String, subtitle: String, titleFont: Typeface) {
        canvas.drawText(title, PAGE_WIDTH / 2f, 112f, Paint().apply {
            isAntiAlias = true; textSize = 40f; color = COL_TITLE; typeface = titleFont; textAlign = Paint.Align.CENTER
        })
        canvas.drawText(subtitle, PAGE_WIDTH / 2f, 134f, Paint().apply {
            isAntiAlias = true; textSize = 11f; color = COL_SUB
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC); textAlign = Paint.Align.CENTER
        })
    }

    private fun drawBadge(canvas: Canvas, text: String) {
        val w = 130f; val h = 32f; val left = (PAGE_WIDTH - w) / 2f
        val rect = RectF(left, 24f, left + w, 24f + h)
        canvas.drawRoundRect(rect, 16f, 16f, Paint().apply { color = Color.parseColor("#C5E1A5"); style = Paint.Style.FILL })
        canvas.drawRoundRect(rect, 16f, 16f, Paint().apply { color = Color.parseColor("#9CCC65"); style = Paint.Style.STROKE; strokeWidth = 1f })
        canvas.drawText(text, PAGE_WIDTH / 2f, 24f + h / 2f + 5f, Paint().apply {
            isAntiAlias = true; textSize = 13f; color = COL_TITLE; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        })
    }

    private fun drawHeaderBox(canvas: Canvas, label: String, left: Float, top: Float, right: Float, bottom: Float) {
        val rect = RectF(left, top, right, bottom)
        canvas.drawRoundRect(rect, 10f, 10f, Paint().apply { color = Color.parseColor("#FDF3DC"); style = Paint.Style.FILL })
        canvas.drawRoundRect(rect, 10f, 10f, Paint().apply { color = Color.parseColor("#D9C9A3"); style = Paint.Style.STROKE; strokeWidth = 1.5f })
        val p = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD }
        val midY = (top + bottom) / 2f + 4f
        canvas.drawText(label, left + 10f, midY, p)
        canvas.drawLine(left + 10f + p.measureText(label) + 6f, midY - 2f, right - 10f, midY - 2f,
            Paint().apply { color = Color.parseColor("#C9B98F"); strokeWidth = 1f })
    }

    private fun drawSectionLabel(canvas: Canvas, text: String, left: Float, width: Float, textY: Float, lineY: Float, color: Int) {
        canvas.drawText(text, left + width / 2f, textY, Paint().apply {
            isAntiAlias = true; this.color = color; textSize = 12f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        })
        canvas.drawLine(left, lineY, left + width, lineY, Paint().apply { this.color = color; strokeWidth = 2f })
    }

    private fun drawLostLettersBox(canvas: Canvas, top: Float, letters: Set<String>, font: Typeface) {
        val left = 40f; val right = PAGE_WIDTH - 40f; val bottom = top + 46f
        val rect = RectF(left, top, right, bottom)
        canvas.drawRoundRect(rect, 10f, 10f, Paint().apply { color = Color.parseColor("#FFF8E7"); style = Paint.Style.FILL })
        canvas.drawRoundRect(rect, 10f, 10f, Paint().apply { color = Color.parseColor("#E6B450"); style = Paint.Style.STROKE; strokeWidth = 1.5f })

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 13f; color = Color.parseColor("#B45309"); typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText("Гэтыя літары згубіліся:", left + 14f, top + 28f, titlePaint)

        val size = 26f; val gap = 6f
        var x = left + 14f + titlePaint.measureText("Гэтыя літары згубіліся:") + 16f
        val y = top + 10f
        val letterPaint = Paint().apply {
            isAntiAlias = true; textSize = 12f; color = COL_TEXT; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        }
        val dashed = Paint().apply {
            color = Color.parseColor("#E6B450"); style = Paint.Style.STROKE; strokeWidth = 1.5f
            pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
        }
        for (l in letters) {
            if (x + size > right - 14f) break
            canvas.drawRoundRect(RectF(x, y, x + size, y + size), 6f, 6f, dashed)
            canvas.drawText(l, x + size / 2f, y + size / 2f - ((letterPaint.descent() + letterPaint.ascent()) / 2f), letterPaint)
            x += size + gap
        }
    }

    private fun drawLegendCard(canvas: Canvas, top: Float, colored: Boolean) {
        val left = 40f; val right = PAGE_WIDTH - 40f; val bottom = 560f
        val card = RectF(left, top, right, bottom)
        canvas.drawRoundRect(card, 14f, 14f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(card, 14f, 14f, Paint().apply { color = Color.parseColor("#E3E3E3"); style = Paint.Style.STROKE; strokeWidth = 1f })

        val col1 = left + 26f
        val col2 = left + (right - left) * 0.52f
        val lh = 30f
        var y = top + 34f

        legendItem(canvas, col1, y, colored, LegendKind.RED, "галосныя", " — А О У Ы Э — пасля цвёрдых,", "Я Ё Ю І Е — пасля мяккіх"); y += lh + 16f
        legendItem(canvas, col1, y, colored, LegendKind.GREEN, "заўсёды мяккія", " — Й ДЗ Ц Ч"); y += lh
        legendItem(canvas, col1, y, colored, LegendKind.WHITE, "гука не абазначае", " — Ь"); y += lh
        legendItem(canvas, col1, y, colored, LegendKind.ICON_HEADPHONES, "", "ніжні рад зычных — глухія")

        y = top + 34f
        legendItem(canvas, col2, y, colored, LegendKind.BLUE, "заўсёды цвёрдыя", " — Р Ў Д ДЖ Ж Т Ц Ч Ш"); y += lh
        legendItem(canvas, col2, y, colored, LegendKind.BOTH, "цвёрдыя або мяккія", " — астатнія зычныя"); y += lh
        legendItem(canvas, col2, y, colored, LegendKind.ICON_BELL, "", "верхні рад зычных — звонкія")
    }

    private enum class LegendKind { RED, BLUE, GREEN, WHITE, BOTH, ICON_BELL, ICON_HEADPHONES }

    private fun legendItem(canvas: Canvas, x: Float, y: Float, colored: Boolean, kind: LegendKind, bold: String, rest: String, secondLine: String? = null) {
        val box = 16f
        val r = RectF(x, y - 12f, x + box, y + 4f)
        when (kind) {
            LegendKind.ICON_BELL, LegendKind.ICON_HEADPHONES -> {
                canvas.drawText(if (kind == LegendKind.ICON_BELL) "🔔" else "🎧", x + box / 2f, y + 3f,
                    Paint().apply { isAntiAlias = true; textSize = 16f; textAlign = Paint.Align.CENTER })
            }
            LegendKind.BOTH -> {
                if (colored) {
                    canvas.drawRoundRect(r, 4f, 4f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
                    val clip = Path().apply { addRoundRect(r, 4f, 4f, Path.Direction.CW) }
                    canvas.save(); canvas.clipPath(clip)
                    canvas.drawPath(Path().apply { moveTo(r.left, r.top); lineTo(r.right, r.top); lineTo(r.left, r.bottom); close() },
                        Paint().apply { color = COL_BLUE; style = Paint.Style.FILL })
                    canvas.drawPath(Path().apply { moveTo(r.right, r.top); lineTo(r.right, r.bottom); lineTo(r.left, r.bottom); close() },
                        Paint().apply { color = COL_GREEN; style = Paint.Style.FILL })
                    canvas.restore()
                } else drawCheckbox(canvas, r)
            }
            else -> {
                val c = when (kind) {
                    LegendKind.RED -> COL_RED
                    LegendKind.BLUE -> COL_BLUE
                    LegendKind.GREEN -> COL_GREEN
                    else -> Color.WHITE
                }
                if (colored) {
                    canvas.drawRoundRect(r, 4f, 4f, Paint().apply { color = c; style = Paint.Style.FILL })
                    if (kind == LegendKind.WHITE) {
                        canvas.drawRoundRect(r, 4f, 4f, Paint().apply { color = COL_BORDER; style = Paint.Style.STROKE; strokeWidth = 1.5f })
                    }
                } else drawCheckbox(canvas, r)
            }
        }

        val textX = x + box + 8f
        val boldP = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.parseColor("#333333"); typeface = Typeface.DEFAULT_BOLD }
        val restP = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.parseColor("#555555"); typeface = Typeface.DEFAULT }
        canvas.drawText(bold, textX, y, boldP)
        canvas.drawText(rest, textX + boldP.measureText(bold), y, restP)
        if (secondLine != null) canvas.drawText(secondLine, textX, y + 16f, restP)
    }

    private fun drawCheckbox(canvas: Canvas, r: RectF) {
        canvas.drawRoundRect(r, 4f, 4f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(r, 4f, 4f, Paint().apply { color = COL_BORDER; style = Paint.Style.STROKE; strokeWidth = 1.5f })
    }

    data class BoardPage(
        val title: String,
        val subtitle: String,
        val category: String,
        val categoryColor: Int,
        val rows: List<List<RibbonByLetter>>,
        val showBell: Boolean,
        val showHeadphones: Boolean,
        val rowAtBottom: Boolean = false,
        val rightRows: List<List<RibbonByLetter>>? = null,
        val rightTitle: String? = null
    )

    private fun getBoardPages(): List<BoardPage> {
        val sonorants = RibbonByData.topConsonants.subList(0, 6)        
        val pairedVoiced = RibbonByData.topConsonants.subList(6, 14)     
        val pairedVoiceless = RibbonByData.bottomConsonants.subList(0, 8) 
        val unpairedVoiceless = RibbonByData.bottomConsonants.subList(8, 9) 
        val signsVertical = RibbonByData.signs.map { listOf(it) }

        return listOf(
            BoardPage(
                title = "Галосныя",
                subtitle = "верхні рад — пасля цвёрдых зычных, ніжні — пасля мяккіх",
                category = "галосныя", categoryColor = COL_RED,
                rows = listOf(RibbonByData.topVowels, RibbonByData.bottomVowels),
                showBell = false, showHeadphones = false
            ),
            BoardPage(
                title = "Звонкія непарныя",
                subtitle = "звонкія зычныя без глухой пары",
                category = "зычныя", categoryColor = COL_BLUE,
                rows = listOf(sonorants),
                showBell = true, showHeadphones = true, rowAtBottom = false
            ),
            BoardPage(
                title = "Звонкія і глухія пары",
                subtitle = "звонкі гук зверху, яго глухая пара знізу",
                category = "зычныя", categoryColor = COL_BLUE,
                rows = listOf(pairedVoiced, pairedVoiceless),
                showBell = true, showHeadphones = true
            ),
            BoardPage(
                title = "Глухія непарныя і мяккі знак",
                subtitle = "глухія зычныя без звонкай пары, Ь гука не абазначае",
                category = "зычныя", categoryColor = COL_BLUE,
                rows = listOf(unpairedVoiceless),
                showBell = true, showHeadphones = true, rowAtBottom = true,
                rightRows = signsVertical, rightTitle = "знакі"
            )
        )
    }

    private fun drawBoardPage(canvas: Canvas, config: RibbonByConfig, page: BoardPage, pageNum: Int, totalPages: Int, context: Context) {
        drawBackground(canvas, config)
        val titleFont = ResourcesCompat.getFont(context, R.font.caveat_regular) ?: Typeface.DEFAULT
        val font = Typeface.DEFAULT

        canvas.drawText(page.title, PAGE_WIDTH / 2f, 62f, Paint().apply {
            isAntiAlias = true; textSize = 34f; color = COL_TITLE; typeface = titleFont; textAlign = Paint.Align.CENTER
        })
        canvas.drawText(page.subtitle, PAGE_WIDTH / 2f, 82f, Paint().apply {
            isAntiAlias = true; textSize = 11f; color = COL_SUB
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC); textAlign = Paint.Align.CENTER
        })

        val gap = 10f
        val maxColsLeft = page.rows.maxOf { it.size }
        val rowCount = page.rows.size
        val reservedRight = if (page.rightRows != null) 190f else 0f
        val availableWidth = PAGE_WIDTH - 100f - reservedRight
        val gridTop = 115f; val gridBottom = 395f

        val cell = (availableWidth / maxColsLeft - gap)
            .coerceAtMost((gridBottom - gridTop) / rowCount - gap)
            .coerceAtMost(125f)

        val colW = cell + gap
        val rowH = cell + gap

        val totalWidth = maxColsLeft * colW - gap
        val baseX = if (page.rightRows != null) 50f else (PAGE_WIDTH - totalWidth) / 2f

        val rowY = if (rowCount == 2) gridTop
        else if (page.rowAtBottom) gridBottom - cell else gridTop

        val rowWidth = page.rows[0].size * colW - gap
        val rowStartX = baseX + (totalWidth - rowWidth) / 2f
        drawSectionLabel(canvas, page.category, rowStartX, rowWidth, rowY - 22f, rowY - 12f, page.categoryColor)

        val iconPaint = Paint().apply { isAntiAlias = true; textSize = 24f; textAlign = Paint.Align.CENTER }
        if (page.showBell) canvas.drawText("🔔", rowStartX - 30f, gridTop + cell / 2f + 8f, iconPaint)
        if (page.showHeadphones) canvas.drawText("🎧", rowStartX - 30f, gridBottom - cell / 2f + 8f, iconPaint)

        page.rows.forEachIndexed { rowIndex, rowLetters ->
            val y = if (rowCount == 2) gridTop + rowIndex * rowH else rowY
            rowLetters.forEachIndexed { colIndex, letter ->
                drawColoredCell(canvas, letter, config, rowStartX + colIndex * colW, y, cell, cell, font,
                    filled = true, radius = 18f, textRatio = 0.38f)
            }
        }

        if (page.rightRows != null && page.rightTitle != null) {
            val rightX = PAGE_WIDTH - 50f - cell
            val rightTotalH = page.rightRows.size * rowH - gap
            val rightStartY = gridTop + (gridBottom - gridTop - rightTotalH) / 2f
            drawSectionLabel(canvas, page.rightTitle, rightX, cell, rightStartY - 22f, rightStartY - 12f, Color.parseColor("#8D6E63"))
            page.rightRows.forEachIndexed { i, rowLetters ->
                rowLetters.forEach { letter ->
                    drawColoredCell(canvas, letter, config, rightX, rightStartY + i * rowH, cell, cell, font,
                        filled = true, radius = 18f, textRatio = 0.38f)
                }
            }
        }

        canvas.drawText(
            "Ліст $pageNum з $totalPages. Павесьце лісты ў рад па парадку — атрымаецца стужка літар ва ўсю дошку",
            PAGE_WIDTH / 2f, 428f, Paint().apply {
                isAntiAlias = true; textSize = 11f; color = COL_SUB
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC); textAlign = Paint.Align.CENTER
            })
    }
}
