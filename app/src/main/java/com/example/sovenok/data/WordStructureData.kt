package com.example.sovenok.data

import kotlin.random.Random

object WordStructureData {

    private val parseWords = listOf(
        WordMorpheme("дом", "", "дом", "", "", "дом", WordStructureDifficulty.SIMPLE, listOf("дома", "домик", "домовой")),
        WordMorpheme("дым", "", "дым", "", "", "дым", WordStructureDifficulty.SIMPLE, listOf("дыма", "дымить", "дымок")),
        WordMorpheme("дуб", "", "дуб", "", "", "дуб", WordStructureDifficulty.SIMPLE, listOf("дуба", "дубы", "дубок")),
        WordMorpheme("лист", "", "лист", "", "", "лист", WordStructureDifficulty.SIMPLE, listOf("листа", "листы", "листок")),
        WordMorpheme("гора", "", "гор", "", "а", "гор", WordStructureDifficulty.SIMPLE, listOf("горы", "горка", "горный")),
        WordMorpheme("снег", "", "снег", "", "", "снег", WordStructureDifficulty.SIMPLE, listOf("снега", "снежный", "снежок")),
        WordMorpheme("город", "", "город", "", "", "город", WordStructureDifficulty.SIMPLE, listOf("города", "городок", "пригород")),
        WordMorpheme("вода", "", "вод", "", "а", "вод", WordStructureDifficulty.SIMPLE, listOf("воды", "водный", "подводник")),
        WordMorpheme("лес", "", "лес", "", "", "лес", WordStructureDifficulty.SIMPLE, listOf("леса", "лесной", "лесник")),
        WordMorpheme("сад", "", "сад", "", "", "сад", WordStructureDifficulty.SIMPLE, listOf("сада", "сады", "садовый")),
        WordMorpheme("дымный", "", "дым", "н", "ый", "дымн", WordStructureDifficulty.MEDIUM, listOf("дым", "дымок", "дымить")),
        WordMorpheme("дымок", "", "дым", "ок", "", "дымок", WordStructureDifficulty.MEDIUM, listOf("дым", "дымный", "дымить")),
        WordMorpheme("листовой", "", "лист", "ов", "ой", "листов", WordStructureDifficulty.MEDIUM, listOf("лист", "листок", "листва")),
        WordMorpheme("дубок", "", "дуб", "ок", "", "дубок", WordStructureDifficulty.MEDIUM, listOf("дуб", "дубовый", "дубрава")),
        WordMorpheme("горный", "", "гор", "н", "ый", "горн", WordStructureDifficulty.MEDIUM, listOf("гора", "горка", "горец")),
        WordMorpheme("садовый", "", "сад", "ов", "ый", "садов", WordStructureDifficulty.MEDIUM, listOf("сад", "садик", "садовник")),
        WordMorpheme("садик", "", "сад", "ик", "", "садик", WordStructureDifficulty.MEDIUM, listOf("сад", "садовый", "садовник")),
        WordMorpheme("дубовый", "", "дуб", "ов", "ый", "дубов", WordStructureDifficulty.MEDIUM, listOf("дуб", "дубок", "дубрава")),
        WordMorpheme("лесной", "", "лес", "н", "ой", "лесн", WordStructureDifficulty.MEDIUM, listOf("лес", "лесок", "лесник")),
        WordMorpheme("речной", "", "реч", "н", "ой", "речн", WordStructureDifficulty.MEDIUM, listOf("река", "речка", "речушка")),
        WordMorpheme("полевой", "", "пол", "ев", "ой", "полев", WordStructureDifficulty.MEDIUM, listOf("поле", "поляна", "полевка")),
        WordMorpheme("снежок", "", "снеж", "ок", "", "снежок", WordStructureDifficulty.MEDIUM, listOf("снег", "снежный", "снежинка")),
        WordMorpheme("грибной", "", "гриб", "н", "ой", "грибн", WordStructureDifficulty.MEDIUM, listOf("гриб", "грибок", "грибник")),
        WordMorpheme("цветок", "", "цвет", "ок", "", "цветок", WordStructureDifficulty.MEDIUM, listOf("цвет", "цветной", "цветик")),
        WordMorpheme("берёзка", "", "берёз", "к", "а", "берёзк", WordStructureDifficulty.MEDIUM, listOf("берёза", "берёзовый", "берёзняк")),
        WordMorpheme("лесник", "", "лес", "ник", "", "лесник", WordStructureDifficulty.MEDIUM, listOf("лес", "лесной", "лесок")),
        WordMorpheme("ручей", "", "руч", "ей", "", "ручей", WordStructureDifficulty.MEDIUM, listOf("рука", "ручка", "рукоять")),
        WordMorpheme("каменный", "", "камен", "н", "ый", "каменн", WordStructureDifficulty.MEDIUM, listOf("камень", "камешек", "каменистый")),
        WordMorpheme("пригородный", "при", "город", "н", "ый", "пригородн", WordStructureDifficulty.FULL, listOf("город", "городок", "пригород")),
        WordMorpheme("бездомный", "без", "дом", "н", "ый", "бездомн", WordStructureDifficulty.FULL, listOf("дом", "дома", "домик")),
        WordMorpheme("травушка", "", "трав", "ушк", "а", "травушк", WordStructureDifficulty.FULL, listOf("трава", "травка", "травинка")),
        WordMorpheme("подснежник", "под", "снеж", "ник", "", "подснежник", WordStructureDifficulty.FULL, listOf("снег", "снежный", "снежок")),
        WordMorpheme("первоцвет", "перв", "цвет", "", "", "первоцвет", WordStructureDifficulty.FULL, listOf("цвет", "цветок", "цветной")),
        WordMorpheme("садовник", "", "сад", "ов", "ник", "садовник", WordStructureDifficulty.FULL, listOf("сад", "садик", "садовый")),
        WordMorpheme("огородник", "о", "город", "ник", "", "огородник", WordStructureDifficulty.FULL, listOf("город", "огород", "горожанин")),
        WordMorpheme("водичка", "", "вод", "ичк", "а", "водичк", WordStructureDifficulty.FULL, listOf("вода", "водный", "водичка")),
        WordMorpheme("деревянный", "", "дерев", "янн", "ый", "деревянн", WordStructureDifficulty.FULL, listOf("дерево", "деревце", "деревня")),
        WordMorpheme("стеклянный", "", "стекл", "янн", "ый", "стеклянн", WordStructureDifficulty.FULL, listOf("стекло", "стёклышко", "стеклярус")),
        WordMorpheme("подводник", "под", "вод", "ник", "", "подводник", WordStructureDifficulty.FULL, listOf("вода", "водный", "подводный")),
        WordMorpheme("пригородный", "при", "город", "н", "ый", "пригородн", WordStructureDifficulty.FULL, listOf("город", "городок", "пригород")),
        WordMorpheme("бездомный", "без", "дом", "н", "ый", "бездомн", WordStructureDifficulty.FULL, listOf("дом", "дома", "домик")),
        WordMorpheme("травушка", "", "трав", "ушк", "а", "травушк", WordStructureDifficulty.FULL, listOf("трава", "травка", "травинка")),
        WordMorpheme("подснежник", "под", "снеж", "ник", "", "подснежник", WordStructureDifficulty.FULL, listOf("снег", "снежный", "снежок")),
        WordMorpheme("первоцвет", "перв", "цвет", "", "", "первоцвет", WordStructureDifficulty.FULL, listOf("цвет", "цветок", "цветной")),
        WordMorpheme("садовник", "", "сад", "ов", "ник", "садовник", WordStructureDifficulty.FULL, listOf("сад", "садик", "садовый")),
        WordMorpheme("огородник", "о", "город", "ник", "", "огородник", WordStructureDifficulty.FULL, listOf("город", "огород", "горожанин")),
        WordMorpheme("водичка", "", "вод", "ичк", "а", "водичк", WordStructureDifficulty.FULL, listOf("вода", "водный", "водичка")),
        WordMorpheme("деревянный", "", "дерев", "янн", "ый", "деревянн", WordStructureDifficulty.FULL, listOf("дерево", "деревце", "деревня")),
        WordMorpheme("стеклянный", "", "стекл", "янн", "ый", "стеклянн", WordStructureDifficulty.FULL, listOf("стекло", "стёклышко", "стеклярус")),
        WordMorpheme("лесничий", "лес", "нич", "ий", "", "лесничий", WordStructureDifficulty.FULL, listOf("лес", "лесной", "лесник")),
        WordMorpheme("подводный", "под", "вод", "н", "ый", "подводн", WordStructureDifficulty.FULL, listOf("вода", "водный", "подводник")),
        WordMorpheme("безлесный", "без", "лес", "н", "ый", "безлесн", WordStructureDifficulty.FULL, listOf("лес", "лесной", "лесник")),
        WordMorpheme("пришкольный", "при", "школь", "н", "ый", "пришкольн", WordStructureDifficulty.FULL, listOf("школа", "школьный", "школьник"))
    )

