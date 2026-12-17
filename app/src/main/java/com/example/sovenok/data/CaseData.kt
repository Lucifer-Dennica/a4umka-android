package com.example.sovenok.data

import kotlin.random.Random

data class DeclineWord(val word: String, val declension: Int)

object CaseData {

    // Примеры форм для таблицы (мама / слон / мышь)
    val tableRows: List<Pair<CaseType, Triple<String, String, String>>> = listOf(
        CaseType.NOMINATIVE to Triple("мама", "слон", "мышь"),
        CaseType.GENITIVE to Triple("мамы", "слона", "мыши"),
        CaseType.DATIVE to Triple("маме", "слону", "мыши"),
        CaseType.ACCUSATIVE to Triple("маму", "слона", "мышь"),
        CaseType.INSTRUMENTAL to Triple("мамой", "слоном", "мышью"),
        CaseType.PREPOSITIONAL to Triple("о маме", "о слоне", "о мыши")
    )

    data class IdentifyItem(val sentence: String, val target: String, val case: CaseType)

    private val identifyItems = listOf(
        IdentifyItem("Мы мечтаем о море.", "море.", CaseType.PREPOSITIONAL),
        IdentifyItem("Девочка любуется морем.", "морем.", CaseType.INSTRUMENTAL),
        IdentifyItem("Утром ярко светит солнце.", "солнце.", CaseType.NOMINATIVE),
        IdentifyItem("Кошка следит за мышью.", "мышью.", CaseType.INSTRUMENTAL),
        IdentifyItem("Мы шли по дороге к речке.", "дороге", CaseType.DATIVE),
        IdentifyItem("Корабль плывёт по морю.", "морю.", CaseType.DATIVE),
        IdentifyItem("Ручка лежит в тетради.", "тетради.", CaseType.PREPOSITIONAL),
        IdentifyItem("На лугу пасётся лошадь.", "лошадь.", CaseType.NOMINATIVE),
        IdentifyItem("Ученик положил тетрадь на парту.", "тетрадь", CaseType.ACCUSATIVE),
        IdentifyItem("Для дедушки мы нарисовали открытку.", "дедушки", CaseType.GENITIVE),
        IdentifyItem("Мама купила хлеб.", "хлеб.", CaseType.ACCUSATIVE),
        IdentifyItem("Без друга тяжело.", "друга", CaseType.GENITIVE),
        IdentifyItem("Мы говорим о лете.", "лете.", CaseType.PREPOSITIONAL),
        IdentifyItem("Ветер гонит облака.", "облака.", CaseType.ACCUSATIVE),
        IdentifyItem("Река несёт воду к морю.", "морю.", CaseType.DATIVE),
        IdentifyItem("Гордая птица летит на юг.", "птица", CaseType.NOMINATIVE),
        IdentifyItem("Мы любуемся закатом.", "закатом.", CaseType.INSTRUMENTAL),
        IdentifyItem("У окна стоит ваза.", "окна", CaseType.GENITIVE),
        IdentifyItem("Дождь намочил дорожки.", "дорожки.", CaseType.ACCUSATIVE),
        IdentifyItem("Сестра читает книгу.", "книгу.", CaseType.ACCUSATIVE),
        IdentifyItem("Мы идём в лес.", "лес.", CaseType.ACCUSATIVE),
        IdentifyItem("Радость наполняет сердце.", "сердце.", CaseType.ACCUSATIVE),
        IdentifyItem("Ночью светит луна.", "луна.", CaseType.NOMINATIVE),
        IdentifyItem("Кот спит на диване.", "диване.", CaseType.PREPOSITIONAL),
        IdentifyItem("Мы гордимся страной.", "страной.", CaseType.INSTRUMENTAL),
        IdentifyItem("Из чаши пьёт вода.", "чаши", CaseType.GENITIVE),
        IdentifyItem("К дереву подбежала белка.", "дереву", CaseType.DATIVE),
        IdentifyItem("На столе лежит тетрадь.", "стол", CaseType.PREPOSITIONAL),
        IdentifyItem("Зима укрыла землю снегом.", "землю", CaseType.ACCUSATIVE),
        IdentifyItem("Мы думаем о будущем.", "будущем.", CaseType.PREPOSITIONAL),
        IdentifyItem("Сильный ветер качает ветки.", "ветки.", CaseType.ACCUSATIVE),
        IdentifyItem("Пчела летит над цветком.", "цветком.", CaseType.INSTRUMENTAL),
        IdentifyItem("У бабушки добрые руки.", "бабушки", CaseType.GENITIVE),
        IdentifyItem("Мы верим в чудо.", "чудо.", CaseType.ACCUSATIVE),
        IdentifyItem("По небу плывёт облако.", "небу", CaseType.DATIVE),
        IdentifyItem("Рано утром проснулся город.", "город.", CaseType.NOMINATIVE),
        IdentifyItem("Дети играют во дворе.", "дворе.", CaseType.PREPOSITIONAL),
        IdentifyItem("Папа чинит велосипед.", "велосипед.", CaseType.ACCUSATIVE),
        IdentifyItem("Мы едем на поезде.", "поезде.", CaseType.PREPOSITIONAL),
        IdentifyItem("Снег искрится на солнце.", "снег", CaseType.NOMINATIVE)
    )

    private val declineWords = listOf(
        DeclineWord("мама", 1), DeclineWord("земля", 1), DeclineWord("папа", 1),
        DeclineWord("слон", 2), DeclineWord("конь", 2), DeclineWord("окно", 2),
        DeclineWord("море", 2), DeclineWord("мышь", 3), DeclineWord("ночь", 3),
        DeclineWord("тетрадь", 3), DeclineWord("книга", 1), DeclineWord("друг", 2),
        DeclineWord("рука", 1), DeclineWord("нога", 1), DeclineWord("дерево", 2),
        DeclineWord("солнце", 2), DeclineWord("вода", 1), DeclineWord("трава", 1)
    )

    fun countIdentify(): Int = identifyItems.size
    fun countDecline(): Int = declineWords.size

    fun getIdentify(count: Int, seed: Long): List<IdentifyItem> =
        identifyItems.shuffled(Random(seed)).take(minOf(count, identifyItems.size))

    fun getDecline(count: Int, seed: Long): List<DeclineWord> =
        declineWords.shuffled(Random(seed)).take(minOf(count, declineWords.size))

    fun getGender(count: Int, seed: Long): List<DeclineWord> =
        declineWords.shuffled(Random(seed)).take(minOf(count, declineWords.size))
}
