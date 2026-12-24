package com.example.sovenok.data

enum class RibbonByMode { DESK, BOARD, MISSING, COLORING }
enum class RibbonByCase { BOTH, UPPERCASE, LOWERCASE }
enum class MissingByCount { EIGHT, SIXTEEN, ALL }
enum class RibbonBgByColor { WHITE, PEACH }

data class RibbonByConfig(
    val mode: RibbonByMode = RibbonByMode.DESK,
    val case: RibbonByCase = RibbonByCase.BOTH,
    val missingCount: MissingByCount = MissingByCount.EIGHT,
    val showHint: Boolean = true,
    val showAnswers: Boolean = false,
    val bgColor: RibbonBgByColor = RibbonBgByColor.WHITE,
    val seed: Long = System.currentTimeMillis()
)
