package com.example.sovenok.data

object ProverbData {
    private val months = listOf("Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь")
    private val days = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
    private val numbers10 = (1..10).map { it.toString() }
    private val numbers30 = (1..30).map { it.toString() }
    private val letters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯІЎ'".map { it.toString() }

    private fun itemsFor(type: ProverbSortType, age: ProverbAge): List<String> = when (type) {
        ProverbSortType.NUMBERS -> if (age == ProverbAge.AGE_5_6) numbers10 else numbers30
        ProverbSortType.DAYS -> days
        ProverbSortType.MONTHS -> months
        ProverbSortType.LETTERS -> letters
    }

    private val proverbsShort = listOf(
        "МИР НЕ БЕЗ ДОБ-РЫХ ЛЮ-ДЕЙ" to "Мир не без добрых людей.",
        "ВЬЮ-ГА ВЬЁТ" to "Вьюга вьёт.",
        "УМ ХО-РО-ШИЙ" to "Ум хорош.",
        "ДОБ-РО В ДЕ-ЛЕ" to "Добро в деле.",
        "СВЕТ НЕ БЕЗ ДОБ-РА" to "Свет не без добра.",
        "БЕЗ ДРУ-ГА БЕЗ НА-У-КИ" to "Без друга без науки.",
        "УЧ-ИСЬ ДА МО-ЛО-ДЕЦ" to "Учись, да молодец.",
        "ДЕ-ЛО ВРЕ-МЯ ПО-ТЕ-ХЕ ЧАС" to "Делу время, потехе час.",
        "ДРУГ ПОЗ-НА-ЁТ-СЯ В БЕ-ДЕ" to "Друг познаётся в беде.",
        "Е-ХАЛ ГРЕ-КА ЧЕ-РЕ-З РЕ-КУ" to "Ехал Грека через реку.",
        "СКАЗ-КА ЛОЖЬ ДА В НЕЙ НА-МЁК" to "Сказка — ложь, да в ней намёк.",
        "ТИ-ШЕ Е-ДЕШЬ ДАЛЬ-ШЕ БУ-ДЕШЬ" to "Тише едешь — дальше будешь.",
        "СТА-РЫЙ ДРУГ ЛУЧ-ШЕ НО-ВЫХ ДВУХ" to "Старый друг лучше новых двух.",
        "СЕМЬ РАЗ ОТ-МЕРЬ О-ДИН РАЗ ОТ-РЕЖЬ" to "Семь раз отмерь — один раз отрежь.",
        "ВОЛ-КОВ БО-ЯТЬ-СЯ В ЛЕС НЕ ХО-ДИТЬ" to "Волков бояться — в лес не ходить.",
        "ДЕ-ЛО МА-СТЕ-РА БО-ИТ-СЯ" to "Дело мастера боится.",
        "НЕ В СВО-И СА-НИ НЕ СА-ДИСЬ" to "Не в свои сани не садись.",
        "МА-ЛА ХО-РО-ШЕ-ГО НЕ И-ЩУТ ВЕ-ЛИ-КО" to "Мала хорошо, не ищут великого."
    )

    private val proverbsLong = listOf(
        "БЕЗ ТРУ-ДА НЕ ВЫ-ТА-ЩИШЬ И РЫБ-КУ ИЗ ПРУ-ДА" to "Без труда не вытащишь и рыбку из пруда.",
        "ГО-ТОВЬ СА-НИ ЛЕ-ТОМ А ТЕ-ЛЕ-ГУ ЗИ-МОЙ" to "Готовь сани летом, а телегу зимой.",
        "ВЕС-НА КРА-СНА ЦВЕ-ТА-МИ А ЧЕ-ЛО-ВЕК ДЕ-ЛА-МИ" to "Весна красна цветами, а человек делами.",
        "НЕ И-МЕЙ СТО РУБ-ЛЕЙ А И-МЕЙ СТО ДРУ-ЗЕЙ" to "Не имей сто рублей, а имей сто друзей.",
        "ТЕР-ПЕ-НИ-Е И ТРУД ВСЁ ПЕ-РЕ-ТРУТ" to "Терпение и труд всё перетрут.",
        "УЧ-СЯ ДО-БРЫМ НА-СТАВ-НИ-КАМ А НЕ ЗЛЫМ СО-СЕ-ДЯМ" to "Учись добрым наставникам, а не злым соседям.",
        "В ОД-НОМ КАР-МА-НЕ ДВУХ РУБ-ЛЕЙ НЕ У-ДЕР-ЖИШЬ" to "В одном кармане двух рублей не удержишь.",
        "ДО-БРЫМ ЧЕ-ЛО-ВЕ-КОМ И ТЕНЬ ХО-РО-ША" to "Добрым человеком и тень хороша.",
        "НЕ СИ-ДИ НА ДВО-РЕ А СИ-ДИ У ДО-МА" to "Не сиди на дворе, а сиди у дома.",
        "УЧ-ИТЬ-СЯ НИ-КОГ-ДА НЕ ПОЗД-НО" to "Учиться никогда не поздно.",
        "РА-БО-ТА НЕ ЗВЕРЬ В ЛЕС НЕ У-БЕ-ЖИТ" to "Работа не зверь, в лес не убежит.",
        "МИР НЕ БЕЗ ДОБ-РЫХ ЛЮ-ДЕЙ" to "Мир не без добрых людей.",
        "БЕЗ ДРУ-ГА БЕЗ НА-У-КИ" to "Без друга без науки.",
        "ВЬЮ-ГА ВЬЁТ" to "Вьюга вьёт.",
        "СВЕТ НЕ БЕЗ ДОБ-РА" to "Свет не без добра.",
        "Е-ХАЛ ГРЕ-КА ЧЕ-РЕ-З РЕ-КУ" to "Ехал Грека через реку."
    )

