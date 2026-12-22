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
        "what_to_skip" to "Что пропускаем",
        "gap_mode_vowel" to "Гласную — проще",
        "gap_mode_any" to "Любую букву — средне",
        "gap_mode_two" to "Две буквы — сложнее",
        "sheets" to "Листы",
        "words_per_sheet" to "Слов на листе",
        "add_answers" to "Добавить вторым листом ответ",
        "preview" to "Предпросмотр",
        "save_pdf" to "Сохранить в PDF",
        "refresh" to "Другие слова",
        "info" to "Справка",
        "back" to "Назад",
        "date" to "Дата",
        "time" to "Время",
        "answer" to "Ответ",
        "for_check" to "для проверки",
        "write_vowel" to "впиши пропущенную гласную — подскажет картинка",
        "write_letter" to "впиши пропущенную букву — подскажет картинка",
        "write_two_letters" to "впиши две пропущенные буквы — подскажет картинка",
        "vowel_chip" to "Гласная",
        "any_letter_chip" to "Любая буква",
        "two_gaps_chip" to "Два пропуска",
        "pages" to "Стр.",
        "of" to "из",
        "zoom_hint" to "Двумя пальцами можно приблизить лист",
        "info_title" to "Пропущенная буква",
        "info_what_is" to "Что это такое и в чём польза",
        "info_age" to "Для какого возраста",
        "info_levels" to "Уровни сложности",
        "info_how_to" to "Как пользоваться генератором",
        "info_tips" to "Советы родителям",
        "info_where" to "Где пригодится"
    )

    private val beStrings = mapOf(
        "missing_letter_title" to "Прапушчаная літара",
        "missing_letter_desc" to "Пад малюнкам слова з прапушчанай літарай — упішы яе",
        "what_to_skip" to "Што прапускаем",
        "gap_mode_vowel" to "Галосную — прасцей",
        "gap_mode_any" to "Любую літару — сярэдне",
        "gap_mode_two" to "Дзве літары — складаней",
        "sheets" to "Лісты",
        "words_per_sheet" to "Слоў на лісце",
        "add_answers" to "Дадаць другім лістом адказ",
        "preview" to "Папярэдні прагляд",
        "save_pdf" to "Захаваць у PDF",
        "refresh" to "Іншыя словы",
        "info" to "Даведка",
        "back" to "Назад",
        "date" to "Дата",
        "time" to "Час",
        "answer" to "Адказ",
        "for_check" to "для праверкі",
        "write_vowel" to "упішы прапушчаную галосную — падкажа малюнак",
        "write_letter" to "упішы прапушчаную літару — падкажа малюнак",
        "write_two_letters" to "упішы дзве прапушчаныя літары — падкажа малюнак",
        "vowel_chip" to "Галосная",
        "any_letter_chip" to "Любая літара",
        "two_gaps_chip" to "Два пропускі",
        "pages" to "Стар.",
        "of" to "з",
        "zoom_hint" to "Двума пальцамі можна наблізіць ліст",
        "info_title" to "Прапушчаная літара",
        "info_what_is" to "Што гэта такое і ў чым карысць",
        "info_age" to "Для якога ўзросту",
        "info_levels" to "Узроўні складанасці",
        "info_how_to" to "Як карыстацца генератарам",
        "info_tips" to "Парады бацькам",
        "info_where" to "Дзе спатрэбіцца"
    )
}
