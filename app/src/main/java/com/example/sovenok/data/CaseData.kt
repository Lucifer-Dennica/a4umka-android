package com.example.sovenok.data

import kotlin.random.Random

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
        // 1 склонение
        DeclineWord("мама", 1, listOf("мама", "мамы", "маме", "маму", "мамой", "о маме")),
        DeclineWord("папа", 1, listOf("папа", "папы", "папе", "папу", "папой", "о папе")),
        DeclineWord("земля", 1, listOf("земля", "земли", "земле", "землю", "землёй", "о земле")),
        DeclineWord("книга", 1, listOf("книга", "книги", "книге", "книгу", "книгой", "о книге")),
        DeclineWord("рука", 1, listOf("рука", "руки", "руке", "руку", "рукой", "о руке")),
        DeclineWord("нога", 1, listOf("нога", "ноги", "ноге", "ногу", "ногой", "о ноге")),
        DeclineWord("вода", 1, listOf("вода", "воды", "воде", "воду", "водой", "о воде")),
        DeclineWord("трава", 1, listOf("трава", "травы", "траве", "траву", "травой", "о траве")),
        DeclineWord("школа", 1, listOf("школа", "школы", "школе", "школу", "школой", "о школе")),
        DeclineWord("белка", 1, listOf("белка", "белки", "белке", "белку", "белкой", "о белке")),
        DeclineWord("зима", 1, listOf("зима", "зимы", "зиме", "зиму", "зимой", "о зиме")),
        DeclineWord("дедушка", 1, listOf("дедушка", "дедушки", "дедушке", "дедушку", "дедушкой", "о дедушке")),
        DeclineWord("рыба", 1, listOf("рыба", "рыбы", "рыбе", "рыбу", "рыбой", "о рыбе")),
        DeclineWord("дорога", 1, listOf("дорога", "дороги", "дороге", "дорогу", "дорогой", "о дороге")),
        // 2 склонение
        DeclineWord("город", 2, listOf("город", "города", "городу", "город", "городом", "о городе")),
        DeclineWord("слон", 2, listOf("слон", "слона", "слону", "слона", "слоном", "о слоне")),
        DeclineWord("конь", 2, listOf("конь", "коня", "коню", "коня", "конём", "о коне")),
        DeclineWord("окно", 2, listOf("окно", "окна", "окну", "окно", "окном", "об окне")),
        DeclineWord("море", 2, listOf("море", "моря", "морю", "море", "морем", "о море")),
        DeclineWord("друг", 2, listOf("друг", "друга", "другу", "друга", "другом", "о друге")),
        DeclineWord("дерево", 2, listOf("дерево", "дерева", "дереву", "дерево", "деревом", "о дереве")),
        DeclineWord("солнце", 2, listOf("солнце", "солнца", "солнцу", "солнце", "солнцем", "о солнце")),
        DeclineWord("стол", 2, listOf("стол", "стола", "столу", "стол", "столом", "о столе")),
        DeclineWord("поле", 2, listOf("поле", "поля", "полю", "поле", "полем", "о поле")),
        DeclineWord("ёж", 2, listOf("ёж", "ежа", "ежу", "ежа", "ежом", "о еже")),
        DeclineWord("мяч", 2, listOf("мяч", "мяча", "мячу", "мяч", "мячом", "о мяче")),
        // 3 склонение
        DeclineWord("ночь", 3, listOf("ночь", "ночи", "ночи", "ночь", "ночью", "о ночи")),
        DeclineWord("мышь", 3, listOf("мышь", "мыши", "мыши", "мышь", "мышью", "о мыши")),
        DeclineWord("тетрадь", 3, listOf("тетрадь", "тетради", "тетради", "тетрадь", "тетрадью", "о тетради")),
        DeclineWord("лошадь", 3, listOf("лошадь", "лошади", "лошади", "лошадь", "лошадью", "о лошади")),
        DeclineWord("дверь", 3, listOf("дверь", "двери", "двери", "дверь", "дверью", "о двери")),
        DeclineWord("морковь", 3, listOf("морковь", "моркови", "моркови", "морковь", "морковью", "о моркови")),
        DeclineWord("неделя", 1, listOf("неделя", "недели", "неделе", "неделю", "неделей", "о неделе")),
        DeclineWord("осень", 3, listOf("осень", "осени", "осени", "осень", "осенью", "об осени")),
        DeclineWord("дом", 2, listOf("дом", "дома", "дому", "дом", "домом", "о доме")),
        DeclineWord("соль", 3, listOf("соль", "соли", "соли", "соль", "солью", "о соли"))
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
