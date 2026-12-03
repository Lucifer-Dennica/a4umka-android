package com.example.sovenok.data

data class RebusConfig(
    val title: String = "Разгадай моё слово",
    val wordsInput: String = "ШКОЛА\nДРУЖБА",
    val cardsPerRow: Int = 6,
    val showHints: Boolean = true,
    val addAnswers: Boolean = true,
    val isBlackAndWhite: Boolean = false
)
