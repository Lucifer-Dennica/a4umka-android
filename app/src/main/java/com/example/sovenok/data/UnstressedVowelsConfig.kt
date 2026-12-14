package com.example.sovenok.data

enum class VowelGroup(val title: String, val vowels: List<Char>) {
    O_A("О/А", listOf('о', 'а')),
    E_I("Е/И", listOf('е', 'и')),
    YA("Я", listOf('я'))
}

enum class VowelTaskType {
    INSERT_AND_CHECK,   
    INSERT_ONLY          
}

data class UnstressedWord(
    val word: String,
    val missingIndex: Int,
    val correctLetter: Char,
    val checkWord: String,
    val group: VowelGroup
) {
    val displayWord: String
        get() = word.substring(0, missingIndex) + "_" + word.substring(missingIndex + 1)

    init {
        require(missingIndex in word.indices) { "missingIndex out of bounds: $word" }
        require(word[missingIndex].lowercaseChar() == correctLetter.lowercaseChar()) {
            "correctLetter mismatch in $word at $missingIndex"
        }
        require(correctLetter.lowercaseChar() in "аеёиоуыэюя") {
            "missing letter must be a vowel in $word"
        }
    }
}

data class UnstressedVowelsConfig(
    val groups: Set<VowelGroup> = setOf(VowelGroup.O_A, VowelGroup.E_I),
    val taskType: VowelTaskType = VowelTaskType.INSERT_AND_CHECK,
    val wordsCount: Int = 12,     
    val showAnswers: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis()
    val sheetsCount: Int = 1,
    val compactAnswers: Boolean = false
)
