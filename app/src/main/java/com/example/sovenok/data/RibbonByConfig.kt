package com.example.sovenok.data

enum class RibbonByMode { DESK, BOARD, MISSING, COLORING }
enum class RibbonByCase { BOTH, UPPERCASE, LOWERCASE }
enum class MissingByCount { EIGHT, SIXTEEN, ALL }
enum class RibbonBgByColor { WHITE, PEACH }

data class RibbonByConfig(
    val mode: RibbonByMode = RibbonByMode.FULL,
    val letterCase: RibbonByCase = RibbonByCase.BOTH,
    val missingCount: MissingByCount = MissingByCount.FOUR,
    val bgColor: RibbonBgByColor = RibbonBgByColor.WHITE,
    val showImage: Boolean = true,
    val showWord: Boolean = true,
    val randomSeed: Long = 0L
)
