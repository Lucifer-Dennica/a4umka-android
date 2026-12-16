package com.example.sovenok.data

enum class WordTransferTaskMode(val title: String) {
    ALL("Все правила"),
    SIMPLE("Простые слова"),
    Y_SOFT("Слова с й и ь"),
    DOUBLE("Удвоенные согласные"),
    CAN_TRANSFER("Можно ли перенести?")
}

enum class WordTransferExercise(val title: String) {
    WRITE("Запиши ответ"),
    CHOOSE("Выбери ответ")
}

enum class WordTransferCategory { SIMPLE, Y_SOFT, DOUBLE, NON_TRANSFERABLE }

data class WordTransferItem(
    val word: String,
    val validTransfers: List<String>,
    val wrongTransfers: List<String>,
    val category: WordTransferCategory
)

data class PreparedTransfer(val item: WordTransferItem, val options: List<String>, val correctIndex: Int)

data class WordTransferConfig(
    val taskMode: WordTransferTaskMode = WordTransferTaskMode.ALL,
    val exercise: WordTransferExercise = WordTransferExercise.WRITE,
    val tasksCount: Int = 4,
    val variantsCount: Int = 1,
    val sheetLabel: String = "",
    val showAnswers: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis()
)
