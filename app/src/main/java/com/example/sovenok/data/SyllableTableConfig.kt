package com.example.sovenok.data

enum class SyllableWorkType { TABLE, CARDS }
enum class SyllableVowelStep { FIRST, ALL }
enum class SyllableType { OPEN, REVERSE, CLOSED, CLUSTER }

data class SyllableTableConfig(
    val workType: SyllableWorkType = SyllableWorkType.TABLE,
    val consonants: Set<String> = setOf("Л", "М", "Н", "Р", "С"),
    val vowelStep: SyllableVowelStep = SyllableVowelStep.FIRST,
    val syllableType: SyllableType = SyllableType.OPEN,
    val shuffle: Boolean = false,
    val findGame: Boolean = true,
    val syllableOfTheDay: Boolean = true,
    val closedSuffix: String = "М",
    val clusterList: List<String> = listOf("СТ", "ТР", "КР"),
    val findSeed: Int = 0
)

object SyllableTableData {
    val allConsonants = listOf("Б", "В", "Г", "Д", "Ж", "З", "К", "Л", "М", "Н", "П", "Р", "С", "Т", "Ф", "Х", "Ц", "Ч", "Ш", "Щ")
    val firstConsonants = listOf("М", "Н", "Л", "Р", "С")
    val vowelsFirst = listOf("А", "О", "У", "Ы", "И")
    val vowelsAll = listOf("А", "О", "У", "Ы", "Э", "Я", "Ё", "Ю", "И", "Е")

    fun getVowels(step: SyllableVowelStep): List<String> {
        return if (step == SyllableVowelStep.FIRST) vowelsFirst else vowelsAll
    }

    fun isValidSyllable(cons: String, vowel: String): Boolean {
        if (cons in listOf("Ж", "Ш") && vowel in listOf("Ы", "Я", "Ю")) return false
        if (cons in listOf("Ч", "Щ") && vowel in listOf("Я", "Ю")) return false
        if (cons in listOf("Г", "К", "Х") && vowel == "Ы") return false
        return true
    }
}
