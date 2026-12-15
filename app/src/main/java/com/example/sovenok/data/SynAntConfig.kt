package com.example.sovenok.data

enum class SynAntTaskMode(val title: String) {
    BOTH("Синонимы и антонимы"),
    ONLY_SYN("Только синонимы"),
    ONLY_ANT("Только антонимы")
}

enum class SynAntExercise(val title: String) {
    WRITE("Запиши ответ"),
    CHOOSE("Выбери ответ")
}

data class SynAntConfig(
    val taskMode: SynAntTaskMode = SynAntTaskMode.BOTH,
    val exercise: SynAntExercise = SynAntExercise.WRITE,
    val tasksCount: Int = 4,
    val variantsCount: Int = 1,
    val sheetLabel: String = "",
    val showAnswers: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis()
)
