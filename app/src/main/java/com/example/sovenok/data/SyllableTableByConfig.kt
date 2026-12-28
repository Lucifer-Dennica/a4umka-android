package com.example.sovenok.data

enum class SyllableByWorkType { TABLE, CARDS }
enum class SyllableByVowelStep { FIRST, ALL }
enum class SyllableByType { OPEN, REVERSE, CLOSED, CLUSTER }
enum class CardByFrameColor { NEUTRAL, GREEN, BLUE, RED }

data class SyllableTableByConfig(
    val workType: SyllableByWorkType = SyllableByWorkType.TABLE,
    val consonants: Set<String> = setOf("Л", "М", "Н", "Р", "С"),
    val clusters: Set<String> = setOf("СТ", "СК", "ТР", "КР", "ПЛ"),
    val vowelStep: SyllableByVowelStep = SyllableByVowelStep.FIRST,
    val syllableType: SyllableByType = SyllableByType.OPEN,
    val shuffle: Boolean = false,
    val findGame: Boolean = true,
    val findSeed: Int = 0,
    val syllableOfTheDay: Boolean = true,
    val closedSuffix: String = "М",
    val cardFrameColor: CardByFrameColor = CardByFrameColor.NEUTRAL
)

object SyllableTableByData {
    val allConsonants = listOf("Б", "В", "Г", "Д", "ДЗ", "ДЖ", "Ж", "З", "К", "Л", "М", "Н", "П", "Р", "С", "Т", "Ф", "Х", "Ц", "Ч", "Ш", "Й")
    val firstConsonants = listOf("М", "Н", "Л", "Р", "С")
    val allClusters = listOf("СТ", "СК", "СП", "СМ", "СН", "СЛ", "СВ", "ШК", "ШТ", "ЗД", "ЗВ", "ТР", "ДР", "КР", "ГР", "ПР", "БР", "ФР", "ХР", "ВР", "КЛ", "ПЛ", "БЛ", "ГЛ", "ФЛ", "ХЛ", "ТВ", "КВ", "ДВ", "ЗН")
    val firstClusters = listOf("СТ", "СК", "ТР", "КР", "ПЛ")
    
    val vowelsFirst = listOf("А", "Ы", "У", "О", "І")
    val vowelsAll = listOf("А", "Ы", "У", "О", "І", "Я", "Ю", "Е", "Ё", "Ь")

    fun getVowels(step: SyllableByVowelStep): List<String> {
        return if (step == SyllableByVowelStep.FIRST) vowelsFirst else vowelsAll
    }

    fun isValidSyllable(cons: String, vowel: String): Boolean {
        if (cons in listOf("Т", "Р", "Ч", "Ж", "Ш") && vowel !in listOf("А", "Ы", "У", "О")) return false
        
        if (cons == "Ф" && vowel == "Ь") return false
        
        if (cons == "Й") return false
        
        return true
    }

    fun isValidReverseSyllable(cons: String, vowel: String): Boolean {
        if (cons == "Й" && vowel == "Ь") return false  // ьй не бывает
        return isValidSyllable(cons, vowel)
    }

    fun isClusterValid(cluster: String, vowel: String): Boolean =
        isValidSyllable(cluster.last().toString(), vowel)
}
