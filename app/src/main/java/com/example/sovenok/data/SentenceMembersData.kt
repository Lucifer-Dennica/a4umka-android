package com.example.sovenok.data

import kotlin.random.Random

enum class MemberType(val label: String) {
    SUBJECT("подлежащее"),
    PREDICATE("сказуемое"),
    DEFINITION("определение"),
    OBJECT("дополнение"),
    ADVERBIAL("обстоятельство")
}

data class MemberWord(val text: String, val type: MemberType)

data class SentenceExample(
    val sentence: String,
    val subject: String,
    val predicate: String,
    val base: String,
    val members: List<MemberWord> = emptyList()
)

object SentenceMembersData {

    private fun m(text: String, type: MemberType) = MemberWord(text, type)

    private val sentences = listOf(
        SentenceExample("Пушистая белка грызёт орех.", "белка", "грызёт", "белка — грызёт",
            listOf(m("Пушистая", MemberType.DEFINITION), m("белка", MemberType.SUBJECT), m("грызёт", MemberType.PREDICATE), m("орех", MemberType.OBJECT))),
        SentenceExample("Мальчик рисует красивый корабль.", "Мальчик", "рисует", "Мальчик — рисует",
            listOf(m("Мальчик", MemberType.SUBJECT), m("рисует", MemberType.PREDICATE), m("красивый", MemberType.DEFINITION), m("корабль", MemberType.OBJECT))),
        SentenceExample("Густой туман скрывает дорогу.", "туман", "скрывает", "туман — скрывает",
            listOf(m("Густой", MemberType.DEFINITION), m("туман", MemberType.SUBJECT), m("скрывает", MemberType.PREDICATE), m("дорогу", MemberType.OBJECT))),
        SentenceExample("Яркое солнце освещает поляну.", "солнце", "освещает", "солнце — освещает",
            listOf(m("Яркое", MemberType.DEFINITION), m("солнце", MemberType.SUBJECT), m("освещает", MemberType.PREDICATE), m("поляну", MemberType.OBJECT))),
        SentenceExample("Маленький котёнок играет с клубком.", "котёнок", "играет", "котёнок — играет",
            listOf(m("Маленький", MemberType.DEFINITION), m("котёнок", MemberType.SUBJECT), m("играет", MemberType.PREDICATE), m("с клубком", MemberType.ADVERBIAL))),
        SentenceExample("Старый дуб стоит у дороги.", "дуб", "стоит", "дуб — стоит",
            listOf(m("Старый", MemberType.DEFINITION), m("дуб", MemberType.SUBJECT), m("стоит", MemberType.PREDICATE), m("у дороги", MemberType.ADVERBIAL))),
        SentenceExample("Весёлые дети бегут по аллее.", "дети", "бегут", "дети — бегут",
            listOf(m("Весёлые", MemberType.DEFINITION), m("дети", MemberType.SUBJECT), m("бегут", MemberType.PREDICATE), m("по аллее", MemberType.ADVERBIAL))),
        SentenceExample("Тихий ветер дует с моря.", "ветер", "дует", "ветер — дует",
            listOf(m("Тихий", MemberType.DEFINITION), m("ветер", MemberType.SUBJECT), m("дует", MemberType.PREDICATE), m("с моря", MemberType.ADVERBIAL))),
        SentenceExample("Красивая бабочка летит над цветком.", "бабочка", "летит", "бабочка — летит",
            listOf(m("Красивая", MemberType.DEFINITION), m("бабочка", MemberType.SUBJECT), m("летит", MemberType.PREDICATE), m("над цветком", MemberType.ADVERBIAL))),
        SentenceExample("Умная сова сидит на ветке.", "сова", "сидит", "сова — сидит",
            listOf(m("Умная", MemberType.DEFINITION), m("сова", MemberType.SUBJECT), m("сидит", MemberType.PREDICATE), m("на ветке", MemberType.ADVERBIAL))),
        SentenceExample("Быстрая река течёт через лес.", "река", "течёт", "река — течёт",
            listOf(m("Быстрая", MemberType.DEFINITION), m("река", MemberType.SUBJECT), m("течёт", MemberType.PREDICATE), m("через лес", MemberType.ADVERBIAL))),
        SentenceExample("Зелёная трава растёт на лугу.", "трава", "растёт", "трава — растёт",
            listOf(m("Зелёная", MemberType.DEFINITION), m("трава", MemberType.SUBJECT), m("растёт", MemberType.PREDICATE), m("на лугу", MemberType.ADVERBIAL))),
        SentenceExample("Маленькая птичка поёт в гнезде.", "птичка", "поёт", "птичка — поёт",
            listOf(m("Маленькая", MemberType.DEFINITION), m("птичка", MemberType.SUBJECT), m("поёт", MemberType.PREDICATE), m("в гнезде", MemberType.ADVERBIAL))),
        SentenceExample("Большой медведь спит в берлоге.", "медведь", "спит", "медведь — спит",
            listOf(m("Большой", MemberType.DEFINITION), m("медведь", MemberType.SUBJECT), m("спит", MemberType.PREDICATE), m("в берлоге", MemberType.ADVERBIAL))),
        SentenceExample("Яркие звёзды светят в небе.", "звёзды", "светят", "звёзды — светят",
            listOf(m("Яркие", MemberType.DEFINITION), m("звёзды", MemberType.SUBJECT), m("светят", MemberType.PREDICATE), m("в небе", MemberType.ADVERBIAL))),
        SentenceExample("Смелый пожарный тушит огонь.", "пожарный", "тушит", "пожарный — тушит",
            listOf(m("Смелый", MemberType.DEFINITION), m("пожарный", MemberType.SUBJECT), m("тушит", MemberType.PREDICATE), m("огонь", MemberType.OBJECT))),
        SentenceExample("Добрая бабушка печёт пирог.", "бабушка", "печёт", "бабушка — печёт",
            listOf(m("Добрая", MemberType.DEFINITION), m("бабушка", MemberType.SUBJECT), m("печёт", MemberType.PREDICATE), m("пирог", MemberType.OBJECT))),
        SentenceExample("Хитрая лиса прячется в норе.", "лиса", "прячется", "лиса — прячется",
            listOf(m("Хитрая", MemberType.DEFINITION), m("лиса", MemberType.SUBJECT), m("прячется", MemberType.PREDICATE), m("в норе", MemberType.ADVERBIAL))),
        SentenceExample("Рыжий кот ловит мышь.", "кот", "ловит", "кот — ловит",
            listOf(m("Рыжий", MemberType.DEFINITION), m("кот", MemberType.SUBJECT), m("ловит", MemberType.PREDICATE), m("мышь", MemberType.OBJECT))),
        SentenceExample("Художник изображает зимний лес.", "Художник", "изображает", "Художник — изображает",
            listOf(m("Художник", MemberType.SUBJECT), m("изображает", MemberType.PREDICATE), m("зимний", MemberType.DEFINITION), m("лес", MemberType.OBJECT))),
        SentenceExample("Младшая сестра собирает пазл.", "сестра", "собирает", "сестра — собирает",
            listOf(m("Младшая", MemberType.DEFINITION), m("сестра", MemberType.SUBJECT), m("собирает", MemberType.PREDICATE), m("пазл", MemberType.OBJECT))),
        SentenceExample("Ранним утром проснулся город.", "город", "проснулся", "город — проснулся",
            listOf(m("Ранним утром", MemberType.ADVERBIAL), m("проснулся", MemberType.PREDICATE), m("город", MemberType.SUBJECT))),
        SentenceExample("Утром птицы громко поют.", "птицы", "поют", "птицы — поют",
            listOf(m("Утром", MemberType.ADVERBIAL), m("птицы", MemberType.SUBJECT), m("громко", MemberType.ADVERBIAL), m("поют", MemberType.PREDICATE))),
        SentenceExample("Летом бабушка выращивает огурцы.", "бабушка", "выращивает", "бабушка — выращивает",
            listOf(m("Летом", MemberType.ADVERBIAL), m("бабушка", MemberType.SUBJECT), m("выращивает", MemberType.PREDICATE), m("огурцы", MemberType.OBJECT))),
        SentenceExample("Быстрый поезд пересекает мост.", "поезд", "пересекает", "поезд — пересекает",
            listOf(m("Быстрый", MemberType.DEFINITION), m("поезд", MemberType.SUBJECT), m("пересекает", MemberType.PREDICATE), m("мост", MemberType.OBJECT))),
        SentenceExample("Красивый цветок привлекает бабочку.", "цветок", "привлекает", "цветок — привлекает",
            listOf(m("Красивый", MemberType.DEFINITION), m("цветок", MemberType.SUBJECT), m("привлекает", MemberType.PREDICATE), m("бабочку", MemberType.OBJECT))),
        SentenceExample("Ночью сова ловит мышей.", "сова", "ловит", "сова — ловит",
            listOf(m("Ночью", MemberType.ADVERBIAL), m("сова", MemberType.SUBJECT), m("ловит", MemberType.PREDICATE), m("мышей", MemberType.OBJECT))),
        SentenceExample("Маленькая девочка читает книгу.", "девочка", "читает", "девочка — читает",
            listOf(m("Маленькая", MemberType.DEFINITION), m("девочка", MemberType.SUBJECT), m("читает", MemberType.PREDICATE), m("книгу", MemberType.OBJECT))),
        SentenceExample("Осенью листья медленно опадают.", "листья", "опадают", "листья — опадают",
            listOf(m("Осенью", MemberType.ADVERBIAL), m("листья", MemberType.SUBJECT), m("медленно", MemberType.ADVERBIAL), m("опадают", MemberType.PREDICATE))),
        SentenceExample("Весной дети сажают цветы.", "дети", "сажают", "дети — сажают",
            listOf(m("Весной", MemberType.ADVERBIAL), m("дети", MemberType.SUBJECT), m("сажают", MemberType.PREDICATE), m("цветы", MemberType.OBJECT))),
        SentenceExample("Добрый доктор лечит детей.", "доктор", "лечит", "доктор — лечит",
            listOf(m("Добрый", MemberType.DEFINITION), m("доктор", MemberType.SUBJECT), m("лечит", MemberType.PREDICATE), m("детей", MemberType.OBJECT))),
        SentenceExample("Пёс охраняет большой дом.", "Пёс", "охраняет", "Пёс — охраняет",
            listOf(m("Пёс", MemberType.SUBJECT), m("охраняет", MemberType.PREDICATE), m("большой", MemberType.DEFINITION), m("дом", MemberType.OBJECT))),
        SentenceExample("Дедушка осторожно несёт корзину.", "Дедушка", "несёт", "Дедушка — несёт",
            listOf(m("Дедушка", MemberType.SUBJECT), m("осторожно", MemberType.ADVERBIAL), m("несёт", MemberType.PREDICATE), m("корзину", MemberType.OBJECT))),
        SentenceExample("Мастер аккуратно красит забор.", "Мастер", "красит", "Мастер — красит",
            listOf(m("Мастер", MemberType.SUBJECT), m("аккуратно", MemberType.ADVERBIAL), m("красит", MemberType.PREDICATE), m("забор", MemberType.OBJECT))),
        SentenceExample("Ребята дружно строят крепость.", "Ребята", "строят", "Ребята — строят",
            listOf(m("Ребята", MemberType.SUBJECT), m("дружно", MemberType.ADVERBIAL), m("строят", MemberType.PREDICATE), m("крепость", MemberType.OBJECT))),
        SentenceExample("Вечером семья смотрит фильм.", "семья", "смотрит", "семья — смотрит",
            listOf(m("Вечером", MemberType.ADVERBIAL), m("семья", MemberType.SUBJECT), m("смотрит", MemberType.PREDICATE), m("фильм", MemberType.OBJECT))),
        SentenceExample("Старший брат чинит велосипед.", "брат", "чинит", "брат — чинит",
            listOf(m("Старший", MemberType.DEFINITION), m("брат", MemberType.SUBJECT), m("чинит", MemberType.PREDICATE), m("велосипед", MemberType.OBJECT))),
        SentenceExample("Сильный ветер качает деревья.", "ветер", "качает", "ветер — качает",
            listOf(m("Сильный", MemberType.DEFINITION), m("ветер", MemberType.SUBJECT), m("качает", MemberType.PREDICATE), m("деревья", MemberType.OBJECT))),
        SentenceExample("Зимой снежинки тихо падают.", "снежинки", "падают", "снежинки — падают",
            listOf(m("Зимой", MemberType.ADVERBIAL), m("снежинки", MemberType.SUBJECT), m("тихо", MemberType.ADVERBIAL), m("падают", MemberType.PREDICATE))),
        SentenceExample("Спортсмен уверенно держит равновесие.", "Спортсмен", "держит", "Спортсмен — держит",
            listOf(m("Спортсмен", MemberType.SUBJECT), m("уверенно", MemberType.ADVERBIAL), m("держит", MemberType.PREDICATE), m("равновесие", MemberType.OBJECT))),
        SentenceExample("Внизу растёт большой гриб.", "гриб", "растёт", "гриб — растёт",
            listOf(m("Внизу", MemberType.ADVERBIAL), m("растёт", MemberType.PREDICATE), m("большой", MemberType.DEFINITION), m("гриб", MemberType.SUBJECT))),
        SentenceExample("Ловкий щенок догоняет мяч.", "щенок", "догоняет", "щенок — догоняет",
            listOf(m("Ловкий", MemberType.DEFINITION), m("щенок", MemberType.SUBJECT), m("догоняет", MemberType.PREDICATE), m("мяч", MemberType.OBJECT))),
        SentenceExample("Малыш радостно встречает папу.", "Малыш", "встречает", "Малыш — встречает",
            listOf(m("Малыш", MemberType.SUBJECT), m("радостно", MemberType.ADVERBIAL), m("встречает", MemberType.PREDICATE), m("папу", MemberType.OBJECT))),
        SentenceExample("Заботливая мама готовит обед.", "мама", "готовит", "мама — готовит",
            listOf(m("Заботливая", MemberType.DEFINITION), m("мама", MemberType.SUBJECT), m("готовит", MemberType.PREDICATE), m("обед", MemberType.OBJECT))),
        SentenceExample("Спелая ягода украшает торт.", "ягода", "украшает", "ягода — украшает",
            listOf(m("Спелая", MemberType.DEFINITION), m("ягода", MemberType.SUBJECT), m("украшает", MemberType.PREDICATE), m("торт", MemberType.OBJECT))),
        SentenceExample("Ночью ярко сияет луна.", "луна", "сияет", "луна — сияет",
            listOf(m("Ночью", MemberType.ADVERBIAL), m("ярко", MemberType.ADVERBIAL), m("сияет", MemberType.PREDICATE), m("луна", MemberType.SUBJECT))),
        SentenceExample("Учитель понятно объясняет правило.", "Учитель", "объясняет", "Учитель — объясняет",
            listOf(m("Учитель", MemberType.SUBJECT), m("понятно", MemberType.ADVERBIAL), m("объясняет", MemberType.PREDICATE), m("правило", MemberType.OBJECT)))
    )

    fun getRandomSentences(count: Int, seed: Long): List<SentenceExample> {
        val random = Random(seed)
        return sentences.shuffled(random).take(minOf(count, sentences.size))
    }

    fun countAvailable(): Int = sentences.size
}