    private val relatedSets = listOf(
        RelatedSet(listOf("лес", "лесной", "лесник"), "лес", "Лесной относится к лесу; лесник заботится о лесе."),
        RelatedSet(listOf("вода", "водный", "подводный"), "вод", "Водный связан с водой; подводный находится под водой."),
        RelatedSet(listOf("дуб", "дубок", "дубовый"), "дуб", "Дубок — маленький дуб; дубовый — из дуба или относящийся к дубу."),
        RelatedSet(listOf("снег", "снежок", "снежный"), "снег / снеж", "Снежок — комочек снега; снежный связан со снегом. В корне чередуются г и ж."),
        RelatedSet(listOf("лист", "листок", "листовой"), "лист", "Листок — небольшой лист; листовой связан с листом."),
        RelatedSet(listOf("город", "городок", "городской"), "город", "Городок — небольшой город; городской относится к городу."),
        RelatedSet(listOf("дым", "дымок", "дымный"), "дым", "Дымок — небольшой дым; дымный — наполненный дымом."),
        RelatedSet(listOf("гора", "горка", "горный"), "гор", "Горка — небольшая гора; горный относится к горам. Город не связан с горой."),
        RelatedSet(listOf("дом", "домик", "домашний"), "дом", "Домик — маленький дом; домашний связан с домом."),
        RelatedSet(listOf("сад", "садик", "садовый"), "сад", "Садик — небольшой сад; садовый относится к саду.")
    )

