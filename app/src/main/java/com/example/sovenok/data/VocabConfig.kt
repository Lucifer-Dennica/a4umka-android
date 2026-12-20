package com.example.sovenok.data

enum class VocabSheetType(val title: String, val desc: String) {
    CARDS("Карточки", "Слова с выделенными буквами, под вырезание"),
    DICTATION("Диктант с пропусками", "Впиши буквы и проверь по ответам"),
    MEMORY("Напиши по памяти", "Посмотри, закрой образец, напиши и проверь"),
    POSTER("Плакат-памятка", "Крупные слова для стены или рабочего стола")
}

enum class VocabClass(val title: String) {
    ONE("1 класс"), TWO("2 класс"), THREE("3 класс"), FOUR("4 класс")
}

enum class VocabTheme(val title: String) {
    ALL("Все темы"),
    SCHOOL("Школа и общение"),
    ANIMALS("Животные"),
    NATURE("Природа и календарь"),
    FOOD("Еда"),
    HOME("Дом и город")
}

enum class VocabWordsPerPage(val title: String, val count: Int) {
    LARGE("6", 6),
    MEDIUM("8", 8),
    TEN("10", 10),
    SMALL("12", 12)
}

data class VocabWord(
    val word: String,
    val markedIndices: List<Int>,  
    val emoji: String? = null,    
    val clazz: VocabClass,
    val theme: VocabTheme
) {
    val displayParts: List<Pair<String, Boolean>>
        get() {
            val result = mutableListOf<Pair<String, Boolean>>()
            var i = 0
            while (i < word.length) {
                val isMarked = i in markedIndices
                val start = i
                while (i < word.length && (i in markedIndices) == isMarked) i++
                result.add(word.substring(start, i) to isMarked)
            }
            return result
        }
}

data class VocabConfig(
    val sheetType: VocabSheetType = VocabSheetType.CARDS,
    val useCustomWords: Boolean = false,
    val customWordsText: String = "",
    val clazz: VocabClass = VocabClass.ONE,
    val theme: VocabTheme = VocabTheme.ALL,
    val searchQuery: String = "",
    val onlyConfusing: Boolean = false,
    val wordsPerPage: VocabWordsPerPage = VocabWordsPerPage.MEDIUM,
    val title: String = "",
    val nameOnSheet: String = "",
    val showImages: Boolean = true,
    val bwPrint: Boolean = false,
    val shuffle: Boolean = true,
    val showDate: Boolean = true,
    val printAnswers: Boolean = true,
    val skipAllMarked: Boolean = true,
    val selectedWords: Set<String> = emptySet(), 
    val confusingWords: Set<String> = emptySet(), 
    val randomSeed: Long = System.currentTimeMillis()
)