    private val vowels = setOf('а', 'е', 'ё', 'и', 'о', 'у', 'ы', 'э', 'ю', 'я', 'і', 'ў')

    private fun splitToSyllables(rawWord: String): List<String> {
        val w = rawWord.lowercase().filter { it in 'а'..'я' || it == 'ё' || it == 'і' || it == 'ў' || it == '\'' }
        if (w.isEmpty()) return emptyList()
        val gl = w.mapIndexedNotNull { i, c -> if (c in vowels) i else null }
        if (gl.isEmpty()) return listOf(w.uppercase())
        val res = mutableListOf<String>()
        var start = 0
        for (k in gl.indices) {
            val gi = gl[k]
            if (k == gl.size - 1) {
                res.add(w.substring(start, w.length)); break
            }
            val gj = gl[k + 1]
            var cut = gi + 1
            if (gj - gi - 1 >= 1) {
                var lastCons = gj - 1
                while (lastCons > gi && (w[lastCons] == 'ь' || w[lastCons] == 'ъ' || w[lastCons] == '\'')) lastCons--
                cut = if (lastCons <= gi) gi + 1 else lastCons
            }
            res.add(w.substring(start, cut)); start = cut
        }
        return res.map { it.uppercase() }.filter { it.isNotEmpty() }
    }

    private fun parsePhrase(raw: String): Pair<List<String>, List<Int>> {
        val syllables = mutableListOf<String>()
        val wordBreaks = mutableListOf<Int>()
        var count = 0
        for (w in raw.trim().split(Regex("\\s+")).filter { it.isNotBlank() }) {
            val parts = splitToSyllables(w)
            syllables.addAll(parts)
            count += parts.size
            wordBreaks.add(count)
        }
        return Pair(syllables, wordBreaks)
    }

    private fun instructionFor(type: ProverbSortType): String = when (type) {
        ProverbSortType.NUMBERS -> "Расставь числа по порядку — от меньшего к большему"
        ProverbSortType.DAYS -> "Расставь дни недели по порядку — с понедельника по воскресенье"
        ProverbSortType.MONTHS -> "Расставь месяцы по порядку — с января по декабрь"
        ProverbSortType.LETTERS -> "Расставь буквы по алфавиту"
    }

    private fun buildTask(type: ProverbSortType, age: ProverbAge, syllables: List<String>, wordBreaks: List<Int>, readable: String): ProverbTask {
        val sourceItems = itemsFor(type, age)
        val selectedItems = sourceItems.shuffled().take(syllables.size)
        val correctOrder = selectedItems.sortedBy { sourceItems.indexOf(it) }
        val cards = correctOrder.mapIndexed { index, item -> Pair(item, syllables[index]) }.shuffled()
        return ProverbTask(instructionFor(type), cards, correctOrder, readable, wordBreaks, type)
    }

    fun generateTask(config: ProverbConfig): ProverbTask? {
        val allowedTypes = if (config.age == ProverbAge.AGE_5_6)
            config.sortTypes.filter { it != ProverbSortType.LETTERS }
        else config.sortTypes
        if (allowedTypes.isEmpty()) return null

        if (config.useCustom && config.customPhrases.isNotEmpty()) {
            if (config.customMode == CustomMode.MIX && kotlin.random.Random.nextBoolean()) {
            } else {
                val phrase = config.customPhrases.random()
                val (syllables, wordBreaks) = parsePhrase(phrase)
                if (syllables.isEmpty()) return null
                val readable = phrase.trim().replaceFirstChar { it.uppercase() }
                val suitableTypes = allowedTypes.filter { syllables.size <= itemsFor(it, config.age).size }
                val type = suitableTypes.randomOrNull() 
                    ?: allowedTypes.maxByOrNull { itemsFor(it, config.age).size }!!
                if (syllables.size > itemsFor(type, config.age).size) return null
                return buildTask(type, config.age, syllables, wordBreaks, readable)
            }
        }

        val pool = if (config.age == ProverbAge.AGE_5_6) proverbsShort else proverbsLong
        for (attempt in 0 until 40) {
            val type = allowedTypes.random()
            val (raw, readable) = pool.random()
            val (syllables, wordBreaks) = parsePhrase(raw)
            if (syllables.isEmpty()) continue
            if (syllables.size > itemsFor(type, config.age).size) continue
            return buildTask(type, config.age, syllables, wordBreaks, readable)
        }
        return null
    }
}
