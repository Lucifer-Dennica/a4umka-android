package com.example.sovenok.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

data class RebusWord(
    val word: String,
    val assetPath: String,
    val isReadyLetter: Boolean = false
)

object RebusData {
    var currentPack: Int = 1
    var randomSeed: Long = System.currentTimeMillis()

    private val letterToFile: Map<Char, String> = mapOf(
        'А' to "ic_rebus_a", 'Б' to "ic_rebus_b", 'В' to "ic_rebus_v",
        'Г' to "ic_rebus_g", 'Д' to "ic_rebus_d", 'Е' to "ic_rebus_e",
        'Ё' to "ic_rebus_yo", 'Ж' to "ic_rebus_zh", 'З' to "ic_rebus_z",
        'И' to "ic_rebus_i", 'Й' to "ic_rebus_ik", 'К' to "ic_rebus_k",
        'Л' to "ic_rebus_l", 'М' to "ic_rebus_m", 'Н' to "ic_rebus_n",
        'О' to "ic_rebus_o", 'П' to "ic_rebus_p", 'Р' to "ic_rebus_r",
        'С' to "ic_rebus_s", 'Т' to "ic_rebus_t", 'У' to "ic_rebus_u",
        'Ф' to "ic_rebus_f", 'Х' to "ic_rebus_h", 'Ц' to "ic_rebus_c",
        'Ч' to "ic_rebus_ch", 'Ш' to "ic_rebus_sh", 'Щ' to "ic_rebus_shch",
        'Ъ' to "ic_rebus_1", 'Ы' to "ic_rebus_2", 'Ь' to "ic_rebus_3",
        'Э' to "ic_rebus_e2", 'Ю' to "ic_rebus_yu", 'Я' to "ic_rebus_ya"
    )

    private val readyLetters = setOf('Ъ', 'Ы', 'Ь')

    private val pack1 = mapOf( 
        'А' to "Арбуз", 'Б' to "Бабочка", 'В' to "Велосипед", 'Г' to "Гриб",
        'Д' to "Дом", 'Е' to "Ель", 'Ё' to "Ёжик", 'Ж' to "Жук", 'З' to "Зебра",
        'И' to "Игрушка", 'Й' to "Йод", 'К' to "Кот", 'Л' to "Лимон", 'М' to "Мяч",
        'Н' to "Носки", 'О' to "Облако", 'П' to "Пингвин", 'Р' to "Рыба", 'С' to "Слон",
        'Т' to "Торт", 'У' to "Утка", 'Ф' to "Флаг", 'Х' to "Хлеб", 'Ц' to "Цветок",
        'Ч' to "Часы", 'Ш' to "Шар", 'Щ' to "Щётка", 'Э' to "Экскаватор", 'Ю' to "Юла",
        'Я' to "Яблоко"
    )
    private val pack2 = mapOf( 
        'А' to "Акула", 'Б' to "Белка", 'В' to "Волк", 'Г' to "Гусь", 'Д' to "Дельфин",
        'Е' to "Енот", 'Ё' to "Ёжик", 'Ж' to "Жираф", 'З' to "Заяц", 'И' to "Игуана",
        'Й' to "Йоркширский терьер",
        'К' to "Кот", 'Л' to "Лев", 'М' to "Медведь", 'Н' to "Носорог", 'О' to "Обезьяна",
        'П' to "Попугай", 'Р' to "Рыба", 'С' to "Слон", 'Т' to "Тигр", 'У' to "Улитка",
        'Ф' to "Фламинго", 'Х' to "Хомяк", 'Ц' to "Цыплёнок", 'Ч' to "Черепаха",
        'Ш' to "Шимпанзе", 'Щ' to "Щука", 'Э' to "Эму", 'Ю' to "Юзу", 
        'Я' to "Ящерица" 
    )
    private val pack3 = mapOf(  
        'А' to "Арбуз", 'Б' to "Банан", 'В' to "Виноград", 'Г' to "Груша", 'Д' to "Дыня",
        'Е' to "Ежевика", 'Ё' to "Ёжик", 
        'Ж' to "Жимолость", 'З' to "Земляника", 'И' to "Инжир",
        'Й' to "Йогурт", 
        'К' to "Клубника", 'Л' to "Лимон", 'М' to "Манго", 'Н' to "Нектарин",
        'О' to "Огурец", 'П' to "Персик", 'Р' to "Редис", 'С' to "Слива", 'Т' to "Тыква",
        'У' to "Укроп", 'Ф' to "Фейхоа", 'Х' to "Хурма", 'Ц' to "Цветная капуста",
        'Ч' to "Черника", 'Ш' to "Шиповник", 'Щ' to "Щавель", 'Э' to "Экзотический фрукт", 
        'Ю' to "Юла", 'Я' to "Яблоко"
    )
    private val pack4 = mapOf(  
        'А' to "Автобус", 'Б' to "Барабан", 'В' to "Велосипед", 'Г' to "Гармошка",
        'Д' to "Домик", 'Е' to "Ёлочная игрушка", 
        'Ё' to "Ёжик", 'Ж' to "Желудь", 'З' to "Зонтик", 'И' to "Паровозик",
        'Й' to "Йод",
        'К' to "Кубики", 'Л' to "Лопатка", 'М' to "Машинка", 'Н' to "Ножницы",
        'О' to "Обруч", 'П' to "Пирамидка", 'Р' to "Резинка", 'С' to "Скакалка",
        'Т' to "Тарелка", 'У' to "Утюжок", 'Ф' to "Флажок", 'Х' to "Хлопушка",
        'Ц' to "Цветок", 'Ч' to "Чашка", 'Ш' to "Шарик", 'Щ' to "Щётка",
        'Э' to "Экскаватор", 'Ю' to "Юла", 'Я' to "Якорь"
    )

