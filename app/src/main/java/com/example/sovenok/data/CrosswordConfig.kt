package com.example.sovenok.data

enum class CrosswordDifficulty { EASY, MEDIUM, HARD, VERY_HARD }

data class CrosswordConfig(
    val difficulty: CrosswordDifficulty = CrosswordDifficulty.EASY,
    val showWordsInClues: Boolean = false,
    val showAnswers: Boolean = true,
    val perPage: Int = 1
)
