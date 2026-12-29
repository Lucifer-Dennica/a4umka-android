package com.example.sovenok.data

enum class AssembleByTaskType { CONNECT, PICTURE, CARDS }
enum class AssembleByDifficulty { EASY, MEDIUM, HARD, SUPER_HARD }

data class AssembleWordByConfig(
    val taskType: AssembleByTaskType = AssembleByTaskType.CONNECT,
    val difficulty: AssembleByDifficulty = AssembleByDifficulty.EASY,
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
        AssembleByTaskType.CONNECT -> 8
        AssembleByTaskType.CARDS -> when (difficulty) {
            AssembleByDifficulty.EASY -> 8
            AssembleByDifficulty.MEDIUM -> 5
            AssembleByDifficulty.HARD -> 5
            AssembleByDifficulty.SUPER_HARD -> 4
        }
        AssembleByTaskType.PICTURE -> when (difficulty) {
            AssembleByDifficulty.EASY -> 8
            AssembleByDifficulty.MEDIUM -> 8
            AssembleByDifficulty.HARD -> 8
            AssembleByDifficulty.SUPER_HARD -> 5
        }
    }
}
