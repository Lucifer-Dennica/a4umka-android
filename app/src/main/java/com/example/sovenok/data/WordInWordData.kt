package com.example.sovenok.data

data class WordPair(
    val longWord: String,
    val shortWord: String,
    val emoji: String
)

object WordInWordData {
    private val allPairs = listOf(
        WordPair("КОСА", "ОСА", "🐝"),
        WordPair("ВОЛКИ", "ВОЛК", "🐺"),
        WordPair("МУХА", "УХА", "👂"),
        WordPair("НИКИТА", "КИТ", "🐋"),
        WordPair("СТРЕКОЗА", "КОЗА", "🐐"),
        WordPair("ВОЛОСЫ", "ОСЫ", "🐝"),
        WordPair("РЫБАК", "РЫБА", "🐟"),
        WordPair("ПОДУШКА", "ДУШ", "🚿"),
        WordPair("ТРАКТОР", "РАК", "🦀"),
        WordPair("ГРОЗА", "РОЗА", "🌹"),
        WordPair("ПИРОГ", "РОГ", "🎺"),
        WordPair("БАРАБАН", "БАР", "🍺"),
        WordPair("МОРКОВЬ", "ОРК", "🎭"),
        WordPair("МОРЕ", "ОР", "🏆"),
        WordPair("ПОЛЕ", "ОЛ", "🐂"),
        WordPair("ХОЛОДИЛЬНИК", "ХОЛОД", "❄️"),
        WordPair("ТАРЕЛКА", "ЕЛКА", "🎄"),
        WordPair("КОНФЕТА", "ФЕТА", "🧀"),
        WordPair("МЕДВЕДЬ", "МЕД", "🍯"),
        WordPair("СНЕЖОК", "СНЕЖ", "❄️"),
        WordPair("ВЕСНА", "ВЕС", "⚖️"),
        WordPair("РАКЕТА", "РАК", "🦀"),
        WordPair("КОРАБЛЬ", "РАБ", "⛓️"),
        WordPair("НОЖНИЦЫ", "НОЖ", "✂️"),
        WordPair("ЧАЙНИК", "ЧАЙ", "🍵"),
        WordPair("МАКАРОНЫ", "КАР", "🎣"),
        WordPair("СВЕКЛА", "ВЕК", "📅"),
        WordPair("ВОРОТА", "РОТ", "👄"),
        WordPair("ТРОСА", "РОСА", "💧"),
        WordPair("ОГОРОД", "РОД", "👪"),
        WordPair("ВОДА", "ОДА", "📜"),
        WordPair("ВЕТЕР", "ВЕТ", "💨"),
        WordPair("ПЕСОК", "СОК", "🥤"),
        WordPair("ГУСЬ", "УС", "🧔"),
        WordPair("СОРОКА", "РОК", "🎵"),
        WordPair("ЗАБОР", "БОР", "🌲")
    )

    fun getRandomPairs(count: Int): List<WordPair> {
        val valid = allPairs.filter { it.longWord.contains(it.shortWord) }
        return valid.shuffled().take(count.coerceAtMost(valid.size))
    }
}
