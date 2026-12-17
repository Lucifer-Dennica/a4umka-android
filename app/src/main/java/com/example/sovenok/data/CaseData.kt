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
        IdentifyItem("Я часто думаю о друге.", "друге.", CaseType.PREPOSITIONAL),
        IdentifyItem("Девочка дала яблоко лошади.", "лошади.", CaseType.DATIVE),
        IdentifyItem("Зайчик грызёт морковь.", "морковь.", CaseType.ACCUSATIVE),
        IdentifyItem("Мы живём в большом городе.", "городе.", CaseType.PREPOSITIONAL),
        IdentifyItem("Дети любят зиму.", "зиму.", CaseType.ACCUSATIVE),
        IdentifyItem("Бабушка стоит за дверью.", "дверью.", CaseType.INSTRUMENTAL),
        IdentifyItem("Около школы растут клёны.", "школы", CaseType.GENITIVE),
        IdentifyItem("Ребята радуются солнцу.", "солнцу.", CaseType.DATIVE),
        IdentifyItem("Ребята вернулись с поля к обеду.", "поля", CaseType.GENITIVE),
        IdentifyItem("Над полем кружат птицы.", "полем", CaseType.INSTRUMENTAL),
        IdentifyItem("Внук пишет письмо дедушке.", "дедушке.", CaseType.DATIVE),
        IdentifyItem("Я подарил книгу другу.", "другу.", CaseType.DATIVE),
        IdentifyItem("Книга лежит на столе.", "столе.", CaseType.PREPOSITIONAL),
        IdentifyItem("Я читаю интересную книгу.", "книгу.", CaseType.ACCUSATIVE),
        IdentifyItem("По небу летит ракета.", "ракета.", CaseType.NOMINATIVE),
        IdentifyItem("В зоопарке мы видели слона.", "слона.", CaseType.ACCUSATIVE),
        IdentifyItem("Я получил письмо от друга.", "друга.", CaseType.GENITIVE),
        IdentifyItem("Зима пришла в наш город.", "Зима", CaseType.NOMINATIVE),
        IdentifyItem("В пруду плавает рыба.", "рыба.", CaseType.NOMINATIVE),
        IdentifyItem("У окна стоит большой стол.", "стол.", CaseType.NOMINATIVE),
        IdentifyItem("Перед школой разбили клумбу.", "школой.", CaseType.INSTRUMENTAL),
        IdentifyItem("Мама позвала папу обедать.", "папу", CaseType.ACCUSATIVE),
        IdentifyItem("На окне стоит цветок.", "окне.", CaseType.PREPOSITIONAL),
        IdentifyItem("До зимы осталось две недели.", "зимы", CaseType.GENITIVE),
        IdentifyItem("Мальчик подошёл к окну.", "окну.", CaseType.DATIVE),
        IdentifyItem("Дети катались на лошади.", "лошади.", CaseType.PREPOSITIONAL),
        IdentifyItem("Мы гуляли с другом в парке.", "другом", CaseType.INSTRUMENTAL),
        IdentifyItem("Кот залез под кровать.", "кровать.", CaseType.ACCUSATIVE),
        IdentifyItem("Белка прыгает с ветки на ветку.", "Белка", CaseType.NOMINATIVE),
        IdentifyItem("У мамы сегодня день рождения.", "мамы", CaseType.GENITIVE),
        IdentifyItem("Папа купил новый мяч.", "мяч.", CaseType.ACCUSATIVE),
        IdentifyItem("Щенок играет с мячом.", "мячом.", CaseType.INSTRUMENTAL),
        IdentifyItem("Мышь спряталась в норке.", "Мышь", CaseType.NOMINATIVE),
        IdentifyItem("Мальчик гордится папой.", "папой.", CaseType.INSTRUMENTAL),
        IdentifyItem("Бабушка рассказала о зиме в деревне.", "зиме", CaseType.PREPOSITIONAL),
        IdentifyItem("Щенок бежит к папе.", "папе.", CaseType.DATIVE),
        IdentifyItem("Мы вышли из дома рано утром.", "дома", CaseType.GENITIVE),
        IdentifyItem("Без соли суп невкусный.", "соли", CaseType.GENITIVE),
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
