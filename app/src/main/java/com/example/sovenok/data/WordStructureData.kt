package com.example.sovenok.data

import kotlin.random.Random

object WordStructureData {

    private val parseWords = listOf(
        WordMorpheme("подводник", "под", "вод", "ник", "", "подводник", WordStructureDifficulty.FULL, listOf("вода", "водный", "подводный")),
        WordMorpheme("дымный", "", "дым", "н", "ый", "дымн", WordStructureDifficulty.MEDIUM, listOf("дым", "дымок", "дымить")),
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
        WordMorpheme("пригородный", "при", "город", "н", "ый", "пригородн", WordStructureDifficulty.FULL, listOf("город", "городок", "пригород")),
        WordMorpheme("дымок", "", "дым", "ок", "", "дымок", WordStructureDifficulty.MEDIUM, listOf("дым", "дымный", "дымить")),
        WordMorpheme("листовой", "", "лист", "ов", "ой", "листов", WordStructureDifficulty.MEDIUM, listOf("лист", "листок", "листва")),
        WordMorpheme("дубок", "", "дуб", "ок", "", "дубок", WordStructureDifficulty.MEDIUM, listOf("дуб", "дубовый", "дубрава")),
        WordMorpheme("горный", "", "гор", "н", "ый", "горн", WordStructureDifficulty.MEDIUM, listOf("гора", "горка", "горец")),
        WordMorpheme("бездомный", "без", "дом", "н", "ый", "бездомн", WordStructureDifficulty.FULL, listOf("дом", "дома", "домик")),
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
        WordMorpheme("травушка", "", "трав", "ушк", "а", "травушк", WordStructureDifficulty.FULL, listOf("трава", "травка", "травинка")),
        WordMorpheme("подснежник", "под", "снеж", "ник", "", "подснежник", WordStructureDifficulty.FULL, listOf("снег", "снежный", "снежок")),
        WordMorpheme("первоцвет", "перв", "цвет", "", "", "первоцвет", WordStructureDifficulty.FULL, listOf("цвет", "цветок", "цветной")),
        WordMorpheme("лесник", "", "лес", "ник", "", "лесник", WordStructureDifficulty.MEDIUM, listOf("лес", "лесной", "лесок")),
        WordMorpheme("садовник", "", "сад", "ов", "ник", "садовник", WordStructureDifficulty.FULL, listOf("сад", "садик", "садовый")),
        WordMorpheme("огородник", "о", "город", "ник", "", "огородник", WordStructureDifficulty.FULL, listOf("город", "огород", "горожанин")),
        WordMorpheme("водичка", "", "вод", "ичк", "а", "водичк", WordStructureDifficulty.FULL, listOf("вода", "водный", "водичка")),
        WordMorpheme("ручей", "", "руч", "ей", "", "ручей", WordStructureDifficulty.MEDIUM, listOf("рука", "ручка", "рукоять")),
        WordMorpheme("каменный", "", "камен", "н", "ый", "каменн", WordStructureDifficulty.MEDIUM, listOf("камень", "камешек", "каменистый")),
        WordMorpheme("деревянный", "", "дерев", "янн", "ый", "деревянн", WordStructureDifficulty.FULL, listOf("дерево", "деревце", "деревня")),
        WordMorpheme("стеклянный", "", "стекл", "янн", "ый", "стеклянн", WordStructureDifficulty.FULL, listOf("стекло", "стёклышко", "стеклярус"))
    )

    private val oddOnes = listOf(
        OddOneOut(listOf("вода", "водный", "водитель", "водичка"), 2, "вод", WordStructureDifficulty.MEDIUM),
        OddOneOut(listOf("лес", "лесной", "лестница", "лесник"), 2, "лес", WordStructureDifficulty.MEDIUM),
        OddOneOut(listOf("сад", "садовник", "садовый", "салат"), 3, "сад", WordStructureDifficulty.MEDIUM),
        OddOneOut(listOf("дом", "домик", "домашний", "домра"), 3, "дом", WordStructureDifficulty.MEDIUM),
        OddOneOut(listOf("гора", "горный", "горшок", "горец"), 2, "гор", WordStructureDifficulty.MEDIUM),
        OddOneOut(listOf("снег", "снежный", "снежок", "снедь"), 3, "снег", WordStructureDifficulty.MEDIUM),
        OddOneOut(listOf("гриб", "грибной", "грибок", "грифель"), 3, "гриб", WordStructureDifficulty.MEDIUM),
        OddOneOut(listOf("цвет", "цветок", "цветной", "цветень"), 3, "цвет", WordStructureDifficulty.MEDIUM),
        OddOneOut(listOf("река", "речной", "речка", "речь"), 3, "реч", WordStructureDifficulty.MEDIUM),
        OddOneOut(listOf("поле", "полевой", "полевка", "полет"), 3, "пол", WordStructureDifficulty.MEDIUM)
    )

    fun countFor(taskTypes: Set<WordStructureTaskType>, difficulty: WordStructureDifficulty): Int {
        var count = 0
        if (WordStructureTaskType.PARSE in taskTypes || WordStructureTaskType.MIXED in taskTypes) {
            count += parseWords.count { it.difficulty == difficulty || (WordStructureTaskType.MIXED in taskTypes && it.difficulty.ordinal <= difficulty.ordinal) }
        }
        if (WordStructureTaskType.ODD_ONE in taskTypes || WordStructureTaskType.MIXED in taskTypes) {
            count += oddOnes.count { it.difficulty == difficulty }
        }
        return count
    }

    fun getRandomTasks(config: WordStructureConfig): List<Any> {
        val random = Random(config.randomSeed)
        val tasks = mutableListOf<Any>()
        val needed = config.tasksCount

        val parseFiltered = parseWords.filter { it.difficulty == config.difficulty || (WordStructureTaskType.MIXED in config.taskTypes && it.difficulty.ordinal <= config.difficulty.ordinal) }
        val oddFiltered = oddOnes.filter { it.difficulty == config.difficulty }

        if (WordStructureTaskType.MIXED in config.taskTypes) {

            val allTasks = mutableListOf<Any>()
            allTasks.addAll(parseFiltered.shuffled(random))
            allTasks.addAll(oddFiltered.shuffled(random))
            return allTasks.shuffled(random).take(needed)
        } else {

            if (WordStructureTaskType.PARSE in config.taskTypes) {
                tasks.addAll(parseFiltered.shuffled(random))
            }
            if (WordStructureTaskType.ODD_ONE in config.taskTypes) {
                tasks.addAll(oddFiltered.shuffled(random))
            }
            if (WordStructureTaskType.RELATED in config.taskTypes) {

                tasks.addAll(parseFiltered.shuffled(random))
            }
            return tasks.shuffled(random).take(needed)
        }
    }
}
