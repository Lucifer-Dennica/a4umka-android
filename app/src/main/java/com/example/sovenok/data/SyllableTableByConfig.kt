package com.example.sovenok.data

enum class SyllableWorkType { TABLE, CARDS }
enum class SyllableVowelStep { FIRST, ALL }
enum class SyllableType { OPEN, REVERSE, CLOSED, CLUSTER }
enum class CardFrameColor { NEUTRAL, GREEN, BLUE, RED }

data class SyllableTableConfig(
    val workType: SyllableWorkType = SyllableWorkType.TABLE,
    val consonants: Set<String> = setOf("Л", "М", "Н", "Р", "С"),
    val clusters: Set<String> = setOf("СТ", "СК", "ТР", "КР", "ПЛ"),
    val vowelStep: SyllableVowelStep = SyllableVowelStep.FIRST,
    val syllableType: SyllableType = SyllableType.OPEN,
    val shuffle: Boolean = false,
    val findGame: Boolean = true,
    val findSeed: Int = 0,
    val syllableOfTheDay: Boolean = true,
    val closedSuffix: String = "М",
    val cardFrameColor: CardFrameColor = CardFrameColor.NEUTRAL
)

object SyllableTableData {
    val allConsonants = listOf("Б", "В", "Г", "Д", "Ж", "З", "К", "Л", "М", "Н", "П", "Р", "С", "Т", "Ф", "Х", "Ц", "Ч", "Ш", "Щ")
    val firstConsonants = listOf("М", "Н", "Л", "Р", "С")
    val allClusters = listOf("СТ", "СК", "СП", "СМ", "СН", "СЛ", "СВ", "ШК", "ШТ", "ЗД", "ЗВ", "ТР", "ДР", "КР", "ГР", "ПР", "БР", "ФР", "ХР", "ВР", "КЛ", "ПЛ", "БЛ", "ГЛ", "ФЛ", "ХЛ", "ТВ", "КВ", "ДВ", "ЗН")
    val firstClusters = listOf("СТ", "СК", "ТР", "КР", "ПЛ")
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

    fun isClusterValid(cluster: String, vowel: String): Boolean =
        isValidSyllable(cluster.last().toString(), vowel)
}
