package com.example.sovenok.data

enum class PartOfSpeechTaskType(val title: String, val desc: String) {
    IDENTIFY("Определи часть речи", "задай вопрос к слову"),
    DISTRIBUTE("Распредели слова", "существительное, прилагательное, глагол"),
    IN_SENTENCE("Части речи в предложении", "подпиши слова"),
    MIXED("Вперемешку", "повтори все три задания")
}

enum class PartOfSpeech(val title: String) {
    NOUN("Существительное"),
    ADJECTIVE("Прилагательное"),
    VERB("Глагол")
}

enum class Gender(val title: String) {
    MASCULINE("какой?"),
    FEMININE("какая?"),
    NEUTER("какое?"),
    PLURAL("какие?")
}

enum class Animacy(val title: String) {
    ANIMATE("кто?"),
    INANIMATE("что?")
}

data class PartOfSpeechWord(
    val word: String,
    val partOfSpeech: PartOfSpeech,
    val gender: Gender? = null,
    val animacy: Animacy? = null
) {
    val question: String
        get() = when (partOfSpeech) {
            PartOfSpeech.NOUN -> animacy?.title ?: "что?"
            PartOfSpeech.ADJECTIVE -> gender?.title ?: "какой?"
            PartOfSpeech.VERB -> "что делает?"
        }

    val answer: String
        get() = when (partOfSpeech) {
            PartOfSpeech.NOUN -> "Существительное; ${animacy?.title ?: "что?"}"
            PartOfSpeech.ADJECTIVE -> "Прилагательное; ${gender?.title ?: "какой?"}"
            PartOfSpeech.VERB -> "Глагол; что делает?"
        }
}

data class PartOfSpeechTriple(
    val noun: PartOfSpeechWord,
    val adjective: PartOfSpeechWord,
    val verb: PartOfSpeechWord,
    val display: List<PartOfSpeechWord>
) {
    val title: String get() = display.joinToString(" · ") { it.word }
}

data class PartOfSpeechSentence(
    val adjective: PartOfSpeechWord,
    val noun: PartOfSpeechWord,
    val verb: PartOfSpeechWord
) {
    val text: String
        get() = "${adjective.word.replaceFirstChar { it.uppercase() }} ${noun.word} ${verb.word}."

    val answers: List<String>
        get() = listOf(
            "${adjective.word} — прилагательное",
            "${noun.word} — существительное",
            "${verb.word} — глагол"
        )
}

data class PartOfSpeechConfig(
    val taskType: PartOfSpeechTaskType = PartOfSpeechTaskType.IDENTIFY,
    val tasksCount: Int = 12,
    val sheetsCount: Int = 1,
    val showMemo: Boolean = true,
    val showAnswers: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis()
)
