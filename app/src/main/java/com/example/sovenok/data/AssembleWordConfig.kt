package com.example.sovenok.data

enum class AssembleTaskType { CONNECT, PICTURE, CARDS }
enum class AssembleDifficulty { EASY, MEDIUM, HARD, SUPER_HARD }

data class AssembleWordConfig(
    val taskType: AssembleTaskType = AssembleTaskType.CONNECT,
    val difficulty: AssembleDifficulty = AssembleDifficulty.EASY,
    val colorSyllables: Boolean = true,
    val firstStepVowelsOnly: Boolean = false,
    val emojiHints: Boolean = false,
    val addAnswerSheet: Boolean = true,
    val wordCount: Int = 7,
    val seed: Long = 0L,
    val sheetCount: Int = 1,
    val compactAnswers: Boolean = false
) {
    fun maxWordCount(): Int = when (taskType) {
        AssembleTaskType.CONNECT -> 8
        AssembleTaskType.CARDS -> when (difficulty) {
            AssembleDifficulty.EASY -> 8
            AssembleDifficulty.MEDIUM -> 5
            AssembleDifficulty.HARD -> 5
            AssembleDifficulty.SUPER_HARD -> 4
        }
        AssembleTaskType.PICTURE -> when (difficulty) {
            AssembleDifficulty.EASY -> 8
            AssembleDifficulty.MEDIUM -> 8
            AssembleDifficulty.HARD -> 8
            AssembleDifficulty.SUPER_HARD -> 5
        }
    }
}
