package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.*

object WordStructurePdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val cardColor = Color.WHITE
    private val borderColor = Color.parseColor("#D4D4C8")
    private val textColor = Color.parseColor("#333333")
    private val numBgColor = Color.parseColor("#4A7A40")
    private val titleColor = Color.parseColor("#4A7A40")
    private val ruleBorderColor = Color.parseColor("#B5B5A8")
    private val morphemeColor = Color.parseColor("#4A7A40")
    private val answerColor = Color.parseColor("#D32F2F")
    private val grayColor = Color.GRAY

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    fun generatePreview(config: WordStructureConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        buildPages(config).forEach { (tasks, isAns, n) ->
            val bmp = newBitmap()
            drawWorksheet(Canvas(bmp), tasks, config, isAns, n)
            pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: WordStructureConfig, context: Context) {
        var pageNum = 1
        buildPages(config).forEach { (tasks, isAns, n) ->
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(info)
            page.canvas.drawColor(Color.WHITE)
            drawWorksheet(page.canvas, tasks, config, isAns, n)
            document.finishPage(page)
        }
    }

    private fun buildPages(config: WordStructureConfig): List<Triple<List<Any>, Boolean, Int>> {
        val list = mutableListOf<Triple<List<Any>, Boolean, Int>>()
        for (i in 0 until config.sheetsCount) {
            val tasks = WordStructureData.getRandomTasks(config.copy(randomSeed = config.randomSeed + i))
            list.add(Triple(tasks, false, i + 1))
            if (config.showAnswers) list.add(Triple(tasks, true, i + 1))
        }
        return list
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)
        return bmp
    }

    private fun drawWorksheet(canvas: Canvas, tasks: List<Any>, config: WordStructureConfig, isAnswer: Boolean, sheetNumber: Int) {
        val margin = 40f
        drawHeader(canvas, margin, isAnswer)

        val usableWidth = PAGE_WIDTH - margin * 2
        var cardTop = 120f
        if (!isAnswer && config.showMemo) {
            drawMemoBox(canvas, margin, 108f, usableWidth)
            cardTop = 222f
        }

        val cols = 2
        val colGap = 16f
        val colW = (usableWidth - colGap) / cols
        val rowGap = 8f
        val bottomLimit = PAGE_HEIGHT - 28f
        val rows = (tasks.size + cols - 1) / cols
        val availH = bottomLimit - cardTop
        val cardH = ((availH - rowGap * (rows - 1)) / rows).coerceAtLeast(64f).coerceAtMost(100f)

        val numBgPaint = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numCircleText = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val cardBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val linePaint = Paint().apply { color = borderColor; strokeWidth = 1f }

        tasks.forEachIndexed { index, task ->
            val col = index % cols
            val row = index / cols
            val left = margin + col * (colW + colGap)
            val top = cardTop + row * (cardH + rowGap)

            val rect = RectF(left, top, left + colW, top + cardH)
            canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = cardColor; style = Paint.Style.FILL })
            canvas.drawRoundRect(rect, 8f, 8f, cardBorder)
            canvas.drawCircle(left + 12f, top + 16f, 9f, numBgPaint)
            canvas.drawText("${index + 1}", left + 12f, top + 19.3f, numCircleText)

            when (task) {
                is WordMorpheme -> {
                    if (isAnswer) {
                        drawMorphemeWord(canvas, task, left + 24f, top + 46f, colW - 34f)
                        val infoText = "Основа: ${task.base}. Окончание: ${if (task.ending.isEmpty()) "нулевое" else "'${task.ending}'."}"
                        canvas.drawText(infoText, left + 16f, top + cardH - 12f, smallGray())
                    } else {
                        val wp = Paint().apply { isAntiAlias = true; textSize = 16f; color = textColor; typeface = sansBold }
                        canvas.drawText(task.word.uppercase(), left + 30f, top + 35f, wp)
                        canvas.drawText("Выдели части слова и основу.", left + 30f, top + 52f, smallGray())
                        canvas.drawLine(left + 30f, top + cardH - 15f, left + colW - 15f, top + cardH - 15f, linePaint)
                    }
                }
                is RelatedSet -> {
                    val avail = colW - 44f
                    val size = fitSize(task.words.joinToString(" · "), 14f, avail)
                    val p = Paint().apply { isAntiAlias = true; textSize = size; color = textColor; typeface = sansBold }
                    val parts = task.words.map { it to p }
                    val titleY = drawWrappedRich(canvas, left + 28f, top + 30f, avail, parts, " · ", 16f)
                    if (isAnswer) {
                        drawRichWrapped(canvas, left + 28f, titleY + 16f, avail,
                            listOf(
                                "Общий корень: " to false,
                                task.root to true,
                                ". " + task.explanation to false
                            ), 9.5f)
                    } else {
                        val gray = smallGray()
                        val lastY = drawWrapped(canvas, left + 28f, titleY + 16f, avail,
                            "Выдели общий корень. Запиши ещё одно родственное слово.", gray, 12f)
                        canvas.drawLine(left + 28f, top + cardH - 12f, left + colW - 16f, top + cardH - 12f, linePaint)
                    }
                }
                is OddSet -> {
                    val avail = colW - 44f
                    val upper = task.words.map { it.uppercase() }
                    val size = fitSize(upper.joinToString(" · "), 14f, avail)
                    val p = Paint().apply { isAntiAlias = true; textSize = size; color = textColor; typeface = sansBold }
                    val rp = Paint(p).apply { color = answerColor }
                    val parts = upper.mapIndexed { i, w -> w to (if (isAnswer && i == task.oddIndex) rp else p) }
                    val titleY = drawWrappedRich(canvas, left + 28f, top + 30f, avail, parts, " · ", 16f)
                    if (isAnswer) {
                        drawRichWrapped(canvas, left + 28f, titleY + 16f, avail,
                            listOf(
                                "Лишнее: " to false,
                                task.words[task.oddIndex] to "odd",
                                ". Родственные имеют корень " to false,
                                task.root to true,
                                ". " + task.explanation to false
                            ), 9.5f)
                    } else {
                        val gray = smallGray()
                        drawWrapped(canvas, left + 28f, titleY + 16f, avail,
                            "Зачеркни неродственное слово. Выдели корень остальных.", gray, 12f)
                        canvas.drawLine(left + 28f, top + cardH - 12f, left + colW - 16f, top + cardH - 12f, linePaint)
                    }
                }
            }
        }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans; textAlign = Paint.Align.CENTER }
        canvas.drawText("Лист $sheetNumber${if (isAnswer) " · Ответы" else ""}", PAGE_WIDTH / 2f, PAGE_HEIGHT - 12f, labelPaint)
    }

    private fun smallGray() = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }

    private fun fitSize(text: String, start: Float, maxWidth: Float): Float {
        var size = start
        val p = Paint().apply { typeface = sansBold }
        while (size > 10f) {
            p.textSize = size
            if (p.measureText(text) <= maxWidth) break
            size -= 0.5f
        }
        return size
    }

    private fun drawWrapped(canvas: Canvas, x: Float, y: Float, maxWidth: Float, text: String, paint: Paint, lineH: Float): Float {
        var lineX = x
        var lineY = y
        val spaceW = paint.measureText(" ")
        for (word in text.split(" ")) {
            if (word.isEmpty()) continue
            val w = paint.measureText(word)
            if (lineX > x && (lineX - x) + spaceW + w > maxWidth) {
                lineX = x; lineY += lineH
            } else if (lineX > x) {
                lineX += spaceW
            }
            canvas.drawText(word, lineX, lineY, paint)
            lineX += w
        }
        return lineY
    }

    private fun drawWrappedRich(canvas: Canvas, x: Float, y: Float, maxWidth: Float, parts: List<Pair<String, Paint>>, sep: String, lineH: Float): Float {
        var lineX = x
        var lineY = y
        val sepPaint = parts.firstOrNull()?.second ?: Paint()
        val sepW = sepPaint.measureText(sep)
        for (i in parts.indices) {
            val word = parts[i].first
            val paint = parts[i].second
            val w = paint.measureText(word)
            val addSep = i < parts.lastIndex
            val needed = if (lineX > x) sepW else 0f
            if (lineX > x && (lineX - x) + needed + w > maxWidth) {
                lineX = x; lineY += lineH
            } else if (lineX > x) {
                canvas.drawText(sep, lineX, lineY, sepPaint)
                lineX += sepW
            }
            canvas.drawText(word, lineX, lineY, paint)
            lineX += w
        }
        return lineY
    }
    
    private fun drawRichWrapped(canvas: Canvas, x: Float, y: Float, maxWidth: Float, parts: List<Pair<String, Any>>, fontSize: Float) {
        val normal = Paint().apply { isAntiAlias = true; textSize = fontSize; color = textColor; typeface = sans }
        val bold = Paint().apply { isAntiAlias = true; textSize = fontSize; color = textColor; typeface = sansBold }
        val redBold = Paint().apply { isAntiAlias = true; textSize = fontSize; color = answerColor; typeface = sansBold }

        val tokens = mutableListOf<Pair<String, Paint>>()
        for (part in parts) {
            val text = part.first
            val style = part.second
            val paint = when (style) {
                true -> bold
                "odd" -> redBold
                else -> normal
            }
            for (w in text.split(" ")) {
                if (w.isNotEmpty()) tokens.add(w to paint)
            }
        }

        var lineX = x
        var lineY = y
        val lineH = fontSize + 4f
        val spaceW = normal.measureText(" ")
        for (token in tokens) {
            val word = token.first
            val paint = token.second
            if (lineX > x && (lineX - x) + spaceW + paint.measureText(word) > maxWidth) {
                lineX = x
                lineY += lineH
            } else if (lineX > x) {
                lineX += spaceW
            }
            canvas.drawText(word, lineX, lineY, paint)
            lineX += paint.measureText(word)
        }
    }

    private fun drawMorphemeWord(canvas: Canvas, word: WordMorpheme, x: Float, y: Float, width: Float) {
        val paint = Paint().apply { color = morphemeColor; style = Paint.Style.STROKE; strokeWidth = 1.5f; isAntiAlias = true }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = textColor; typeface = sansBold; textAlign = Paint.Align.LEFT }

        val list = mutableListOf<Triple<String, String, Float>>()
        if (word.hasPrefix) list.add(Triple(word.prefix, "prefix", wordPaint.measureText(word.prefix)))
        list.add(Triple(word.root, "root", wordPaint.measureText(word.root)))
        if (word.hasSuffix) list.add(Triple(word.suffix, "suffix", wordPaint.measureText(word.suffix)))
        if (word.hasEnding) list.add(Triple(word.ending, "ending", wordPaint.measureText(word.ending)))

        val gap = 12f
        val nullGap = 6f
        val nullW = 16f
        var total = 0f
        for (m in list) total += m.third
        total += gap * (list.size - 1)
        if (!word.hasEnding) total += nullGap + nullW
        val startX = x + (width - total) / 2f

        val markTop = y - 25f
        val markBase = y - 15f
        val baseY = y + 12f

        var cur = startX
        var prefixX0 = 0f; var prefixX1 = 0f
        var rootX0 = 0f; var rootX1 = 0f
        var suffX0 = 0f; var suffX1 = 0f
        var endX0 = 0f; var endX1 = 0f
        var lastTextEnd = startX

        for (m in list) {
            when (m.second) {
                "prefix" -> { canvas.drawText(m.first, cur, y, wordPaint); prefixX0 = cur; prefixX1 = cur + m.third; cur += m.third + gap; lastTextEnd = prefixX1 }
                "root" -> { canvas.drawText(m.first, cur, y, wordPaint); rootX0 = cur; rootX1 = cur + m.third; cur += m.third + gap; lastTextEnd = rootX1 }
                "suffix" -> { canvas.drawText(m.first, cur, y, wordPaint); suffX0 = cur; suffX1 = cur + m.third; cur += m.third + gap; lastTextEnd = suffX1 }
                "ending" -> { endX0 = cur; canvas.drawText(m.first, cur, y, wordPaint); endX1 = cur + m.third; cur += m.third }
            }
        }
        if (!word.hasEnding) { endX0 = lastTextEnd + nullGap; endX1 = endX0 + nullW }
        val baseEnd = if (word.hasEnding) endX0 else lastTextEnd

        if (word.hasPrefix) {
            val p = Path(); p.moveTo(prefixX0, markBase); p.lineTo(prefixX0, markTop); p.lineTo(prefixX1, markTop); p.lineTo(prefixX1, markBase); canvas.drawPath(p, paint)
        }
        val rp = Path(); rp.moveTo(rootX0, markBase); rp.quadTo((rootX0 + rootX1) / 2f, markTop - 2f, rootX1, markBase); canvas.drawPath(rp, paint)
        if (word.hasSuffix) {
            val sp = Path(); sp.moveTo(suffX0, markBase); sp.lineTo((suffX0 + suffX1) / 2f, markTop); sp.lineTo(suffX1, markBase); canvas.drawPath(sp, paint)
        }
        val ep = RectF(endX0 - 3f, markBase - 2f, endX1 + 3f, y + 3f)
        canvas.drawRect(ep, paint)
        val baseStart = if (word.hasPrefix) prefixX0 else rootX0
        val bp = Path(); bp.moveTo(baseStart, baseY - 7f); bp.lineTo(baseStart, baseY); bp.lineTo(baseEnd, baseY); bp.lineTo(baseEnd, baseY - 7f); canvas.drawPath(bp, paint)
    }

    private fun drawMemoBox(canvas: Canvas, x: Float, y: Float, width: Float) {
        val border = Paint().apply { color = ruleBorderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val rect = RectF(x, y, x + width, y + 108f)
        canvas.drawRoundRect(rect, 8f, 8f, border)

        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold }
        canvas.drawText("Памятка", x + 12f, y + 18f, titlePaint)

        val textPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
        canvas.drawText("1. Измени форму слова и найди окончание: гора — горы. Если оно не выражено звуками, обозначь пустым", x + 12f, y + 34f, textPaint)
        canvas.drawText("квадратом: дом — дома.", x + 12f, y + 48f, textPaint)
        canvas.drawText("2. Выдели основу — часть слова без окончания.", x + 12f, y + 62f, textPaint)
        canvas.drawText("3. Подбери родственные слова, сравни смысл. Определи приставку и суффикс, затем корень. Сходства", x + 12f, y + 76f, textPaint)
        canvas.drawText("букв недостаточно!", x + 12f, y + 90f, textPaint)

        val legendPaint = Paint().apply { color = morphemeColor; style = Paint.Style.STROKE; strokeWidth = 1.4f; isAntiAlias = true }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 8f; color = textColor; typeface = sans }
        val types = listOf("prefix", "root", "suffix", "ending", "base")
        val labels = listOf("приставка", "корень", "суффикс", "окончание", "основа")
        val iconW = 16f; val iconGap = 4f; val groupGap = 14f
        val labelBaseY = y + 104f; val iconBaseY = labelBaseY - 3f
        var total = 0f
        for (i in types.indices) {
            total += iconW + iconGap + labelPaint.measureText(labels[i])
            if (i < types.lastIndex) total += groupGap
        }
        var cx = x + 12f + (width - 24f - total) / 2f
        for (i in types.indices) {
            val type = types[i]
            val label = labels[i]
            val p = Path()
            when (type) {
                "prefix" -> { p.moveTo(cx, iconBaseY); p.lineTo(cx, iconBaseY - 7f); p.lineTo(cx + iconW, iconBaseY - 7f); p.lineTo(cx + iconW, iconBaseY) }
                "root" -> { p.moveTo(cx, iconBaseY); p.quadTo(cx + iconW / 2f, iconBaseY - 11f, cx + iconW, iconBaseY) }
                "suffix" -> { p.moveTo(cx, iconBaseY); p.lineTo(cx + iconW / 2f, iconBaseY - 8f); p.lineTo(cx + iconW, iconBaseY) }
                "ending" -> { p.addRect(cx, iconBaseY - 8f, cx + iconW, iconBaseY, Path.Direction.CW) }
                "base" -> { p.moveTo(cx, iconBaseY - 7f); p.lineTo(cx, iconBaseY); p.lineTo(cx + iconW, iconBaseY); p.lineTo(cx + iconW, iconBaseY - 7f) }
            }
            canvas.drawPath(p, legendPaint)
            canvas.drawText(label, cx + iconW + iconGap, labelBaseY, labelPaint)
            cx += iconW + iconGap + labelPaint.measureText(label) + groupGap
        }
    }

    private fun drawHeader(canvas: Canvas, margin: Float, isAnswer: Boolean) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Имя:", margin + 5f, 38f, labelPaint)
        canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)

        val centerBg = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val chipText = "2–4 класс"
        val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = numBgColor; typeface = sansBold }
        val chipW = chipPaint.measureText(chipText) + 24f
        val centerRect = RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f)
        canvas.drawRoundRect(centerRect, 5f, 5f, centerBg)
        canvas.drawRoundRect(centerRect, 5f, 5f, boxBorder)
        canvas.drawText(chipText, PAGE_WIDTH / 2f, 38f, Paint(chipPaint).apply { textAlign = Paint.Align.CENTER })

        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Дата:", PAGE_WIDTH - margin - 115f, 38f, labelPaint)
        canvas.drawLine(PAGE_WIDTH - margin - 85f, 40f, PAGE_WIDTH - margin - 10f, 40f, linePaint)

        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 26f; color = titleColor; typeface = cursive; textAlign = Paint.Align.CENTER }
        canvas.drawText("Состав слова", PAGE_WIDTH / 2f, 78f, titlePaint)

        val subPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        val sub = if (isAnswer) "ответы и образцы разбора — для взрослого" else "разбирай, сравнивай и находи родственные слова"
        canvas.drawText(sub, PAGE_WIDTH / 2f, 94f, subPaint)
    }
}
