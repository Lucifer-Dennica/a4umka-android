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
import com.example.sovenok.data.FunnyStory
import com.example.sovenok.data.FunnyStoryConfig
import com.example.sovenok.data.FunnyStoryData
import com.example.sovenok.data.FunnyStoryWriter

object FunnyStoryPdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val blankRegex = Regex("\\{(\\d+)\\}")

    private data class Piece(val text: String, val isBlank: Boolean, val number: Int)

    fun generatePreview(config: FunnyStoryConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        for (story in config.currentStories) {
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(if (config.isBlackAndWhite) Color.WHITE else Color.parseColor("#FAFAFA"))
            drawPage(canvas, config, story)
            pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: FunnyStoryConfig, context: Context) {
        var pageNum = 1
        for (story in config.currentStories) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(if (config.isBlackAndWhite) Color.WHITE else Color.parseColor("#FAFAFA"))
            drawPage(page.canvas, config, story)
            document.finishPage(page)
        }
    }

    private fun drawPage(canvas: Canvas, config: FunnyStoryConfig, story: FunnyStory) {
        val margin = 40f
        val textColor = if (config.isBlackAndWhite) Color.BLACK else Color.parseColor("#33691E")
        val isChild = config.writer == FunnyStoryWriter.CHILD

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 28f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText(story.title, PAGE_WIDTH / 2f, 60f, titlePaint)

        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText(FunnyStoryData.themeSubtitle(story.theme), PAGE_WIDTH / 2f, 80f, subtitlePaint)

        // Рамка-предупреждение
        val boxPaint = Paint().apply {
            color = if (config.isBlackAndWhite) Color.BLACK else Color.parseColor("#E57373")
            style = Paint.Style.STROKE; strokeWidth = 1.5f
            pathEffect = DashPathEffect(floatArrayOf(5f, 5f), 0f)
        }
        canvas.drawRoundRect(RectF(margin, 100f, PAGE_WIDTH - margin, 145f), 8f, 8f, boxPaint)
        val warnPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD }
        canvas.drawText("Сначала спросите слова — и не показывайте ребёнку нижнюю половину листа.", margin + 10f, 120f, warnPaint)
        canvas.drawText("В этом вся соль: слова придумываются вслепую.", margin + 10f, 138f, warnPaint)

        val stepPaint = Paint().apply { isAntiAlias = true; textSize = 16f; color = Color.BLACK; typeface = Typeface.DEFAULT_BOLD }
        canvas.drawText("1. Спросите слова", margin, 180f, stepPaint)

        // Блок вопросов: текст слева, линия до правого поля
        val qPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.BLACK; typeface = Typeface.DEFAULT }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        val lineStartX = margin + 140f
        var currentY = 210f
        val qSpacing = if (isChild) 36f else 28f
        for (i in story.questions.indices) {
            val qText = "${i + 1}. ${story.questions[i]}"
            canvas.drawText(qText, margin, currentY, qPaint)
            val startX = maxOf(lineStartX, margin + qPaint.measureText(qText) + 12f)
            canvas.drawLine(startX, currentY - 4f, PAGE_WIDTH - margin, currentY - 4f, linePaint)
            currentY += qSpacing
        }

        // Блок истории
        currentY += 16f
        canvas.drawText("2. Впишите их в историю и прочитайте вслух", margin, currentY, stepPaint)
        currentY += 30f

        val bodyPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.BLACK; typeface = Typeface.DEFAULT }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = Color.GRAY; typeface = Typeface.DEFAULT }
        val lineHeight = 26f
        val spaceW = bodyPaint.measureText(" ")
        val blankW = if (isChild) 130f else 110f
        val maxLineWidth = PAGE_WIDTH - margin * 2

        val pieces = tokenize(story.template, bodyPaint, spaceW)

        // Раскладываем куски по строкам
        val lines = mutableListOf<List<Piece>>()
        var line = mutableListOf<Piece>()
        var lineWidth = 0f
        for (p in pieces) {
            val pieceW = if (p.isBlank) blankW + numPaint.measureText("(${p.number})") + 2f else bodyPaint.measureText(p.text)
            val add = if (line.isEmpty()) pieceW else spaceW + pieceW
            if (lineWidth + add > maxLineWidth && line.isNotEmpty()) {
                lines.add(line.toList())
                line.clear()
                lineWidth = pieceW
                line.add(p)
            } else {
                lineWidth += add
                line.add(p)
            }
        }
        if (line.isNotEmpty()) lines.add(line.toList())

        // Рисуем строки
        for (l in lines) {
            var x = margin
            for ((idx, p) in l.withIndex()) {
                if (idx > 0) x += spaceW
                if (p.isBlank) {
                    val ly = currentY - 4f
                    canvas.drawLine(x, ly, x + blankW, ly, linePaint)
                    x += blankW + 2f
                    val numText = "(${p.number})"
                    canvas.drawText(numText, x, currentY - 2f, numPaint)
                    x += numPaint.measureText(numText)
                } else {
                    canvas.drawText(p.text, x, currentY, bodyPaint)
                    x += bodyPaint.measureText(p.text)
                }
            }
            currentY += lineHeight
        }

        // Рамка для рисунка
        currentY += 20f
        if (currentY < PAGE_HEIGHT - 120f) {
            val framePaint = Paint().apply {
                color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f
                pathEffect = DashPathEffect(floatArrayOf(5f, 5f), 0f)
            }
            canvas.drawRoundRect(RectF(margin, currentY, PAGE_WIDTH - margin, PAGE_HEIGHT - 60f), 10f, 10f, framePaint)
            val hintPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
            canvas.drawText("Нарисуй самый смешной момент этой истории", PAGE_WIDTH / 2f, currentY + 20f, hintPaint)
        }
    }

    private fun tokenize(template: String, bodyPaint: Paint, spaceW: Float): List<Piece> {
        val result = mutableListOf<Piece>()
        var lastEnd = 0
        for (m in blankRegex.findAll(template)) {
            addWords(result, template.substring(lastEnd, m.range.first))
            val num = m.groupValues[1].toIntOrNull() ?: 1
            result.add(Piece("", true, num))
            lastEnd = m.range.last + 1
        }
        addWords(result, template.substring(lastEnd))
        return result
    }

    private fun addWords(list: MutableList<Piece>, text: String) {
        if (text.isEmpty()) return
        for (w in text.split(" ")) {
            if (w.isNotEmpty()) list.add(Piece(w, false, 0))
        }
    }
}
