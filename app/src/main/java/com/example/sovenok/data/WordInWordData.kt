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
        WordPair("ХОЛОДИЛЬНИК", "ХОЛОД", "❄️"),
        WordPair("ТАРЕЛКА", "ЕЛКА", "🎄"),
        WordPair("КОНФЕТА", "ФЕТА", "🧀"),
        WordPair("МЕДВЕДЬ", "МЕД", "🍯"),
        WordPair("СНЕГОВИК", "СНЕГ", "❄️"),
        WordPair("ВЕСНА", "ВЕС", "⚖️"),
        WordPair("РАКЕТА", "РАК", "🦀"),
        WordPair("КОРАБЛЬ", "РАБ", "⛓️"),
        WordPair("НОЖНИЦЫ", "НОЖ", "✂️"),
        WordPair("ЧАЙНИК", "ЧАЙ", "🍵"),
        WordPair("СВЕКЛА", "ВЕК", "📅"),
        WordPair("ВОРОТА", "РОТ", "👄"),
        WordPair("ТРОСА", "РОСА", "💧"),
        WordPair("ОГОРОД", "РОД", "👪"),
        WordPair("ПЕСОК", "СОК", "🥤"),
        WordPair("СОРОКА", "РОК", "🎵"),
        WordPair("ЗАБОР", "БОР", "🌲"),
        WordPair("КОТЛЕТА", "КОТ", "🐱"),
        WordPair("СЫРНИК", "СЫР", "🧀"),
        WordPair("КОЗАК", "КОЗА", "🐐"),
        WordPair("МАШИНА", "ШИНА", "🚗"),
        WordPair("ДОЧКИНОЙ", "КИНО", "🎬"),
        WordPair("ШАРИК", "ШАР", "🎈"),
        WordPair("КРАНИК", "КРАН", "🚰"),
        WordPair("УСЫПИТЬ", "УСЫ", "🧔"),
        WordPair("СОБАКА", "БАК", "🛢️"),
        WordPair("МАНДАРИН", "ДАР", "🎁"),
        WordPair("ЛИМОНАД", "ЛИМОН", "🍋"),
        WordPair("ШОКОЛАД", "КОЛА", "🥤"),
        WordPair("БАБОЧКА", "БОЧКА", "🛢️"),
        WordPair("КОРОВА", "РОВ", "🕳️"),
        WordPair("ТЕЛЕВИЗОР", "ЛЕВ", "🦁")
        WordPair("ЛУКОВИЦА", "ЛУК", "🧅"),
        WordPair("КОМАР", "КОМА", "🦟"),
        WordPair("ПЕРЕЦОВЫЙ", "ПЕРЕЦ", "🫑"),
    )

    fun getRandomPairs(count: Int): List<WordPair> {
        val valid = allPairs.filter { it.longWord.contains(it.shortWord) }
        return valid.shuffled().take(count.coerceAtMost(valid.size))
    }
}
