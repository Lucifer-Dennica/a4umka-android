package com.example.sovenok.util

import android.content.Context
import android.graphics.Path
import android.graphics.DashPathEffect
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.res.ResourcesCompat
import com.example.sovenok.R
import com.example.sovenok.data.*

object CasePdfDrawer {
    const val PAGE_WIDTH = 595f
    const val PAGE_HEIGHT = 842f

    private val borderColor = Color.parseColor("#D4D4C8")
    private val textColor = Color.parseColor("#333333")
    private val numBgColor = Color.parseColor("#4A7A40")
    private val titleColor = Color.parseColor("#4A7A40")
    private val ruleBgColor = Color.parseColor("#E8F5E9")
    private val ruleBorderColor = Color.parseColor("#81C784")
    private val grayColor = Color.GRAY
    private val headBg = Color.parseColor("#F5F0E1")
    private val rowBg = Color.parseColor("#FAF7EF")
    private val dashed = Color.parseColor("#C8A97A")
    private val handColor = Color.parseColor("#C05621")

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)
    private var hand: Typeface = cursive

    private fun loadHand(context: Context) {
        hand = try { ResourcesCompat.getFont(context, R.font.caveat) ?: cursive } catch (e: Exception) { cursive }
    }

    fun generatePreview(config: CaseConfig, context: Context): List<Bitmap> {
        loadHand(context)
        val pages = mutableListOf<Bitmap>()
        if (config.printTable) pages.add(renderPage { drawTable(it, config) })
        if (config.printIdentify) for (i in 0 until config.sheetsCount)
            pages.add(renderPage { drawIdentify(it, CaseData.getIdentify(10, config.randomSeed + i), false, i + 1, config) })
        if (config.printDecline) for (i in 0 until config.sheetsCount)
            pages.add(renderPage { drawDecline(it, CaseData.getDecline(3, config.randomSeed + 100 + i), false, i + 1, config) })
        if (config.printGender) for (i in 0 until config.sheetsCount)
            pages.add(renderPage { drawGender(it, CaseData.getGender(18, config.randomSeed + 200 + i), false, i + 1, config) })
        if (config.showAnswers) pages.addAll(renderAnswerPages(config))
        return pages
    }

    fun drawDocument(document: PdfDocument, config: CaseConfig, context: Context) {
        loadHand(context)
        var pageNum = 1
        val render: (Canvas) -> Unit -> Unit = { block ->
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(info); page.canvas.drawColor(Color.WHITE)
            block(page.canvas); document.finishPage(page)
        }
        if (config.printTable) render { drawTable(it, config) }
        if (config.printIdentify) for (i in 0 until config.sheetsCount)
            render { drawIdentify(it, CaseData.getIdentify(10, config.randomSeed + i), false, i + 1, config) }
        if (config.printDecline) for (i in 0 until config.sheetsCount)
            render { drawDecline(it, CaseData.getDecline(3, config.randomSeed + 100 + i), false, i + 1, config) }
        if (config.printGender) for (i in 0 until config.sheetsCount)
            render { drawGender(it, CaseData.getGender(18, config.randomSeed + 200 + i), false, i + 1, config) }
        if (config.showAnswers) {
            val blocks = answerBlocks(config)
            var y = 118f; var canvas: Canvas? = null
            blocks.forEach { b ->
                val bh = b.height
                if (canvas == null || y + bh > PAGE_HEIGHT - 30f) {
                    canvas?.let { /* bitmap-лист уже в списке ниже не нужен для pdf */ }
                    val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
                    val page = document.startPage(info); page.canvas.drawColor(Color.WHITE)
                    drawHeader(page.canvas, 40f, "✅ Ответы", "Ответы", "для взрослого — проверить себя", true)
                    y = 118f; canvas = page.canvas
                }
                drawAnswerBlock(canvas!!, b, y); y += bh + 14f
                if (y >= PAGE_HEIGHT - 30f) {
                    document.finishPage(document.pages.let { it } as PdfDocument.Page) 
                }
            }
        }
    }

    private fun renderPage(block: (Canvas) -> Unit): Bitmap {
        val bmp = newBitmap(); block(Canvas(bmp)); return bmp
    }

    private fun renderAnswerPages(config: CaseConfig): List<Bitmap> {
        val out = mutableListOf<Bitmap>()
        val blocks = answerBlocks(config)
        var canvas: Canvas? = null; var y = 0f
        blocks.forEach { b ->
            if (canvas == null || y + b.height > PAGE_HEIGHT - 30f) {
                val bmp = newBitmap()
                drawHeader(Canvas(bmp), 40f, "✅ Ответы", "Ответы", "для взрослого — проверить себя", true)
                canvas = Canvas(bmp); out.add(bmp); y = 118f
            }
            drawAnswerBlock(canvas!!, b, y); y += b.height + 14f
        }
        return out
    }

    private data class AnswerBlock(val kind: Int, val title: String, val items: List<Any>, val height: Float)

    private fun answerBlocks(config: CaseConfig): List<AnswerBlock> {
        val res = mutableListOf<AnswerBlock>()
        if (config.printIdentify) for (i in 0 until config.sheetsCount) {
            val l = CaseData.getIdentify(10, config.randomSeed + i)
            res.add(AnswerBlock(1, "Определи падеж — лист ${i + 1}", l, 30f + ((l.size + 1) / 2) * 20f + 12f))
        }
        if (config.printDecline) for (i in 0 until config.sheetsCount) {
            val l = CaseData.getDecline(3, config.randomSeed + 100 + i)
            res.add(AnswerBlock(2, "Просклоняй слово — лист ${i + 1}", l, 30f + 150f + 12f))
        }
        if (config.printGender) for (i in 0 until config.sheetsCount) {
            val l = CaseData.getGender(18, config.randomSeed + 200 + i)
            res.add(AnswerBlock(3, "Определи склонение — лист ${i + 1}", l, 30f + ((l.size + 2) / 3) * 20f + 12f))
        }
        return res
    }

    private fun drawAnswerBlock(canvas: Canvas, b: AnswerBlock, y: Float) {
        val margin = 40f
        val rect = RectF(margin, y, PAGE_WIDTH - margin, y + b.height)
        canvas.drawRoundRect(rect, 12f, 12f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(rect, 12f, 12f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
        val title = Paint().apply { isAntiAlias = true; textSize = 12f; color = numBgColor; typeface = sansBold }
        canvas.drawText(b.title, margin + 16f, y + 20f, title)
        val ansPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
        val formPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = textColor; typeface = hand }
        val dashPaint = Paint().apply { color = borderColor; strokeWidth = 0.8f; pathEffect = DashPathEffect(floatArrayOf(3f, 3f), 0f) }
        val abbrP = Paint().apply { isAntiAlias = true; textSize = 10f; typeface = sansBold }
        val wordLabel = Paint().apply { isAntiAlias = true; textSize = 12f; color = textColor; typeface = sans }
        val handPaint = Paint().apply { isAntiAlias = true; textSize = 15f; color = handColor; typeface = hand }
        when (b.kind) {
            1 -> {
                @Suppress("UNCHECKED_CAST") val list = b.items as List<CaseData.IdentifyItem>
                val colW = (PAGE_WIDTH - margin * 2 - 32f) / 2f
                list.forEachIndexed { i, it ->
                    val cx = margin + 16f + (i % 2) * colW
                    val cy = y + 38f + (i / 2) * 20f
                    val word = it.target.trimEnd('.', ',', ';', ':', '!', '?')
                    canvas.drawText("${i + 1}. $word — ${it.case.title.lowercase()} (${it.case.question})", cx, cy, ansPaint)
                }
            }
            2 -> {
                @Suppress("UNCHECKED_CAST") val list = b.items as List<DeclineWord>
                val innerLeft = margin + 12f; val innerRight = PAGE_WIDTH - margin - 12f; val gap = 10f
                val cardW = (innerRight - innerLeft - 2 * gap) / 3f; val cardH = 150f; val cy0 = y + 30f
                list.forEachIndexed { wi, w ->
                    val cx = innerLeft + wi * (cardW + gap)
                    val cr = RectF(cx, cy0, cx + cardW, cy0 + cardH)
                    canvas.drawRoundRect(cr, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
                    canvas.drawRoundRect(cr, 8f, 8f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f })
                    canvas.drawText("Слово: ", cx + 10f, cy0 + 20f, wordLabel)
                    canvas.drawText(w.word, cx + 10f + wordLabel.measureText("Слово: "), cy0 + 20f, handPaint)
                    CaseType.values().forEachIndexed { pi, ct ->
                        val ry = cy0 + 38f + pi * 18f
                        abbrP.color = c(ct.colorHex)
                        canvas.drawText(ct.abbr, cx + 10f, ry, abbrP)
                        canvas.drawText(w.forms[pi], cx + 10f + abbrP.measureText(ct.abbr) + 8f, ry, formPaint)
                        if (pi < 5) canvas.drawLine(cx + 10f, ry + 5f, cx + cardW - 10f, ry + 5f, dashPaint)
                    }
                }
            }
            3 -> {
                @Suppress("UNCHECKED_CAST") val list = b.items as List<DeclineWord>
                val rows3 = (list.size + 2) / 3; val colW = (PAGE_WIDTH - margin * 2 - 32f) / 3f
                list.forEachIndexed { i, w ->
                    val col = i / rows3; val row = i % rows3
                    val cx = margin + 16f + col * colW; val cy = y + 38f + row * 20f
                    canvas.drawText("${w.word} — ${w.declension} скл. (${genderOf(w)})", cx, cy, ansPaint)
                }
            }
        }
    }
    
    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp); c.drawColor(Color.WHITE); return bmp
    }

    private fun c(hex: String) = Color.parseColor(hex)

    // ---------- ТАБЛИЦА ----------
    private fun drawTable(canvas: Canvas, config: CaseConfig) {
        val margin = 30f
        drawHeader(canvas, margin, "Таблица", "Падежи русского языка", "вопросы, слова-помощники, предлоги и примеры для трёх склонений", false)
        val left = margin; val right = PAGE_WIDTH - margin; val tableW = right - left
        val cols = floatArrayOf(0f, 0.195f, 0.335f, 0.460f, 0.675f, 0.790f, 0.905f, 1f)
        val cx = FloatArray(cols.size) { left + cols[it] * tableW }
        val headers = arrayOf("Падеж", "Вопросы", "Слово-помощник", "Предлоги", "1 скл.", "2 скл.", "3 скл.")
        val top = 118f; val headH = 28f; val rowH = 48f
        val tableH = headH + CaseData.tableRows.size * rowH; val radius = 10f
        val tablePath = Path(); tablePath.addRoundRect(RectF(left, top, right, top + tableH), radius, radius, Path.Direction.CW)
        val namePaint = Paint().apply { isAntiAlias = true; textSize = 12f; typeface = sansBold }
        val abbrPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val qPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val helpPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = numBgColor; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        val prepPaint = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = grayColor; typeface = sans; textAlign = Paint.Align.CENTER }
        val formPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = Typeface.create(sansBold, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        canvas.save(); canvas.clipPath(tablePath)
        canvas.drawRect(left, top, right, top + headH, Paint().apply { color = headBg; style = Paint.Style.FILL })
        val headPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        for (i in 0 until 7) canvas.drawText(headers[i], (cx[i] + cx[i + 1]) / 2f, top + 19f, headPaint)
        val rows = CaseData.tableRows
        rows.forEachIndexed { ri, pair ->
            val type = pair.first; val forms = pair.second
            val rTop = top + headH + ri * rowH; val cy = rTop + rowH / 2f
            if (ri % 2 == 0) canvas.drawRect(left, rTop, right, rTop + rowH, Paint().apply { color = rowBg; style = Paint.Style.FILL })
            canvas.drawRect(left, rTop, left + 4f, rTop + rowH, Paint().apply { color = c(type.colorHex); style = Paint.Style.FILL })
            namePaint.color = c(type.colorHex)
            canvas.drawText(type.title, cx[0] + 12f, cy - 7f, namePaint)
            canvas.drawText(type.abbr, cx[0] + 12f, cy + 12f, abbrPaint)
            canvas.drawText(type.question, (cx[1] + cx[2]) / 2f, centeredBaseline(qPaint, cy), qPaint)
            canvas.drawText(type.helper, (cx[2] + cx[3]) / 2f, centeredBaseline(helpPaint, cy), helpPaint)
            drawWrappedCentered(canvas, (cx[3] + cx[4]) / 2f, cy, cx[4] - cx[3] - 12f, type.prepositions, prepPaint, 12f)
            canvas.drawText(forms.first, (cx[4] + cx[5]) / 2f, centeredBaseline(formPaint, cy), formPaint)
            canvas.drawText(forms.second, (cx[5] + cx[6]) / 2f, centeredBaseline(formPaint, cy), formPaint)
            canvas.drawText(forms.third, (cx[6] + cx[7]) / 2f, centeredBaseline(formPaint, cy), formPaint)
        }
        val gridPaint = Paint().apply { color = borderColor; strokeWidth = 0.8f }
        canvas.drawLine(left, top + headH, right, top + headH, gridPaint)
        for (r in 1 until rows.size) canvas.drawLine(left, top + headH + r * rowH, right, top + headH + r * rowH, gridPaint)
        canvas.restore()
        canvas.drawRoundRect(RectF(left, top, right, top + tableH), radius, radius, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f })
        val tableBottom = top + tableH
        val memY = tableBottom + 24f; val memH = 46f
        val memRect = RectF(left, memY, right, memY + memH)
        canvas.drawRoundRect(memRect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(memRect, 8f, 8f, Paint().apply { color = dashed; style = Paint.Style.STROKE; strokeWidth = 1.2f; pathEffect = DashPathEffect(floatArrayOf(5f, 3f), 0f) })
        val memLabel = Paint().apply { isAntiAlias = true; textSize = 13f; color = textColor; typeface = sansBold }
        val memWord = Paint().apply { isAntiAlias = true; textSize = 13f; color = textColor; typeface = sansBold }
        val memWords = listOf("Иван" to "И", "Родил" to "Р", "Девочку," to "Д", "Велел" to "В", "Тащить" to "Т", "Пёлёнку." to "П")
        val spaceW = memWord.measureText(" ")
        var totalW = memLabel.measureText("Запоминалка:") + spaceW
        memWords.forEach { (w, _) -> totalW += memWord.measureText(w) + spaceW }
        var mx = left + (tableW - totalW) / 2f
        val memBase = centeredBaseline(memLabel, memY + memH / 2f)
        canvas.drawText("Запоминалка:", mx, memBase, memLabel); mx += memLabel.measureText("Запоминалка:") + spaceW
        memWords.forEach { (w, letter) ->
            val lp = Paint(memWord).apply { color = c(colorForLetter(letter)) }
            canvas.drawText(letter, mx, memBase, lp); mx += lp.measureText(letter)
            canvas.drawText(w.substring(1), mx, memBase, memWord); mx += memWord.measureText(w.substring(1)) + spaceW
        }
        val declY = memY + memH + 22f; val declH = 100f
        val declRect = RectF(left, declY, right, declY + declH)
        canvas.drawRoundRect(declRect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(declRect, 8f, 8f, Paint().apply { color = dashed; style = Paint.Style.STROKE; strokeWidth = 1.2f })
        val dPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sans }
        val dBold = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold }
        val declLines = listOf(
            "1 склонение — " to "женский и мужской род с окончанием -а, -я: мама, земля, папа.",
            "2 склонение — " to "мужской род с нулевым окончанием и средний род с окончанием -о, -е: слон, конь, окно, море.",
            "3 склонение — " to "женский род с ь на конце: мышь, ночь, тетрадь."
        )
        declLines.forEachIndexed { i, (prefix, body) ->
            val ly = declY + 28f + i * 26f
            canvas.drawText(prefix, left + 14f, ly, dBold)
            drawWrapped(canvas, left + 14f + dBold.measureText(prefix), ly, right - 14f - (left + 14f + dBold.measureText(prefix)), body, dPaint, 14f)
        }
        val howY = declY + declH + 22f; val howH = (PAGE_HEIGHT - 30f) - howY
        val howRect = RectF(left, howY, right, howY + howH)
        canvas.drawRoundRect(howRect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(howRect, 8f, 8f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
        val howTitle = Paint().apply { isAntiAlias = true; textSize = 12f; color = numBgColor; typeface = sansBold }
        canvas.drawText("Как определить падеж", left + 14f, howY + 24f, howTitle)
        val steps = listOf(
            "1. Найди слово, от которого зависит существительное: подошёл к окну.",
            "2. Задай от него вопрос: подошёл к чему? — к окну.",
            "3. Найди вопрос в таблице или подставь слово-помощник: дать окну.",
            "4. Проверь предлог: к бывает только с дательным. Значит, дательный падеж."
        )
        val stepPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sans }
        steps.forEachIndexed { i, s -> canvas.drawText(s, left + 14f, howY + 48f + i * 22f, stepPaint) }
        val notePaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC) }
        drawWrapped(canvas, left + 14f, howY + 48f + steps.size * 22f + 6f, tableW - 28f, "Именительный и винительный у неживых предметов совпадают: что? — стол. Различай по смыслу: стол стоит (И. п.), вижу стол (В. п.).", notePaint, 14f)
    }

    private fun colorForLetter(l: String) = when (l) {
        "И" -> "#C62828"; "Р" -> "#E65100"; "Д" -> "#2E7D32"
        "В" -> "#1565C0"; "Т" -> "#6A1B9A"; "П" -> "#AD1457"; else -> "#333333"
    }

    private fun genderOf(w: DeclineWord): String = when (w.declension) {
        3 -> "ж. р."
        2 -> { val lw = w.word.lowercase(); if (lw.endsWith("о") || lw.endsWith("е")) "ср. р." else "м. р." }
        else -> {
            val masc = listOf("папа", "дедушка", "дядя", "юноша", "мужчина", "старик", "мальчик", "друг")
            if (w.word.lowercase() in masc) "м. р." else "ж. р."
        }
    }
        
    // ---------- ПОДСКАЗКА (белый фон) ----------
    private fun drawHint(canvas: Canvas, x: Float, y: Float, width: Float) {
        val rect = RectF(x, y, x + width, y + 46f)
        canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
        val colW = width / 3f
        val abbr = Paint().apply { isAntiAlias = true; textSize = 9f; typeface = sansBold }
        val rest = Paint().apply { isAntiAlias = true; textSize = 9f; color = textColor; typeface = sans }
        val items = listOf(CaseType.NOMINATIVE, CaseType.GENITIVE, CaseType.DATIVE, CaseType.ACCUSATIVE, CaseType.INSTRUMENTAL, CaseType.PREPOSITIONAL)
        items.forEachIndexed { i, t ->
            val cx = x + (i % 3) * colW + 10f
            val cy = y + 18f + (i / 3) * 22f
            canvas.drawRect(cx - 4f, cy - 9f, cx - 1f, cy + 2f, Paint().apply { color = c(t.colorHex); style = Paint.Style.FILL })
            abbr.color = c(t.colorHex)
            canvas.drawText("${t.abbr} ", cx, cy, abbr)
            val w = abbr.measureText("${t.abbr} ")
            canvas.drawText("${t.question} ", cx + w, cy, rest)
            val w2 = rest.measureText("${t.question} ")
            val it = Paint(rest).apply { typeface = Typeface.create(sans, Typeface.ITALIC); color = grayColor }
            canvas.drawText(t.helper, cx + w + w2, cy, it)
        }
    }

    // ---------- ОПРЕДЕЛИ ПАДЕЖ ----------
    private fun drawIdentify(canvas: Canvas, items: List<*>, isAnswer: Boolean, n: Int, config: CaseConfig) {
        val margin = 40f
        if (isAnswer) drawHeader(canvas, margin, "Ответы", "Ответы", "для взрослого — проверить себя", true)
        else drawHeader(canvas, margin, "Падеж", "Определи падеж", "Задай вопрос к подчёркнутому слову и напиши падеж", false)
        if (!isAnswer && config.showHint) drawHint(canvas, margin, 108f, PAGE_WIDTH - margin * 2)
        val top = if (!isAnswer && config.showHint) 166f else 118f
        val bottom = PAGE_HEIGHT - 30f
        @Suppress("UNCHECKED_CAST") val list = items as List<CaseData.IdentifyItem>
        if (isAnswer) {
            val rows = (list.size + 1) / 2
            val lineH = 20f
            val boxH = 30f + rows * lineH + 12f
            val boxRect = RectF(margin, top, PAGE_WIDTH - margin, top + boxH)
            canvas.drawRoundRect(boxRect, 12f, 12f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
            canvas.drawRoundRect(boxRect, 12f, 12f, Paint().apply { color = dashed; style = Paint.Style.STROKE; strokeWidth = 1.2f })
            val title = Paint().apply { isAntiAlias = true; textSize = 12f; color = numBgColor; typeface = sansBold }
            canvas.drawText("Определи падеж", margin + 16f, top + 20f, title)
            val ansPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
            val colW = (PAGE_WIDTH - margin * 2 - 32f) / 2f
            list.forEachIndexed { i, it ->
                val cx = margin + 16f + (i % 2) * colW
                val cy = top + 36f + (i / 2) * lineH
                val word = it.target.trimEnd('.', ',', ';', ':', '!', '?')
                canvas.drawText("${i + 1}. $word — ${it.case.title.lowercase()} (${it.case.question})", cx, cy, ansPaint)
            }
            return
        }
        val boxRect = RectF(margin, top, PAGE_WIDTH - margin, bottom)
        canvas.drawRoundRect(boxRect, 12f, 12f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(boxRect, 12f, 12f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
        val pad = 14f; val innerTop = top + pad; val innerBottom = bottom - pad
        val rowH = (innerBottom - innerTop) / list.size
        val numBg = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numT = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val sentPaint = Paint().apply { isAntiAlias = true; textSize = 13f; color = textColor; typeface = sansBold }
        val fieldPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        val dashPaint = Paint().apply { color = borderColor; strokeWidth = 1f; pathEffect = DashPathEffect(floatArrayOf(3f, 3f), 0f) }
        val underPaint = Paint().apply { color = textColor; strokeWidth = 1.2f }
        list.forEachIndexed { i, it ->
            val ty = innerTop + i * rowH
            canvas.drawCircle(margin + 22f, ty + 18f, 11f, numBg)
            canvas.drawText("${i + 1}", margin + 22f, ty + 21.5f, numT)
            canvas.drawText(it.sentence, margin + 42f, ty + 18f, sentPaint)
            val clean = it.target.trimEnd('.', ',', ';', ':', '!', '?')
            val sIdx = it.sentence.indexOf(clean, ignoreCase = true)
            if (sIdx >= 0) {
                val x0 = margin + 42f + sentPaint.measureText(it.sentence.substring(0, sIdx))
                canvas.drawLine(x0, ty + 22f, x0 + sentPaint.measureText(clean), ty + 22f, underPaint)
            }
            val fy = ty + 38f
            val halfW = (PAGE_WIDTH - margin * 2 - 42f - 12f) / 2f
            canvas.drawText("вопрос:", margin + 42f, fy, fieldPaint)
            canvas.drawLine(margin + 42f + fieldPaint.measureText("вопрос:") + 4f, fy - 2f, margin + 42f + halfW, fy - 2f, linePaint)
            canvas.drawText("падеж:", margin + 42f + halfW + 12f, fy, fieldPaint)
            canvas.drawLine(margin + 42f + halfW + 12f + fieldPaint.measureText("падеж:") + 4f, fy - 2f, PAGE_WIDTH - margin - 14f, fy - 2f, linePaint)
            if (i < list.size - 1) canvas.drawLine(margin + 18f, ty + rowH - 4f, PAGE_WIDTH - margin - 18f, ty + rowH - 4f, dashPaint)
        }
    }

    // ---------- ПРОСКЛОНЯЙ СЛОВО (скрин 2) ----------
    private fun drawDecline(canvas: Canvas, items: List<*>, isAnswer: Boolean, n: Int, config: CaseConfig) {
        val margin = 40f
        if (isAnswer) drawHeader(canvas, margin, "Ответы", "Ответы", "для взрослого — проверить себя", true)
        else drawHeader(canvas, margin, "✏️ Склоняем", "Просклоняй слово", "Поставь слово в каждый падеж — помогут вопросы и слова-помощники", false)
        if (!isAnswer && config.showHint) drawHint(canvas, margin, 108f, PAGE_WIDTH - margin * 2)
        val top = if (!isAnswer && config.showHint) 166f else 118f
        val bottom = PAGE_HEIGHT - 30f
        @Suppress("UNCHECKED_CAST") val list = items as List<DeclineWord>

        val abbrP = Paint().apply { isAntiAlias = true; textSize = 10f; typeface = sansBold }
        val qP = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = grayColor; typeface = sans }
        val helpP = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC) }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        val dashPaint = Paint().apply { color = borderColor; strokeWidth = 0.8f; pathEffect = DashPathEffect(floatArrayOf(3f, 3f), 0f) }
        val wordLabel = Paint().apply { isAntiAlias = true; textSize = 12f; color = textColor; typeface = sans }
        val handPaint = Paint().apply { isAntiAlias = true; textSize = 15f; color = handColor; typeface = hand }      
        val formPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = textColor; typeface = hand }       

        if (isAnswer) {
            val innerLeft = margin + 12f
            val innerRight = PAGE_WIDTH - margin - 12f
            val gap = 10f
            val cardW = (innerRight - innerLeft - 2 * gap) / 3f
            val cardH = 150f
            val boxH = 30f + cardH + 14f
            val boxRect = RectF(margin, top, PAGE_WIDTH - margin, top + boxH)
            canvas.drawRoundRect(boxRect, 12f, 12f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
            canvas.drawRoundRect(boxRect, 12f, 12f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
            val title = Paint().apply { isAntiAlias = true; textSize = 12f; color = numBgColor; typeface = sansBold }
            canvas.drawText("Просклоняй слово", margin + 16f, top + 20f, title)
            list.forEachIndexed { wi, w ->
                val cx = innerLeft + wi * (cardW + gap)
                val cy = top + 30f
                val cr = RectF(cx, cy, cx + cardW, cy + cardH)
                canvas.drawRoundRect(cr, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
                canvas.drawRoundRect(cr, 8f, 8f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f })
                canvas.drawText("Слово: ", cx + 10f, cy + 20f, wordLabel)
                canvas.drawText(w.word, cx + 10f + wordLabel.measureText("Слово: "), cy + 20f, handPaint)
                CaseType.values().forEachIndexed { pi, ct ->
                    val ry = cy + 38f + pi * 18f
                    abbrP.color = c(ct.colorHex)
                    canvas.drawText(ct.abbr, cx + 10f, ry, abbrP)
                    canvas.drawText(w.forms[pi], cx + 10f + abbrP.measureText(ct.abbr) + 8f, ry, formPaint)
                    if (pi < 5) canvas.drawLine(cx + 10f, ry + 5f, cx + cardW - 10f, ry + 5f, dashPaint)
                }
            }
            return
        }

        val cardH = (bottom - top - 24f) / list.size
        list.forEachIndexed { wi, w ->
            val cy = top + wi * (cardH + 12f)
            val cr = RectF(margin, cy, PAGE_WIDTH - margin, cy + cardH)
            canvas.drawRoundRect(cr, 10f, 10f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
            canvas.drawRoundRect(cr, 10f, 10f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
            canvas.drawText("Слово: ", margin + 16f, cy + 24f, wordLabel)
            canvas.drawText(w.word, margin + 16f + wordLabel.measureText("Слово: "), cy + 24f, handPaint)
            val helperX = margin + (PAGE_WIDTH - margin * 2) * 0.5f
            val lineEnd = PAGE_WIDTH - margin - 16f
            CaseType.values().forEachIndexed { pi, ct ->
                val ry = cy + 44f + pi * ((cardH - 50f) / 6f)
                abbrP.color = c(ct.colorHex)
                canvas.drawText(ct.abbr, margin + 16f, ry, abbrP)
                val ax = margin + 16f + abbrP.measureText(ct.abbr) + 8f
                canvas.drawText(ct.question, ax, ry, qP)
                canvas.drawText(ct.helper, helperX, ry, helpP)
                val hx = helperX + helpP.measureText(ct.helper) + 8f
                if (pi == 0) canvas.drawText(w.word, hx, ry, formPaint)
                else canvas.drawLine(hx, ry - 2f, lineEnd, ry - 2f, linePaint)
                if (pi < 5) canvas.drawLine(margin + 12f, ry + 8f, PAGE_WIDTH - margin - 12f, ry + 8f, dashPaint)
            }
        }
    }

    // ---------- ОПРЕДЕЛИ СКЛОНЕНИЕ ----------
    private fun drawGender(canvas: Canvas, items: List<*>, isAnswer: Boolean, n: Int, config: CaseConfig) {
        val margin = 40f
        if (isAnswer) drawHeader(canvas, margin, "✅ Ответы", "Ответы", "для взрослого — проверить себя", true)
        else drawHeader(canvas, margin, "🔢 Склонение", "Определи склонение", "Обведи номер склонения у каждого слова", false)
        val top = 118f
        val bottom = PAGE_HEIGHT - 30f
        @Suppress("UNCHECKED_CAST") val list = items as List<DeclineWord>

        if (isAnswer) {
            val rows3 = (list.size + 2) / 3
            val lineH = 20f
            val boxH = 30f + rows3 * lineH + 12f
            val boxRect = RectF(margin, top, PAGE_WIDTH - margin, top + boxH)
            canvas.drawRoundRect(boxRect, 12f, 12f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
            canvas.drawRoundRect(boxRect, 12f, 12f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
            val title = Paint().apply { isAntiAlias = true; textSize = 12f; color = numBgColor; typeface = sansBold }
            canvas.drawText("Определи склонение — лист $n", margin + 16f, top + 20f, title)
            val ansPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
            val colW = (PAGE_WIDTH - margin * 2 - 32f) / 3f
            list.forEachIndexed { i, w ->
                val col = i / rows3
                val row = i % rows3
                val cx = margin + 16f + col * colW
                val cy = top + 38f + row * lineH
                canvas.drawText("${w.word} — ${w.declension} скл. (${genderOf(w)})", cx, cy, ansPaint)
            }
            return
        }

        var blockTop = top
        if (config.showHint) {
            val hintRect = RectF(margin, top, PAGE_WIDTH - margin, top + 30f)
            canvas.drawRoundRect(hintRect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
            canvas.drawRoundRect(hintRect, 8f, 8f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
            val hintPaint = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = textColor; typeface = sans; textAlign = Paint.Align.CENTER }
            canvas.drawText("1 — ж. и м. р. на -а, -я · 2 — м. р. без окончания, ср. р. на -о, -е · 3 — ж. р. на -ь", PAGE_WIDTH / 2f, top + 19f, hintPaint)
            blockTop = top + 30f + 14f
        }

        val cols = 2
        val colGap = 14f
        val colW = (PAGE_WIDTH - margin * 2 - colGap) / cols
        val rowGap = 8f
        val rows = (list.size + 1) / 2
        val availH = bottom - blockTop
        val cardH = (availH - (rows - 1) * rowGap) / rows

        val cardFill = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val cardStroke = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 19f; color = textColor; typeface = hand }
        val circFill = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val circStroke = Paint().apply { color = dashed; style = Paint.Style.STROKE; strokeWidth = 1.2f }
        val numPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold; textAlign = Paint.Align.CENTER }

        list.forEachIndexed { i, w ->
            val col = i % cols
            val row = i / cols
            val left = margin + col * (colW + colGap)
            val t = blockTop + row * (cardH + rowGap)
            val cr = RectF(left, t, left + colW, t + cardH)
            canvas.drawRoundRect(cr, 10f, 10f, cardFill)
            canvas.drawRoundRect(cr, 10f, 10f, cardStroke)
            val cy = t + cardH / 2f
            canvas.drawText(w.word, left + 16f, centeredBaseline(wordPaint, cy), wordPaint)
            val lastX = left + colW - 18f
            for (k in 0 until 3) {
                val ccx = lastX - (2 - k) * 24f
                canvas.drawCircle(ccx, cy, 11f, circFill)
                canvas.drawCircle(ccx, cy, 11f, circStroke)
                canvas.drawText("${k + 1}", ccx, centeredBaseline(numPaint, cy), numPaint)
            }
        }
    }

    private fun centeredBaseline(paint: Paint, cy: Float): Float = cy - (paint.fontMetrics.ascent + paint.fontMetrics.descent) / 2f

    private fun drawWrappedCentered(canvas: Canvas, centerX: Float, cy: Float, maxWidth: Float, text: String, paint: Paint, lineH: Float) {
        val oldAlign = paint.textAlign; paint.textAlign = Paint.Align.CENTER
        val words = text.split(" "); val lines = mutableListOf<String>(); val cur = StringBuilder()
        for (w in words) {
            val test = if (cur.isEmpty()) w else "$cur $w"
            if (cur.isEmpty() || paint.measureText(test) <= maxWidth) { if (cur.isNotEmpty()) cur.append(" "); cur.append(w) }
            else { lines.add(cur.toString()); cur.clear(); cur.append(w) }
        }
        if (cur.isNotEmpty()) lines.add(cur.toString())
        val startY = cy - (lines.size - 1) * lineH / 2f
        lines.forEachIndexed { i, l -> canvas.drawText(l, centerX, startY + i * lineH, paint) }
        paint.textAlign = oldAlign
    }

    private fun drawWrapped(canvas: Canvas, x: Float, y: Float, maxWidth: Float, text: String, paint: Paint, lineH: Float) {
        var lineX = x; var lineY = y; val spaceW = paint.measureText(" ")
        for (word in text.split(" ")) {
            if (word.isEmpty()) continue
            val w = paint.measureText(word)
            if (lineX > x && (lineX - x) + spaceW + w > maxWidth) { lineX = x; lineY += lineH } else if (lineX > x) lineX += spaceW
            canvas.drawText(word, lineX, lineY, paint); lineX += w
        }
    }

    private fun drawHeader(canvas: Canvas, margin: Float, chip: String, title: String, sub: String, isAnswer: Boolean) {
        val boxPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        val boxBorder = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val labelPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(margin, 25f, margin + 120f, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Имя:", margin + 5f, 38f, labelPaint)
        canvas.drawLine(margin + 30f, 40f, margin + 110f, 40f, linePaint)
        val centerBg = Paint().apply { color = Color.parseColor("#C8E6C9"); style = Paint.Style.FILL }
        val chipPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = numBgColor; typeface = sansBold }
        val chipW = chipPaint.measureText(chip) + 24f
        val centerRect = RectF(PAGE_WIDTH / 2f - chipW / 2f, 25f, PAGE_WIDTH / 2f + chipW / 2f, 45f)
        canvas.drawRoundRect(centerRect, 5f, 5f, centerBg); canvas.drawRoundRect(centerRect, 5f, 5f, boxBorder)
        canvas.drawText(chip, PAGE_WIDTH / 2f, 38f, Paint(chipPaint).apply { textAlign = Paint.Align.CENTER })
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxPaint)
        canvas.drawRoundRect(RectF(PAGE_WIDTH - margin - 120f, 25f, PAGE_WIDTH - margin, 45f), 5f, 5f, boxBorder)
        canvas.drawText("Дата:", PAGE_WIDTH - margin - 115f, 38f, labelPaint)
        canvas.drawLine(PAGE_WIDTH - margin - 85f, 40f, PAGE_WIDTH - margin - 10f, 40f, linePaint)
        val titlePaint = Paint().apply { isAntiAlias = true; textSize = 26f; color = titleColor; typeface = cursive; textAlign = Paint.Align.CENTER }
        canvas.drawText(title, PAGE_WIDTH / 2f, 78f, titlePaint)
        val subPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC); textAlign = Paint.Align.CENTER }
        canvas.drawText(sub, PAGE_WIDTH / 2f, 94f, subPaint)
    }
}
