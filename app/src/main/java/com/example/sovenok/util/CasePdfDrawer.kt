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
    private val dashed = Color.parseColor("#C8A97A")

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)
    private val cursive = Typeface.create("cursive", Typeface.BOLD)

    fun generatePreview(config: CaseConfig, context: Context): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        buildPages(config).forEach { (kind, payload, isAns, n) ->
            val bmp = newBitmap()
            val c = Canvas(bmp); c.drawColor(Color.WHITE)
            when (kind) {
                0 -> drawTable(c, config)
                1 -> drawIdentify(c, payload as List<*>, isAns, n, config)
                2 -> drawDecline(c, payload as List<*>, isAns, n, config)
                3 -> drawGender(c, payload as List<*>, isAns, n, config)
            }
            pages.add(bmp)
        }
        return pages
    }

    fun drawDocument(document: PdfDocument, config: CaseConfig, context: Context) {
        var pageNum = 1
        buildPages(config).forEach { (kind, payload, isAns, n) ->
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNum++).create()
            val page = document.startPage(info)
            page.canvas.drawColor(Color.WHITE)
            when (kind) {
                0 -> drawTable(page.canvas, config)
                1 -> drawIdentify(page.canvas, payload as List<*>, isAns, n, config)
                2 -> drawDecline(page.canvas, payload as List<*>, isAns, n, config)
                3 -> drawGender(page.canvas, payload as List<*>, isAns, n, config)
            }
            document.finishPage(page)
        }
    }

    // kind: 0 table, 1 identify, 2 decline, 3 gender
    private fun buildPages(config: CaseConfig): List<Quad> {
        val list = mutableListOf<Quad>()
        if (config.printTable) list.add(Quad(0, emptyList<Any>(), false, 1))
        if (config.printIdentify) for (i in 0 until config.sheetsCount) {
            val items = CaseData.getIdentify(10, config.randomSeed + i)
            list.add(Quad(1, items, false, i + 1))
            list.add(Quad(1, items, true, i + 1))
        }
        if (config.printDecline) for (i in 0 until config.sheetsCount) {
            val items = CaseData.getDecline(3, config.randomSeed + 100 + i)
            list.add(Quad(2, items, false, i + 1))
            list.add(Quad(2, items, true, i + 1))
        }
        if (config.printGender) for (i in 0 until config.sheetsCount) {
            val items = CaseData.getGender(18, config.randomSeed + 200 + i)
            list.add(Quad(3, items, false, i + 1))
            list.add(Quad(3, items, true, i + 1))
        }
        return list
    }

    private data class Quad(val kind: Int, val payload: List<Any>, val isAns: Boolean, val n: Int)

    private fun newBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp); c.drawColor(Color.WHITE); return bmp
    }

    private fun c(hex: String) = Color.parseColor(hex)

    // ---------- ТАБЛИЦА ----------
    private fun drawTable(canvas: Canvas, config: CaseConfig) {
        val margin = 30f
        drawHeader(canvas, margin, "Таблица", "Падежи русского языка", "вопросы, слова-помощники, предлоги и примеры для трёх склонений", false)

        val left = margin
        val cols = floatArrayOf(0f, 100f, 185f, 255f, 365f, 425f, 485f, 535f)
        val headers = arrayOf("Падеж", "Вопросы", "Слово-помощник", "Предлоги", "1 скл.", "2 скл.", "3 скл.")

        var y = 118f
        val rowH = 40f
        val headH = 24f

        val tablePaint = Paint().apply { color = Color.parseColor("#EDE7D8"); style = Paint.Style.FILL }
        canvas.drawRect(left, y, left + 535f, y + headH, tablePaint)
        val headPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sansBold; textAlign = Paint.Align.CENTER }
        for (i in 0 until 7) {
            val cx = left + (cols[i] + cols[i + 1]) / 2f
            canvas.drawText(headers[i], cx, y + 16f, headPaint)
        }
        y += headH

        val namePaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold }
        val abbrPaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = grayColor; typeface = sans }
        val qPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sansBold }
        val helpPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = numBgColor; typeface = sansBold }
        val prepPaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = grayColor; typeface = sans }
        val formPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sansBold }

        val rows = CaseData.tableRows
        rows.forEachIndexed { ri, (type, forms) ->
            val top = y + ri * rowH
            // чередующийся фон
            if (ri % 2 == 0) {
                canvas.drawRect(left, top, left + 535f, top + rowH, Paint().apply { color = Color.parseColor("#FAF7EF"); style = Paint.Style.FILL })
            }
            // цветная полоса
            canvas.drawRect(left, top, left + 4f, top + rowH, Paint().apply { color = c(type.colorHex); style = Paint.Style.FILL })

            val nameP = Paint(namePaint).apply { color = c(type.colorHex) }
            canvas.drawText(type.title, left + cols[0] + 10f, top + 17f, nameP)
            canvas.drawText(type.abbr, left + cols[0] + 10f, top + 31f, abbrPaint)

            canvas.drawText(type.question, left + cols[1] + 8f, top + 24f, qPaint)
            canvas.drawText(type.helper, left + cols[2] + 8f, top + 24f, helpPaint)
            drawWrapped(canvas, left + cols[3] + 6f, top + 16f, cols[4] - cols[3] - 10f, type.prepositions, prepPaint, 11f)
            canvas.drawText(forms.first, left + cols[4] + 6f, top + 24f, formPaint)
            canvas.drawText(forms.second, left + cols[5] + 6f, top + 24f, formPaint)
            canvas.drawText(forms.third, left + cols[6] + 6f, top + 24f, formPaint)
        }
        val tableBottom = y + rows.size * rowH
        // сетка
        val gridPaint = Paint().apply { color = borderColor; strokeWidth = 0.8f }
        canvas.drawRect(left, 118f, left + 535f, tableBottom, gridPaint)
        for (i in 0 until 7) canvas.drawLine(left + cols[i], 118f, left + cols[i], tableBottom, gridPaint)
        for (r in 0..rows.size) canvas.drawLine(left, 118f + headH + r * rowH, left + 535f, 118f + headH + r * rowH, gridPaint)

        // Запоминалка
        var memY = tableBottom + 18f
        val memRect = RectF(left, memY, left + 535f, memY + 34f)
        val memBorder = Paint().apply { color = dashed; style = Paint.Style.STROKE; strokeWidth = 1.2f; pathEffect = android.graphics.DashPathEffect(floatArrayOf(5f, 3f), 0f) }
        canvas.drawRoundRect(memRect, 6f, 6f, memBorder)
        val memLabel = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold }
        canvas.drawText("Запоминалка:", left + 12f, memY + 21f, memLabel)
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = textColor; typeface = sansBold }
        val memWords = listOf("Иван" to "И", "Родил" to "Р", "Девочку," to "Д", "Велел" to "В", "Тащить" to "Т", "Пёлёнку." to "П")
        var mx = left + 12f + memLabel.measureText("Запоминалка:") + 8f
        memWords.forEach { (w, letter) ->
            val lp = Paint(wordPaint).apply { color = c(colorForLetter(letter)) }
            canvas.drawText(letter, mx, memY + 21f, lp)
            mx += lp.measureText(letter)
            canvas.drawText(w.substring(1), mx, memY + 21f, wordPaint)
            mx += wordPaint.measureText(w.substring(1)) + 5f
        }

        // Склонения
        var declY = memY + 34f + 14f
        val declBox = Paint().apply { color = ruleBgColor; style = Paint.Style.FILL }
        val declRect = RectF(left, declY, left + 535f, declY + 66f)
        canvas.drawRoundRect(declRect, 8f, 8f, declBox)
        val dPaint = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = textColor; typeface = sans }
        val dBold = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = textColor; typeface = sansBold }
        canvas.drawText("1 склонение — ", left + 12f, declY + 18f, dBold)
        canvas.drawText("женский и мужской род с окончанием -а, -я: мама, земля, папа.", left + 12f + dBold.measureText("1 склонение — "), declY + 18f, dPaint)
        canvas.drawText("2 склонение — ", left + 12f, declY + 36f, dBold)
        canvas.drawText("мужской род с нулевым окончанием и средний род с окончанием -о, -е: слон, конь, окно, море.", left + 12f + dBold.measureText("2 склонение — "), declY + 36f, dPaint)
        canvas.drawText("3 склонение — ", left + 12f, declY + 54f, dBold)
        canvas.drawText("женский род с ь на конце: мышь, ночь, тетрадь.", left + 12f + dBold.measureText("3 склонение — "), declY + 54f, dPaint)

        // Как определить
        var howY = declY + 66f + 14f
        val howRect = RectF(left, howY, left + 535f, howY + 92f)
        canvas.drawRoundRect(howRect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(howRect, 8f, 8f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
        val howTitle = Paint().apply { isAntiAlias = true; textSize = 11f; color = numBgColor; typeface = sansBold }
        canvas.drawText("Как определить падеж", left + 12f, howY + 18f, howTitle)
        val steps = listOf(
            "1. Найди слово, от которого зависит существительное: подошёл к окну.",
            "2. Задай от него вопрос: подошёл к чему? — к окну.",
            "3. Найди вопрос в таблице или подставь слово-помощник: дать окну.",
            "4. Проверь предлог: к бывает только с дательным. Значит, дательный падеж."
        )
        val stepPaint = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = textColor; typeface = sans }
        steps.forEachIndexed { i, s -> canvas.drawText(s, left + 12f, howY + 34f + i * 13f, stepPaint) }
        val notePaint = Paint().apply { isAntiAlias = true; textSize = 9f; color = grayColor; typeface = Typeface.create(sans, Typeface.ITALIC) }
        canvas.drawText("Именительный и винительный у неживых совпадают: что? — стол. Различай по смыслу: стол стоит (И. п.), вижу стол (В. п.).", left + 12f, howY + 86f, notePaint)
    }

    private fun colorForLetter(l: String) = when (l) {
        "И" -> "#C62828"; "Р" -> "#E65100"; "Д" -> "#2E7D32"
        "В" -> "#1565C0"; "Т" -> "#6A1B9A"; "П" -> "#AD1457"; else -> "#333333"
    }

    // ---------- ПОДСКАНКА (скрин 4) ----------
    private fun drawHint(canvas: Canvas, x: Float, y: Float, width: Float) {
        val rect = RectF(x, y, x + width, y + 46f)
        canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
        canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
        val colW = width / 3f
        val abbr = Paint().apply { isAntiAlias = true; textSize = 9f; typeface = sansBold }
        val rest = Paint().apply { isAntiAlias = true; textSize = 9f; color = textColor; typeface = sans }
        val items = listOf(
            CaseType.NOMINATIVE, CaseType.GENITIVE, CaseType.DATIVE,
            CaseType.ACCUSATIVE, CaseType.INSTRUMENTAL, CaseType.PREPOSITIONAL
        )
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
        if (isAnswer) {
            drawHeader(canvas, margin, "Ответы", "Ответы", "для взрослого — проверить себя", true)
        } else {
            drawHeader(canvas, margin, "Падеж", "Определи падеж", "Задай вопрос к подчёркнутому слову и напиши падеж", false)
        }

        if (!isAnswer && config.showHint) {
            drawHint(canvas, margin, 108f, PAGE_WIDTH - margin * 2)
        }

        var top = if (!isAnswer && config.showHint) 166f else 118f
        val bottom = PAGE_HEIGHT - 30f
        val list = items as List<CaseData.IdentifyItem>

        if (isAnswer) {
            val boxRect = RectF(margin, top, PAGE_WIDTH - margin, bottom)
            canvas.drawRoundRect(boxRect, 10f, 10f, Paint().apply { color = Color.WHITE; style = Paint.Style.FILL })
            canvas.drawRoundRect(boxRect, 10f, 10f, Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1.2f })
            val title = Paint().apply { isAntiAlias = true; textSize = 12f; color = numBgColor; typeface = sansBold }
            canvas.drawText("Определи падеж", margin + 16f, top + 22f, title)
            val ansPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = textColor; typeface = sans }
            val colW = (PAGE_WIDTH - margin * 2 - 32f) / 2f
            list.forEachIndexed { i, it ->
                val cx = margin + 16f + (i % 2) * colW
                val cy = top + 44f + (i / 2) * 26f
                canvas.drawText("${i + 1}. ${it.target.trimEnd('.')} — ${it.case.title.lowercase()} (${it.case.question})", cx, cy, ansPaint)
            }
            return
        }

        val availH = bottom - top
        val rowH = availH / list.size
        val numBg = Paint().apply { color = numBgColor; style = Paint.Style.FILL }
        val numT = Paint().apply { isAntiAlias = true; textSize = 10f; color = Color.WHITE; typeface = sansBold; textAlign = Paint.Align.CENTER }
        val sentPaint = Paint().apply { isAntiAlias = true; textSize = 13f; color = textColor; typeface = sansBold }
        val fieldPaint = Paint().apply { isAntiAlias = true; textSize = 10f; color = grayColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        val dashPaint = Paint().apply { color = borderColor; strokeWidth = 1f; pathEffect = android.graphics.DashPathEffect(floatArrayOf(3f, 3f), 0f) }
        val underPaint = Paint().apply { color = textColor; strokeWidth = 1.2f }

        list.forEachIndexed { i, it ->
            val ty = top + i * rowH
            canvas.drawCircle(margin + 14f, ty + 18f, 11f, numBg)
            canvas.drawText("${i + 1}", margin + 14f, ty + 21.5f, numT)
            canvas.drawText(it.sentence, margin + 34f, ty + 18f, sentPaint)
            // подчёркивание target
            val sIdx = it.sentence.indexOf(it.target)
            if (sIdx >= 0) {
                val x0 = margin + 34f + sentPaint.measureText(it.sentence.substring(0, sIdx))
                val x1 = x0 + sentPaint.measureText(it.target)
                canvas.drawLine(x0, ty + 22f, x1, ty + 22f, underPaint)
            }
            val fy = ty + 38f
            canvas.drawText("вопрос:", margin + 34f, fy, fieldPaint)
            canvas.drawLine(margin + 34f + fieldPaint.measureText("вопрос:") + 4f, fy - 2f, margin + 34f + colWFor(margin), fy - 2f, linePaint)
            canvas.drawText("падеж:", margin + 34f + colWFor(margin) + 12f, fy, fieldPaint)
            canvas.drawLine(margin + 34f + colWFor(margin) + 12f + fieldPaint.measureText("падеж:") + 4f, fy - 2f, PAGE_WIDTH - margin - 10f, fy - 2f, linePaint)
            if (i < list.size - 1) canvas.drawLine(margin + 10f, ty + rowH - 4f, PAGE_WIDTH - margin - 10f, ty + rowH - 4f, dashPaint)
        }
    }

    private fun colWFor(margin: Float): Float {
        val total = PAGE_WIDTH - margin * 2 - 34f - 12f - fieldPaintW() - 10f
        return total / 2f
    }
    private fun fieldPaintW(): Float {
        val p = Paint().apply { textSize = 10f; typeface = sans }
        return p.measureText("падеж:") + 4f
    }

    // ---------- ПРОСКЛОНЯЙ СЛОВО ----------
    private fun drawDecline(canvas: Canvas, items: List<*>, isAnswer: Boolean, n: Int, config: CaseConfig) {
        val margin = 40f
        if (isAnswer) drawHeader(canvas, margin, "Ответы", "Ответы", "для взрослого — проверить себя", true)
        else drawHeader(canvas, margin, "Падеж", "Просклоняй слово", "Запиши форму слова в каждом падеже", false)
        if (!isAnswer && config.showHint) drawHint(canvas, margin, 108f, PAGE_WIDTH - margin * 2)
        var top = if (!isAnswer && config.showHint) 166f else 118f
        val bottom = PAGE_HEIGHT - 30f
        val list = items as List<DeclineWord>
        val availH = bottom - top
        val blockH = availH / list.size
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 14f; color = textColor; typeface = sansBold }
        val labPaint = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = textColor; typeface = sans }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        val ansPaint = Paint().apply { isAntiAlias = true; textSize = 9.5f; color = numBgColor; typeface = sans }

        list.forEachIndexed { i, w ->
            val ty = top + i * blockH
            canvas.drawText(w.word, margin, ty + 18f, wordPaint)
            if (isAnswer) canvas.drawText("(${w.declension} склонение)", margin + wordPaint.measureText(w.word) + 8f, ty + 18f, ansPaint)
            val innerH = blockH - 28f
            val rowH = innerH / 3f
            val colW = (PAGE_WIDTH - margin * 2) / 2f
            CaseType.values().forEachIndexed { pi, ct ->
                val cx = margin + (pi % 2) * colW
                val cy = ty + 30f + (pi / 2) * rowH
                val lp = Paint(labPaint).apply { color = c(ct.colorHex) }
                canvas.drawText(ct.abbr, cx, cy + 12f, lp)
                canvas.drawLine(cx + labPaint.measureText(ct.abbr) + 6f, cy + 12f, cx + colW - 12f, cy + 12f, linePaint)
            }
        }
    }

    // ---------- ОПРЕДЕЛИ СКЛОНЕНИЕ ----------
    private fun drawGender(canvas: Canvas, items: List<*>, isAnswer: Boolean, n: Int, config: CaseConfig) {
        val margin = 40f
        if (isAnswer) drawHeader(canvas, margin, "Ответы", "Ответы", "для взрослого — проверить себя", true)
        else drawHeader(canvas, margin, "Падеж", "Определи склонение", "Напиши 1, 2 или 3 склонение у каждого слова", false)
        if (!isAnswer && config.showHint) drawHint(canvas, margin, 108f, PAGE_WIDTH - margin * 2)
        var top = if (!isAnswer && config.showHint) 166f else 118f
        val bottom = PAGE_HEIGHT - 30f
        val list = items as List<DeclineWord>
        val availH = bottom - top
        val rows = (list.size + 1) / 2
        val rowH = availH / rows
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = textColor; typeface = sansBold }
        val linePaint = Paint().apply { color = Color.LTGRAY; strokeWidth = 1f }
        val ansPaint = Paint().apply { isAntiAlias = true; textSize = 11f; color = numBgColor; typeface = sansBold }
        val colW = (PAGE_WIDTH - margin * 2) / 2f

        list.forEachIndexed { i, w ->
            val cx = margin + (i % 2) * colW
            val cy = top + (i / 2) * rowH + rowH / 2f
            val label = "${i + 1}. ${w.word}"
            canvas.drawText(label, cx, cy, wordPaint)
            val x0 = cx + wordPaint.measureText(label) + 8f
            if (isAnswer) canvas.drawText("${w.declension} скл.", x0, cy, ansPaint)
            else canvas.drawLine(x0, cy - 1f, cx + colW - 14f, cy - 1f, linePaint)
        }
    }

    private fun drawWrapped(canvas: Canvas, x: Float, y: Float, maxWidth: Float, text: String, paint: Paint, lineH: Float) {
        var lineX = x; var lineY = y
        val spaceW = paint.measureText(" ")
        for (word in text.split(" ")) {
            if (word.isEmpty()) continue
            val w = paint.measureText(word)
            if (lineX > x && (lineX - x) + spaceW + w > maxWidth) { lineX = x; lineY += lineH }
            else if (lineX > x) lineX += spaceW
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
        canvas.drawRoundRect(centerRect, 5f, 5f, centerBg)
        canvas.drawRoundRect(centerRect, 5f, 5f, boxBorder)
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
