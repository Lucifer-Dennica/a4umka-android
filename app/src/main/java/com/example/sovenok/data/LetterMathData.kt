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
        Triple("МИР", "🌍", 3), Triple("ДУБ", "🌳", 3), Triple("ХОД", "🚶", 3),
        Triple("ЧАС", "⏰", 3), Triple("ШАГ", "👣", 3), Triple("ПЁС", "🐕", 3),
        Triple("ЯМА", "🕳️", 3), Triple("КОМ", "❄️", 3), Triple("ЛАК", "💅", 3),
        Triple("РАК", "🦀", 3), Triple("МАК", "🌺", 3), Triple("ЛЕВ", "🦁", 3),
        Triple("РОСТ", "📏", 4), Triple("МОРЕ", "🌊", 4), Triple("ЧАЙ", "🍵", 3),
        Triple("РИС", "🍚", 3), Triple("ДЫНЯ", "🍈", 4), Triple("ЛИСА", "🦊", 4),
        Triple("ЛУНА", "🌙", 4), Triple("РЫБА", "🐟", 4), Triple("РОЗА", "🌹", 4),
        Triple("ЗИМА", "❄️", 4), Triple("ЛЕТО", "☀️", 4), Triple("ГОРА", "⛰️", 4),
        Triple("НЕБО", "☁️", 4), Triple("ВОДА", "💧", 4), Triple("РУКА", "✋", 4),
        Triple("НОГА", "🦵", 4), Triple("СТОЛ", "🪑", 4), Triple("ТУЧА", "☁️", 4),
        Triple("СНЕГ", "❄️", 4), Triple("КЛЮЧ", "🔑", 4), Triple("ГРИБ", "🍄", 4),
        Triple("УТКА", "🦆", 4), Triple("ЁЖИК", "🦔", 4), Triple("ПАПА", "👨", 4),
        Triple("МАМА", "👩", 4), Triple("БРАТ", "👦", 4), Triple("ДРУГ", "🤝", 4),
        Triple("ИГРА", "🎮", 4), Triple("ХЛЕБ", "🍞", 4), Triple("ФЛАГ", "🚩", 4),
        Triple("ЗОНТ", "☂️", 4), Triple("ШАР", "🎈", 3), Triple("КЛЕН", "🍁", 4),
        Triple("КАША", "🥣", 4), Triple("ЛАПА", "🐾", 4), Triple("КОНЬ", "🐴", 4),
        Triple("ОРЁЛ", "🦅", 4), Triple("ВОЛК", "🐺", 4), Triple("ЗАМОК", "🔒", 5),
        Triple("ПЧЕЛА", "🐝", 5), Triple("САНКИ", "🛷", 5), Triple("КОШКА", "🐈", 5),
        Triple("ВЕСНА", "🌸", 5), Triple("ДОЖДЬ", "🌧️", 5), Triple("ПТИЦА", "🐦", 5),
        Triple("БАНАН", "🍌", 5), Triple("ЛИМОН", "🍋", 5), Triple("АРБУЗ", "🍉", 5),
        Triple("РОБОТ", "🤖", 5), Triple("КНИГА", "📖", 5), Triple("ШКОЛА", "🏫", 5),
        Triple("СОБАКА", "🐕", 6), Triple("МАШИНА", "🚗", 6), Triple("ЗВЕЗДА", "⭐", 6),
        Triple("ЦВЕТОК", "💐", 6), Triple("ДЕРЕВО", "🌳", 6), Triple("РАКЕТА", "🚀", 6),
        Triple("ОБЛАКО", "☁️", 6), Triple("СВЕЧА", "🕯️", 5), Triple("ЛОДКА", "🛶", 5),
        Triple("МОЛОКО", "🥛", 6), Triple("СИРЕНЬ", "💜", 6), Triple("САМОЛЁТ", "✈️", 7),
        Triple("ТЕЛЕФОН", "📱", 7), Triple("ЧЕРЕПАХА", "🐢", 8), Triple("КУКУРУЗА", "🌽", 8),
        Triple("ГУСЕНИЦА", "🐛", 8), Triple("ПИРАМИДА", "🔺", 8), Triple("ВЕЛОСИПЕД", "🚲", 9),

        Triple("ТИГР", "🐯", 4), Triple("СЛОН", "🐘", 4), Triple("ЖИРАФ", "🦒", 5),
        Triple("ОБЕЗЬЯНА", "🐵", 8), Triple("ПИНГВИН", "🐧", 7), Triple("ДЕЛЬФИН", "🐬", 7),
        Triple("БАБОЧКА", "🦋", 7), Triple("КРОКОДИЛ", "🐊", 8), Triple("БЕГЕМОТ", "🦛", 7),
        Triple("НОСОРОГ", "🦏", 7), Triple("ВЕРБЛЮД", "🐪", 7), Triple("ПАНДА", "🐼", 5),
        Triple("КОАЛА", "🐨", 5), Triple("ЛИСИЦА", "🦊", 6), Triple("ЗАЯЦ", "🐇", 4),
        Triple("МЫШЬ", "🐭", 4), Triple("БЕЛКА", "🐿️", 5), Triple("МЕДВЕДЬ", "🐻", 7),

        Triple("ПИЦЦА", "🍕", 5), Triple("БУЛОЧКА", "🥐", 7), Triple("ТОРТ", "🎂", 4),
        Triple("МОРОЖЕНОЕ", "🍦", 9), Triple("КОНФЕТА", "🍬", 7), Triple("ПЕЧЕНЬЕ", "🍪", 7),
        Triple("ЯБЛОКО", "🍎", 6), Triple("ГРУША", "🍐", 5), Triple("АПЕЛЬСИН", "🍊", 8),
        Triple("ВИНОГРАД", "🍇", 8), Triple("КЛУБНИКА", "🍓", 8), Triple("ВИШНЯ", "🍒", 5),
        Triple("ТЫКВА", "🎃", 5), Triple("МОРКОВЬ", "🥕", 7), Triple("КАРТОФЕЛЬ", "🥔", 9),
        Triple("ПОМИДОР", "🍅", 7), Triple("ОГУРЕЦ", "🥒", 6), Triple("КАПУСТА", "🥬", 7),
        Triple("ОРЁХ", "🥜", 4),

        Triple("СОЛНЦЕ", "☀️", 6), Triple("РАДУГА", "🌈", 6), Triple("ГРОЗА", "⛈️", 5),
        Triple("ВЕТЕР", "💨", 5), Triple("ОГОНЬ", "🔥", 5), Triple("РЕКА", "🏞️", 4),

        Triple("АВТОБУС", "🚌", 7), Triple("ПОЕЗД", "🚂", 5), Triple("ВЕРТОЛЁТ", "🚁", 8),
        Triple("КОРАБЛЬ", "🚢", 7), Triple("МОТОЦИКЛ", "🏍️", 8), Triple("ТРАМВАЙ", "🚋", 7),
        Triple("ТАКСИ", "🚕", 5), Triple("ГРУЗОВИК", "🚛", 8), Triple("САМОКАТ", "🛴", 7),
        Triple("ТЕЛЕЖКА", "🛒", 7),

        Triple("ТЕТРАДЬ", "📓", 7), Triple("КАРАНДАШ", "✏️", 8), Triple("РУЧКА", "🖊️", 5),
        Triple("НОЖНИЦЫ", "✂️", 7), Triple("МОЛОТОК", "🔨", 7), Triple("ОТВЁРТКА", "🪛", 8),
        Triple("ЧАСЫ", "⌚", 4), Triple("КОМПЬЮТЕР", "💻", 9), Triple("КАМЕРА", "📷", 6),
        Triple("МИКРОФОН", "🎤", 8), Triple("ГИТАРА", "🎸", 6), Triple("БАРАБАН", "🥁", 7),
        Triple("КУКЛА", "🪆", 5),

        Triple("БАБУШКА", "👵", 7), Triple("ДЕДУШКА", "👴", 7), Triple("СЕСТРА", "👧", 6),
        Triple("СЕМЬЯ", "👨‍👩‍👧", 5), Triple("УЧИТЕЛЬ", "👨‍🏫", 7), Triple("ВРАЧ", "👨‍⚕️", 4)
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
