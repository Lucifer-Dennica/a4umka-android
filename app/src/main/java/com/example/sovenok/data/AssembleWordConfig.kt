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
    val wordCount: Int = 7
) {
    fun maxWordCount(): Int = when (taskType) {
        AssembleTaskType.CONNECT -> 7
        AssembleTaskType.CARDS -> 4
        AssembleTaskType.PICTURE -> when (difficulty) {
            AssembleDifficulty.EASY -> 7
            AssembleDifficulty.MEDIUM -> 6
            AssembleDifficulty.HARD -> 6
            AssembleDifficulty.SUPER_HARD -> 5
        }
    }
}
