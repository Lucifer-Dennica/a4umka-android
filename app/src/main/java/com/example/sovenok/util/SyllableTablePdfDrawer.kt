package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.*
import kotlin.random.Random

object SyllableTablePdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val VOWELS = setOf("А", "О", "У", "Ы", "Э", "Я", "Ё", "Ю", "И", "Е")

    fun generatePreview(config: SyllableTableConfig, context: Context): List<Bitmap> {
        val renderers = buildPages(config)
        return renderers.map { renderer ->
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            renderer(canvas)
            bmp
        }
    }

    fun drawDocument(document: PdfDocument, config: SyllableTableConfig, context: Context) {
        val renderers = buildPages(config)
        renderers.forEachIndexed { i, renderer ->
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), i + 1).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            renderer(page.canvas)
            document.finishPage(page)
        }
    }

    private fun buildPages(config: SyllableTableConfig): List<(Canvas) -> Unit> {
        if (config.workType == SyllableWorkType.TABLE) {
            return listOf { canvas -> drawTablePage(canvas, config) }
        }
        val syllables = buildCardSyllables(config)
        if (syllables.isEmpty()) {
            return listOf { canvas -> drawEmptyMessage(canvas) }
        }
        val chunks = syllables.chunked(4)
        return chunks.mapIndexed { idx, chunk ->
            { canvas -> drawCardsPage(canvas, config, chunk, idx + 1, chunks.size) }
        }
    }

    private fun drawEmptyMessage(canvas: Canvas) {
        val paint = Paint().apply { isAntiAlias = true; textSize = 20f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("Выберите хотя бы одну букву", PAGE_WIDTH / 2f, PAGE_HEIGHT / 2f, paint)
    }

    // Слог для таблицы; null = пустая клетка
    private fun buildSyllable(row: String, vowel: String, config: SyllableTableConfig): String? {
        if (config.syllableType == SyllableType.CLUSTER) {
            if (!SyllableTableData.isClusterValid(row, vowel)) return null
            return (row + vowel.lowercase()).uppercase()
        }
        if (!SyllableTableData.isValidSyllable(row, vowel)) return null
        return when (config.syllableType) {
            SyllableType.OPEN -> (row + vowel.lowercase()).uppercase()
            SyllableType.REVERSE -> (vowel + row.lowercase()).uppercase()
            SyllableType.CLOSED -> (row + vowel.lowercase() + config.closedSuffix.lowercase()).uppercase()
            else -> null
        }
    }

    // Слоги для карточек: только 2-буквенные (открытый/обратный), закрытый/стечение → открытый
    private fun buildCardSyllables(config: SyllableTableConfig): List<String> {
        val vowels = SyllableTableData.getVowels(config.vowelStep)
        val consonants = config.consonants.toList().sorted()
        val type = if (config.syllableType == SyllableType.CLOSED || config.syllableType == SyllableType.CLUSTER)
            SyllableType.OPEN else config.syllableType
        val list = mutableListOf<String>()
        for (cons in consonants) for (vowel in vowels) {
            if (!SyllableTableData.isValidSyllable(cons, vowel)) continue
            list.add(if (type == SyllableType.OPEN) (cons + vowel.lowercase()).uppercase()
            else (vowel + cons.lowercase()).uppercase())
        }
        if (config.shuffle) list.shuffle()
        return list
    }

    // Рисуем слог посимвольно: гласные красные, остальные синие
    private fun drawColored(canvas: Canvas, text: String, cx: Float, y: Float, size: Float, blue: Int, red: Int) {
        val paint = Paint().apply { isAntiAlias = true; textSize = size; typeface = Typeface.DEFAULT_BOLD }
        var total = 0f
        for (ch in text) total += paint.measureText(ch.toString())
        var x = cx - total / 2f
        for (ch in text) {
            val s = ch.toString()
            paint.color = if (VOWELS.contains(s)) red else blue
            val w = paint.measureText(s)
            canvas.drawText(s, x, y, paint)
            x += w
        }
    }

    // Подгоняем размер текста под ширину карточки
    private fun drawColoredFit(canvas: Canvas, text: String, cx: Float, y: Float, maxWidth: Float, blue: Int, red: Int) {
        var size = 90f
        val probe = Paint().apply { isAntiAlias = true; typeface = Typeface.DEFAULT_BOLD }
        while (size > 24f) {
            probe.textSize = size
            var w = 0f
            for (ch in text) w += probe.measureText(ch.toString())
            if (w <= maxWidth) break
            size -= 4f
        }
        drawColored(canvas, text, cx, y, size, blue, red)
    }

    private fun frameColors(color: CardFrameColor): Pair<Int, Int> = when (color) {
        CardFrameColor.NEUTRAL -> Color.parseColor("#C8A97A") to Color.parseColor("#DDDDDD")
        CardFrameColor.GREEN -> Color.parseColor("#66BB6A") to Color.parseColor("#C8E6C9")
        CardFrameColor.BLUE -> Color.parseColor("#42A5F5") to Color.parseColor("#BBDEFB")
        CardFrameColor.RED -> Color.parseColor("#EF5350") to Color.parseColor("#FFCDD2")
    }

    private fun drawTablePage(canvas: Canvas, config: SyllableTableConfig) {
        val margin = 40f
        val textColor = Color.parseColor("#33691E")
        val redColor = Color.parseColor("#D32F2F")
        val blueColor = Color.parseColor("#1976D2")

        val rows = if (config.syllableType == SyllableType.CLUSTER)
            config.clusters.toList().sorted() else config.consonants.toList().sorted()
        if (rows.isEmpty()) { drawEmptyMessage(canvas); return }

        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        canvas.drawText("Дата:", margin, 40f, headerPaint)
        canvas.drawLine(margin + 30f, 42f, margin + 100f, 42f, linePaint)

        val lettersStr = "Буквы: " + rows.joinToString(" ")
        val lettersWidth = headerPaint.measureText(lettersStr)
        val rectPaint = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - lettersWidth / 2f - 10f, 25f, PAGE_WIDTH / 2f + lettersWidth / 2f + 10f, 45f), 5f, 5f, rectPaint)
        canvas.drawText(lettersStr, PAGE_WIDTH / 2f - lettersWidth / 2f, 40f, headerPaint)

        canvas.drawText("Время:", PAGE_WIDTH - 120f, 40f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - 85f, 42f, PAGE_WIDTH - margin, 42f, linePaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 28f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Слоговая таблица", PAGE_WIDTH / 2f, 90f, titlePaint)

        val subtitleText = when (config.syllableType) {
            SyllableType.OPEN -> "читай слоги по строкам • прочитал строку — закрась кружочек"
            SyllableType.REVERSE -> "обратные слоги: гласная впереди • прочитал строку — закрась кружочек"
            SyllableType.CLOSED -> "закрытые слоги: третья буква в конце • прочитал строку — закрась кружочек"
            SyllableType.CLUSTER -> "слоги со стечением согласных — читай не спеша • прочитал строку — закрась кружочек"
        }
        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText(subtitleText, PAGE_WIDTH / 2f, 110f, subtitlePaint)

        val vowels = SyllableTableData.getVowels(config.vowelStep)
        val cols = vowels.size
        val tableTop = 160f
        val tableLeft = margin + 40f
        val tableRight = PAGE_WIDTH - margin
        val tableWidth = tableRight - tableLeft
        val circleColW = 36f
        val gridW = tableWidth - circleColW
        val cellW = gridW / cols
        val tableBottom = PAGE_HEIGHT - 150f
        val cellH = ((tableBottom - tableTop) / rows.size).coerceAtMost(110f)

        var sylSize = 22f
        val probe = Paint().apply { isAntiAlias = true; typeface = Typeface.DEFAULT_BOLD }
        val longest = if (config.syllableType == SyllableType.CLUSTER) "СТЫ" else "ЛЫР"
        while (sylSize > 10f) {
            probe.textSize = sylSize
            if (probe.measureText(longest) <= cellW - 8f) break
            sylSize -= 1f
        }

        val gridPaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f; style = Paint.Style.STROKE }
        val consPaint = Paint().apply { isAntiAlias = true; textSize = sylSize; color = blueColor; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val headerSize = if (cols > 6) 16f else 22f
        val vowelPaint = Paint().apply { isAntiAlias = true; textSize = headerSize; color = redColor; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val circlePaint = Paint().apply { color = Color.GRAY; style = Paint.Style.STROKE; strokeWidth = 1.5f }

        if (!config.shuffle) {
            for (c in 0 until cols) {
                val x = tableLeft + c * cellW + cellW / 2f
                canvas.drawText(vowels[c], x, tableTop - 10f, vowelPaint)
            }
        }

        val tableHeight = cellH * rows.size
        canvas.drawRect(tableLeft, tableTop, tableLeft + tableWidth, tableTop + tableHeight, gridPaint)
        for (c in 1 until cols) {
            val x = tableLeft + c * cellW
            canvas.drawLine(x, tableTop, x, tableTop + tableHeight, gridPaint)
        }
        canvas.drawLine(tableLeft + gridW, tableTop, tableLeft + gridW, tableTop + tableHeight, gridPaint)

        val allSyllables = mutableListOf<String>()

        for (r in rows.indices) {
            val y = tableTop + r * cellH
            val rowLabel = rows[r]
            val rowVowels = if (config.shuffle) vowels.shuffled() else vowels
            if (r > 0) canvas.drawLine(tableLeft, y, tableLeft + tableWidth, y, gridPaint)

            canvas.drawText(rowLabel, tableLeft - 20f, y + cellH / 2f + sylSize / 3f, consPaint)
            canvas.drawCircle(tableLeft + gridW + circleColW / 2f, y + cellH / 2f, 8f, circlePaint)

            for (c in 0 until cols) {
                val x = tableLeft + c * cellW
                val vowel = rowVowels[c]
                val syl = buildSyllable(rowLabel, vowel, config)
                if (syl != null) {
                    allSyllables.add(syl)
                    drawColored(canvas, syl, x + cellW / 2f, y + cellH / 2f + sylSize / 3f, sylSize, blueColor, redColor)
                    if (config.syllableOfTheDay && r == 1 && c == 2) {
                        val starPaint = Paint().apply { color = Color.parseColor("#FFC107"); style = Paint.Style.STROKE; strokeWidth = 2f }
                        canvas.drawRect(x + 2f, y + 2f, x + cellW - 2f, y + cellH - 2f, starPaint)
                        val starText = Paint().apply { isAntiAlias = true; textSize = 18f; color = Color.parseColor("#FFC107"); typeface = Typeface.DEFAULT_BOLD }
                        canvas.drawText("★", x + cellW - 18f, y + 22f, starText)
                    }
                }
            }
        }

        if (config.findGame && allSyllables.isNotEmpty()) {
            val bottomY = PAGE_HEIGHT - 80f
            val findPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
            canvas.drawText("🔍 Найди и обведи в таблице слоги:", margin, bottomY, findPaint)

            val rnd = if (config.findSeed == 0) Random else Random(config.findSeed)
            val picked = allSyllables.shuffled(rnd).distinct().take(3)

            val boxPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f }
            val boxProbe = Paint().apply { isAntiAlias = true; textSize = sylSize; typeface = Typeface.DEFAULT_BOLD }
            val gap = 12f
            val widths = picked.map { boxProbe.measureText(it) + 24f }
            val totalW = widths.sum() + gap * (picked.size - 1)
            var xOffset = PAGE_WIDTH - margin - totalW
            val labelEnd = margin + findPaint.measureText("🔍 Найди и обведи в таблице слоги:") + 10f
            if (xOffset < labelEnd) xOffset = labelEnd

            picked.forEachIndexed { i, syl ->
                val w = widths[i]
                canvas.drawRoundRect(RectF(xOffset, bottomY - 18f, xOffset + w, bottomY + 6f), 5f, 5f, boxPaint)
                drawColored(canvas, syl, xOffset + w / 2f, bottomY, sylSize, blueColor, redColor)
                xOffset += w + gap
            }
        }
    }

    private fun drawCardsPage(canvas: Canvas, config: SyllableTableConfig, syllables: List<String>, pageIdx: Int, pageCount: Int) {
        val margin = 40f
        val textColor = Color.parseColor("#33691E")
        val redColor = Color.parseColor("#D32F2F")
        val blueColor = Color.parseColor("#1976D2")

        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        canvas.drawText("Дата:", margin, 40f, headerPaint)
        canvas.drawLine(margin + 30f, 42f, margin + 100f, 42f, linePaint)

        val consonants = config.consonants.toList().sorted()
        val lettersStr = "Буквы: " + consonants.joinToString(" ")
        val lw = headerPaint.measureText(lettersStr)
        val chipPaint = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - lw / 2f - 10f, 25f, PAGE_WIDTH / 2f + lw / 2f + 10f, 45f), 5f, 5f, chipPaint)
        canvas.drawText(lettersStr, PAGE_WIDTH / 2f - lw / 2f, 40f, headerPaint)

        val pageStr = "Лист $pageIdx / $pageCount"
        val pw = headerPaint.measureText(pageStr)
        val pageChipPaint = Paint().apply { color = Color.parseColor("#F5E6C8"); style = Paint.Style.FILL }
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - pw - 16f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, pageChipPaint)
        canvas.drawText(pageStr, PAGE_WIDTH - margin - pw - 8f, 40f, headerPaint)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 28f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Слоговые карточки", PAGE_WIDTH / 2f, 90f, titlePaint)
        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("вырежьте карточки по контуру · читайте и составляйте слова", PAGE_WIDTH / 2f, 110f, subtitlePaint)

        val (outerColor, innerColor) = frameColors(config.cardFrameColor)
        val gap = 24f
        val top = 140f
        val bottom = PAGE_HEIGHT - 40f
        val cardW = (PAGE_WIDTH - margin * 2 - gap) / 2f
        val cardH = (bottom - top - gap) / 2f
        val dashPaint = Paint().apply {
            isAntiAlias = true; color = outerColor; style = Paint.Style.STROKE; strokeWidth = 1.5f
            pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
        }
        val innerPaint = Paint().apply { isAntiAlias = true; color = innerColor; style = Paint.Style.STROKE; strokeWidth = 2f }

        for (i in 0 until 4) {
            val col = i % 2
            val row = i / 2
            val left = margin + col * (cardW + gap)
            val t = top + row * (cardH + gap)
            canvas.drawRoundRect(RectF(left, t, left + cardW, t + cardH), 14f, 14f, dashPaint)
            canvas.drawRoundRect(RectF(left + 10f, t + 10f, left + cardW - 10f, t + cardH - 10f), 12f, 12f, innerPaint)
            if (i < syllables.size) {
                drawColoredFit(canvas, syllables[i], left + cardW / 2f, t + cardH / 2f + 28f, cardW * 0.72f, blueColor, redColor)
            }
        }
    }
}
