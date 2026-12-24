package com.example.sovenok.data

enum class RibbonByMode { DESK, BOARD, MISSING, COLORING }
enum class RibbonByCase { BOTH, UPPERCASE, LOWERCASE }
enum class MissingByCount { EIGHT, SIXTEEN, ALL }
enum class RibbonBgByColor { WHITE, PEACH }

data class RibbonByConfig(
    val mode: RibbonMode = RibbonMode.DESK,
    val case: RibbonCase = RibbonCase.BOTH,
    val missingCount: MissingCount = MissingCount.EIGHT,
    val showHint: Boolean = true,
    val showAnswers: Boolean = false,
    val bgColor: RibbonBgColor = RibbonBgColor.WHITE,
    val seed: Long = System.currentTimeMillis()
)
