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

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)
    private val mono = Typeface.create("monospace", Typeface.NORMAL)

    fun generatePreview(config: WordStructureConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val tasks = WordStructureData.getRandomTasks(config)
        
        val bmp1 = newBitmap()
        drawWorksheet(Canvas(bmp1), tasks, config, false)
        pages.add(bmp1)

        if (config.showAnswers) {
            val bmp2 = newBitmap()
            drawWorksheet(Canvas(bmp2), tasks, config, true)
            pages.add(bmp2)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: WordStructureConfig, context: Context) {
        var pageNum = 1
        val tasks = WordStructureData.getRandomTasks(config)
        
        val info1 = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
        val page1 = document.startPage(info1)
        page1.canvas.drawColor(Color.WHITE)
        drawWorksheet(page1.canvas, tasks, config, false)
        document.finishPage(page1)

        if (config.showAnswers) {
            val info2 = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page2 = document.startPage(info2)
            page2.canvas.drawColor(Color.WHITE)
            drawWorksheet(page2.canvas, tasks, config, true)
            document.finishPage(page2)
        }
    }

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.WHITE)
        return bmp
    }

    private fun drawWorksheet(canvas: Canvas, tasks: List<Any>, config: WordStructureConfig, isAnswer: Boolean) {
        val margin = 40f
        drawHeader(canvas, margin, isAnswer)

        val usableWidth = PAGE_WIDTH - margin * 2
        var cardTop = 120f

        if (!isAnswer && config.showMemo) {
            drawMemoBox(canvas, margin, 108f, usableWidth)
            cardTop = 220f
        }

        val cols = 2
        val colGap = 16f
        val colW = (usableWidth - colGap) / cols
        val cardH = 90f
        val rowGap = 12f
        
        val numBgPaint = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numCircleText = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = textColor; typeface = sansBold; textAlign = Paint.Align.LEFT }
        val taskPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; typeface = sans; textAlign = Paint.Align.LEFT }
        val linePaint = Paint().apply { color = borderColor; strokeWidth = 1f }
        val cardBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }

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
                        drawMorphemeWord(canvas, task, left + 30f, top + 35f, colW - 40f)
                        val infoText = "Основа: ${task.base}. Окончание: ${if (task.ending.isEmpty()) "нулевое" else "'${task.ending}'."}"
                        canvas.drawText(infoText, left + 30f, top + cardH - 12f, taskPaint)
                    } else {
                        canvas.drawText(task.word.uppercase(), left + 30f, top + 35f, wordPaint)
                        canvas.drawText("Выдели части слова и основу.", left + 30f, top + 52f, taskPaint)
                        canvas.drawLine(left + 30f, top + cardH - 15f, left + colW - 15f, top + cardH - 15f, linePaint)
                    }
                }
                is OddOneOut -> {
                    canvas.drawText("Найди лишнее:", left + 30f, top + 25f, taskPaint)
                    task.words.forEachIndexed { i, word ->
                        val x = left + 30f + (i % 2) * (colW / 2 - 15f)
                        val y = top + 42f + (i / 2) * 18f
                        canvas.drawText(word, x, y, wordPaint)
                    }
                }
            }
        }
    }

    private fun drawMorphemeWord(canvas: Canvas, word: WordMorpheme, x: Float, y: Float, width: Float) {
        val paint = Paint().apply { color = morphemeColor; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = textColor; typeface = sansBold; textAlign = Paint.Align.LEFT }
        
        val morphemes = mutableListOf<Triple<String, String, Float>>() // текст, тип, ширина
        var totalWidth = 0f
        
        if (word.hasPrefix) {
            val w = wordPaint.measureText(word.prefix)
            morphemes.add(Triple(word.prefix, "prefix", w))
            totalWidth += w
        }
        
        val rootW = wordPaint.measureText(word.root)
        morphemes.add(Triple(word.root, "root", rootW))
        totalWidth += rootW
        
        if (word.hasSuffix) {
            val w = wordPaint.measureText(word.suffix)
            morphemes.add(Triple(word.suffix, "suffix", w))
            totalWidth += w
        }
        
        if (word.hasEnding) {
            val w = wordPaint.measureText(word.ending)
            morphemes.add(Triple(word.ending, "ending", w))
            totalWidth += w
        } else {
            morphemes.add(Triple("", "null-ending", 15f))
            totalWidth += 15f
        }
        
        val gap = 8f
        val totalWithGaps = totalWidth + gap * (morphemes.size - 1)
        val startX = x + (width - totalWithGaps) / 2f
        val markY = y - 25f
        
        var currentX = startX
        var prefixEnd = startX
        var rootStart = startX
        var rootEnd = startX
        var suffixEnd = startX
        var endingStart = startX
        var endingEnd = startX
        
        morphemes.forEach { (text, type, w) ->
            when (type) {
                "prefix" -> {
                    canvas.drawText(text, currentX, y, wordPaint)
                    prefixEnd = currentX + w
                    currentX += w + gap
                    rootStart = currentX
                }
                "root" -> {
                    canvas.drawText(text, currentX, y, wordPaint)
                    rootEnd = currentX + w
                    currentX += w + gap
                    if (!word.hasSuffix && !word.hasEnding) {
                        suffixEnd = currentX
                        endingStart = currentX
                        endingEnd = currentX
                    }
                }
                "suffix" -> {
                    canvas.drawText(text, currentX, y, wordPaint)
                    suffixEnd = currentX + w
                    currentX += w + gap
                    endingStart = currentX
                    endingEnd = currentX
                }
                "ending" -> {
                    canvas.drawText(text, currentX, y, wordPaint)
                    endingEnd = currentX + w
                    currentX += w + gap
                }
                "null-ending" -> {
                    endingStart = currentX
                    endingEnd = currentX + 15f
                    currentX += 15f + gap
                }
            }
        }
        
        if (word.hasPrefix) {
            val path = Path()
            path.moveTo(startX, markY)
            path.lineTo(startX, markY - 8f)
            path.lineTo(prefixEnd, markY - 8f)
            path.lineTo(prefixEnd, markY)
            canvas.drawPath(path, paint)
        }
        
        val rootMidX = (rootStart + rootEnd) / 2f
        val path = Path()
        path.moveTo(rootStart, markY)
        path.quadTo(rootMidX, markY - 15f, rootEnd, markY)
        canvas.drawPath(path, paint)
        
        if (word.hasSuffix) {
            val suffixMidX = (rootEnd + suffixEnd) / 2f
            val path2 = Path()
            path2.moveTo(rootEnd, markY)
            path2.lineTo(suffixMidX - 5f, markY - 8f)
            path2.lineTo(suffixMidX + 5f, markY - 8f)
            path2.lineTo(suffixEnd, markY)
            canvas.drawPath(path2, paint)
        }
        
        if (word.hasEnding) {
            val rect = RectF(endingStart, markY - 6f, endingEnd, markY + 6f)
            canvas.drawRect(rect, paint)
        } else {
            val rect = RectF(endingStart, markY - 6f, endingEnd, markY + 6f)
            canvas.drawRect(rect, paint)
        }
        
        val baseStart = if (word.hasPrefix) prefixEnd else rootStart
        val baseEnd = if (word.hasEnding) endingStart else endingEnd
        val baseY = y + 12f
        val path3 = Path()
        path3.moveTo(baseStart, baseY - 5f)
        path3.lineTo(baseStart, baseY)
        path3.lineTo(baseEnd, baseY)
        path3.lineTo(baseEnd, baseY - 5f)
        canvas.drawPath(path3, paint)
    }

    private fun drawMemoBox(canvas: Canvas, x: Float, y: Float, width: Float) {
        val border = Paint().apply { color = ruleBorderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val rect = RectF(x, y, x + width, y + 100f)
        canvas.drawRoundRect(rect, 8f, 8f, border)

        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold }
        canvas.drawText("Памятка", x + 12f, y + 18f, titlePaint)

        val textPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
        canvas.drawText("1. Измени форму слова и найди окончание: гора — горы. Если оно не выражено звуками, обозначь пустым", x + 12f, y + 34f, textPaint)
        canvas.drawText("квадратом: дом — дома.", x + 12f, y + 48f, textPaint)
        canvas.drawText("2. Выдели основу — часть слова без окончания.", x + 12f, y + 62f, textPaint)
        canvas.drawText("3. Подбери родственные слова, сравни смысл. Определи приставку и суффикс, затем корень. Сходства букв", x + 12f, y + 76f, textPaint)
        canvas.drawText("недостаточно!", x + 12f, y + 90f, textPaint)

        val symbolPaint = Paint().apply { isAntiAlias = true; textSize = 8f; color = morphemeColor; typeface = mono }
        canvas.drawText("⌜⌝ приставка   ⌒ корень   ∧ суффикс   □ окончание   └─┘ основа", x + 12f, y + 108f, symbolPaint)
    }

    private fun drawHeader(canvas: Canvas, margin: Float, isAnswer: Boolean) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; typeface = sans }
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

        val subPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        val sub = if (isAnswer) "ответы и образцы разбора — для взрослого" else "разбирай, сравнивай и находи родственные слова"
        canvas.drawText(sub, PAGE_WIDTH / 2f, 94f, subPaint)
    }
}
