package com.example.sovenok.data

enum class LetterMathDifficulty { EASY, MEDIUM, HARD }
enum class LetterMathHint { NONE, PICTURE }
enum class LetterMathBg { WHITE, PEACH }

data class LetterMathConfig(
    val difficulty: LetterMathDifficulty = LetterMathDifficulty.EASY,
    val hint: LetterMathHint = LetterMathHint.NONE,
    val pagesCount: Int = 1,
    val background: LetterMathBg = LetterMathBg.WHITE,
    val mirrorAnswers: Boolean = false
)
