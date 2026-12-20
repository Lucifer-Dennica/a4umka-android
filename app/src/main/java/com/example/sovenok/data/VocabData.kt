package com.example.sovenok.data

import kotlin.random.Random

object VocabData {

    // "слово|индексы выделенных букв через запятую|emoji|класс|тема"
    // Индексы с 0. Пример: "пенал|1||ONE|SCHOOL" → пЕнал
    private val rawWords = listOf(
        // 1 класс
        "пенал|1|✏️|ONE|SCHOOL",
        "карандаш|1,3|✏️|ONE|SCHOOL",
        "тетрадь|1|📓|ONE|SCHOOL",
        "ученик|2|🎒|ONE|SCHOOL",
        "учитель|4||ONE|SCHOOL",
        "класс|3,4||ONE|SCHOOL",
        "русский|2,3||ONE|SCHOOL",
        "собака|1|🐕|ONE|ANIMALS",
        "корова|1|🐄|ONE|ANIMALS",
        "ворона|1||ONE|ANIMALS",
        "воробей|1||ONE|ANIMALS",
        "медведь|1|🐻|ONE|ANIMALS",
        "заяц|2|🐇|ONE|ANIMALS",
        "петух|1|🐓|ONE|ANIMALS",
        "лисица|1|🦊|ONE|ANIMALS",
        "берёза|1|🌳|ONE|NATURE",
        "мороз|1|❄️|ONE|NATURE",
        "язык|0||ONE|NATURE",
        "ягода|2|🍓|ONE|FOOD",
        "молоко|1,3|🥛|ONE|FOOD",
        "капуста|1|🥬|ONE|FOOD",
        "морковь|1|🥕|ONE|FOOD",
        "лопата|1||ONE|HOME",
        "машина|1|🚗|ONE|HOME",
        "пальто|1|🧥|ONE|HOME",
        "сапоги|1|👢|ONE|HOME",
        "работа|1||ONE|HOME",
        "девочка|3||ONE|HOME",
        "Москва|1||ONE|HOME",
        "хорошо|1,3||ONE|HOME",
        // 2 класс
        "дежурный|1||TWO|SCHOOL",
        "рисунок|1|🎨|TWO|SCHOOL",
        "алфавит|1||TWO|SCHOOL",
        "альбом|1|📒|TWO|SCHOOL",
        "фамилия|1||TWO|SCHOOL",
        "ошибка|1||TWO|SCHOOL",
        "ответ|1||TWO|SCHOOL",
        "обед|1||TWO|SCHOOL",
        "сорока|1||TWO|ANIMALS",
        "обезьяна|1|🐒|TWO|ANIMALS",
        "осина|1|🌳|TWO|NATURE",
        "погода|1|🌤️|TWO|NATURE",
        "ветер|1|💨|TWO|NATURE",
        "деревня|1||TWO|NATURE",
        "ракета|1||TWO|NATURE",
        "суббота|1,4||TWO|NATURE",
        "четверг|1||TWO|NATURE",
        "пятница|1||TWO|NATURE",
        "вторник|1||TWO|NATURE",
        "завтра|1||TWO|NATURE",
        "сегодня|1||TWO|NATURE",
        "огурец|1|🥒|TWO|FOOD",
        "сахар|1||TWO|FOOD",
        "яблоко|1|🍎|TWO|FOOD",
        "мебель|1||TWO|HOME",
        "посуда|1||TWO|HOME",
        "одежда|1|👕|TWO|HOME",
        "комната|1||TWO|HOME",
        "картина|1|🖼️|TWO|HOME",
        "народ|1||TWO|HOME",
        // 3 класс
        "библиотека|1|📚|THREE|SCHOOL",
        "адрес|1||THREE|SCHOOL",
        "каникулы|1||THREE|SCHOOL",
        "товарищ|1||THREE|SCHOOL",
        "праздник|1||THREE|SCHOOL",
        "рассказ|1||THREE|SCHOOL",
        "баран|1||THREE|ANIMALS",
        "пшеница|1|🌾|THREE|NATURE",
        "овёс|1|🌾|THREE|NATURE",
        "горизонт|1|🌅|THREE|NATURE",
        "овощи|1|🥕|THREE|FOOD",
        "ромашка|1|🌱|THREE|NATURE",
        "север|1||THREE|NATURE",
        "октябрь|1||THREE|NATURE",
        "ноябрь|1||THREE|NATURE",
        "декабрь|1||THREE|NATURE",
        "январь|1||THREE|NATURE",
        "февраль|1||THREE|NATURE",
        "картофель|1|🥔|THREE|FOOD",
        "помидор|1|🍅|THREE|FOOD",
        "аппетит|1||THREE|FOOD",
        "завтрак|1||THREE|FOOD",
        "автомобиль|1|🚗|THREE|HOME",
        "трамвай|1|🚋|THREE|HOME",
        "троллейбус|1||THREE|HOME",
        "шоссе|1||THREE|HOME",
        "костёр|1|🔥|THREE|HOME",
        "магазин|1||THREE|HOME",
        "лестница|1||THREE|HOME",
        "кровать|1|🛏️|THREE|HOME",
        // 4 класс
        "билет|1|🎟️|FOUR|SCHOOL",
        "беседа|1||FOUR|SCHOOL",
        "директор|1||FOUR|SCHOOL",
        "кабинет|1,3||FOUR|SCHOOL",
        "календарь|1,3|🗓️|FOUR|SCHOOL",
        "интересный|1,3||FOUR|SCHOOL",
        "профессия|1||FOUR|SCHOOL",
        "коллектив|1||FOUR|SCHOOL",
        "экскурсия|1||FOUR|SCHOOL",
        "расстояние|1||FOUR|SCHOOL",
        "агроном|1||FOUR|NATURE",
        "аллея|1|🌳|FOUR|NATURE",
        "пейзаж|1||FOUR|NATURE",
        "апельсин|1||FOUR|FOOD",
        "сентябрь|1||FOUR|NATURE",
        "апрель|1||FOUR|NATURE",
        "июль|1||FOUR|NATURE",
        "вокзал|1|🚉|FOUR|HOME",
        "газета|1|📰|FOUR|HOME",
        "коридор|1||FOUR|HOME",
        "командир|1||FOUR|HOME",
        "космонавт|1|🧑‍🚀|FOUR|HOME",
        "инженер|1||FOUR|HOME",
        "трактор|1|🚜|FOUR|HOME",
        "хозяин|1||FOUR|HOME",
        "аккуратный|1||FOUR|HOME",
        "одиннадцать|1||FOUR|HOME",
        "двенадцать|1||FOUR|HOME",
        "автобус|1|🚌|FOUR|HOME",
        "аптека|1||FOUR|HOME"
    )

