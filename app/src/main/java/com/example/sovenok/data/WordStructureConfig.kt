package com.example.sovenok.data

enum class WordStructureTaskType(val title: String, val desc: String) {
    PARSE("Разбери по составу", "обозначь части слова"),
    RELATED("Однокоренные слова", "найди корень и продолжи ряд"),
    ODD_ONE("Найди лишнее", "сравни значение и корень"),
    MIXED("Вперемешку", "повтори все три задания")
}

enum class WordStructureDifficulty(val title: String, val desc: String) {
    SIMPLE("Первые шаги", "корень и окончание"),
    MEDIUM("С суффиксами", "без приставок"),
    FULL("Все части слова", "в том числе приставки")
}

data class WordMorpheme(
    val word: String,
    val prefix: String,
    val root: String,
    val suffix: String,
    val ending: String,
    val base: String,
    val difficulty: WordStructureDifficulty,
    val relatedWords: List<String> = emptyList()
) {
    val hasPrefix: Boolean get() = prefix.isNotEmpty()
    val hasSuffix: Boolean get() = suffix.isNotEmpty()
    val hasEnding: Boolean get() = ending.isNotEmpty()
}

data class RelatedSet(
    val words: List<String>,
    val root: String,
    val explanation: String
)

data class OddSet(
    val words: List<String>,
    val oddIndex: Int,
    val root: String,
    val explanation: String
)

data class WordStructureConfig(
    val taskTypes: Set<WordStructureTaskType> = setOf(WordStructureTaskType.PARSE),
    val difficulty: WordStructureDifficulty = WordStructureDifficulty.FULL,
    val tasksCount: Int = 12,
    val sheetsCount: Int = 1,
    val showMemo: Boolean = true,
    val showAnswers: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis()
)
