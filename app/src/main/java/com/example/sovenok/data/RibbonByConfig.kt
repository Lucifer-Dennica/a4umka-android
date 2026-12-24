package com.example.sovenok.data

enum class RibbonByMode { DESK, BOARD, MISSING, COLORING }
enum class RibbonByCase { BOTH, UPPERCASE, LOWERCASE }
enum class MissingByCount { EIGHT, SIXTEEN, ALL }
enum class RibbonBgByColor { WHITE, PEACH }

data class RibbonByConfig(
    val mode: RibbonByMode = RibbonMode.DESK,
    val case: RibbonByCase = RibbonCase.BOTH,
    val missingCount: MissingByCount = MissingCount.EIGHT,
    val showHint: Boolean = true,
    val showAnswers: Boolean = false,
    val bgColor: RibbonBgByColor = RibbonBgColor.WHITE,
    val seed: Long = System.currentTimeMillis()
)