    val allWords: List<VocabWord> = rawWords.map { line ->
        val parts = line.split("|")
        val word = parts[0]
        val indices = if (parts[1].isBlank()) emptyList() else parts[1].split(",").map { it.trim().toInt() }
        val emoji = parts[2].ifBlank { null }
        val clazz = VocabClass.valueOf(parts[3])
        val theme = VocabTheme.valueOf(parts[4])
        VocabWord(word, indices, emoji, clazz, theme)
    }

    fun parseCustomWords(text: String): List<VocabWord> {
        val result = mutableListOf<VocabWord>()
        val open = setOf('[', '(', '{', '<')
        val close = setOf(']', ')', '}', '>')
        text.lines().forEach { line ->
            val cleaned = line.trim().removeSuffix(",").removeSuffix(";").trim()
            if (cleaned.isEmpty()) return@forEach
            val indices = mutableListOf<Int>()
            val sb = StringBuilder()
            var i = 0
            var inBracket = false
            while (i < cleaned.length) {
                val c = cleaned[i]
                if (c in open) { inBracket = true; i++; continue }
                if (c in close) { inBracket = false; i++; continue }
                if (inBracket) {
                    indices.add(sb.length)
                    sb.append(c)
                } else {
                    sb.append(c)
                }
                i++
            }
            if (sb.isNotEmpty()) {
                result.add(VocabWord(sb.toString(), indices, null, VocabClass.ONE, VocabTheme.ALL))
            }
        }
        return result
    }

    fun getWords(config: VocabConfig): List<VocabWord> {
        if (config.useCustomWords) {
            return parseCustomWords(config.customWordsText)
        }
        return allWords.filter { w ->
            w.clazz == config.clazz &&
            (config.theme == VocabTheme.ALL || w.theme == config.theme) &&
            (config.searchQuery.isBlank() || w.word.contains(config.searchQuery, ignoreCase = true)) &&
            (!config.onlyConfusing || w.word in config.confusingWords)
        }
    }

    fun getSelectedAndShuffled(config: VocabConfig): List<VocabWord> {
        val base = getWords(config)
        val selected = base.filter { it.word in config.selectedWords }
        return if (config.shuffle) selected.shuffled(Random(config.randomSeed)) else selected
    }
}
