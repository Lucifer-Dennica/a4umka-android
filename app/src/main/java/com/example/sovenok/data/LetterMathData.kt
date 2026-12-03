package com.example.sovenok.data

import kotlin.random.Random

data class MathProblem(
    val targetWord: String,
    val emoji: String,
    val formula: String,
    val steps: List<String> 
)

object LetterMathData {
    private val words = listOf(

        Triple("КОТ", "🐱", 3), Triple("ДОМ", "🏠", 3), Triple("ЛУК", "🧅", 3),
        Triple("СЫР", "🧀", 3), Triple("МЯЧ", "⚽", 3), Triple("ЛЕС", "🌲", 3),
        Triple("САД", "🌳", 3), Triple("МЁД", "🍯", 3), Triple("НОС", "👃", 3),
        Triple("РОТ", "👄", 3), Triple("СОК", "🥤", 3), Triple("ЖУК", "🐞", 3),
        Triple("БЫК", "🐂", 3), Triple("МИР", "🌍", 3), Triple("ДУБ", "🌳", 3),
        Triple("ХОД", "🚶", 3), Triple("ЧАС", "⏰", 3), Triple("ШАГ", "👣", 3),
        Triple("ПЁС", "🐕", 3), Triple("ЯМА", "🕳️", 3), Triple("КОМ", "❄️", 3),
        Triple("ЛАК", "💅", 3), Triple("РАК", "🦀", 3), Triple("МАК", "🌺", 3),

        Triple("ЛИСА", "🦊", 4), Triple("ЛУНА", "🌙", 4), Triple("РЫБА", "🐟", 4),
        Triple("РОЗА", "🌹", 4), Triple("ЗИМА", "❄️", 4), Triple("ВЕСНА", "🌸", 5),
        Triple("ЛЕТО", "☀️", 4), Triple("ГОРА", "⛰️", 4), Triple("МОРЕ", "🌊", 4),
        Triple("НЕБО", "☁️", 4), Triple("ВОДА", "💧", 4), Triple("РУКА", "✋", 4),
        Triple("НОГА", "🦵", 4), Triple("СТОЛ", "🪑", 4), Triple("СТУЛ", "🪑", 4),
        Triple("КНИГА", "📖", 5), Triple("ШКОЛА", "🏫", 5), Triple("ЗВЕЗДА", "⭐", 6),
        Triple("ТУЧА", "☁️", 4), Triple("СНЕГ", "❄️", 4), Triple("ДОЖДЬ", "🌧️", 5),
        Triple("ПТИЦА", "🐦", 5), Triple("СОБАКА", "🐶", 6), Triple("МАШИНА", "🚗", 6),
        Triple("БАНАН", "🍌", 5), Triple("ЛИМОН", "🍋", 5), Triple("АРБУЗ", "🍉", 5),
        Triple("ЦВЕТОК", "🌸", 6), Triple("ДЕРЕВО", "🌳", 6), Triple("САМОЛЁТ", "✈️", 7),
        Triple("РАКЕТА", "🚀", 6), Triple("РОБОТ", "🤖", 5), Triple("ТЕЛЕФОН", "📱", 7),
        Triple("КЛЮЧ", "🔑", 4), Triple("ЗАМОК", "🔒", 5), Triple("ОРЁЛ", "🦅", 4),
        Triple("ВОЛК", "🐺", 4), Triple("ПЧЕЛА", "🐝", 5), Triple("САНКИ", "🛷", 5),
        Triple("ГРИБ", "🍄", 4), Triple("КОШКА", "🐱", 5), Triple("ЁЖИК", "🦔", 4),
        Triple("УТКА", "🦆", 4), Triple("КУРИЦА", "🐔", 6), Triple("КОВА", "🔨", 4),
        Triple("ПАПА", "👨", 4), Triple("МАМА", "👩", 4), Triple("БАБА", "👵", 4),
        Triple("ДЕД", "👴", 3), Triple("СЕСТРА", "👧", 6), Triple("БРАТ", "👦", 4),
        Triple("ДРУГ", "🤝", 4), Triple("ИГРА", "🎮", 4), Triple("МЯСО", "🥩", 4),
        Triple("ХЛЕБ", "🍞", 4), Triple("МОЛОКО", "🥛", 6), Triple("СИРЕНЬ", "🌸", 6),
        Triple("ПОДАРК", "🎁", 6), Triple("ФЛАГ", "🚩", 4), Triple("ЗОНТ", "☂️", 4),
        Triple("ШАР", "🎈", 3), Triple("МЯЧ", "⚽", 3), Triple("КЛЕН", "🍁", 4),
        Triple("КАША", "🥣", 4), Triple("КАША", "🥣", 4), Triple("КАША", "🥣", 4)
    ).distinctBy { it.first }

