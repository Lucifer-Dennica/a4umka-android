package com.example.sovenok.data

data class StressSyllablesConfig(
    val wordsCount: Int = 6,
    val showAnswers: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis(),
    val sheetsCount: Int = 1,
    val compactAnswers: Boolean = false
)

data class StressWord(
    val word: String,
    val emoji: String,
    val syllables: List<String>,
    val stressedSyllable: Int
) {
    val syllablesCount: Int get() = syllables.size
}
