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
    private val borderColor = Color.parseColor("#CCCCCC")
    private val textColor = Color.parseColor("#333333")
    private val numBgColor = Color.parseColor("#4A7A40")
    private val titleColor = Color.parseColor("#4A7A40")
    private val ruleBorderColor = Color.parseColor("#B5B5A8")
    private val morphemeColor = Color.parseColor("#4A7A40")
    private val answerColor = Color.parseColor("#D32F2F")

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)
    private val mono = Typeface.create("monospace", Typeface.NORMAL)

    fun generatePreview(config: WordStructureConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val tasks = WordStructureData.getRandomTasks(config)
        
        val bmp1 = newBitmap()
        drawWorksheet(Canvas(bmp1), tasks, config, false, 1)
        pages.add(bmp1)

        if (config.showAnswers) {
            val bmp2 = newBitmap()
            drawWorksheet(Canvas(bmp2), tasks, config, true, 1)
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
        drawWorksheet(page1.canvas, tasks, config, false, 1)
        document.finishPage(page1)

        if (config.showAnswers) {
            val info2 = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page2 = document.startPage(info2)
            page2.canvas.drawColor(Color.WHITE)
            drawWorksheet(page2.canvas, tasks, config, true, 1)
            document.finishPage(page2)
        }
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
            cardTop = 220f
        }

        val cardBottom = PAGE_HEIGHT - 30f
        drawOuterCard(canvas, margin, cardTop, usableWidth, cardBottom - cardTop)

        val cols = 2
        val innerPadX = 16f
        val innerPadTop = 14f
        val innerPadBottom = 12f
        val colGap = 22f
        val colW = (usableWidth - innerPadX * 2 - colGap) / cols
        val rows = (tasks.size + cols - 1) / cols
        val availH = (cardBottom - cardTop) - innerPadTop - innerPadBottom
        val rowH = (availH / rows).coerceAtLeast(80f).coerceAtMost(120f)
        val gridTop = cardTop + innerPadTop

        val numBgPaint = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numCircleText = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 18f; color = textColor; typeface = sansBold; textAlign = Paint.Align.LEFT }
        val taskPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; typeface = sans; textAlign = Paint.Align.LEFT }
        val linePaint = Paint().apply { color = borderColor; strokeWidth = 1f }

        tasks.forEachIndexed { index, task ->
            val col = index % cols
            val row = index / cols
            val left = margin + innerPadX + col * (colW + colGap)
            val top = gridTop + row * rowH
            val centerY = top + rowH / 2f

            canvas.drawCircle(left + 10f, top + 20f, 9f, numBgPaint)
            canvas.drawText("${index + 1}", left + 10f, top + 23.3f, numCircleText)

            when (task) {
                is WordMorpheme -> {
                    canvas.drawText(task.word.uppercase(), left + 26f, top + 28f, wordPaint)
                    val taskText = if (isAnswer) "Основа: ${task.base}. Окончание: ${if (task.ending.isEmpty()) "нулевое" else "'${task.ending}'."}" else "Выдели части слова и основу."
                    canvas.drawText(taskText, left + 26f, top + 46f, taskPaint)
                    canvas.drawLine(left + 26f, top + rowH - 10f, left + colW - 10f, top + rowH - 10f, linePaint)
                    
                    if (isAnswer) {
                        drawMorphemeMarks(canvas, task, left + 26f, top + 55f, colW - 36f)
                    }
                }
                is OddOneOut -> {
                    canvas.drawText("Найди лишнее:", left + 26f, top + 28f, taskPaint)
                    task.words.forEachIndexed { i, word ->
                        val x = left + 26f + (i % 2) * (colW / 2 - 13f)
                        val y = top + 46f + (i / 2) * 18f
                        canvas.drawText(word, x, y, wordPaint)
                    }
                }
            }
        }
    }

    private fun drawMorphemeMarks(canvas: Canvas, word: WordMorpheme, x: Float, y: Float, width: Float) {
        val paint = Paint().apply { color = morphemeColor; style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val textPaint = Paint().apply { isAntiAlias = true; textSize = 8f; color = morphemeColor; typeface = sans }
        
        val wordLen = word.word.length.toFloat()
        val charW = width / wordLen
        
        var prefixEnd = 0f
        if (word.hasPrefix) {
            prefixEnd = word.prefix.length * charW
            val path = Path()
            path.moveTo(x, y)
            path.lineTo(x, y - 8f)
            path.lineTo(x + prefixEnd, y - 8f)
            path.lineTo(x + prefixEnd, y)
            canvas.drawPath(path, paint)
            canvas.drawText("⌜⌝ приставка", x + prefixEnd / 2 - 20f, y - 10f, textPaint)
        }
        
        var rootEnd = prefixEnd + word.root.length * charW
        val path = Path()
        path.moveTo(x + prefixEnd, y + 5f)
        path.quadTo(x + (prefixEnd + rootEnd) / 2, y - 5f, x + rootEnd, y + 5f)
        canvas.drawPath(path, paint)
        canvas.drawText("⌒ корень", x + (prefixEnd + rootEnd) / 2 - 15f, y + 15f, textPaint)
        
        if (word.hasSuffix) {
            val suffixEnd = rootEnd + word.suffix.length * charW
            val path2 = Path()
            path2.moveTo(x + rootEnd, y)
            path2.lineTo(x + rootEnd + 5f, y - 8f)
            path2.lineTo(x + suffixEnd - 5f, y - 8f)
            path2.lineTo(x + suffixEnd, y)
            canvas.drawPath(path2, paint)
            canvas.drawText("∧ суффикс", x + (rootEnd + suffixEnd) / 2 - 20f, y - 10f, textPaint)
            rootEnd = suffixEnd
        }
        
        if (word.hasEnding) {
            val endingEnd = rootEnd + word.ending.length * charW
            val rect = RectF(x + rootEnd, y - 3f, x + endingEnd, y + 7f)
            canvas.drawRect(rect, paint)
            canvas.drawText("□ окончание", x + (rootEnd + endingEnd) / 2 - 25f, y + 15f, textPaint)
        }
    }

    private fun drawMemoBox(canvas: Canvas, x: Float, y: Float, width: Float) {
        val border = Paint().apply { color = ruleBorderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val rect = RectF(x, y, x + width, y + 100f)
        canvas.drawRoundRect(rect, 8f, 8f, border)

        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold }
        canvas.drawText("Памятка", x + 12f, y + 18f, titlePaint)

        val textPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
        canvas.drawText("1. Измени форму слова и найди окончание: гора — горы. Если оно не выражено звуками, обозначь пустым квадратом: дом — дома.", x + 12f, y + 34f, textPaint)
        canvas.drawText("2. Выдели основу — часть слова без окончания.", x + 12f, y + 48f, textPaint)
        canvas.drawText("3. Подбери родственные слова, сравни смысл. Определи приставку и суффикс, затем корень. Сходства букв недостаточно!", x + 12f, y + 62f, textPaint)

        val symbolPaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = morphemeColor; typeface = mono }
        canvas.drawText("⌜⌝ приставка    ⌒ корень    ∧ суффикс    □ окончание    └─┘ основа", x + 12f, y + 82f, symbolPaint)
    }

    private fun drawOuterCard(canvas: Canvas, x: Float, y: Float, width: Float, height: Float) {
        val bg = Paint().apply { color = cardColor; style = Paint.Style.FILL }
        val border = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val rect = RectF(x, y, x + width, y + height)
        canvas.drawRoundRect(rect, 12f, 12f, bg)
        canvas.drawRoundRect(rect, 12f, 12f, border)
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
