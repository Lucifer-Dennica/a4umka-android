package com.example.sovenok.data

import kotlin.random.Random

object UnstressedVowelsData {

    private val oAWords = listOf(
        UnstressedWord("вода", 1, 'о', "воды", VowelGroup.O_A),
        UnstressedWord("гора", 1, 'о', "горы", VowelGroup.O_A),
        UnstressedWord("дома", 1, 'о', "дом", VowelGroup.O_A),
        UnstressedWord("доска", 1, 'о', "доски", VowelGroup.O_A),
        UnstressedWord("сова", 1, 'о', "совы", VowelGroup.O_A),
        UnstressedWord("сосна", 1, 'о', "сосны", VowelGroup.O_A),
        UnstressedWord("волна", 1, 'о', "волны", VowelGroup.O_A),
        UnstressedWord("полоса", 1, 'о', "полосы", VowelGroup.O_A),
        UnstressedWord("мосты", 1, 'о', "мост", VowelGroup.O_A),
        UnstressedWord("хвосты", 1, 'о', "хвост", VowelGroup.O_A),
        UnstressedWord("косы", 1, 'о', "коса", VowelGroup.O_A),
        UnstressedWord("козы", 1, 'о', "коза", VowelGroup.O_A),
        UnstressedWord("коза", 1, 'о', "козы", VowelGroup.O_A),
        UnstressedWord("поля", 1, 'о', "поле", VowelGroup.O_A),
        UnstressedWord("моря", 1, 'о', "море", VowelGroup.O_A),
        UnstressedWord("слоны", 1, 'о', "слон", VowelGroup.O_A),
        UnstressedWord("кроты", 1, 'о', "крот", VowelGroup.O_A),
        UnstressedWord("коты", 1, 'о', "кот", VowelGroup.O_A),
        UnstressedWord("тропинка", 1, 'о', "тропа", VowelGroup.O_A),
        UnstressedWord("скворец", 1, 'о', "скворцы", VowelGroup.O_A),
        UnstressedWord("накопить", 2, 'о', "копит", VowelGroup.O_A),
        UnstressedWord("холодно", 1, 'о', "холод", VowelGroup.O_A),
        UnstressedWord("молоток", 2, 'о', "молот", VowelGroup.O_A),
        UnstressedWord("колесо", 2, 'о', "колёса", VowelGroup.O_A),
        UnstressedWord("колосок", 2, 'о', "колос", VowelGroup.O_A),
        UnstressedWord("просить", 1, 'о', "просит", VowelGroup.O_A),
        UnstressedWord("бросать", 1, 'о', "бросит", VowelGroup.O_A),
        UnstressedWord("крошить", 1, 'о', "крошит", VowelGroup.O_A),
        UnstressedWord("топить", 1, 'о', "топит", VowelGroup.O_A),
        UnstressedWord("копать", 1, 'о', "копает", VowelGroup.O_A),
        UnstressedWord("слова", 1, 'о', "слово", VowelGroup.O_A),
        UnstressedWord("домой", 1, 'о', "дом", VowelGroup.O_A),
        UnstressedWord("роса", 1, 'о', "росы", VowelGroup.O_A),
        UnstressedWord("молчать", 1, 'о', "молча", VowelGroup.O_A),
        UnstressedWord("трава", 1, 'а', "травы", VowelGroup.O_A),
        UnstressedWord("шаги", 1, 'а', "шаг", VowelGroup.O_A),
        UnstressedWord("сады", 1, 'а', "сад", VowelGroup.O_A),
        UnstressedWord("часы", 1, 'а', "час", VowelGroup.O_A),
        UnstressedWord("стаи", 1, 'а', "стая", VowelGroup.O_A),
        UnstressedWord("глаза", 1, 'а', "глаз", VowelGroup.O_A),
        UnstressedWord("края", 1, 'а', "край", VowelGroup.O_A),
        UnstressedWord("малыш", 1, 'а', "мал", VowelGroup.O_A),
        UnstressedWord("покрасить", 4, 'а', "красит", VowelGroup.O_A),
        UnstressedWord("таскать", 1, 'а', "тащит", VowelGroup.O_A),
        UnstressedWord("смахнуть", 1, 'а', "смахнёт", VowelGroup.O_A),
        UnstressedWord("хвалить", 1, 'а', "хвалит", VowelGroup.O_A),
        UnstressedWord("катать", 1, 'а', "катит", VowelGroup.O_A),
        UnstressedWord("качаться", 1, 'а', "качается", VowelGroup.O_A),
        UnstressedWord("зайцы", 1, 'а', "заяц", VowelGroup.O_A)
    )

