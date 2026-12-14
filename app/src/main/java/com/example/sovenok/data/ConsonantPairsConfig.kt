package com.example.sovenok.data

enum class PairGroup(val title: String, val pair: String) {
    BP("Б/П", "Б-П"),
    VF("В/Ф", "В-Ф"),
    GK("Г/К", "Г-К"),
    DT("Д/Т", "Д-Т"),
    JSH("Ж/Ш", "Ж-Ш"),
    ZS("З/С", "З-С")
}

enum class ConsonantPosition { MIXED, END, MIDDLE }

enum class ConsonantTaskType { INSERT_AND_CHECK, INSERT_ONLY }

data class ConsonantWord(
    val word: String,
    val missingIndex: Int,
    val correctLetter: Char,
    val checkWord: String,
    val group: PairGroup,
    val position: ConsonantPosition,
    val hint: String? = null
) {
    val displayWord: String
        get() = word.substring(0, missingIndex) + "_" + word.substring(missingIndex + 1)
}

data class ConsonantPairsConfig(
    val groups: Set<PairGroup> = PairGroup.values().toSet(),
    val position: ConsonantPosition = ConsonantPosition.MIXED,
    val taskType: ConsonantTaskType = ConsonantTaskType.INSERT_AND_CHECK,
    val wordsCount: Int = 20,
    val sheetsCount: Int = 1,
    val showAnswers: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis()
)
