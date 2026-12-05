package com.example.sovenok.data

object ProverbData {
    private val months = listOf("Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь")
    private val days = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
    private val numbers10 = (1..10).map { it.toString() }
    private val numbers30 = (1..30).map { it.toString() }
    private val letters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ".map { it.toString() }

    private val proverbsShort = listOf(
        "МИР НЕ БЕЗ ДОБ-РЫХ ЛЮ-ДЕЙ" to "Мир не без добрых людей.",
        "А БУ-КИ ВЕ-ДИ" to "Аз буки веди.",
        "ДЕ-ЛО ВРЕ-МЯ ПО-ТЕ-ХЕ ЧАС" to "Делу время, потехе час.",
        "УМ ХО-РО-ШИЙ" to "Ум хорош.",
        "ДОБ-РО В ДЕ-ЛЕ" to "Добро в деле.",
        "СВЕТ НЕ БЕЗ ДОБ-РА" to "Свет не без добра.",
        "ВЬЮ-ГА ВЬЁТ" to "Вьюга вьёт.",
        "УТ-РО ВЕ-ЧЕ-РА МУД-РЕ-НЕ-Е" to "Утро вечера мудренее.",
        "ДРУГ ПОЗ-НА-ЁТ-СЯ В БЕ-ДЕ" to "Друг познаётся в беде.",
        "ВОЛ-КОВ БО-ЯТЬ-СЯ В ЛЕС НЕ ХО-ДИТЬ" to "Волков бояться — в лес не ходить.",
        "ТИ-ШЕ Е-ДЕШЬ ДАЛЬ-ШЕ БУ-ДЕШЬ" to "Тише едешь — дальше будешь.",
        "СТА-РЫЙ ДРУГ ЛУЧ-ШЕ НО-ВЫХ ДВУХ" to "Старый друг лучше новых двух.",
        "СЕМЬ РАЗ ОТ-МЕРЬ О-ДИН РАЗ ОТ-РЕЖЬ" to "Семь раз отмерь — один раз отрежь.",
        "Е-ХАЛ ГРЕ-КА ЧЕ-РЕ-З РЕ-КУ" to "Ехал Грека через реку.",
        "СКАЗ-КА ЛОЖЬ ДА В НЕЙ НА-МЁК" to "Сказка — ложь, да в ней намёк.",
        "ДЕ-ЛО МА-СТЕ-РА БО-ИТ-СЯ" to "Дело мастера боится."
    )

    private val proverbsLong = listOf(
        "БЕЗ ТРУ-ДА НЕ ВЫ-ТА-ЩИШЬ И РЫБ-КУ ИЗ ПРУ-ДА" to "Без труда не вытащишь и рыбку из пруда.",
        "ГО-ТОВЬ СА-НИ ЛЕ-ТОМ А ТЕ-ЛЕ-ГУ ЗИ-МОЙ" to "Готовь сани летом, а телегу зимой.",
        "ВЕС-НА КРА-СНА ЦВЕ-ТА-МИ А ЧЕ-ЛО-ВЕК ДЕ-ЛА-МИ" to "Весна красна цветами, а человек делами.",
        "НЕ И-МЕЙ СТО РУБ-ЛЕЙ А И-МЕЙ СТО ДРУ-ЗЕЙ" to "Не имей сто рублей, а имей сто друзей.",
        "ТЕР-ПЕ-НИ-Е И ТРУД ВСЁ ПЕ-РЕ-ТРУТ" to "Терпение и труд всё перетрут.",
        "УЧ-СЯ ДО-БРЫМ НА-СТАВ-НИ-КАМ А НЕ ЗЛЫМ СО-СЕ-ДЯМ" to "Учись добрым наставникам, а не злым соседям.",
        "В ОД-НОМ КАР-МА-НЕ ДВУХ РУБ-ЛЕЙ НЕ У-ДЕР-ЖИШЬ" to "В одном кармане двух рублей не удержишь.",
        "МА-ТЬ И ОТ-ЧИМ НА ВСЕ ПЛЕ-ЧО НИ-КО-МУ НЕ ВЕ-ДОМ" to "Мать и отчим на плече никому не ведом.",
        "НЕ СИ-ДИ НА ДВО-РЕ А СИ-ДИ У ДО-МА" to "Не сиди на дворе, а сиди у дома.",
        "ДО-БРЫМ ЧЕ-ЛО-ВЕ-КОМ И ТЕНЬ ХО-РО-ША" to "Добрым человеком и тень хороша.",
        "УЧ-ИТЬ-СЯ НИ-КОГ-ДА НЕ ПОЗД-НО" to "Учиться никогда не поздно.",
        "РА-БО-ТА НЕ ЗВЕРЬ В ЛЕС НЕ У-БЕ-ЖИТ" to "Работа не зверь, в лес не убежит.",
        "ДЕ-ЛО ВРЕ-МЯ ПО-ТЕ-ХЕ ЧАС" to "Делу время, потехе час.",
        "Е-ХАЛ ГРЕ-КА ЧЕ-РЕ-З РЕ-КУ" to "Ехал Грека через реку.",
        "СКАЗ-КА ЛОЖЬ ДА В НЕЙ НА-МЁК" to "Сказка — ложь, да в ней намёк.",
        "МИР НЕ БЕЗ ДОБ-РЫХ ЛЮ-ДЕЙ" to "Мир не без добрых людей."
    )

    fun generateTask(config: ProverbConfig): ProverbTask? {
        if (config.sortTypes.isEmpty()) return null

        val phrasePool = if (config.age == ProverbAge.AGE_5_6) proverbsShort else proverbsLong

        for (attempt in 0 until 30) {
            val type = config.sortTypes.random()
            val sourceItems = when (type) {
                ProverbSortType.NUMBERS -> if (config.age == ProverbAge.AGE_5_6) numbers10 else numbers30
                ProverbSortType.DAYS -> days
                ProverbSortType.MONTHS -> months
                ProverbSortType.LETTERS -> letters
            }
            val (raw, readable) = phrasePool.random()

            val syllables = mutableListOf<String>()
            val wordBreaks = mutableListOf<Int>()
            var count = 0
            for (w in raw.split(" ")) {
                for (s in w.split("-")) {
                    syllables.add(s.uppercase())
                    count++
                }
                wordBreaks.add(count)
            }
            if (syllables.size > sourceItems.size) continue

            val selectedItems = sourceItems.shuffled().take(syllables.size)
            val correctOrder = selectedItems.sortedBy { sourceItems.indexOf(it) }
            val cards = correctOrder.mapIndexed { index, item ->
                Pair(item, syllables[index])
            }.shuffled()

            val instruction = when (type) {
                ProverbSortType.NUMBERS -> "Расставь числа по порядку — от меньшего к большему"
                ProverbSortType.DAYS -> "Расставь дни недели по порядку — с понедельника по воскресенье"
                ProverbSortType.MONTHS -> "Расставь месяцы по порядку — с января по декабрь"
                ProverbSortType.LETTERS -> "Расставь буквы по алфавиту"
            }

            return ProverbTask(instruction, cards, correctOrder, readable, wordBreaks, type)
        }
        return null
    }
}
