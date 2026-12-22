package com.example.sovenok.data

object LocalizedStrings {
    fun get(lang: LocaleManager.Language, key: String): String {
        return when (lang) {
            LocaleManager.Language.RU -> ruStrings[key] ?: key
            LocaleManager.Language.BE -> beStrings[key] ?: key
        }
    }

    private val ruStrings = mapOf(
        "missing_letter_title" to "Пропущенная буква",
        "missing_letter_desc" to "Под картинкой слово с пропущенной буквой — впиши её",
        "gap_mode_vowel" to "Гласную — проще",
        "gap_mode_any" to "Любую букву — средне",
        "gap_mode_two" to "Две буквы — сложнее",
        "sheets" to "Листы",
        "words_per_sheet" to "Слов на листе",
        "add_answers" to "Добавить вторым листом ответ",
        "preview" to "Предпросмотр",
        "save_pdf" to "Сохранить в PDF",
        "refresh" to "Другие слова",
        "info" to "Справка"
    )

    private val beStrings = mapOf(
        "missing_letter_title" to "Прапушчаная літара",
        "missing_letter_desc" to "Пад малюнкам слова з прапушчанай літарай — упішы яе",
        "gap_mode_vowel" to "Галосную — прасцей",
        "gap_mode_any" to "Любую літару — сярэдне",
        "gap_mode_two" to "Дзве літары — складаней",
        "sheets" to "Лісты",
        "words_per_sheet" to "Слоў на лісце",
        "add_answers" to "Дадаць другім лістом адказ",
        "preview" to "Папярэдні прагляд",
        "save_pdf" to "Захаваць у PDF",
        "refresh" to "Іншыя словы",
        "info" to "Даведка"
    )
}
