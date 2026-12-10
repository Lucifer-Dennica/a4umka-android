package com.example.sovenok.data

enum class PrepositionEnum(val ruName: String, val fileName: String) {
    NA("на", "na"),
    POD("под", "pod"),
    V("в", "v"),
    NAD("над", "nad"),
    ZA("за", "za"),
    PERED("перед", "pered"),
    MEZHDU("между", "mezhdu"),
    SLEVA("слева от", "sleva"),
    SPRAVA("справа от", "sprava")
}

enum class ScenePair(val folderName: String, val targetName: String, val baseName: String, val targetNom: String, val baseNom: String, val baseFile: String) {
    MOUSE_BASKET("mouse_basket", "мышка", "корзина", "мышка", "корзина", "korzina"),
    CAT_SHELF("cat_shelf", "кот", "полка", "кот", "полка", "polka"),
    APPLE_TABLE("apple_table", "яблоко", "стол", "яблоко", "стол", "stol"),
    BIRD_TREE("bird_tree", "птичка", "дерево", "птичка", "дерево", "derevo"),
    TOYS_BOX("toys_box", "игрушки", "коробка", "игрушки", "коробка", "korobka")
}

data class PrepositionTask(
    val preposition: PrepositionEnum,
    val scene: ScenePair,
    val question: String,
    val correctAnswer: String,
    val options: List<String>,
    val wrongPrepositions: List<PrepositionEnum>
)

object PrepositionData {
    private val simplePrepositions = listOf(PrepositionEnum.NA, PrepositionEnum.POD, PrepositionEnum.V)
    private val basicPrepositions = listOf(PrepositionEnum.NAD, PrepositionEnum.ZA, PrepositionEnum.PERED)
    private val allPrepositions = listOf(PrepositionEnum.MEZHDU, PrepositionEnum.SLEVA, PrepositionEnum.SPRAVA)

    private fun baseForm(base: String, prep: PrepositionEnum): String = when (prep) {
        PrepositionEnum.NA, PrepositionEnum.V -> when (base) {
            "корзина" -> "корзине"; "полка" -> "полке"; "стол" -> "столе"
            "дерево" -> "дереве"; "коробка" -> "коробке"; else -> base
        }
        PrepositionEnum.POD, PrepositionEnum.NAD, PrepositionEnum.ZA, PrepositionEnum.PERED -> when (base) {
            "корзина" -> "корзиной"; "полка" -> "полкой"; "стол" -> "столом"
            "дерево" -> "деревом"; "коробка" -> "коробкой"; else -> base
        }
        PrepositionEnum.SLEVA, PrepositionEnum.SPRAVA -> when (base) {
            "корзина" -> "корзины"; "полка" -> "полки"; "стол" -> "стола"
            "дерево" -> "дерева"; "коробка" -> "коробки"; else -> base
        }
        PrepositionEnum.MEZHDU -> when (base) {
            "корзина" -> "корзинами"; "полка" -> "полками"; "стол" -> "столами"
            "дерево" -> "деревьями"; "коробка" -> "коробками"; else -> base
        }
    }

    private fun getAnswer(prep: PrepositionEnum, scene: ScenePair): String =
        "${prep.ruName} ${baseForm(scene.baseNom, prep)}"

    fun generateTasks(config: PrepositionConfig): List<PrepositionTask> {
        val prepositionsToUse = when (config.level) {
            PrepositionLevel.SIMPLE -> simplePrepositions
            PrepositionLevel.BASIC -> simplePrepositions + basicPrepositions
            PrepositionLevel.ALL -> simplePrepositions + basicPrepositions + allPrepositions
        }
        val allScenes = ScenePair.values()

        val combos = mutableListOf<Pair<PrepositionEnum, ScenePair>>()
        for (p in prepositionsToUse) for (s in allScenes) combos.add(Pair(p, s))
        combos.shuffle()

        val total = config.pagesCount * config.tasksCount
        val result = mutableListOf<PrepositionTask>()
        var comboIdx = 0
        repeat(total) {
            val (prep, scene) = if (comboIdx < combos.size) combos[comboIdx++]
            else combos.random() 

            val correctAnswer = getAnswer(prep, scene)
            val wrongOptions = mutableSetOf<String>()
            val wrongPreps = mutableSetOf<PrepositionEnum>()
            var guard = 0
            while (wrongOptions.size < 2 && guard < 50) {
                guard++
                val wrongPrep = prepositionsToUse.random()
                if (wrongPrep != prep) {
                    val wrongAns = getAnswer(wrongPrep, scene)
                    if (wrongAns != correctAnswer) {
                        wrongOptions.add(wrongAns); wrongPreps.add(wrongPrep)
                    }
                }
            }
            result.add(
                PrepositionTask(
                    preposition = prep,
                    scene = scene,
                    question = "Где ${scene.targetNom}?",
                    correctAnswer = correctAnswer,
                    options = (wrongOptions + correctAnswer).shuffled(),
                    wrongPrepositions = wrongPreps.toList()
                )
            )
        }
        return result
    }
}