    private val packs: Map<Int, Map<Char, String>> = mapOf(
        1 to pack1, 2 to pack2, 3 to pack3, 4 to pack4
    )

    fun getParsedWords(input: String): List<String> =
        input.split("\n").map { it.trim().uppercase() }
            .filter { it.isNotBlank() && it.length in 2..10 }

    private fun resolvePack(): Int =
        if (currentPack in 1..4) currentPack
        else kotlin.random.Random(randomSeed).nextInt(1, 5)

    fun getRebusWordsForWord(word: String): List<RebusWord?> {
        val result = mutableListOf<RebusWord?>()
        val usedWords = mutableSetOf<String>()
        for (char in word) {
            if (char == ' ') {
                result.add(null)
                continue
            }
            val fileName = letterToFile[char]
            if (fileName == null) {
                result.add(null)
                continue
            }
            val packNum = resolvePack()
            val isReady = char in readyLetters
            val wordName = if (isReady) char.toString()
                else packs[packNum]?.get(char) ?: char.toString()

            if (!isReady && wordName in usedWords) {
                val altCandidates = (1..4).filter { it != packNum }
                val alt = if (altCandidates.isEmpty()) null else altCandidates.random()
                val altWord = if (alt != null) packs[alt]?.get(char) else null
                if (altWord != null && altWord !in usedWords) {
                    result.add(RebusWord(altWord, "Alfavit$alt/$fileName.png", false))
                    usedWords.add(altWord)
                    continue
                }
            }
            result.add(RebusWord(wordName, "Alfavit$packNum/$fileName.png", isReady))
            usedWords.add(wordName)
        }
        return result
    }

    fun getAnswersForWord(word: String): String {
        val rebuses = getRebusWordsForWord(word)
        return rebuses.mapIndexed { index, rebus ->
            val char = word[index]
            if (rebus != null && !rebus.isReadyLetter) rebus.word else "буква $char"
        }.joinToString(", ")
    }

    fun loadBitmap(context: Context, assetPath: String): Bitmap? =
        try {
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            null
        }
}
