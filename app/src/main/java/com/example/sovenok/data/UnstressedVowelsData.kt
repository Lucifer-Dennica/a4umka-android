package com.example.sovenok.data

import kotlin.random.Random

object UnstressedVowelsData {

    private val oAWords = listOf(
        UnstressedWord("вода", 1, 'о', "вОды", VowelGroup.O_A),
        UnstressedWord("гора", 1, 'о', "гОры", VowelGroup.O_A),
        UnstressedWord("дома", 1, 'о', "дОм", VowelGroup.O_A),
        UnstressedWord("доска", 1, 'о', "дОски", VowelGroup.O_A),
        UnstressedWord("сова", 1, 'о', "сОвы", VowelGroup.O_A),
        UnstressedWord("сосна", 1, 'о', "сОсны", VowelGroup.O_A),
        UnstressedWord("волна", 1, 'о', "вОлны", VowelGroup.O_A),
        UnstressedWord("полоса", 1, 'о', "пОлосы", VowelGroup.O_A),
        UnstressedWord("мосты", 1, 'о', "мОст", VowelGroup.O_A),
        UnstressedWord("хвосты", 1, 'о', "хвОст", VowelGroup.O_A),
        UnstressedWord("косы", 1, 'о', "кОса", VowelGroup.O_A),
        UnstressedWord("козы", 1, 'о', "кОза", VowelGroup.O_A),
        UnstressedWord("коза", 1, 'о', "кОзы", VowelGroup.O_A),
        UnstressedWord("поля", 1, 'о', "пОле", VowelGroup.O_A),
        UnstressedWord("моря", 1, 'о', "мОре", VowelGroup.O_A),
        UnstressedWord("слоны", 1, 'о', "слОн", VowelGroup.O_A),
        UnstressedWord("кроты", 1, 'о', "крОт", VowelGroup.O_A),
        UnstressedWord("коты", 1, 'о', "кОт", VowelGroup.O_A),
        UnstressedWord("тропинка", 1, 'о', "трОпа", VowelGroup.O_A),
        UnstressedWord("скворец", 1, 'о', "сквОрцы", VowelGroup.O_A),
        UnstressedWord("накопить", 2, 'о', "кОпит", VowelGroup.O_A),
        UnstressedWord("холодно", 1, 'о', "хОлод", VowelGroup.O_A),
        UnstressedWord("молоток", 2, 'о', "мОлот", VowelGroup.O_A),
        UnstressedWord("колесо", 2, 'о', "кОлеса", VowelGroup.O_A),
        UnstressedWord("колосок", 2, 'о', "кОлос", VowelGroup.O_A),
        UnstressedWord("просить", 1, 'о', "прОсит", VowelGroup.O_A),
        UnstressedWord("бросать", 1, 'о', "брОсит", VowelGroup.O_A),
        UnstressedWord("крошить", 1, 'о', "крОшит", VowelGroup.O_A),
        UnstressedWord("топить", 1, 'о', "тОпит", VowelGroup.O_A),
        UnstressedWord("копать", 1, 'о', "кОпает", VowelGroup.O_A),
        UnstressedWord("слова", 1, 'о', "слОво", VowelGroup.O_A),
        UnstressedWord("домой", 1, 'о', "дОм", VowelGroup.O_A),
        UnstressedWord("роса", 1, 'о', "рОсы", VowelGroup.O_A),
        UnstressedWord("молчать", 1, 'о', "мОлча", VowelGroup.O_A),
        UnstressedWord("трава", 1, 'а', "трАвы", VowelGroup.O_A),
        UnstressedWord("шаги", 1, 'а', "шАг", VowelGroup.O_A),
        UnstressedWord("сады", 1, 'а', "сАд", VowelGroup.O_A),
        UnstressedWord("часы", 1, 'а', "чАс", VowelGroup.O_A),
        UnstressedWord("стаи", 1, 'а', "стАя", VowelGroup.O_A),
        UnstressedWord("глаза", 1, 'а', "глАз", VowelGroup.O_A),
        UnstressedWord("края", 1, 'а', "крАй", VowelGroup.O_A),
        UnstressedWord("малыш", 1, 'а', "мАл", VowelGroup.O_A),
        UnstressedWord("покрасить", 4, 'а', "крАсит", VowelGroup.O_A),
        UnstressedWord("таскать", 1, 'а', "тАщит", VowelGroup.O_A),
        UnstressedWord("смахнуть", 1, 'а', "смАхнёт", VowelGroup.O_A),
        UnstressedWord("хвалить", 1, 'а', "хвАлит", VowelGroup.O_A),
        UnstressedWord("катать", 1, 'а', "кАтит", VowelGroup.O_A),
        UnstressedWord("качаться", 1, 'а', "кАчается", VowelGroup.O_A),
        UnstressedWord("зайцы", 1, 'а', "зАец", VowelGroup.O_A)
    )