    private val alphabet = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"

    fun generateProblems(config: LetterMathConfig, count: Int): List<MathProblem> {
        val result = mutableListOf<MathProblem>()
        val shuffledWords = words.shuffled()
        for (i in 0 until count) {
            val (word, emoji, _) = shuffledWords[i % shuffledWords.size]
            val problem = generateFormula(word, config.difficulty)
            if (problem != null) {
                result.add(MathProblem(word, emoji, problem.first, problem.second))
            } else {
                val chunks = word.chunked(2)
                val formula = chunks.joinToString(" + ")
                val steps = mutableListOf<String>()
                var acc = ""
                for (c in chunks) {
                    acc += c
                    steps.add(acc)
                }
                result.add(MathProblem(word, emoji, formula, steps))
            }
        }
        return result
    }

    private fun generateFormula(word: String, difficulty: LetterMathDifficulty): Pair<String, List<String>>? {
        val noiseCount = when (difficulty) {
            LetterMathDifficulty.EASY -> 1
            LetterMathDifficulty.MEDIUM -> 2
            LetterMathDifficulty.HARD -> 3
        }

        val chunks = mutableListOf<String>()
        var i = 0
        while (i < word.length) {
            if (i == word.length - 1 || Random.nextBoolean()) {
                chunks.add(word[i].toString())
                i++
            } else {
                chunks.add(word.substring(i, minOf(i + 2, word.length)))
                i += 2
            }
        }

        val wordLetters = word.toSet()
        val noises = mutableListOf<Char>()
        val availableNoise = alphabet.filter { it !in wordLetters && it != ' ' }
        if (availableNoise.length < noiseCount) return null

        for (n in 0 until noiseCount) {
            noises.add(availableNoise[Random.nextInt(availableNoise.length)])
        }

        val itemsToAdd = mutableListOf<String>()
        var noiseIdx = 0
        for ((chunkIdx, chunk) in chunks.withIndex()) {
            itemsToAdd.add(chunk)

            if (chunkIdx < chunks.size - 1 && noiseIdx < noises.size && Random.nextBoolean()) {
                itemsToAdd.add(noises[noiseIdx].toString())
                noiseIdx++
            }
        }

        while (noiseIdx < noises.size) {
            itemsToAdd.add(noises[noiseIdx].toString())
            noiseIdx++
        }

        val formulaBuilder = StringBuilder()
        formulaBuilder.append(itemsToAdd[0])
        for (j in 1 until itemsToAdd.size) {
            formulaBuilder.append(" + ")
            formulaBuilder.append(itemsToAdd[j])
        }

        var currentResult = itemsToAdd[0]
        for (j in 1 until itemsToAdd.size) {
            currentResult += itemsToAdd[j]
        }

        val steps = mutableListOf<String>()
        var running = currentResult
        steps.add(running)

        for (noise in noises.reversed()) {
            val noiseStr = noise.toString()
            val occurrences = running.count { it == noise }
            if (occurrences != 1) {
                return null
            }
            running = running.replaceFirst(noiseStr, "")
            steps.add(running)
            formulaBuilder.append(" − ")
            formulaBuilder.append(noiseStr)
        }

        if (running != word) return null

        return Pair(formulaBuilder.toString(), steps)
    }
}
