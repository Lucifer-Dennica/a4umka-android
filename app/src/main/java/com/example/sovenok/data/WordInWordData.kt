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
        WordPair("ЗУБР", "ЗУБ", "🦷"),
        WordPair("РЫБАК", "РЫБА", "🐟"),
        WordPair("ПОДУШКА", "ДУШ", "🚿"),
        WordPair("ТРАКТОР", "РАК", "🦀"),
        WordPair("ГРОЗА", "РОЗА", "🌹"),
        WordPair("ПИРОГ", "РОГ", "🎺"),
        WordPair("ДОЧКА", "ДОЧЬ", "👧"),
        WordPair("ОБЛАКО", "ЛАК", "💅"),
        WordPair("КРОТ", "РОТ", "👄"),
        WordPair("ЗАБОР", "БОР", "🌲"),
        WordPair("БАБОЧКА", "БОЧКА", "🛢️"),
        WordPair("ХОЛОДИЛЬНИК", "ХОЛОД", "❄️"),
        WordPair("ТАРЕЛКА", "ЕЛКА", "🎄"),
        WordPair("КОНФЕТА", "ФЕН", "💨"),
        WordPair("МАШИНА", "ШИНА", "🛞"),
        WordPair("БАРАБАН", "РАБ", "🧎"),
        WordPair("КАРТИНА", "ТИНА", "🖼️"),
        WordPair("ПАЛИТРА", "ЛАПА", "🐾"),
        WordPair("ЛЮСТРА", "ЛЮСТ", "✨"),
        WordPair("КОВРИК", "ВРИ", "✍️"),
        WordPair("МОРКОВЬ", "ОРК", "🎭"),
        WordPair("КАПУСТА", "ПУСТ", "😶"),
        WordPair("ЯБЛОКО", "ЛОКО", "🔒"),
        WordPair("ВИШНЯ", "ВН", "📶"),
        WordPair("ГРУША", "РУШ", "🪵"),
        WordPair("ЛИМОН", "ИМОН", "💍"),
        WordPair("АРБУЗ", "РБУ", "🏃"),
        WordPair("БАНАН", "АНА", "🙆"),
        WordPair("СОЛНЦЕ", "ОЛЕН", "🦌"),
        WordPair("ЛУНА", "УНА", "🤰"),
        WordPair("ЗВЕЗДА", "ВЕЗ", "🚛"),
        WordPair("ТУЧА", "УЧА", "🎓"),
        WordPair("ДОЖДЬ", "ОЖ", "⏳"),
        WordPair("СНЕГ", "НЕГ", "🕴️"),
        WordPair("ГОРА", "ОРА", "📣"),
        WordPair("РЕКА", "ЕКА", "📖"),
        WordPair("МОРЕ", "ОР", "🏆"),
        WordPair("ЛЕС", "ЕС", "🇪🇸"),
        WordPair("ПОЛЕ", "ОЛ", "🐂"),
        WordPair("ДЕРЕВО", "ЕРЕ", "🫐"),
        WordPair("ЦВЕТОК", "ВЕТО", "🚲"),
        WordPair("МАЛИНА", "АЛИ", "🏮"),
        WordPair("КЛУБНИКА", "ЛУБ", "🥬"),
        WordPair("ВИНОГРАД", "ИН", "🇮🇳")
    )

    fun getRandomPairs(count: Int): List<WordPair> {
        return allPairs.shuffled().take(count.coerceAtMost(allPairs.size))
    }
}