    private val eIWords = listOf(
        UnstressedWord("река", 1, 'е', "рЕки", VowelGroup.E_I),
        UnstressedWord("леса", 1, 'е', "лЕс", VowelGroup.E_I),
        UnstressedWord("лесной", 1, 'е', "лЕс", VowelGroup.E_I),
        UnstressedWord("плита", 1, 'и', "плИты", VowelGroup.E_I),
        UnstressedWord("дела", 1, 'е', "дЕло", VowelGroup.E_I),
        UnstressedWord("грибы", 1, 'и', "грИб", VowelGroup.E_I),
        UnstressedWord("листы", 1, 'и', "лИст", VowelGroup.E_I),
        UnstressedWord("киты", 1, 'и', "кИт", VowelGroup.E_I),
        UnstressedWord("письмо", 1, 'и', "пИсьма", VowelGroup.E_I),
        UnstressedWord("висят", 1, 'и', "вИсит", VowelGroup.E_I),
        UnstressedWord("свинья", 1, 'и', "свИньи", VowelGroup.E_I),
        UnstressedWord("кривой", 1, 'и', "крИв", VowelGroup.E_I),
        UnstressedWord("светлеть", 1, 'е', "свЕт", VowelGroup.E_I),
        UnstressedWord("смешной", 1, 'е', "смЕшен", VowelGroup.E_I),
        UnstressedWord("ленивый", 1, 'е', "лЕнь", VowelGroup.E_I),
        UnstressedWord("зелёный", 1, 'е', "зЕлень", VowelGroup.E_I),
        UnstressedWord("дерево", 1, 'е', "дрЕва", VowelGroup.E_I),
        UnstressedWord("передовой", 1, 'е', "пЕред", VowelGroup.E_I),
        UnstressedWord("снежинка", 1, 'е', "снЕг", VowelGroup.E_I),
        UnstressedWord("снега", 1, 'е', "снЕг", VowelGroup.E_I),
        UnstressedWord("чистота", 1, 'и', "чИстый", VowelGroup.E_I),
        UnstressedWord("лететь", 1, 'е', "лЕт", VowelGroup.E_I),
        UnstressedWord("кричать", 1, 'и', "кричИт", VowelGroup.E_I),
        UnstressedWord("бежать", 1, 'е', "бЕг", VowelGroup.E_I),
        UnstressedWord("летать", 1, 'е', "лЕт", VowelGroup.E_I),
        UnstressedWord("синий", 1, 'и', "сИнь", VowelGroup.E_I),
        UnstressedWord("кисель", 1, 'и', "кИслый", VowelGroup.E_I),
        UnstressedWord("весело", 1, 'е', "вЕс", VowelGroup.E_I),
        UnstressedWord("сестра", 1, 'е', "сЁстры", VowelGroup.E_I),
        UnstressedWord("зерно", 1, 'е', "зЁрна", VowelGroup.E_I),
        UnstressedWord("гнездо", 1, 'е', "гнёзда", VowelGroup.E_I),
        UnstressedWord("зима", 1, 'и', "зИмы", VowelGroup.E_I),
        UnstressedWord("темнеть", 1, 'е', "тЁмный", VowelGroup.E_I),
        UnstressedWord("плечо", 1, 'е', "плЕчи", VowelGroup.E_I),
        UnstressedWord("следы", 1, 'е', "слЕд", VowelGroup.E_I),
        UnstressedWord("мести", 1, 'е', "мёл", VowelGroup.E_I),
        UnstressedWord("стеклянный", 1, 'е', "стёкла", VowelGroup.E_I),
        UnstressedWord("свеча", 1, 'е', "свЕчи", VowelGroup.E_I)
    )

    private val yaWords = listOf(
        UnstressedWord("рябина", 1, 'я', "рЯбины", VowelGroup.YA),
        UnstressedWord("ряды", 1, 'я', "рЯд", VowelGroup.YA),
        UnstressedWord("вязать", 1, 'я', "вЯжет", VowelGroup.YA),
        UnstressedWord("тянуть", 1, 'я', "тЯнет", VowelGroup.YA),
        UnstressedWord("плясать", 1, 'я', "плЯшет", VowelGroup.YA),
        UnstressedWord("лягушка", 1, 'я', "лЯгушки", VowelGroup.YA),
        UnstressedWord("пятилетка", 1, 'я', "пЯть", VowelGroup.YA),
        UnstressedWord("сядут", 1, 'я', "сЯдет", VowelGroup.YA),
        UnstressedWord("пятно", 1, 'я', "пЯтна", VowelGroup.YA),
        UnstressedWord("ясно", 1, 'я', "Ясен", VowelGroup.YA),
        UnstressedWord("мячи", 1, 'я', "мЯч", VowelGroup.YA),
        UnstressedWord("тяжело", 1, 'я', "тЯжесть", VowelGroup.YA),
        UnstressedWord("вязанка", 1, 'я', "вЯжет", VowelGroup.YA),
        UnstressedWord("пятак", 1, 'я', "пЯть", VowelGroup.YA),
        UnstressedWord("пяток", 1, 'я', "пЯта", VowelGroup.YA),
        UnstressedWord("пялить", 1, 'я', "пЯлит", VowelGroup.YA),
        UnstressedWord("рябой", 1, 'я', "рЯбчик", VowelGroup.YA),
        UnstressedWord("мятый", 1, 'я', "мЯть", VowelGroup.YA),
        UnstressedWord("вялый", 1, 'я', "вЯнет", VowelGroup.YA)
    )

    val allWords: List<UnstressedWord> = (oAWords + eIWords + yaWords).distinctBy { it.word }

    fun getRandomWords(count: Int, groups: Set<VowelGroup>, seed: Long): List<UnstressedWord> {
        val random = Random(seed)
        val filtered = allWords.filter { it.group in groups }
        return filtered.shuffled(random).take(minOf(count, filtered.size))
    }
}
