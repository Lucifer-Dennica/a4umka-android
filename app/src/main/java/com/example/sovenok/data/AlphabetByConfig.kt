package com.example.sovenok.data

enum class AlphabetByCase { UPPERCASE, LOWERCASE, BOTH }
enum class AlphabetByFilter { ALL, VOWELS, CONSONANTS }
enum class PosterByColor { WHITE, GREEN, BLUE, PINK, ORANGE, BLACK_WHITE }
enum class AlphabetByLayoutType { POSTER, FLASHCARDS, COLORING, FULL_PAGE_LETTER }

data class AlphabetByConfig(
    val layoutType: AlphabetLayoutType = AlphabetLayoutType.POSTER,
    val case: AlphabetCase = AlphabetCase.BOTH,
    val filter: AlphabetFilter = AlphabetFilter.ALL,
    val color: PosterColor = PosterColor.WHITE,
    val showImage: Boolean = true,
    val showWord: Boolean = true,
    val isCursive: Boolean = false,
    val startLetterIndex: Int = 0,
    val endLetterIndex: Int = 32,
    val cardsPerPage: Int = 4,
    val iconPack: Int = 1 
)