    private val eIWords = listOf(
        UnstressedWord("река", 1, 'е', "реки", VowelGroup.E_I),
        UnstressedWord("леса", 1, 'е', "лес", VowelGroup.E_I),
        UnstressedWord("лесной", 1, 'е', "лес", VowelGroup.E_I),
        UnstressedWord("плита", 1, 'и', "плиты", VowelGroup.E_I),
        UnstressedWord("дела", 1, 'е', "дело", VowelGroup.E_I),
        UnstressedWord("грибы", 1, 'и', "гриб", VowelGroup.E_I),
        UnstressedWord("листы", 1, 'и', "лист", VowelGroup.E_I),
        UnstressedWord("киты", 1, 'и', "кит", VowelGroup.E_I),
        UnstressedWord("письмо", 1, 'и', "письма", VowelGroup.E_I),
        UnstressedWord("висят", 1, 'и', "висит", VowelGroup.E_I),
        UnstressedWord("свинья", 1, 'и', "свиньи", VowelGroup.E_I),
        UnstressedWord("кривой", 1, 'и', "крив", VowelGroup.E_I),
        UnstressedWord("светлеть", 1, 'е', "свет", VowelGroup.E_I),
        UnstressedWord("смешной", 1, 'е', "смешен", VowelGroup.E_I),
        UnstressedWord("ленивый", 1, 'е', "лень", VowelGroup.E_I),
        UnstressedWord("зелёный", 1, 'е', "зелень", VowelGroup.E_I),
        UnstressedWord("дерево", 1, 'е', "древа", VowelGroup.E_I),
        UnstressedWord("передовой", 1, 'е', "перед", VowelGroup.E_I),
        UnstressedWord("снежинка", 1, 'е', "снег", VowelGroup.E_I),
        UnstressedWord("снега", 1, 'е', "снег", VowelGroup.E_I),
        UnstressedWord("чистота", 1, 'и', "чистый", VowelGroup.E_I),
        UnstressedWord("лететь", 1, 'е', "лет", VowelGroup.E_I),
        UnstressedWord("кричать", 1, 'и', "кричит", VowelGroup.E_I),
        UnstressedWord("бежать", 1, 'е', "бег", VowelGroup.E_I),
        UnstressedWord("летать", 1, 'е', "лет", VowelGroup.E_I),
        UnstressedWord("синий", 1, 'и', "синь", VowelGroup.E_I),
        UnstressedWord("кисель", 1, 'и', "кислый", VowelGroup.E_I),
        UnstressedWord("весело", 1, 'е', "вес", VowelGroup.E_I),
        UnstressedWord("сестра", 1, 'е', "сёстры", VowelGroup.E_I),
        UnstressedWord("зерно", 1, 'е', "зёрна", VowelGroup.E_I),
        UnstressedWord("гнездо", 1, 'е', "гнёзда", VowelGroup.E_I),
        UnstressedWord("зима", 1, 'и', "зимы", VowelGroup.E_I),
        UnstressedWord("темнеть", 1, 'е', "тёмный", VowelGroup.E_I),
        UnstressedWord("плечо", 1, 'е', "плечи", VowelGroup.E_I),
        UnstressedWord("следы", 1, 'е', "след", VowelGroup.E_I),
        UnstressedWord("мести", 1, 'е', "мёл", VowelGroup.E_I),
        UnstressedWord("стеклянный", 1, 'е', "стёкла", VowelGroup.E_I),
        UnstressedWord("свеча", 1, 'е', "свечи", VowelGroup.E_I)
    )

    private val yaWords = listOf(
        UnstressedWord("рябина", 1, 'я', "рябины", VowelGroup.YA),
        UnstressedWord("ряды", 1, 'я', "ряд", VowelGroup.YA),
        UnstressedWord("вязать", 1, 'я', "вяжет", VowelGroup.YA),
        UnstressedWord("тянуть", 1, 'я', "тянет", VowelGroup.YA),
        UnstressedWord("плясать", 1, 'я', "пляшет", VowelGroup.YA),
        UnstressedWord("лягушка", 1, 'я', "лягушки", VowelGroup.YA),
        UnstressedWord("пятилетка", 1, 'я', "пять", VowelGroup.YA),
        UnstressedWord("сядут", 1, 'я', "сядет", VowelGroup.YA),
        UnstressedWord("пятно", 1, 'я', "пятна", VowelGroup.YA),
        UnstressedWord("ясно", 1, 'я', "ясен", VowelGroup.YA),
        UnstressedWord("мячи", 1, 'я', "мяч", VowelGroup.YA),
        UnstressedWord("тяжело", 1, 'я', "тяжесть", VowelGroup.YA),
        UnstressedWord("вязанка", 1, 'я', "вяжет", VowelGroup.YA),
        UnstressedWord("пятак", 1, 'я', "пять", VowelGroup.YA),
        UnstressedWord("пяток", 1, 'я', "пята", VowelGroup.YA),
        UnstressedWord("пялить", 1, 'я', "пялит", VowelGroup.YA),
        UnstressedWord("рябой", 1, 'я', "рябчик", VowelGroup.YA),
        UnstressedWord("мятый", 1, 'я', "мять", VowelGroup.YA),
        UnstressedWord("вялый", 1, 'я', "вянет", VowelGroup.YA)
    )

    val allWords: List<UnstressedWord> = (oAWords + eIWords + yaWords).distinctBy { it.word }

    fun getRandomWords(count: Int, groups: Set<VowelGroup>, seed: Long): List<UnstressedWord> {
        val random = Random(seed)
        val filtered = allWords.filter { it.group in groups }
        return filtered.shuffled(random).take(minOf(count, filtered.size))
    }
}
