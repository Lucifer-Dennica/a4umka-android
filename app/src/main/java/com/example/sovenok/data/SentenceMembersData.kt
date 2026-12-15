package com.example.sovenok.data

import kotlin.random.Random

data class SentenceExample(
    val sentence: String,
    val subject: String,
    val predicate: String,
    val base: String
)

object SentenceMembersData {

    private val sentences = listOf(
        SentenceExample("Пушистая белка грызёт орех.", "белка", "грызёт", "белка — грызёт"),
        SentenceExample("Мальчик рисует красивый корабль.", "Мальчик", "рисует", "Мальчик — рисует"),
        SentenceExample("Густой туман скрывает дорогу.", "туман", "скрывает", "туман — скрывает"),
        SentenceExample("Яркое солнце освещает поляну.", "солнце", "освещает", "солнце — освещает"),
        SentenceExample("Маленький котёнок играет с клубком.", "котёнок", "играет", "котёнок — играет"),
        SentenceExample("Старый дуб стоит у дороги.", "дуб", "стоит", "дуб — стоит"),
        SentenceExample("Весёлые дети бегут по аллее.", "дети", "бегут", "дети — бегут"),
        SentenceExample("Тихий ветер дует с моря.", "ветер", "дует", "ветер — дует"),
        SentenceExample("Красивая бабочка летит над цветком.", "бабочка", "летит", "бабочка — летит"),
        SentenceExample("Умная сова сидит на ветке.", "сова", "сидит", "сова — сидит"),
        SentenceExample("Быстрая река течёт через лес.", "река", "течёт", "река — течёт"),
        SentenceExample("Зелёная трава растёт на лугу.", "трава", "растёт", "трава — растёт"),
        SentenceExample("Маленькая птичка поёт в гнезде.", "птичка", "поёт", "птичка — поёт"),
        SentenceExample("Большой медведь спит в берлоге.", "медведь", "спит", "медведь — спит"),
        SentenceExample("Яркие звёзды светят в небе.", "звёзды", "светят", "звёзды — светят"),
        SentenceExample("Тёплый дождь поливает землю.", "дождь", "поливают", "дождь — поливают"),
        SentenceExample("Смелый пожарный тушит огонь.", "пожарный", "тушит", "пожарный — тушит"),
        SentenceExample("Добрая бабушка печёт пирог.", "бабушка", "печёт", "бабушка — печёт"),
        SentenceExample("Хитрая лиса прячется в норе.", "лиса", "прячется", "лиса — прячется"),
        SentenceExample("Громкий гром гремит вдалеке.", "гром", "гремит", "гром — гремит")
    )

    fun getRandomSentences(count: Int, seed: Long): List<SentenceExample> {
        val random = Random(seed)
        return sentences.shuffled(random).take(minOf(count, sentences.size))
    }

    fun countAvailable(): Int = sentences.size
}
