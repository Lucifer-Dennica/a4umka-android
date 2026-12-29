package com.example.sovenok.data

import kotlin.random.Random

data class WordByItem(
    val word: String,
    val syllables: List<String>,
    val emoji: String,
    val difficulty: AssembleByDifficulty
)

object AssembleWordByData {
    val allWords = listOf(
        // Лёгкія (2 склады)
        WordByItem("мама", listOf("ма", "ма"), "👩", AssembleByDifficulty.EASY),
        WordByItem("тата", listOf("та", "та"), "👨", AssembleByDifficulty.EASY),
        WordByItem("каша", listOf("ка", "ша"), "🥣", AssembleByDifficulty.EASY),
        WordByItem("вада", listOf("ва", "да"), "💧", AssembleByDifficulty.EASY),
        WordByItem("нага", listOf("на", "га"), "🦵", AssembleByDifficulty.EASY),
        WordByItem("рука", listOf("ру", "ка"), "✋", AssembleByDifficulty.EASY),
        WordByItem("каза", listOf("ка", "за"), "🐐", AssembleByDifficulty.EASY),
        WordByItem("луна", listOf("лу", "на"), "🌙", AssembleByDifficulty.EASY),
        WordByItem("сова", listOf("со", "ва"), "🦉", AssembleByDifficulty.EASY),
        WordByItem("рыба", listOf("ры", "ба"), "🐟", AssembleByDifficulty.EASY),
        WordByItem("муха", listOf("му", "ха"), "🪰", AssembleByDifficulty.EASY),
        WordByItem("жаба", listOf("жа", "ба"), "🐸", AssembleByDifficulty.EASY),
        WordByItem("ліса", listOf("лі", "са"), "🦊", AssembleByDifficulty.EASY),
        WordByItem("кава", listOf("ка", "ва"), "☕", AssembleByDifficulty.EASY),
        WordByItem("вата", listOf("ва", "та"), "☁️", AssembleByDifficulty.EASY),
        WordByItem("саны", listOf("са", "ны"), "🛷", AssembleByDifficulty.EASY),
        WordByItem("малы", listOf("ма", "лы"), "👶", AssembleByDifficulty.EASY),
        WordByItem("дамы", listOf("да", "мы"), "🏠", AssembleByDifficulty.EASY),
        WordByItem("косы", listOf("ко", "сы"), "💇", AssembleByDifficulty.EASY),
        WordByItem("поле", listOf("по", "ле"), "🌾", AssembleByDifficulty.EASY),
        WordByItem("мора", listOf("мо", "ра"), "🌊", AssembleByDifficulty.EASY),
        WordByItem("восы", listOf("во", "сы"), "🐝", AssembleByDifficulty.EASY),
        WordByItem("носы", listOf("но", "сы"), "👃", AssembleByDifficulty.EASY),
        WordByItem("домы", listOf("до", "мы"), "🏘️", AssembleByDifficulty.EASY),
        WordByItem("горы", listOf("го", "ры"), "⛰️", AssembleByDifficulty.EASY),
        WordByItem("гусь", listOf("гусь"), "🪿", AssembleByDifficulty.EASY),
        WordByItem("пеўнік", listOf("пеў", "нік"), "🐓", AssembleByDifficulty.EASY),
        WordByItem("краб", listOf("краб"), "🦀", AssembleByDifficulty.EASY),
        WordByItem("жук", listOf("жук"), "🪲", AssembleByDifficulty.EASY),
        WordByItem("павук", listOf("па", "вук"), "🕷️", AssembleByDifficulty.EASY),
        WordByItem("пчала", listOf("пча", "ла"), "🐝", AssembleByDifficulty.EASY),
        WordByItem("мурашка", listOf("му", "раш", "ка"), "🐜", AssembleByDifficulty.EASY),
        WordByItem("матыль", listOf("ма", "тыль"), "🦋", AssembleByDifficulty.EASY),
        WordByItem("слімак", listOf("слі", "мак"), "🐌", AssembleByDifficulty.EASY),
        
        // Сярэднія (3 склады)
        WordByItem("машына", listOf("ма", "шы", "на"), "🚗", AssembleByDifficulty.MEDIUM),
        WordByItem("сабака", listOf("са", "ба", "ка"), "🐶", AssembleByDifficulty.MEDIUM),
        WordByItem("карова", listOf("ка", "ро", "ва"), "🐮", AssembleByDifficulty.MEDIUM),
        WordByItem("малако", listOf("ма", "ла", "ко"), "🥛", AssembleByDifficulty.MEDIUM),
        WordByItem("варона", listOf("ва", "ро", "на"), "🐦", AssembleByDifficulty.MEDIUM),
        WordByItem("бяроза", listOf("бя", "ро", "за"), "🌳", AssembleByDifficulty.MEDIUM),
        WordByItem("карэта", listOf("ка", "рэ", "та"), "🎠", AssembleByDifficulty.MEDIUM),
        WordByItem("бананы", listOf("ба", "на", "ны"), "🍌", AssembleByDifficulty.MEDIUM),
        WordByItem("памідор", listOf("па", "мі", "дор"), "🍅", AssembleByDifficulty.MEDIUM),
        WordByItem("агурок", listOf("а", "гу", "рок"), "🥒", AssembleByDifficulty.MEDIUM),
        WordByItem("тэлефон", listOf("тэ", "ле", "фон"), "📱", AssembleByDifficulty.MEDIUM),
        WordByItem("чарапаха", listOf("ча", "ра", "па", "ха"), "🐢", AssembleByDifficulty.MEDIUM),
        WordByItem("яшчарка", listOf("яш", "чар", "ка"), "🦎", AssembleByDifficulty.MEDIUM),
        WordByItem("папугай", listOf("па", "пу", "гай"), "🦜", AssembleByDifficulty.MEDIUM),
        WordByItem("паўлін", listOf("паў", "лін"), "🦚", AssembleByDifficulty.MEDIUM),
        WordByItem("фламінга", listOf("фла", "мін", "га"), "🦩", AssembleByDifficulty.MEDIUM),
        WordByItem("жыраф", listOf("жы", "раф"), "🦒", AssembleByDifficulty.MEDIUM),
        WordByItem("зебра", listOf("зе", "бра"), "🦓", AssembleByDifficulty.MEDIUM),
        WordByItem("кенгуру", listOf("кен", "гу", "ру"), "🦘", AssembleByDifficulty.MEDIUM),
        WordByItem("панда", listOf("пан", "да"), "🐼", AssembleByDifficulty.MEDIUM),
        WordByItem("каала", listOf("ка", "а", "ла"), "🐨", AssembleByDifficulty.MEDIUM),

        // Суперскладаныя (4 склады)
        WordByItem("кукуруза", listOf("ку", "ку", "ру", "за"), "🌽", AssembleByDifficulty.SUPER_HARD),
        WordByItem("гусеніца", listOf("гу", "се", "ні", "ца"), "🐛", AssembleByDifficulty.SUPER_HARD),
        WordByItem("піраміда", listOf("пі", "ра", "мі", "да"), "🔺", AssembleByDifficulty.SUPER_HARD),
        WordByItem("веласіпед", listOf("ве", "ла", "сі", "пед"), "🚲", AssembleByDifficulty.SUPER_HARD),
        WordByItem("матацыкл", listOf("ма", "та", "цыкл"), "🏍️", AssembleByDifficulty.SUPER_HARD),
        WordByItem("самалёт", listOf("са", "ма", "лёт"), "✈️", AssembleByDifficulty.SUPER_HARD),
        WordByItem("дыназаўр", listOf("ды", "на", "заўр"), "🦕", AssembleByDifficulty.SUPER_HARD),
        WordByItem("кракадзіл", listOf("кра", "ка", "дзіл"), "🐊", AssembleByDifficulty.SUPER_HARD),
        WordByItem("бегемот", listOf("бе", "ге", "мот"), "🦛", AssembleByDifficulty.SUPER_HARD),
        WordByItem("насарог", listOf("на", "са", "рог"), "🦏", AssembleByDifficulty.SUPER_HARD),
        WordByItem("вярблюд", listOf("вяр", "блюд"), "🐪", AssembleByDifficulty.SUPER_HARD),
        WordByItem("абезьяна", listOf("а", "безь", "я", "на"), "🐵", AssembleByDifficulty.SUPER_HARD),
        WordByItem("аўтамабіль", listOf("аў", "та", "ма", "біль"), "🚗", AssembleByDifficulty.SUPER_HARD),
        WordByItem("тэлевізар", listOf("тэ", "ле", "ві", "зар"), "📺", AssembleByDifficulty.SUPER_HARD),
        WordByItem("акварыум", listOf("а", "ква", "ры", "ум"), "🐠", AssembleByDifficulty.SUPER_HARD),
        WordByItem("гармоніка", listOf("гар", "мо", "ні", "ка"), "🪗", AssembleByDifficulty.SUPER_HARD),
        WordByItem("апельсін", listOf("а", "пе", "ль", "сін"), "🍊", AssembleByDifficulty.SUPER_HARD),
        WordByItem("шакаладка", listOf("ша", "ка", "лад", "ка"), "🍫", AssembleByDifficulty.SUPER_HARD),
        WordByItem("вітаміны", listOf("ві", "та", "мі", "ны"), "💊", AssembleByDifficulty.SUPER_HARD),
        WordByItem("аэрапорт", listOf("а", "э", "ра", "порт"), "🛫", AssembleByDifficulty.SUPER_HARD),
        WordByItem("прафесія", listOf("пра", "фе", "сі", "я"), "🎓", AssembleByDifficulty.SUPER_HARD),
        WordByItem("міліцыя", listOf("мі", "лі", "цы", "я"), "👮", AssembleByDifficulty.SUPER_HARD),
        WordByItem("ветэрынар", listOf("ве", "тэ", "ры", "нар"), "🐾", AssembleByDifficulty.SUPER_HARD),
        WordByItem("архітэктар", listOf("ар", "хі", "тэк", "тар"), "📐", AssembleByDifficulty.SUPER_HARD),
        WordByItem("падручнік", listOf("па", "друч", "нік"), "📚", AssembleByDifficulty.SUPER_HARD),
        WordByItem("фатограф", listOf("фа", "то", "граф"), "📷", AssembleByDifficulty.SUPER_HARD),
        WordByItem("аўтограф", listOf("аў", "то", "граф"), "✍️", AssembleByDifficulty.SUPER_HARD),
        WordByItem("мультфільм", listOf("мульт", "фільм"), "🎬", AssembleByDifficulty.SUPER_HARD),
        WordByItem("інтэрнэт", listOf("ін", "тэр", "нэт"), "🌐", AssembleByDifficulty.SUPER_HARD),
        WordByItem("камп'ютар", listOf("кам", "п'ю", "тар"), "💻", AssembleByDifficulty.SUPER_HARD),
        WordByItem("мікрафон", listOf("мі", "кра", "фон"), "🎤", AssembleByDifficulty.SUPER_HARD),
        WordByItem("парашут", listOf("па", "ра", "шут"), "🪂", AssembleByDifficulty.SUPER_HARD),
        WordByItem("рэстаран", listOf("рэ", "ста", "ран"), "🍽️", AssembleByDifficulty.SUPER_HARD),
        WordByItem("хмарачос", listOf("хма", "ра", "чос"), "🏙️", AssembleByDifficulty.SUPER_HARD),
        WordByItem("ювелір", listOf("ю", "ве", "лір"), "💎", AssembleByDifficulty.SUPER_HARD),
        WordByItem("сланечнік", listOf("сла", "неч", "нік"), "🌻", AssembleByDifficulty.SUPER_HARD),
        WordByItem("аўтобус", listOf("аў", "то", "бус"), "🚌", AssembleByDifficulty.SUPER_HARD),
        WordByItem("верталёт", listOf("вер", "та", "лёт"), "🚁", AssembleByDifficulty.SUPER_HARD),
        WordByItem("паравоз", listOf("па", "ра", "воз"), "🚂", AssembleByDifficulty.SUPER_HARD),
        WordByItem("пінгвін", listOf("пін", "гвін"), "🐧", AssembleByDifficulty.SUPER_HARD),
        WordByItem("дэльфін", listOf("дэль", "фін"), "🐬", AssembleByDifficulty.SUPER_HARD)
    )

