package com.example.sovenok.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.sovenok.data.ConnectHalvesTask
import com.example.sovenok.data.FairyTale
import com.example.sovenok.data.FairyTaleAge
import com.example.sovenok.data.FairyTaleConfig
import com.example.sovenok.data.FairyTaleData
import com.example.sovenok.data.FairyTaleTaskType
import com.example.sovenok.data.FixNameTask
import kotlin.math.ceil

object FairyTalePdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val GREEN = Color.parseColor("#33691E")
    private val BORDER_COLOR = Color.parseColor("#C8A97A")
    
    private data class Section(
        val type: FairyTaleTaskType,
        val fix: List<FixNameTask>,
        val guess: List<FairyTale>,
        val connect: ConnectHalvesTask?
    )

    private fun buildSections(config: FairyTaleConfig): List<Section> {
        val enabled = listOf(
            FairyTaleTaskType.FIX_NAMES,
            FairyTaleTaskType.GUESS_PICTURES,
            FairyTaleTaskType.CONNECT_HALVES
        ).filter { config.taskTypes.contains(it) }
        if (enabled.isEmpty()) return emptyList()

        val total = config.pagesCount * 2
        val result = mutableListOf<Section>()
        for (i in 0 until total) {
            val type = enabled[i % enabled.size]
            val section = when (type) {
                FairyTaleTaskType.FIX_NAMES ->
                    Section(type, FairyTaleData.fixNamesFor(config), emptyList(), null)
                FairyTaleTaskType.GUESS_PICTURES ->
                    Section(type, emptyList(), FairyTaleData.guessFor(config), null)
                FairyTaleTaskType.CONNECT_HALVES ->
                    Section(type, emptyList(), emptyList(), FairyTaleData.connectFor(config))
            }
            result.add(section)
        }
        return result
    }

    fun generatePreview(config: FairyTaleConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        val sections = buildSections(config)
        val pagesCount = ceil(sections.size / 2f).toInt().coerceAtLeast(1)
        for (p in 0 until pagesCount) {
            val from = p * 2
            val to = minOf(from + 2, sections.size)
            if (from >= to) break
            val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            canvas.drawColor(Color.WHITE)
            drawPage(canvas, config, sections.subList(from, to), p + 1, from + 1)
            pages.add(bmp)
        }

        val ansBmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val ansCanvas = Canvas(ansBmp)
        ansCanvas.drawColor(Color.WHITE)
        drawAnswersPage(ansCanvas, config, sections)
        pages.add(ansBmp)

        return pages
    }

    fun drawDocument(document: PdfDocument, config: FairyTaleConfig, context: Context) {
        val sections = buildSections(config)
        var pageNum = 1
        val pagesCount = ceil(sections.size / 2f).toInt().coerceAtLeast(1)
        for (p in 0 until pagesCount) {
            val from = p * 2
            val to = minOf(from + 2, sections.size)
            if (from >= to) break
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawColor(Color.WHITE)
            drawPage(page.canvas, config, sections.subList(from, to), p + 1, from + 1)
            document.finishPage(page)
        }

        val ansPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum).create()
        val ansPage = document.startPage(ansPageInfo)
        ansPage.canvas.drawColor(Color.WHITE)
        drawAnswersPage(ansPage.canvas, config, sections)
        document.finishPage(ansPage)
    }

    private fun drawHeader(canvas: Canvas, config: FairyTaleConfig) {
        val margin = 40f
        val pillBorder = Paint().apply { color = BORDER_COLOR; style = Paint.Style.STROKE; strokeWidth = 1f }
        val pillFill = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val chipFill = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val headerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; typeface = Typeface.DEFAULT_BOLD }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }

        val nameText = "Имя:"
        val nameW = headerPaint.measureText(nameText) + 70f
        canvas.drawRoundRect(RectF(margin, 25f, margin + nameW, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(margin, 25f, margin + nameW, 45f), 8f, 8f, pillBorder)
        canvas.drawText(nameText, margin + 8f, 39f, headerPaint)
        canvas.drawLine(margin + 42f, 40f, margin + nameW - 8f, 40f, linePaint)

        val ageStr = if (config.age == FairyTaleAge.AGE_5_6) "5–6 лет" else "6–7 лет"
        val chipText = "📚 $ageStr"
        val chipW = headerPaint.measureText(chipText) + 24f
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, chipFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f), 8f, 8f, pillBorder)
        canvas.drawText(chipText, PAGE_WIDTH / 2f, 39f, Paint(headerPaint).apply { textAlign = Paint.Align.CENTER })

        val dateW = 90f
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - dateW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillFill)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - dateW, 25f, PAGE_WIDTH - margin, 45f), 8f, 8f, pillBorder)
        canvas.drawText("Дата:", PAGE_WIDTH - margin - dateW + 8f, 39f, headerPaint)
        canvas.drawLine(PAGE_WIDTH - margin - dateW + 42f, 40f, PAGE_WIDTH - margin - 8f, 40f, linePaint)
    }

    private fun drawPage(canvas: Canvas, config: FairyTaleConfig, sections: List<Section>, pageNum: Int, startNumber: Int) {
        val margin = 40f
        drawHeader(canvas, config)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Назови сказку правильно", PAGE_WIDTH / 2f, 82f, titlePaint)

        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("Кто-то перепутал названия сказок. Помоги их исправить!", PAGE_WIDTH / 2f, 102f, subPaint)

        val cardHeight = 330f
        val gap = 16f
        var currentY = 120f
        for ((index, section) in sections.withIndex()) {
            drawSection(canvas, section, startNumber + index, currentY, margin, PAGE_WIDTH - margin * 2, cardHeight)
            currentY += cardHeight + gap
        }

        val footerPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("лист $pageNum", PAGE_WIDTH / 2f, PAGE_HEIGHT - 12f, footerPaint)
    }

    private fun drawSection(canvas: Canvas, section: Section, taskNum: Int, top: Float, left: Float, width: Float, height: Float) {
        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.parseColor("#E0E0E0"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val taskRect = RectF(left, top, left + width, top + height)
        canvas.drawRoundRect(taskRect, 14f, 14f, cardBgPaint)
        canvas.drawRoundRect(taskRect, 14f, 14f, cardBorderPaint)

        val numPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val numCirclePaint = Paint().apply { color = Color.parseColor("#4CAF50"); style = Paint.Style.FILL }
        canvas.drawCircle(left + 22f, top + 28f, 12f, numCirclePaint)
        canvas.drawText("$taskNum", left + 22f, top + 33f, numPaint)

        val headPaint = Paint().apply { isAntiAlias = true; textSize = 15f; color = Color.parseColor("#212121"); typeface = Typeface.DEFAULT_BOLD }
        val notePaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }

        val startY = top + 90f
        val avail = height - 110f

        when (section.type) {
            FairyTaleTaskType.FIX_NAMES -> {
                canvas.drawText("Исправь названия сказок", left + 44f, top + 33f, headPaint)
                canvas.drawText("В названиях сказок всё перепуталось. Напиши, как они называются на самом деле.", left + 22f, top + 60f, notePaint)
                val step = (avail / section.fix.size).coerceIn(22f, 55f)
                drawFixRows(canvas, section.fix, left, width, startY, step)
            }
            FairyTaleTaskType.GUESS_PICTURES -> {
                canvas.drawText("Угадай сказку по картинкам", left + 44f, top + 33f, headPaint)
                canvas.drawText("По картинкам угадай сказку и напиши её название.", left + 22f, top + 60f, notePaint)
                val step = (avail / section.guess.size).coerceIn(22f, 55f)
                drawGuessRows(canvas, section.guess, left, width, startY, step)
            }
            FairyTaleTaskType.CONNECT_HALVES -> {
                canvas.drawText("Соедини половинки названий", left + 44f, top + 33f, headPaint)
                canvas.drawText("Соедини линией начало и конец названия сказки.", left + 22f, top + 60f, notePaint)
                val n = section.connect?.starts?.size ?: 1
                val step = (avail / n).coerceIn(22f, 45f)
                drawConnectRows(canvas, section.connect, left, width, startY, step)
            }
        }
    }

    private fun rowCircle(canvas: Canvas, x: Float, cy: Float, text: String, border: Paint, numPaint: Paint) {
        canvas.drawCircle(x, cy, 11f, border)
        canvas.drawText(text, x, cy + 4f, numPaint)
    }

    private fun drawCenteredWrapped(
        canvas: Canvas,
        text: String,
        paint: Paint,
        centerX: Float,
        cy: Float,
        maxWidth: Float,
        step: Float
    ) {
        val baseAlign = paint.textAlign
        if (baseAlign != Paint.Align.CENTER) paint.textAlign = Paint.Align.CENTER
        val baselineOffset = 5f

        if (paint.measureText(text) <= maxWidth) {
            canvas.drawText(text, centerX, cy + baselineOffset, paint)
        } else {
            val lineH2 = 16f
            if (step >= lineH2 + 12f) {
                val words = text.split(" ")
                val first = StringBuilder()
                var splitIdx = 1
                for (i in words.indices) {
                    val test = if (first.isEmpty()) words[i] else "$first ${words[i]}"
                    if (paint.measureText(test) <= maxWidth && i < words.lastIndex) {
                        first.clear(); first.append(test)
                        splitIdx = i + 1
                    } else {
                        break
                    }
                }
                val line1 = words.subList(0, splitIdx).joinToString(" ")
                val line2 = words.subList(splitIdx, words.size).joinToString(" ")
                canvas.drawText(line1, centerX, cy - lineH2 / 2f + baselineOffset, paint)
                canvas.drawText(line2, centerX, cy + lineH2 / 2f + baselineOffset, paint)
            } else {
                val origSize = paint.textSize
                var s = origSize
                while (s > 9f && paint.measureText(text) > maxWidth) {
                    s -= 0.5f
                    paint.textSize = s
                }
                canvas.drawText(text, centerX, cy + baselineOffset, paint)
                paint.textSize = origSize
            }
        }
        if (baseAlign != Paint.Align.CENTER) paint.textAlign = baseAlign
    }

    private fun drawFixRows(canvas: Canvas, names: List<FixNameTask>, left: Float, width: Float, startY: Float, step: Float) {
        val circleBorder = Paint().apply { color = BORDER_COLOR; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val namePaint = Paint().apply { isAntiAlias = true; textSize = 15f; color = Color.parseColor("#212121"); typeface = Typeface.DEFAULT_BOLD }
        val arrowPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.GRAY }
        val linePaint = Paint().apply { color = Color.parseColor("#BDBDBD"); strokeWidth = 1f }

        for (i in names.indices) {
            val cy = startY + i * step + step / 2f
            rowCircle(canvas, left + 30f, cy, "${i + 1}", circleBorder, numPaint)
            val text = "«${names[i].brokenName}»"
            canvas.drawText(text, left + 52f, cy + 5f, namePaint)
            val arrowX = left + 52f + namePaint.measureText(text) + 14f
            canvas.drawText("→", arrowX, cy + 5f, arrowPaint)
            canvas.drawLine(arrowX + 20f, cy + 1f, left + width - 20f, cy + 1f, linePaint)
        }
    }

    private fun drawGuessRows(canvas: Canvas, tales: List<FairyTale>, left: Float, width: Float, startY: Float, step: Float) {
        val circleBorder = Paint().apply { color = BORDER_COLOR; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 20f }
        val arrowPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.GRAY }
        val linePaint = Paint().apply { color = Color.parseColor("#BDBDBD"); strokeWidth = 1f }

        for (i in tales.indices) {
            val cy = startY + i * step + step / 2f
            rowCircle(canvas, left + 30f, cy, "${i + 1}", circleBorder, numPaint)
            canvas.drawText(tales[i].emojis, left + 52f, cy + 6f, emojiPaint)
            val arrowX = left + 52f + emojiPaint.measureText(tales[i].emojis) + 14f
            canvas.drawText("→", arrowX, cy + 4f, arrowPaint)
            canvas.drawLine(arrowX + 20f, cy + 1f, left + width - 20f, cy + 1f, linePaint)
        }
    }

    private fun drawConnectRows(canvas: Canvas, task: ConnectHalvesTask?, left: Float, width: Float, startY: Float, step: Float) {
        if (task == null) return
        val circleBorder = Paint().apply { color = BORDER_COLOR; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val letterPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val textPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = Color.parseColor("#212121"); typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
        val dotPaint = Paint().apply { color = BORDER_COLOR; style = Paint.Style.FILL }

        val leftDotX = left + width * 0.42f
        val rightDotX = left + width * 0.58f
        val letterX = left + width - 26f
        val letters = "АБВГДЕЖЗИКЛМ"

        val leftCenter = (left + 50f + leftDotX) / 2f
        val leftMax = (leftDotX - 8f) - (left + 46f)
        val rightCenter = (rightDotX + letterX - 16f) / 2f
        val rightMax = (letterX - 16f) - (rightDotX + 8f)

        for (i in task.starts.indices) {
            val cy = startY + i * step + step / 2f
            rowCircle(canvas, left + 30f, cy, "${i + 1}", circleBorder, numPaint)
            drawCenteredWrapped(canvas, task.starts[i], textPaint, leftCenter, cy, leftMax, step)
            canvas.drawCircle(leftDotX, cy, 4f, dotPaint)
            drawCenteredWrapped(canvas, task.ends[i], textPaint, rightCenter, cy, rightMax, step)
            canvas.drawCircle(rightDotX, cy, 4f, dotPaint)
            canvas.drawCircle(letterX, cy, 11f, circleBorder)
            canvas.drawText(letters[i % letters.length].toString(), letterX, cy + 4f, letterPaint)
        }
    }

    private data class AnsLine(val emoji: String, val prefix: String, val answer: String)

    private fun buildAnswerLines(section: Section): List<AnsLine> {
        val result = mutableListOf<AnsLine>()
        when (section.type) {
            FairyTaleTaskType.FIX_NAMES -> {
                section.fix.forEachIndexed { i, t ->
                    result.add(AnsLine(FairyTaleData.coverForTitle(t.correctName), "${i + 1}. «${t.brokenName}» → ", t.correctName))
                }
            }
            FairyTaleTaskType.GUESS_PICTURES -> {
                section.guess.forEachIndexed { i, t ->
                    result.add(AnsLine(t.emojis, "${i + 1}. ", t.title))
                }
            }
            FairyTaleTaskType.CONNECT_HALVES -> {
                val c = section.connect ?: return result
                val letters = "АБВГДЕЖЗИКЛМ"
                for (i in c.starts.indices) {
                    val start = c.starts[i]
                    val matchingEnd = c.ends.firstOrNull { end ->
                        c.fullNames.any { fn -> fn == "$start $end" }
                    } ?: ""
                    val full = c.fullNames.firstOrNull { fn -> fn == "$start $matchingEnd" } ?: "$start $matchingEnd".trim()
                    val letterIdx = if (matchingEnd.isNotEmpty()) c.ends.indexOf(matchingEnd) else i
                    val letter = letters.getOrElse(letterIdx) { '?' }.toString()
                    result.add(AnsLine(FairyTaleData.coverForTitle(full), "${i + 1} — $letter: ", full))
                }
            }
        }
        return result
    }

    private fun drawAnswersPage(canvas: Canvas, config: FairyTaleConfig, sections: List<Section>) {
        val margin = 40f
        drawHeader(canvas, config)

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = GREEN
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответы", PAGE_WIDTH / 2f, 82f, titlePaint)
        val subPaint = Paint().apply {
            isAntiAlias = true; textSize = 11f; color = Color.GRAY; textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("для взрослого", PAGE_WIDTH / 2f, 102f, subPaint)

        val cardWidth = PAGE_WIDTH - margin * 2
        val gap = 8f
        var currentY = 120f

        val cardBgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardBorderPaint = Paint().apply { color = Color.parseColor("#E0E0E0"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD }
        val numCirclePaint = Paint().apply { color = Color.parseColor("#4CAF50"); style = Paint.Style.FILL }
        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 12f }
        val plainPaint = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = Color.parseColor("#424242"); typeface = Typeface.DEFAULT }
        val boldPaint = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = Color.parseColor("#212121"); typeface = Typeface.DEFAULT_BOLD }

        val colW = (cardWidth - 50f) / 2f
        val lineH = 13f
        val baseline = 9f

        fun wrapLine(line: AnsLine, emojiW: Float): List<Pair<String, String>> {
            val prefix = line.prefix
            val prefixW = plainPaint.measureText(prefix)
            val firstAvail = (colW - emojiW - 4f - prefixW).coerceAtLeast(40f)
            val restAvail = colW
            val words = line.answer.split(" ")
            val chunks = mutableListOf<String>()
            val cur = StringBuilder()
            var avail = firstAvail
            for (w in words) {
                val add = if (cur.isEmpty()) w else " $w"
                if (boldPaint.measureText(cur.toString() + add) <= avail || cur.isEmpty()) {
                    cur.append(add)
                } else {
                    chunks.add(cur.toString())
                    cur.clear(); cur.append(w); avail = restAvail
                }
            }
            chunks.add(cur.toString())
            val out = mutableListOf<Pair<String, String>>()
            chunks.forEachIndexed { idx, ch -> out.add(if (idx == 0) Pair(prefix, ch) else Pair("", ch)) }
            return out
        }

        fun colVisualCount(colLines: List<AnsLine>): Int {
            var total = 0
            for (line in colLines) {
                val eW = emojiPaint.measureText(line.emoji)
                total += wrapLine(line, eW).size
            }
            return total
        }

        for ((i, section) in sections.withIndex()) {
            val lines = buildAnswerLines(section)
            val leftLines = lines.filterIndexed { idx, _ -> idx % 2 == 0 }
            val rightLines = lines.filterIndexed { idx, _ -> idx % 2 == 1 }

            val leftVis = colVisualCount(leftLines)
            val rightVis = colVisualCount(rightLines)
            val maxVis = maxOf(leftVis, rightVis, 1)
            val cardHeight = 18f + maxVis * lineH + lines.size * 4f + 8f

            val top = currentY
            val cardRect = RectF(margin, top, margin + cardWidth, top + cardHeight)
            canvas.drawRoundRect(cardRect, 12f, 12f, cardBgPaint)
            canvas.drawRoundRect(cardRect, 12f, 12f, cardBorderPaint)

            val centerY = top + cardHeight / 2f
            canvas.drawCircle(margin + 20f, centerY, 10f, numCirclePaint)
            val numFm = numPaint.fontMetrics
            canvas.drawText("${i + 1}", margin + 20f, centerY - (numFm.ascent + numFm.descent) / 2f, numPaint)

            val colLeftX = margin + 40f
            val colRightX = colLeftX + colW + 8f

            var yL = top + 18f
            for (line in leftLines) {
                val eW = emojiPaint.measureText(line.emoji)
                val visual = wrapLine(line, eW)
                visual.forEachIndexed { vIdx, (pref, ansPart) ->
                    val yy = yL + vIdx * lineH + baseline
                    if (vIdx == 0) {
                        canvas.drawText(line.emoji, colLeftX, yy, emojiPaint)
                        val tx = colLeftX + eW + 4f
                        canvas.drawText(pref, tx, yy, plainPaint)
                        canvas.drawText(ansPart, tx + plainPaint.measureText(pref), yy, boldPaint)
                    } else {
                        canvas.drawText(ansPart, colLeftX, yy, boldPaint)
                    }
                }
                yL += visual.size * lineH + 4f
            }

            var yR = top + 18f
            for (line in rightLines) {
                val eW = emojiPaint.measureText(line.emoji)
                val visual = wrapLine(line, eW)
                visual.forEachIndexed { vIdx, (pref, ansPart) ->
                    val yy = yR + vIdx * lineH + baseline
                    if (vIdx == 0) {
                        canvas.drawText(line.emoji, colRightX, yy, emojiPaint)
                        val tx = colRightX + eW + 4f
                        canvas.drawText(pref, tx, yy, plainPaint)
                        canvas.drawText(ansPart, tx + plainPaint.measureText(pref), yy, boldPaint)
                    } else {
                        canvas.drawText(ansPart, colRightX, yy, boldPaint)
                    }
                }
                yR += visual.size * lineH + 4f
            }

            currentY += cardHeight + gap
            if (currentY > PAGE_HEIGHT - 30f) break
        }
    }
}
