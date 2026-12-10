package com.example.sovenok.data

enum class SoundSchemeLength { THREE, FOUR, FIVE, MIX }
enum class SoundSchemeColors { TWO, THREE }

data class SoundSchemeConfig(
    val length: SoundSchemeLength = SoundSchemeLength.THREE,
    val colors: SoundSchemeColors = SoundSchemeColors.TWO,
    val wordsCount: Int = 6,
    val pagesCount: Int = 1,
    val showAnswers: Boolean = true
)