    private val oddSets = listOf(
        OddSet(listOf("дым", "домовой", "домик", "дом"), 0, "дом", "Домик — маленький дом; домашний связан с домом."),
        OddSet(listOf("лес", "лист", "листовой", "листок"), 0, "лист", "Листок — небольшой лист; листовой связан с листом."),
        OddSet(listOf("городской", "гора", "город", "городок"), 1, "город", "Городок — небольшой город; городской относится к городу."),
        OddSet(listOf("вода", "подводный", "дом", "водный"), 2, "вод", "Водный связан с водой; подводный находится под водой."),
        OddSet(listOf("лесник", "лес", "лист", "лесной"), 2, "лес", "Лесной относится к лесу; лесник заботится о лесе."),
        OddSet(listOf("гора", "горный", "город", "горка"), 2, "гор", "Горка — небольшая гора; горный относится к горам. Город не связан с горой."),
        OddSet(listOf("дымный", "дым", "дуб", "дымок"), 2, "дым", "Дымок — небольшой дым; дымный — наполненный дымом."),
        OddSet(listOf("сад", "садовый", "снег", "садик"), 2, "сад", "Садик — небольшой сад; садовый относится к саду."),
        OddSet(listOf("сад", "снежок", "снег", "снежный"), 0, "снег / снеж", "Снежок — комочек снега; снежный связан со снегом. В корне чередуются г и ж."),
        OddSet(listOf("дубок", "дуб", "дом", "дубовый"), 2, "дуб", "Дубок — маленький дуб; дубовый — из дуба или относящийся к дубу.")
    )

    fun countFor(taskTypes: Set<WordStructureTaskType>, difficulty: WordStructureDifficulty): Int {
        var count = 0
        if (WordStructureTaskType.PARSE in taskTypes || WordStructureTaskType.MIXED in taskTypes) {
            count += parseWords.count { it.difficulty == difficulty || (WordStructureTaskType.MIXED in taskTypes && it.difficulty.ordinal <= difficulty.ordinal) }
        }
        if (WordStructureTaskType.RELATED in taskTypes || WordStructureTaskType.MIXED in taskTypes) {
            count += relatedSets.size
        }
        if (WordStructureTaskType.ODD_ONE in taskTypes || WordStructureTaskType.MIXED in taskTypes) {
            count += oddSets.size
        }
        return count
    }

    fun getRandomTasks(config: WordStructureConfig): List<Any> {
        val random = Random(config.randomSeed)
        val tasks = mutableListOf<Any>()
        val needed = config.tasksCount

        val parseFiltered = parseWords.filter { it.difficulty == config.difficulty || (WordStructureTaskType.MIXED in config.taskTypes && it.difficulty.ordinal <= config.difficulty.ordinal) }

        if (WordStructureTaskType.MIXED in config.taskTypes) {
            tasks.addAll(parseFiltered.shuffled(random))
            tasks.addAll(relatedSets.shuffled(random))
            tasks.addAll(oddSets.shuffled(random))
            return tasks.shuffled(random).take(needed)
        } else {
            if (WordStructureTaskType.PARSE in config.taskTypes) tasks.addAll(parseFiltered.shuffled(random))
            if (WordStructureTaskType.RELATED in config.taskTypes) tasks.addAll(relatedSets.shuffled(random))
            if (WordStructureTaskType.ODD_ONE in config.taskTypes) tasks.addAll(oddSets.shuffled(random))
            return tasks.shuffled(random).take(needed)
        }
    }
}
