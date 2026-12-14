package com.example.sovenok.data

import kotlin.random.Random

object ConsonantPairsData {

    private val bpWords = listOf(
        ConsonantWord("дуб", 2, 'б', "дубы", PairGroup.BP, ConsonantPosition.END),
        ConsonantWord("хлеб", 3, 'б', "хлебы", PairGroup.BP, ConsonantPosition.END),
        ConsonantWord("краб", 3, 'б', "крабы", PairGroup.BP, ConsonantPosition.END),
        ConsonantWord("гриб", 3, 'б', "грибы", PairGroup.BP, ConsonantPosition.END),
        ConsonantWord("столб", 4, 'б', "столбы", PairGroup.BP, ConsonantPosition.END),
        ConsonantWord("суп", 2, 'п', "супы", PairGroup.BP, ConsonantPosition.END),
        ConsonantWord("стоп", 3, 'п', "стопы", PairGroup.BP, ConsonantPosition.END),
        ConsonantWord("шапка", 2, 'п', "шапки", PairGroup.BP, ConsonantPosition.MIDDLE),
        ConsonantWord("стопка", 3, 'п', "стопки", PairGroup.BP, ConsonantPosition.MIDDLE),
        ConsonantWord("улыбка", 4, 'б', "улыбаться", PairGroup.BP, ConsonantPosition.MIDDLE),
        ConsonantWord("шубка", 2, 'б', "шуба", PairGroup.BP, ConsonantPosition.MIDDLE),
        ConsonantWord("рыбка", 2, 'б', "рыба", PairGroup.BP, ConsonantPosition.MIDDLE),
        ConsonantWord("кнопка", 3, 'п', "кнопочка", PairGroup.BP, ConsonantPosition.MIDDLE),
        ConsonantWord("клубок", 3, 'б', "клубочки", PairGroup.BP, ConsonantPosition.MIDDLE),
        ConsonantWord("скрипка", 4, 'п', "скрипочки", PairGroup.BP, ConsonantPosition.MIDDLE),
        ConsonantWord("лопата", 2, 'п', "лопатка", PairGroup.BP, ConsonantPosition.MIDDLE),
        ConsonantWord("бабушка", 2, 'б', "бабушки", PairGroup.BP, ConsonantPosition.MIDDLE)
    )

    private val vfWords = listOf(
        ConsonantWord("рукав", 4, 'в', "рукава", PairGroup.VF, ConsonantPosition.END),
        ConsonantWord("шарф", 3, 'ф', "шарфы", PairGroup.VF, ConsonantPosition.END),
        ConsonantWord("шкаф", 3, 'ф', "шкафы", PairGroup.VF, ConsonantPosition.END),
        ConsonantWord("торф", 3, 'ф', "торфы", PairGroup.VF, ConsonantPosition.END, "горючее"),
        ConsonantWord("лов", 2, 'в', "ловить", PairGroup.VF, ConsonantPosition.END, "поймать"),
        ConsonantWord("ловушка", 2, 'в', "ловить", PairGroup.VF, ConsonantPosition.MIDDLE),
        ConsonantWord("шарфик", 3, 'ф', "шарфы", PairGroup.VF, ConsonantPosition.MIDDLE),
        ConsonantWord("головка", 4, 'в', "голова", PairGroup.VF, ConsonantPosition.MIDDLE),
        ConsonantWord("лавка", 2, 'в', "лавочка", PairGroup.VF, ConsonantPosition.MIDDLE),
        ConsonantWord("травка", 3, 'в', "трава", PairGroup.VF, ConsonantPosition.MIDDLE),
        ConsonantWord("верёвка", 4, 'в', "верёвочка", PairGroup.VF, ConsonantPosition.MIDDLE),
        ConsonantWord("повар", 2, 'в', "повара", PairGroup.VF, ConsonantPosition.MIDDLE),
        ConsonantWord("дрова", 3, 'в', "дровишки", PairGroup.VF, ConsonantPosition.MIDDLE),
        ConsonantWord("творог", 1, 'в', "творожки", PairGroup.VF, ConsonantPosition.MIDDLE)
    )

