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

object SyllableTablePdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val VOWELS = setOf("А", "О", "У", "Ы", "Э", "Я", "Ё", "Ю", "И", "Е")

    fun generatePreview(config: SyllableTableConfig, context: Context): List<Bitmap> {
        val scale = 1f
        val pw = (PAGE_WIDTH * scale).toInt()
        val ph = (PAGE_HEIGHT * scale).toInt()
        val bmp = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.scale(scale, scale)
        canvas.drawColor(Color.parseColor("#FAFAFA"))
        drawPage(canvas, config)
        return listOf(bmp)
    }

    fun drawDocument(document: PdfDocument, config: SyllableTableConfig, context: Context) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), 1).create()
        val page = document.startPage(pageInfo)
        page.canvas.drawColor(Color.parseColor("#FAFAFA"))
        drawPage(page.canvas, config)
        document.finishPage(page)
    }

    // Собираем слог по типу; null = клетка пустая (запрещённое сочетание)
    private fun buildSyllable(cons: String, vowel: String, config: SyllableTableConfig): String? {
        if (config.syllableType == SyllableType.CLUSTER) {
            val cluster = config.clusterList.firstOrNull() ?: "СТ"
            return (cluster.lowercase() + vowel.lowercase()).uppercase()
        }
        if (!SyllableTableData.isValidSyllable(cons, vowel)) return null
        return when (config.syllableType) {
            SyllableType.OPEN -> (cons + vowel.lowercase()).uppercase()
            SyllableType.REVERSE -> (vowel + cons.lowercase()).uppercase()
            SyllableType.CLOSED -> (cons + vowel.lowercase() + config.closedSuffix.lowercase()).uppercase()
            else -> null
        }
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

    private fun drawPage(canvas: Canvas, config: SyllableTableConfig) {
        val margin = 40f
        val textColor = Color.parseColor("#33691E")
        val redColor = Color.parseColor("#D32F2F")
        val blueColor = Color.parseColor("#1976D2")

        if (config.consonants.isEmpty()) {
            val paint = Paint().apply { isAntiAlias = true; textSize = 20f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
            canvas.drawText("Выберите хотя бы одну согласную букву", PAGE_WIDTH / 2f, PAGE_HEIGHT / 2f, paint)
            return
        }

        if (config.workType == SyllableWorkType.TABLE) {
            val consonants = config.consonants.toList().sorted()
            val vowels = SyllableTableData.getVowels(config.vowelStep)
            val cols = vowels.size
            val rows = consonants.size

            // ===== Шапка: Дата / Буквы / Время =====
            val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT }
            val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
            canvas.drawText("Дата:", margin, 40f, headerPaint)
            canvas.drawLine(margin + 30f, 42f, margin + 100f, 42f, linePaint)

            val lettersStr = "Буквы: " + consonants.joinToString(" ")
            val lettersWidth = headerPaint.measureText(lettersStr)
            val rectPaint = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
            canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - lettersWidth / 2f - 10f, 25f, PAGE_WIDTH / 2f + lettersWidth / 2f + 10f, 45f), 5f, 5f, rectPaint)
            canvas.drawText(lettersStr, PAGE_WIDTH / 2f - lettersWidth / 2f, 40f, headerPaint)

            canvas.drawText("Время:", PAGE_WIDTH - 120f, 40f, headerPaint)
            canvas.drawLine(PAGE_WIDTH - 85f, 42f, PAGE_WIDTH - margin, 42f, linePaint)

            // ===== Заголовок и подзаголовок =====
            val titlePaint = Paint().apply {
                isAntiAlias = true; textSize = 28f; color = textColor
                typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Слоговая таблица", PAGE_WIDTH / 2f, 90f, titlePaint)

            val subtitleText = when (config.syllableType) {
                SyllableType.OPEN -> "читай слоги по строкам • прочитал строку — закрась кружочек"
                SyllableType.REVERSE -> "обратные слоги: гласная впереди • прочитал строку — закрась кружочек"
                SyllableType.CLOSED -> "закрытые слоги: третья буква в конце • прочитал строку — закрась кружочек"
                SyllableType.CLUSTER -> "стечение согласных • прочитал строку — закрась кружочек"
            }
            val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
            canvas.drawText(subtitleText, PAGE_WIDTH / 2f, 110f, subtitlePaint)

            // ===== Геометрия таблицы =====
            val tableTop = 160f
            val tableLeft = margin + 30f
            val tableRight = PAGE_WIDTH - margin
            val tableWidth = tableRight - tableLeft
            val circleColW = 36f
            val gridW = tableWidth - circleColW
            val cellW = gridW / cols
            val tableBottom = PAGE_HEIGHT - 150f
            val cellH = ((tableBottom - tableTop) / rows.coerceAtLeast(1)).coerceAtMost(110f)

            // Динамический размер шрифта: при 10 гласных клетки узкие — уменьшаем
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

            val tableHeight = cellH * rows

            // Заголовки-гласные (красные), сверху таблицы
            if (!config.shuffle) {
                for (c in 0 until cols) {
                    val x = tableLeft + c * cellW + cellW / 2f
                    canvas.drawText(vowels[c], x, tableTop - 10f, vowelPaint)
                }
            }

            // Сетка рисуем ОДИН раз — аккуратно, без двойных линий
            canvas.drawRect(tableLeft, tableTop, tableLeft + tableWidth, tableTop + tableHeight, gridPaint)
            for (c in 1 until cols) {
                val x = tableLeft + c * cellW
                canvas.drawLine(x, tableTop, x, tableTop + tableHeight, gridPaint)
            }
            // Линия, отделяющая колонку с кружочками — кружки теперь часть таблицы
            canvas.drawLine(tableLeft + gridW, tableTop, tableLeft + gridW, tableTop + tableHeight, gridPaint)

            val allSyllables = mutableListOf<String>()

            for (r in 0 until rows) {
                val y = tableTop + r * cellH
                val cons = consonants[r]
                val rowVowels = if (config.shuffle) vowels.shuffled() else vowels

                if (r > 0) canvas.drawLine(tableLeft, y, tableLeft + tableWidth, y, gridPaint)

                canvas.drawText(cons, tableLeft - 15f, y + cellH / 2f + sylSize / 3f, consPaint)
                // Кружочек ВНУТРИ таблицы, по центру своей колонки
                canvas.drawCircle(tableLeft + gridW + circleColW / 2f, y + cellH / 2f, 8f, circlePaint)

                for (c in 0 until cols) {
                    val x = tableLeft + c * cellW
                    val vowel = rowVowels[c]
                    val syl = buildSyllable(cons, vowel, config)
                    if (syl != null) {
                        allSyllables.add(syl)
                        drawColored(canvas, syl, x + cellW / 2f, y + cellH / 2f + sylSize / 3f, sylSize, blueColor, redColor)
                        if (config.syllableOfTheDay && r == 1 && c == 2) {
                            val starPaint = Paint().apply { color = Color.parseColor("#FFC107"); style = Paint.Style.STROKE; strokeWidth = 2f }
                            canvas.drawRect(x + 2f, y + 2f, x + cellW - 2f, y + cellH - 2f, starPaint)
                            canvas.drawText("★", x + cellW - 4f, y + 8f, Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.parseColor("#FFC107") })
                        }
                    }
                }
            }

            // ===== Игра «найди слог»: реальные слоги из таблицы, справа, цветные =====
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
                // не лезем на подпись
                val labelEnd = margin + findPaint.measureText("🔍 Найди и обведи в таблице слоги:") + 10f
                if (xOffset < labelEnd) xOffset = labelEnd

                picked.forEachIndexed { i, syl ->
                    val w = widths[i]
                    canvas.drawRoundRect(RectF(xOffset, bottomY - 18f, xOffset + w, bottomY + 6f), 5f, 5f, boxPaint)
                    drawColored(canvas, syl, xOffset + w / 2f, bottomY, sylSize, blueColor, redColor)
                    xOffset += w + gap
                }
            }
        } else {
            // ===== РЕЖИМ КАРТОЧЕК — без изменений =====
            val titlePaint = Paint().apply {
                isAntiAlias = true; textSize = 24f; color = textColor
                typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Слоговые карточки", PAGE_WIDTH / 2f, 50f, titlePaint)
            val vowels = SyllableTableData.getVowels(config.vowelStep)
            val consonants = config.consonants.toList().sorted()
            val allSyllables = mutableListOf<String>()
            for (cons in consonants) {
                for (vowel in vowels) {
                    if (SyllableTableData.isValidSyllable(cons, vowel)) {
                        allSyllables.add((cons + vowel.lowercase()).uppercase())
                    }
                }
            }
            if (config.shuffle) allSyllables.shuffle()
            val margin = 40f
            val cardW = (PAGE_WIDTH - margin * 2 - 20f) / 2f
            val cardH = (PAGE_HEIGHT - 80f - 20f) / 2f
            val borderPaint = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 2f }
            val textPaint = Paint().apply { isAntiAlias = true; textSize = 48f; color = textColor; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
            for (i in 0 until 4) {
                val col = i % 2
                val row = i / 2
                val left = margin + col * (cardW + 20f)
                val top = 80f + row * (cardH + 20f)
                canvas.drawRect(left, top, left + cardW, top + cardH, borderPaint)
                if (i < allSyllables.size) {
                    canvas.drawText(allSyllables[i], left + cardW / 2f, top + cardH / 2f + 15f, textPaint)
                }
            }
        }
    }
}
