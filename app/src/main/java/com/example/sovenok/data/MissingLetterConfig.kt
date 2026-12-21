package com.example.sovenok.data

enum class GapMode(val title: String, val desc: String) {
    VOWEL("Гласную — проще", "Р_БА, К_Т"),
    ANY("Любую букву — средне", "КО_, _ОМ"),
    TWO("Две буквы — сложнее", "_О_А")
}

data class MissingLetterConfig(
    val mode: GapMode = GapMode.VOWEL,
    val wordsPerSheet: Int = 8,
    val sheetsCount: Int = 1,
    val addAnswers: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis()
)
