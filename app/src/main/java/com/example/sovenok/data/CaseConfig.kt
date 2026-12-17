package com.example.sovenok.data

enum class CaseType(val title: String, val abbr: String, val question: String, val helper: String, val prepositions: String, val colorHex: String) {
    NOMINATIVE("Именительный", "И. п.", "кто? что?", "есть", "без предлогов", "#C62828"),
    GENITIVE("Родительный", "Р. п.", "кого? чего?", "нет", "у, от, до, из, без, для, около, с", "#E65100"),
    DATIVE("Дательный", "Д. п.", "кому? чему?", "дать", "к, по", "#2E7D32"),
    ACCUSATIVE("Винительный", "В. п.", "кого? что?", "вижу", "в, на, за, про, через, под", "#1565C0"),
    INSTRUMENTAL("Творительный", "Т. п.", "кем? чем?", "доволен", "с, за, под, над, перед", "#6A1B9A"),
    PREPOSITIONAL("Предложный", "П. п.", "о ком? о чём?", "думаю о", "о, об, в, на, при", "#AD1457")
}

data class DeclineWord(val word: String, val declension: Int, val forms: List<String>)

data class CaseConfig(
    val printTable: Boolean = true,
    val printIdentify: Boolean = true,
    val printDecline: Boolean = false,
    val printGender: Boolean = false,
    val sheetsCount: Int = 1,
    val showHint: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis(),
    val showAnswers: Boolean = true,
)
