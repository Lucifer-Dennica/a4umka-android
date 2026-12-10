package com.example.sovenok.data

data class AnagramWord(
    val word: String,
    val emoji: String,
    val syllables: List<String>,
    val letters: List<String>
)

data class AnagramTask(
    val word: AnagramWord,
    val shuffledParts: List<String>
)

object AnagramData {
    private val allWords = listOf(
        AnagramWord("КОТ", "🐱", listOf("КОТ"), "КОТ".map { it.toString() }),
        AnagramWord("ПЁС", "🐶", listOf("ПЁС"), "ПЁС".map { it.toString() }),
        AnagramWord("СОБАКА", "🐶", listOf("СО", "БА", "КА"), "СОБАКА".map { it.toString() }),
        AnagramWord("ЛИСА", "🦊", listOf("ЛИ", "СА"), "ЛИСА".map { it.toString() }),
        AnagramWord("ВОЛК", "🐺", listOf("ВОЛК"), "ВОЛК".map { it.toString() }),
        AnagramWord("ЗАЯЦ", "🐰", listOf("ЗА", "ЯЦ"), "ЗАЯЦ".map { it.toString() }),
        AnagramWord("ЁЖИК", "🦔", listOf("Ё", "ЖИК"), "ЁЖИК".map { it.toString() }),
        AnagramWord("МЕДВЕДЬ", "🐻", listOf("МЕД", "ВЕДЬ"), "МЕДВЕДЬ".map { it.toString() }),
        AnagramWord("СЛОН", "🐘", listOf("СЛОН"), "СЛОН".map { it.toString() }),
        AnagramWord("ТИГР", "🐯", listOf("ТИГР"), "ТИГР".map { it.toString() }),
        AnagramWord("ЛОШАДЬ", "🐴", listOf("ЛО", "ШАДЬ"), "ЛОШАДЬ".map { it.toString() }),
        AnagramWord("КОРОВА", "🐄", listOf("КО", "РО", "ВА"), "КОРОВА".map { it.toString() }),
        AnagramWord("КОЗА", "🐐", listOf("КО", "ЗА"), "КОЗА".map { it.toString() }),
        AnagramWord("БАРАН", "🐏", listOf("БА", "РАН"), "БАРАН".map { it.toString() }),
        AnagramWord("СВИНЬЯ", "🐷", listOf("СВИНЬ", "Я"), "СВИНЬЯ".map { it.toString() }),
        AnagramWord("УТКА", "🦆", listOf("УТ", "КА"), "УТКА".map { it.toString() }),
        AnagramWord("ЛЕБЕДЬ", "🦢", listOf("ЛЕ", "БЕДЬ"), "ЛЕБЕДЬ".map { it.toString() }),
        AnagramWord("КУРИЦА", "🐔", listOf("КУ", "РИ", "ЦА"), "КУРИЦА".map { it.toString() }),
        AnagramWord("ПЕТУХ", "🐓", listOf("ПЕ", "ТУХ"), "ПЕТУХ".map { it.toString() }),
        AnagramWord("ОРЁЛ", "🦅", listOf("ОРЁЛ"), "ОРЁЛ".map { it.toString() }),
        AnagramWord("СОВА", "🦉", listOf("СО", "ВА"), "СОВА".map { it.toString() }),
        AnagramWord("ВОРОНА", "🐦", listOf("ВО", "РО", "НА"), "ВОРОНА".map { it.toString() }),
        AnagramWord("ЛЯГУШКА", "🐸", listOf("ЛЯ", "ГУШ", "КА"), "ЛЯГУШКА".map { it.toString() }),
        AnagramWord("РЫБА", "🐟", listOf("РЫ", "БА"), "РЫБА".map { it.toString() }),
        AnagramWord("АКУЛА", "🦈", listOf("А", "КУ", "ЛА"), "АКУЛА".map { it.toString() }),
        AnagramWord("КИТ", "🐋", listOf("КИТ"), "КИТ".map { it.toString() }),
        AnagramWord("ДЕЛЬФИН", "🐬", listOf("ДЕЛЬ", "ФИН"), "ДЕЛЬФИН".map { it.toString() }),
        AnagramWord("КРАБ", "🦀", listOf("КРАБ"), "КРАБ".map { it.toString() }),
        AnagramWord("УЛИТКА", "🐌", listOf("У", "ЛИТ", "КА"), "УЛИТКА".map { it.toString() }),
        AnagramWord("ПЧЕЛА", "🐝", listOf("ПЧЕ", "ЛА"), "ПЧЕЛА".map { it.toString() }),
        AnagramWord("МУРАВЕЙ", "🐜", listOf("МУ", "РА", "ВЕЙ"), "МУРАВЕЙ".map { it.toString() }),
        AnagramWord("БАБОЧКА", "🦋", listOf("БА", "БОЧ", "КА"), "БАБОЧКА".map { it.toString() }),
        AnagramWord("ЖУК", "🐞", listOf("ЖУК"), "ЖУК".map { it.toString() }),
        AnagramWord("ПАУК", "🕷️", listOf("ПА", "УК"), "ПАУК".map { it.toString() }),
        AnagramWord("ОБЕЗЬЯНА", "🐵", listOf("О", "БЕЗЬ", "Я", "НА"), "ОБЕЗЬЯНА".map { it.toString() }),
        AnagramWord("КРОТ", "🦫", listOf("КРОТ"), "КРОТ".map { it.toString() }),
        AnagramWord("БАРСУК", "🦡", listOf("БАР", "СУК"), "БАРСУК".map { it.toString() }),
        AnagramWord("ЕНОТ", "🦝", listOf("Е", "НОТ"), "ЕНОТ".map { it.toString() }),
        AnagramWord("СКУНС", "🦨", listOf("СКУНС"), "СКУНС".map { it.toString() }),
        AnagramWord("ВЫДРА", "🦦", listOf("ВЫ", "ДРА"), "ВЫДРА".map { it.toString() }),
        AnagramWord("ЛЕНЕЦ", "🦥", listOf("ЛЕ", "НЕЦ"), "ЛЕНЕЦ".map { it.toString() }),
        AnagramWord("КЕНГУРУ", "🦘", listOf("КЕН", "ГУ", "РУ"), "КЕНГУРУ".map { it.toString() }),
        AnagramWord("ЛАМА", "🦙", listOf("ЛА", "МА"), "ЛАМА".map { it.toString() }),
        AnagramWord("ЗЕБРА", "🦓", listOf("ЗЕ", "БРА"), "ЗЕБРА".map { it.toString() }),
        AnagramWord("ПАНДА", "🐼", listOf("ПАН", "ДА"), "ПАНДА".map { it.toString() }),
        AnagramWord("КОАЛА", "🐨", listOf("КО", "АЛА"), "КОАЛА".map { it.toString() }),
        AnagramWord("ВЕРБЛЮД", "🐪", listOf("ВЕР", "БЛЮД"), "ВЕРБЛЮД".map { it.toString() }),
        AnagramWord("БЕГЕМОТ", "🦛", listOf("БЕ", "ГЕ", "МОТ"), "БЕГЕМОТ".map { it.toString() }),
        AnagramWord("НОСОРОГ", "🦏", listOf("НО", "СО", "РОГ"), "НОСОРОГ".map { it.toString() }),
        AnagramWord("ЯЩЕРИЦА", "🦎", listOf("Я", "ЩЕ", "РИ", "ЦА"), "ЯЩЕРИЦА".map { it.toString() }),
        AnagramWord("ЗМЕЯ", "🐍", listOf("ЗМЕ", "Я"), "ЗМЕЯ".map { it.toString() }),
        AnagramWord("ЧЕРЕПАХА", "🐢", listOf("ЧЕ", "РЕ", "ПА", "ХА"), "ЧЕРЕПАХА".map { it.toString() }),
        AnagramWord("ДРАКОН", "🐉", listOf("ДРА", "КОН"), "ДРАКОН".map { it.toString() }),
        AnagramWord("ДИНОЗАВР", "🦕", listOf("ДИ", "НО", "ЗАВР"), "ДИНОЗАВР".map { it.toString() }),
        AnagramWord("ПОПУГАЙ", "🦜", listOf("ПО", "ПУ", "ГАЙ"), "ПОПУГАЙ".map { it.toString() }),
        AnagramWord("ПАВЛИН", "🦚", listOf("ПАВ", "ЛИН"), "ПАВЛИН".map { it.toString() }),
        AnagramWord("ФЛАМИНГО", "🦩", listOf("ФЛА", "МИН", "ГО"), "ФЛАМИНГО".map { it.toString() }),

        AnagramWord("ГОРА", "⛰️", listOf("ГО", "РА"), "ГОРА".map { it.toString() }),
        AnagramWord("РЕКА", "🏞️", listOf("РЕ", "КА"), "РЕКА".map { it.toString() }),
        AnagramWord("МОРЕ", "🌊", listOf("МО", "РЕ"), "МОРЕ".map { it.toString() }),
        AnagramWord("ЛЕС", "🌲", listOf("ЛЕС"), "ЛЕС".map { it.toString() }),
        AnagramWord("ПОЛЕ", "🌾", listOf("ПО", "ЛЕ"), "ПОЛЕ".map { it.toString() }),
        AnagramWord("ДЕРЕВО", "🌳", listOf("ДЕ", "РЕ", "ВО"), "ДЕРЕВО".map { it.toString() }),
        AnagramWord("ЦВЕТОК", "🌸", listOf("ЦВЕ", "ТОК"), "ЦВЕТОК".map { it.toString() }),
        AnagramWord("РОЗА", "🌹", listOf("РО", "ЗА"), "РОЗА".map { it.toString() }),
        AnagramWord("ТЮЛЬПАН", "🌷", listOf("ТЮЛЬ", "ПАН"), "ТЮЛЬПАН".map { it.toString() }),
        AnagramWord("СОЛНЦЕ", "☀️", listOf("СОЛН", "ЦЕ"), "СОЛНЦЕ".map { it.toString() }),
        AnagramWord("ЛУНА", "🌙", listOf("ЛУ", "НА"), "ЛУНА".map { it.toString() }),
        AnagramWord("ЗВЕЗДА", "⭐", listOf("ЗВЕЗ", "ДА"), "ЗВЕЗДА".map { it.toString() }),
        AnagramWord("ТУЧА", "☁️", listOf("ТУ", "ЧА"), "ТУЧА".map { it.toString() }),
        AnagramWord("ДОЖДЬ", "🌧️", listOf("ДОЖДЬ"), "ДОЖДЬ".map { it.toString() }),
        AnagramWord("СНЕГ", "❄️", listOf("СНЕГ"), "СНЕГ".map { it.toString() }),
        AnagramWord("ЗИМА", "🌨️", listOf("ЗИ", "МА"), "ЗИМА".map { it.toString() }),
        AnagramWord("ВЕСНА", "🌱", listOf("ВЕС", "НА"), "ВЕСНА".map { it.toString() }),
        AnagramWord("ЛЕТО", "🌞", listOf("ЛЕ", "ТО"), "ЛЕТО".map { it.toString() }),
        AnagramWord("ОСЕНЬ", "🍂", listOf("О", "СЕНЬ"), "ОСЕНЬ".map { it.toString() }),
        AnagramWord("КАМЕНЬ", "🪨", listOf("КА", "МЕНЬ"), "КАМЕНЬ".map { it.toString() }),
        AnagramWord("ВУЛКАН", "🌋", listOf("ВУЛ", "КАН"), "ВУЛКАН".map { it.toString() }),
        AnagramWord("ПАЛЬМА", "🌴", listOf("ПАЛЬ", "МА"), "ПАЛЬМА".map { it.toString() }),
        AnagramWord("КАКТУС", "🌵", listOf("КАК", "ТУС"), "КАКТУС".map { it.toString() }),

        AnagramWord("ХЛЕБ", "🍞", listOf("ХЛЕБ"), "ХЛЕБ".map { it.toString() }),
        AnagramWord("СЫР", "🧀", listOf("СЫР"), "СЫР".map { it.toString() }),
        AnagramWord("МОЛОКО", "🥛", listOf("МО", "ЛО", "КО"), "МОЛОКО".map { it.toString() }),
        AnagramWord("МЯСО", "🍖", listOf("МЯ", "СО"), "МЯСО".map { it.toString() }),
        AnagramWord("ЯБЛОКО", "🍎", listOf("ЯБ", "ЛО", "КО"), "ЯБЛОКО".map { it.toString() }),
        AnagramWord("ГРУША", "🍐", listOf("ГРУ", "ША"), "ГРУША".map { it.toString() }),
        AnagramWord("БАНАН", "🍌", listOf("БА", "НАН"), "БАНАН".map { it.toString() }),
        AnagramWord("ЛИМОН", "🍋", listOf("ЛИ", "МОН"), "ЛИМОН".map { it.toString() }),
        AnagramWord("АРБУЗ", "🍉", listOf("АР", "БУЗ"), "АРБУЗ".map { it.toString() }),
        AnagramWord("ВИНОГРАД", "🍇", listOf("ВИ", "НО", "ГРАД"), "ВИНОГРАД".map { it.toString() }),
        AnagramWord("КЛУБНИКА", "🍓", listOf("КЛУБ", "НИ", "КА"), "КЛУБНИКА".map { it.toString() }),
        AnagramWord("КАПУСТА", "🥬", listOf("КА", "ПУС", "ТА"), "КАПУСТА".map { it.toString() }),
        AnagramWord("МОРКОВЬ", "🥕", listOf("МОР", "КОВЬ"), "МОРКОВЬ".map { it.toString() }),
        AnagramWord("ОГУРЕЦ", "🥒", listOf("О", "ГУ", "РЕЦ"), "ОГУРЕЦ".map { it.toString() }),
        AnagramWord("ТЫКВА", "🎃", listOf("ТЫК", "ВА"), "ТЫКВА".map { it.toString() }),
        AnagramWord("КАРТОШКА", "🥔", listOf("КА", "ТОШ", "КА"), "КАРТОШКА".map { it.toString() }),
        AnagramWord("ПИРОГ", "🥧", listOf("ПИ", "РОГ"), "ПИРОГ".map { it.toString() }),
        AnagramWord("ТОРТ", "🎂", listOf("ТОРТ"), "ТОРТ".map { it.toString() }),
        AnagramWord("КОНФЕТА", "🍬", listOf("КОН", "ФЕ", "ТА"), "КОНФЕТА".map { it.toString() }),
        AnagramWord("ПЕЧЕНЬЕ", "🍪", listOf("ПЕ", "ЧЕ", "НЬЕ"), "ПЕЧЕНЬЕ".map { it.toString() }),
        AnagramWord("ШОКОЛАД", "🍫", listOf("ШО", "КО", "ЛАД"), "ШОКОЛАД".map { it.toString() }),
        AnagramWord("СОК", "🥤", listOf("СОК"), "СОК".map { it.toString() }),
        AnagramWord("ВОДА", "💧", listOf("ВО", "ДА"), "ВОДА".map { it.toString() }),
        AnagramWord("ЧАЙ", "🍵", listOf("ЧАЙ"), "ЧАЙ".map { it.toString() }),
        AnagramWord("МЁД", "🍯", listOf("МЁД"), "МЁД".map { it.toString() }),
        AnagramWord("ПЕРЕЦ", "🫑", listOf("ПЕ", "РЕЦ"), "ПЕРЕЦ".map { it.toString() }),
        AnagramWord("БРОККОЛИ", "🥦", listOf("БРОК", "КО", "ЛИ"), "БРОККОЛИ".map { it.toString() }),
        AnagramWord("ЧЕСНОК", "🧄", listOf("ЧЕС", "НОК"), "ЧЕСНОК".map { it.toString() }),
        AnagramWord("ЛУК", "🧅", listOf("ЛУК"), "ЛУК".map { it.toString() }),
        AnagramWord("КАШТАН", "🌰", listOf("КАШ", "ТАН"), "КАШТАН".map { it.toString() }),
        AnagramWord("ФАСОЛЬ", "🫘", listOf("ФА", "СОЛЬ"), "ФАСОЛЬ".map { it.toString() }),
        AnagramWord("АВОКАДО", "🥑", listOf("А", "ВО", "КА", "ДО"), "АВОКАДО".map { it.toString() }),

        AnagramWord("МАШИНА", "🚗", listOf("МА", "ШИ", "НА"), "МАШИНА".map { it.toString() }),
        AnagramWord("ПОЕЗД", "🚂", listOf("ПО", "ЕЗД"), "ПОЕЗД".map { it.toString() }),
        AnagramWord("САМОЛЁТ", "✈️", listOf("СА", "МО", "ЛЁТ"), "САМОЛЁТ".map { it.toString() }),
        AnagramWord("КОРАБЛЬ", "🚢", listOf("КО", "РАБЛЬ"), "КОРАБЛЬ".map { it.toString() }),
        AnagramWord("АВТОБУС", "🚌", listOf("АВ", "ТО", "БУС"), "АВТОБУС".map { it.toString() }),
        AnagramWord("ТАКСИ", "🚕", listOf("ТАК", "СИ"), "ТАКСИ".map { it.toString() }),
        AnagramWord("РАКЕТА", "🚀", listOf("РА", "КЕ", "ТА"), "РАКЕТА".map { it.toString() }),
        AnagramWord("ВЕЛОСИПЕД", "🚲", listOf("ВЕ", "ЛО", "СИ", "ПЕД"), "ВЕЛОСИПЕД".map { it.toString() }),
        AnagramWord("САМОКАТ", "🛴", listOf("СА", "МО", "КАТ"), "САМОКАТ".map { it.toString() }),
        AnagramWord("МОПЕД", "🛵", listOf("МО", "ПЕД"), "МОПЕД".map { it.toString() }),
        AnagramWord("ПИКАП", "🛻", listOf("ПИ", "КАП"), "ПИКАП".map { it.toString() }),
        AnagramWord("ТРАКТОР", "🚜", listOf("ТРАК", "ТОР"), "ТРАКТОР".map { it.toString() }),

        AnagramWord("КИНО", "🎬", listOf("КИ", "НО"), "КИНО".map { it.toString() }),
        AnagramWord("ДОМ", "🏠", listOf("ДОМ"), "ДОМ".map { it.toString() }),
        AnagramWord("КРОВАТЬ", "🛏️", listOf("КРО", "ВАТЬ"), "КРОВАТЬ".map { it.toString() }),
        AnagramWord("ДИВАН", "🛋️", listOf("ДИ", "ВАН"), "ДИВАН".map { it.toString() }),
        AnagramWord("КНИГА", "📖", listOf("КНИ", "ГА"), "КНИГА".map { it.toString() }),
        AnagramWord("РУЧКА", "🖊️", listOf("РУЧ", "КА"), "РУЧКА".map { it.toString() }),
        AnagramWord("ЛОЖКА", "🥄", listOf("ЛОЖ", "КА"), "ЛОЖКА".map { it.toString() }),
        AnagramWord("ВИЛКА", "🍴", listOf("ВИЛ", "КА"), "ВИЛКА".map { it.toString() }),
        AnagramWord("ТАРЕЛКА", "🍽️", listOf("ТА", "РЕЛ", "КА"), "ТАРЕЛКА".map { it.toString() }),
        AnagramWord("ЧАШКА", "☕", listOf("ЧАШ", "КА"), "ЧАШКА".map { it.toString() }),
        AnagramWord("ВАЗА", "🏺", listOf("ВА", "ЗА"), "ВАЗА".map { it.toString() }),
        AnagramWord("МЯЧ", "⚽", listOf("МЯЧ"), "МЯЧ".map { it.toString() }),
        AnagramWord("ШАР", "🎈", listOf("ШАР"), "ШАР".map { it.toString() }),
        AnagramWord("ШАРЫ", "🎈", listOf("ША", "РЫ"), "ШАРЫ".map { it.toString() }),
        AnagramWord("ЧАСЫ", "🕐", listOf("ЧА", "СЫ"), "ЧАСЫ".map { it.toString() }),
        AnagramWord("СТУЛ", "🪑", listOf("СТУЛ"), "СТУЛ".map { it.toString() }),
        AnagramWord("ЗЕРКАЛО", "🪞", listOf("ЗЕР", "КА", "ЛО"), "ЗЕРКАЛО".map { it.toString() }),
        AnagramWord("ОКНО", "🪟", listOf("ОК", "НО"), "ОКНО".map { it.toString() }),
        AnagramWord("ИГЛА", "🪡", listOf("ИГ", "ЛА"), "ИГЛА".map { it.toString() }),
        AnagramWord("КЛУБОК", "🧶", listOf("КЛУ", "БОК"), "КЛУБОК".map { it.toString() }),
        AnagramWord("НИТКА", "🧵", listOf("НИТ", "КА"), "НИТКА".map { it.toString() }),
        AnagramWord("ПАЗЛ", "🧩", listOf("ПАЗЛ"), "ПАЗЛ".map { it.toString() }),
        AnagramWord("МАГНИТ", "🧲", listOf("МАГ", "НИТ"), "МАГНИТ".map { it.toString() }),
        AnagramWord("ПРОБИРКА", "🧪", listOf("ПРО", "БИР", "КА"), "ПРОБИРКА".map { it.toString() }),

        AnagramWord("ШАПКА", "🧢", listOf("ШАП", "КА"), "ШАПКА".map { it.toString() }),
        AnagramWord("САПОГИ", "👢", listOf("СА", "ПО", "ГИ"), "САПОГИ".map { it.toString() }),
        AnagramWord("ПЛАТЬЕ", "👗", listOf("ПЛАТЬ", "Е"), "ПЛАТЬЕ".map { it.toString() }),
        AnagramWord("РУБАШКА", "👕", listOf("РУ", "БАШ", "КА"), "РУБАШКА".map { it.toString() }),
        AnagramWord("ПАЛЬТО", "🧥", listOf("ПАЛЬ", "ТО"), "ПАЛЬТО".map { it.toString() }),
        AnagramWord("ШАРФ", "🧣", listOf("ШАРФ"), "ШАРФ".map { it.toString() }),
        AnagramWord("НОСКИ", "🧦", listOf("НОС", "КИ"), "НОСКИ".map { it.toString() }),
        AnagramWord("НОГА", "🦵", listOf("НО", "ГА"), "НОГА".map { it.toString() }),
        AnagramWord("РУКА", "✋", listOf("РУ", "КА"), "РУКА".map { it.toString() }),
        AnagramWord("ГЛАЗ", "👁️", listOf("ГЛАЗ"), "ГЛАЗ".map { it.toString() }),
        AnagramWord("НОС", "👃", listOf("НОС"), "НОС".map { it.toString() }),
        AnagramWord("УХО", "👂", listOf("У", "ХО"), "УХО".map { it.toString() }),
        AnagramWord("ЗУБ", "🦷", listOf("ЗУБ"), "ЗУБ".map { it.toString() })
    ).distinctBy { it.word.uppercase() }

    private fun shuffledDistinct(parts: List<String>): List<String> {
        if (parts.size <= 1) return parts.toList()
        var shuffled = parts.shuffled()
        var guard = 0
        while (shuffled == parts && guard < 20) {
            shuffled = parts.shuffled()
            guard++
        }
        return shuffled
    }

    private fun poolFor(type: AnagramType): List<AnagramWord> =
        if (type == AnagramType.SYLLABLES) allWords.filter { it.syllables.size >= 2 }
        else allWords.filter { it.letters.size >= 2 }

    fun generateTask(config: AnagramConfig): AnagramTask {
        val word = poolFor(config.type).random()
        val parts = if (config.type == AnagramType.SYLLABLES) word.syllables else word.letters
        return AnagramTask(word, shuffledDistinct(parts))
    }

    fun generateTasks(config: AnagramConfig, count: Int): List<AnagramTask> {
        val pool = poolFor(config.type)
        val picked = pool.shuffled().take(count.coerceAtMost(pool.size))
        return picked.map { word ->
            val parts = if (config.type == AnagramType.SYLLABLES) word.syllables else word.letters
            AnagramTask(word, shuffledDistinct(parts))
        }
    }
}
