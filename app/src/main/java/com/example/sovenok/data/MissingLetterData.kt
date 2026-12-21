package com.example.sovenok.data

import kotlin.random.Random

object MissingLetterData {
    data class GapWord(val word: String, val emoji: String, val gaps: Set<Int>)

    private val bank = listOf(
        "ВОЛК" to "🐺",
        "ГРИБ" to "🍄",
        "РУКА" to "🤚",
        "КЛЮЧ" to "🔑",
        "МЫШЬ" to "🐭",
        "ОБЛАКО" to "☁️",
        "МАШИНА" to "🚗",
        "ЛУНА" to "🌙",
        "НОГА" to "🦵",
        "ЗИМА" to "❄️",
        "ПИЛА" to "🪚",
        "СОВА" to "🦉",
        "КОРОВА" to "🐄",
        "РЫБА" to "🐟",
        "КОТ" to "🐱",
        "МЯЧ" to "⚽",
        "РАКЕТА" to "🚀",
        "ПАУК" to "🕷️",
        "БАНАН" to "🍌",
        "ЯБЛОКО" to "🍎",
        "МАЛИНА" to "🍓",
        "ШАРЫ" to "🎈",
        "СЫР" to "🧀",
        "ЛИМОН" to "🍋",
        "ДОМ" to "🏠",
        "ТИГР" to "🐯",
        "СОН" to "😴",
        "КИТ" to "🐳"
    )

    private val vowels = setOf('А', 'Е', 'Ё', 'И', 'О', 'У', 'Ы', 'Э', 'Ю', 'Я')

    private fun pickGaps(word: String, mode: GapMode, rnd: Random): Set<Int> = when (mode) {
        GapMode.VOWEL -> {
            val idx = word.indices.filter { word[it] in vowels }
            if (idx.isEmpty()) setOf(rnd.nextInt(word.length)) else setOf(idx[rnd.nextInt(idx.size)])
        }
        GapMode.ANY -> setOf(rnd.nextInt(word.length))
        GapMode.TWO -> (word.indices.toList().shuffled(rnd)).take(2).toSet()
    }

    fun buildSheets(config: MissingLetterConfig): List<List<GapWord>> {
        val sheets = mutableListOf<List<GapWord>>()
        val pool = if (config.mode == GapMode.TWO) bank.filter { it.first.length >= 4 } else bank
        for (s in 0 until config.sheetsCount) {
            val rnd = Random(config.randomSeed + s * 101L)
            val chosen = pool.shuffled(rnd).take(minOf(config.wordsPerSheet, pool.size))
            sheets.add(chosen.map { (w, e) -> GapWord(w, e, pickGaps(w, config.mode, rnd)) })
        }
        return sheets
    }
}
