package com.example.sovenok.data

enum class AlphabetByCase { UPPERCASE, LOWERCASE, BOTH }
enum class AlphabetByFilter { ALL, VOWELS, CONSONANTS }
enum class PosterByColor { WHITE, GREEN, BLUE, PINK, ORANGE, BLACK_WHITE }
enum class AlphabetByLayoutType { POSTER, FLASHCARDS, COLORING, FULL_PAGE_LETTER }

data class AlphabetByConfig(
    val layoutType: AlphabetByLayoutType = AlphabetByLayoutType.POSTER,
    val startLetterIndex: Int = 0,
    val endLetterIndex: Int = AlphabetByData.belarusianAlphabet.size - 1,
    val filter: AlphabetByFilter = AlphabetByFilter.ALL,
    val case: AlphabetByCase = AlphabetByCase.BOTH,
    val color: PosterByColor = PosterByColor.WHITE,
    val isCursive: Boolean = false,
    val showImage: Boolean = true,
    val showWord: Boolean = true,
    val iconPack: Int = 1,
    val cardsPerPage: Int = 4,
    val randomSeed: Long = 0L,
)
