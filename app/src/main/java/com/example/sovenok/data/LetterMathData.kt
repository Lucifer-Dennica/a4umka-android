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
        // Животные (20 слов)
        Triple("ТИГР", "🐯", 4), Triple("СЛОН", "🐘", 4), Triple("ЖИРАФ", "🦒", 5),
        Triple("ОБЕЗЬЯНА", "🐵", 8), Triple("ПИНГВИН", "🐧", 7), Triple("ДЕЛЬФИН", "🐬", 7),
        Triple("БАБОЧКА", "🦋", 7), Triple("ЧЕРЕПАХА", "🐢", 8), Triple("КРОКОДИЛ", "🐊", 8),
        Triple("БЕГЕМОТ", "🦛", 7), Triple("НОСОРОГ", "🦏", 7), Triple("ВЕРБЛЮД", "🐪", 7),
        Triple("ПАНДА", "🐼", 5), Triple("КОАЛА", "🐨", 5), Triple("ЛИСИЦА", "🦊", 6),
        Triple("ЗАЯЦ", "🐰", 4), Triple("МЫШЬ", "🐭", 4), Triple("ЁЖИК", "🦔", 4),
        Triple("БЕЛКА", "🐿️", 5), Triple("МЕДВЕДЬ", "🐻", 7),

        // Еда (20 слов)
        Triple("ПИЦЦА", "🍕", 5), Triple("БУЛОЧКА", "🥐", 7), Triple("ТОРТ", "🎂", 4),
        Triple("МОРОЖЕНОЕ", "🍦", 9), Triple("КОНФЕТА", "🍬", 7), Triple("ПЕЧЕНЬЕ", "🍪", 7),
        Triple("ЯБЛОКО", "🍎", 6), Triple("ГРУША", "🍐", 5), Triple("АПЕЛЬСИН", "🍊", 8),
        Triple("ВИНОГРАД", "🍇", 8), Triple("КЛУБНИКА", "🍓", 8), Triple("МАЛИНА", "🫐", 6),
        Triple("ТЫКВА", "🎃", 5), Triple("МОРКОВЬ", "🥕", 7), Triple("КАРТОФЕЛЬ", "🥔", 9),
        Triple("ПОМИДОР", "🍅", 7), Triple("ОГУРЕЦ", "🥒", 6), Triple("КАПУСТА", "🥬", 7),
        Triple("ГРИБ", "🍄", 4), Triple("ОРЁХ", "🥜", 4),

        // Природа (15 слов)
        Triple("СОЛНЦЕ", "☀️", 6), Triple("ЛУНА", "🌙", 4), Triple("ЗВЕЗДА", "⭐", 6),
        Triple("ОБЛАКО", "☁️", 6), Triple("РАДУГА", "🌈", 6), Triple("СНЕГ", "❄️", 4),
        Triple("ДОЖДЬ", "🌧️", 5), Triple("ГРОЗА", "⛈️", 5), Triple("ВЕТЕР", "💨", 5),
        Triple("ОГОНЬ", "🔥", 5), Triple("ВОДА", "💧", 4), Triple("РЕКА", "🌊", 4),
        Triple("ГОРА", "⛰️", 4), Triple("ДЕРЕВО", "🌳", 6), Triple("ЦВЕТОК", "🌸", 6),

        // Транспорт (15 слов)
        Triple("МАШИНА", "🚗", 6), Triple("АВТОБУС", "🚌", 7), Triple("ПОЕЗД", "🚂", 5),
        Triple("САМОЛЁТ", "✈️", 7), Triple("ВЕРТОЛЁТ", "🚁", 8), Triple("КОРАБЛЬ", "🚢", 7),
        Triple("ВЕЛОСИПЕД", "🚲", 9), Triple("МОТОЦИКЛ", "🏍️", 8), Triple("РАКЕТА", "🚀", 6),
        Triple("ТРАМВАЙ", "🚋", 7), Triple("ТАКСИ", "🚕", 5), Triple("ГРУЗОВИК", "🚛", 8),
        Triple("ПОДВОДНАЯ", "🚤", 9), Triple("САМОКАТ", "🛴", 7), Triple("ТЕЛЕЖКА", "🛒", 7),

        // Предметы (20 слов)
        Triple("КНИГА", "📖", 5), Triple("ТЕТРАДЬ", "📓", 7), Triple("КАРАНДАШ", "✏️", 8),
        Triple("РУЧКА", "🖊️", 5), Triple("ЛАСТИК", "🧹", 6), Triple("НОЖНИЦЫ", "✂️", 7),
        Triple("МОЛОТОК", "🔨", 7), Triple("ОТВЁРТКА", "🪛", 8), Triple("КЛЮЧ", "🔑", 4),
        Triple("ЗАМОК", "🔒", 5), Triple("ЧАСЫ", "⏰", 4), Triple("ТЕЛЕФОН", "📱", 7),
        Triple("КОМПЬЮТЕР", "💻", 9), Triple("КАМЕРА", "📷", 6), Triple("МИКРОФОН", "🎤", 8),
        Triple("ГИТАРА", "🎸", 6), Triple("БАРАБАН", "🥁", 7), Triple("МЯЧ", "⚽", 3),
        Triple("КУКЛА", "🎎", 5), Triple("РОБОТ", "🤖", 5),

        // Семья и люди (10 слов)
        Triple("МАМА", "👩", 4), Triple("ПАПА", "👨", 4), Triple("БАБУШКА", "👵", 7),
        Triple("ДЕДУШКА", "👴", 7), Triple("СЕСТРА", "👧", 6), Triple("БРАТ", "👦", 4),
        Triple("СЕМЬЯ", "👨‍👩‍👧", 5), Triple("ДРУГ", "🤝", 4), Triple("УЧИТЕЛЬ", "👨‍🏫", 7),
        Triple("ВРАЧ", "👨‍⚕️", 4)
    ).distinctBy { it.first }

    private val alphabet = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"

    fun generateProblems(config: LetterMathConfig, count: Int): List<MathProblem> {
        val result = mutableListOf<MathProblem>()
        val shuffled = words.shuffled()
        for (i in 0 until count) {
            val (word, emoji, _) = shuffled[i % shuffled.size]
            val problem = buildProblem(word, emoji, config.difficulty)
            if (problem != null) result.add(problem)
        }
        return result
    }

    private fun buildProblem(word: String, emoji: String, difficulty: LetterMathDifficulty): MathProblem? {
        val noiseCount = when (difficulty) {
            LetterMathDifficulty.EASY -> 1
            LetterMathDifficulty.MEDIUM -> 2
            LetterMathDifficulty.HARD -> 3
        }
        val noiseLen = when (difficulty) {
            LetterMathDifficulty.EASY -> 1
            LetterMathDifficulty.MEDIUM -> 2
            LetterMathDifficulty.HARD -> 3
        }

        val chunks = mutableListOf<String>()
        var i = 0
        while (i < word.length) {
            val take = when {
                difficulty == LetterMathDifficulty.EASY -> 1 + Random.nextInt(2) // 1–2
                difficulty == LetterMathDifficulty.MEDIUM -> 1 + Random.nextInt(2) // 1–2
                else -> 1 + Random.nextInt(3) // 1–3
            }.coerceAtMost(word.length - i)
            chunks.add(word.substring(i, i + take))
            i += take
        }

        val wordLetters = word.toSet()
        val pool = alphabet.filter { it !in wordLetters }.toMutableList()
        pool.shuffle()
        val noises = mutableListOf<String>()
        var p = 0
        for (n in 0 until noiseCount) {
            val len = (1 + Random.nextInt(noiseLen)).coerceAtMost(3)
            if (p + len > pool.size) break
            noises.add(pool.subList(p, p + len).joinToString(""))
            p += len
        }
        if (noises.isEmpty()) return null

        val items = chunks.toMutableList()
        for (noise in noises) {
            val pos = Random.nextInt(0, items.size + 1)
            items.add(pos, noise)
        }

        val formula = items.joinToString(" + ") + " − " + noises.joinToString(" − ")

        val steps = mutableListOf<String>()
        var acc = items[0]
        steps.add(acc)
        for (j in 1 until items.size) {
            acc += items[j]
            steps.add(acc)
        }
        for (noise in noises) {
            if (!acc.contains(noise)) return null
            acc = acc.replaceFirst(noise, "")
            steps.add(acc)
        }
        if (acc != word) return null

        return MathProblem(word, emoji, formula, steps)
    }
}
