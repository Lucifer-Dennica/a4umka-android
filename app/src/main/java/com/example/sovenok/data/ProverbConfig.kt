package com.example.sovenok.data

enum class ProverbSortType { NUMBERS, DAYS, MONTHS, LETTERS }
enum class ProverbAge { AGE_5_6, AGE_6_7 }

data class ProverbConfig(
    val sortTypes: Set<ProverbSortType> = setOf(ProverbSortType.NUMBERS, ProverbSortType.DAYS, ProverbSortType.MONTHS),
    val age: ProverbAge = ProverbAge.AGE_5_6,
    val pagesCount: Int = 1,
    val useCustom: Boolean = false,
    val customPhrases: List<String> = emptyList(),
    val customMode: CustomMode = CustomMode.ONLY_CUSTOM 
)

enum class CustomMode { ONLY_CUSTOM, MIX }

data class ProverbTask(
    val instruction: String,
    val cards: List<Pair<String, String>>,
    val correctSequence: List<String>,
    val phrase: String,
    val wordBreaks: List<Int>,
    val type: ProverbSortType
)