    private val gkWords = listOf(
        ConsonantWord("снег", 3, 'г', "снега", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("друг", 3, 'г', "дружок", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("бег", 2, 'г', "беги", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("пирог", 4, 'г', "пироги", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("луг", 2, 'г', "луга", PairGroup.GK, ConsonantPosition.END, "зелёная поляна"),
        ConsonantWord("берег", 4, 'г', "берега", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("носок", 4, 'к', "носки", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("бок", 2, 'к', "боки", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("враг", 3, 'г', "враги", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("юг", 1, 'г', "юга", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("кустик", 5, 'к', "кустики", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("пенёк", 4, 'к', "пеньки", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("ученик", 5, 'к', "ученики", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("язык", 3, 'к', "языки", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("кусок", 4, 'к', "кусочки", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("уголок", 5, 'к', "уголки", PairGroup.GK, ConsonantPosition.END),
        ConsonantWord("ногти", 2, 'г', "ноготь", PairGroup.GK, ConsonantPosition.MIDDLE),
        ConsonantWord("когти", 2, 'г', "коготь", PairGroup.GK, ConsonantPosition.MIDDLE),
        ConsonantWord("реки", 2, 'к', "река", PairGroup.GK, ConsonantPosition.MIDDLE),
        ConsonantWord("руки", 2, 'к', "рука", PairGroup.GK, ConsonantPosition.MIDDLE),
        ConsonantWord("ноги", 2, 'г', "нога", PairGroup.GK, ConsonantPosition.MIDDLE)
    )

    private val dtWords = listOf(
        ConsonantWord("сад", 2, 'д', "сады", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("плод", 3, 'д', "плоды", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("холод", 4, 'д', "холода", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("ряд", 2, 'д', "ряды", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("поход", 4, 'д', "походы", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("аист", 3, 'т', "аисты", PairGroup.DT, ConsonantPosition.END, "птица"),
        ConsonantWord("лист", 3, 'т', "листы", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("хвост", 4, 'т', "хвосты", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("куст", 3, 'т', "кусты", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("плот", 3, 'т', "плоты", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("кот", 2, 'т', "коты", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("год", 2, 'д', "года", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("род", 2, 'д', "роды", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("народ", 4, 'д', "народы", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("завод", 5, 'д', "заводы", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("мёд", 2, 'д', "медовый", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("лёд", 2, 'д', "льды", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("вред", 3, 'д', "вредить", PairGroup.DT, ConsonantPosition.END),
        ConsonantWord("лодка", 2, 'д', "лодочка", PairGroup.DT, ConsonantPosition.MIDDLE),
        ConsonantWord("ветка", 2, 'т', "ветки", PairGroup.DT, ConsonantPosition.MIDDLE),
        ConsonantWord("клетка", 3, 'т', "клетки", PairGroup.DT, ConsonantPosition.MIDDLE),
        ConsonantWord("лошадка", 4, 'д', "лошади", PairGroup.DT, ConsonantPosition.MIDDLE),
        ConsonantWord("розетка", 4, 'т', "розетки", PairGroup.DT, ConsonantPosition.MIDDLE),
        ConsonantWord("грядка", 3, 'д', "грядочка", PairGroup.DT, ConsonantPosition.MIDDLE),
        ConsonantWord("сладкий", 3, 'д', "сладок", PairGroup.DT, ConsonantPosition.MIDDLE),
        ConsonantWord("сетка", 2, 'т', "сеточка", PairGroup.DT, ConsonantPosition.MIDDLE),
        ConsonantWord("редкий", 2, 'д', "редок", PairGroup.DT, ConsonantPosition.MIDDLE)
    )

    private val jshWords = listOf(
        ConsonantWord("ёж", 1, 'ж', "ежи", PairGroup.JSH, ConsonantPosition.END),
        ConsonantWord("нож", 2, 'ж', "ножи", PairGroup.JSH, ConsonantPosition.END),
        ConsonantWord("камыш", 4, 'ш', "камыши", PairGroup.JSH, ConsonantPosition.END),
        ConsonantWord("гараж", 4, 'ж', "гаражи", PairGroup.JSH, ConsonantPosition.END),
        ConsonantWord("чиж", 2, 'ж', "чижи", PairGroup.JSH, ConsonantPosition.END),
        ConsonantWord("плюш", 3, 'ш', "плюшевый", PairGroup.JSH, ConsonantPosition.END),
        ConsonantWord("ложка", 2, 'ж', "ложечка", PairGroup.JSH, ConsonantPosition.MIDDLE),
        ConsonantWord("плюшка", 3, 'ш', "плюшечка", PairGroup.JSH, ConsonantPosition.MIDDLE, "булочка"),
        ConsonantWord("подушка", 4, 'ш', "подушечка", PairGroup.JSH, ConsonantPosition.MIDDLE),
        ConsonantWord("кукушка", 4, 'ш', "кукушечка", PairGroup.JSH, ConsonantPosition.MIDDLE),
        ConsonantWord("кошка", 2, 'ш', "кошечка", PairGroup.JSH, ConsonantPosition.MIDDLE),
        ConsonantWord("кружка", 3, 'ж', "кружечка", PairGroup.JSH, ConsonantPosition.MIDDLE),
        ConsonantWord("варежка", 4, 'ж', "варежечка", PairGroup.JSH, ConsonantPosition.MIDDLE),
        ConsonantWord("ежик", 1, 'ж', "ежи", PairGroup.JSH, ConsonantPosition.MIDDLE),
        ConsonantWord("камешек", 4, 'ш', "камешки", PairGroup.JSH, ConsonantPosition.MIDDLE)
    )

    private val zsWords = listOf(
        ConsonantWord("мороз", 4, 'з', "морозы", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("лес", 2, 'с', "леса", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("глаз", 3, 'з', "глаза", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("час", 2, 'с', "часы", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("насос", 4, 'с', "насосы", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("вопрос", 5, 'с', "вопросы", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("заказ", 4, 'з', "заказы", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("наказ", 4, 'з', "наказы", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("воз", 2, 'з', "возы", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("нос", 2, 'с', "носы", PairGroup.ZS, ConsonantPosition.END),
        ConsonantWord("записка", 4, 'с', "записать", PairGroup.ZS, ConsonantPosition.MIDDLE),
        ConsonantWord("подписка", 5, 'с', "подписать", PairGroup.ZS, ConsonantPosition.MIDDLE),
        ConsonantWord("расписка", 5, 'с', "расписать", PairGroup.ZS, ConsonantPosition.MIDDLE),
        ConsonantWord("риска", 2, 'с', "рисовать", PairGroup.ZS, ConsonantPosition.MIDDLE),
        ConsonantWord("блузка", 3, 'з', "блузы", PairGroup.ZS, ConsonantPosition.MIDDLE),
        ConsonantWord("маска", 2, 'с', "масочка", PairGroup.ZS, ConsonantPosition.MIDDLE),
        ConsonantWord("носки", 2, 'с', "носок", PairGroup.ZS, ConsonantPosition.MIDDLE),
        ConsonantWord("сказка", 3, 'з', "сказочка", PairGroup.ZS, ConsonantPosition.MIDDLE),
        ConsonantWord("вязка", 2, 'з', "вязать", PairGroup.ZS, ConsonantPosition.MIDDLE)
    )

    val allWords: List<ConsonantWord> =
        (bpWords + vfWords + gkWords + dtWords + jshWords + zsWords).distinctBy { it.word }

    fun countFor(groups: Set<PairGroup>, position: ConsonantPosition): Int =
        allWords.count { it.group in groups && (position == ConsonantPosition.MIXED || it.position == position) }

    fun getRandomWords(count: Int, groups: Set<PairGroup>, position: ConsonantPosition, seed: Long): List<ConsonantWord> {
        val random = Random(seed)
        val filtered = allWords.filter { it.group in groups && (position == ConsonantPosition.MIXED || it.position == position) }
        return filtered.shuffled(random).take(minOf(count, filtered.size))
    }
}
