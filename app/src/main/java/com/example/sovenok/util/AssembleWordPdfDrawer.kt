        for (word in words) {
            val syls = word.syllables.map { it.uppercase() }
            val n = syls.size
            val rows = ceil(n / 3f).toInt()
            val groupH = rows * boxH + (rows - 1) * rowGap
            val blockLeft = margin + 55f

            canvas.drawText(word.emoji, margin + 12f, groupTop + groupH / 2f + 7f, emojiPaint)

            val shuffled = syls.shuffled()
            for (i in shuffled.indices) {
                val r = i / 3
                val c = i % 3
                val x = blockLeft + c * (boxW + boxGap)
                val y = groupTop + r * (boxH + rowGap)
                canvas.drawRoundRect(RectF(x, y, x + boxW, y + boxH), 6f, 6f, boxBorderPaint)
                val sylWidth = measureColoredSyllable(shuffled[i], 22f, textPaint, config.colorSyllables)
                drawColoredSyllable(canvas, x + boxW / 2f - sylWidth / 2f, y + boxH / 2f + 7f, shuffled[i], 22f, textPaint, config.colorSyllables)
            }

            val midY = groupTop + groupH / 2f + 6f
            val arrowX = blockLeft + minOf(n, 3) * (boxW + boxGap) + 12f
            canvas.drawText("→", arrowX, midY, arrowPaint)

            var cx = arrowX + 26f
            val cellTop = groupTop + (groupH - cellSize) / 2f
            for (j in n - 1 downTo 0) {
                canvas.drawRoundRect(RectF(cx, cellTop, cx + cellSize, cellTop + cellSize), 3f, 3f, dashPaint)
                cx += cellSize + cellGap
            }

            groupTop += groupH + groupGap
        }
    }

    private fun drawCardsTask(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val margin = 40f
        val textSize = 32f
        val textPaint = Paint().apply { isAntiAlias = true; this.textSize = textSize; typeface = Typeface.DEFAULT_BOLD }
        val dashPaint = Paint().apply {
            isAntiAlias = true; color = Color.parseColor("#9AA8A0"); style = Paint.Style.STROKE; strokeWidth = 1.2f
            pathEffect = DashPathEffect(floatArrayOf(6f, 4f), 0f)
        }

        val allSyllables = mutableListOf<String>()
        for (w in words) allSyllables.addAll(w.syllables)
        allSyllables.shuffle()

        val cols = 4
        val cellW = (PAGE_WIDTH - margin * 2) / cols
        val cellH = 80f
        val rows = ceil(allSyllables.size / cols.toFloat()).toInt().coerceAtMost(4)

        val footerPaint = Paint().apply { isAntiAlias = true; this.textSize = 13f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val prefix = "✂ Разрежь по пунктиру и собери слова: "
        val list = words.joinToString(" · ") { "${it.emoji} ${it.word.uppercase()}" }
        val footerY = PAGE_HEIGHT - 70f

        val gridTop = 160f + ((footerY - 110f) - 160f - rows * cellH) / 2f

        for (i in allSyllables.indices) {
            if (i >= cols * rows) break
            val row = i / cols
            val inRow = if (row == rows - 1) allSyllables.size - row * cols else cols
            val col = i - row * cols
            val rowWidth = inRow * cellW
            val rowLeft = (PAGE_WIDTH - rowWidth) / 2f
            val left = rowLeft + col * cellW
            val t = gridTop + row * cellH
            canvas.drawRect(RectF(left, t, left + cellW, t + cellH), dashPaint)
            val sylText = allSyllables[i].uppercase()
            val sylWidth = measureColoredSyllable(sylText, textSize, textPaint, config.colorSyllables)
            drawColoredSyllable(canvas, left + cellW / 2f - sylWidth / 2f, t + cellH / 2f + textSize / 3f, sylText, textSize, textPaint, config.colorSyllables)
        }

        val full = prefix + list
        if (footerPaint.measureText(full) <= PAGE_WIDTH - margin * 2) {
            canvas.drawText(full, PAGE_WIDTH / 2f, footerY, footerPaint)
        } else {
            canvas.drawText(prefix, PAGE_WIDTH / 2f, footerY - 10f, footerPaint)
            canvas.drawText(list, PAGE_WIDTH / 2f, footerY + 10f, footerPaint)
        }
    }

    private fun drawAnswerSheet(canvas: Canvas, config: AssembleWordConfig, words: List<WordItem>) {
        val textColor = Color.parseColor("#33691E")

        val titlePaint = Paint().apply {
            isAntiAlias = true; textSize = 32f; color = textColor
            typeface = Typeface.create("cursive", Typeface.BOLD); textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Ответ", PAGE_WIDTH / 2f, 80f, titlePaint)

        val subtitlePaint = Paint().apply { isAntiAlias = true; textSize = 12f; color = Color.GRAY; textAlign = Paint.Align.CENTER }
        canvas.drawText("слова, которые должны получиться", PAGE_WIDTH / 2f, 105f, subtitlePaint)

        val emojiPaint = Paint().apply { isAntiAlias = true; textSize = 22f; textAlign = Paint.Align.CENTER }
        val sylPaint = Paint().apply { isAntiAlias = true; textSize = 20f; typeface = Typeface.DEFAULT_BOLD }
        val arrowPaint = Paint().apply { isAntiAlias = true; textSize = 20f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        val wordPaint = Paint().apply { isAntiAlias = true; textSize = 24f; color = textColor; typeface = Typeface.DEFAULT_BOLD }

        val startY = 180f
        val rowHeight = 80f
        val gap = 18f

        val emojiColW = 28f
        val maxSylW = words.maxOf {
            measureColoredSyllable(it.syllables.joinToString("-").uppercase(), 20f, sylPaint, config.colorSyllables)
        }
        val maxWordW = words.maxOf { wordPaint.measureText(it.word.uppercase()) }
        val arrowW = arrowPaint.measureText("→")

        val totalW = emojiColW + gap + maxSylW + gap + arrowW + gap + maxWordW
        val startX = (PAGE_WIDTH - totalW) / 2f

        val emojiX = startX + emojiColW / 2f
        val sylX = startX + emojiColW + gap
        val arrowX = sylX + maxSylW + gap + arrowW / 2f
        val wordX = sylX + maxSylW + gap + arrowW + gap

        for (i in words.indices) {
            val word = words[i]
            val y = startY + i * rowHeight
            val fullWord = word.syllables.joinToString("-").uppercase()
            val joined = word.word.uppercase()

            canvas.drawText(word.emoji, emojiX, y + 8f, emojiPaint)
            drawColoredSyllable(canvas, sylX, y + 8f, fullWord, 20f, sylPaint, config.colorSyllables)
            canvas.drawText("→", arrowX, y + 8f, arrowPaint)
            canvas.drawText(joined, wordX, y + 8f, wordPaint)
        }
    }
}