    private val firstStepVowels = setOf('а', 'о', 'у', 'ы', 'і')

    fun getWordsForTask(config: AssembleWordByConfig, sheetIndex: Int = 0): List<WordByItem> {
        var filtered = allWords.filter {
            when (config.difficulty) {
                AssembleByDifficulty.EASY -> it.difficulty == AssembleByDifficulty.EASY
                AssembleByDifficulty.MEDIUM -> it.difficulty == AssembleByDifficulty.MEDIUM
                AssembleByDifficulty.HARD -> it.difficulty == AssembleByDifficulty.EASY || it.difficulty == AssembleByDifficulty.MEDIUM
                AssembleByDifficulty.SUPER_HARD -> it.difficulty == AssembleByDifficulty.SUPER_HARD
            }
        }
        if (config.taskType == AssembleByTaskType.CONNECT) {
            filtered = filtered.filter { it.syllables.size >= 2 }
        }
        if (config.firstStepVowelsOnly) {
            filtered = filtered.filter { word ->
                word.word.all { char -> char.lowercaseChar() !in "яёюе" }
            }
        }
        val limit = minOf(config.wordCount, config.maxWordCount())
        val effectiveSeed = if (config.seed == 0L) 0L else config.seed + sheetIndex
        return if (effectiveSeed == 0L) filtered.shuffled().take(limit)
        else filtered.shuffled(Random(effectiveSeed)).take(limit)
    }
}
