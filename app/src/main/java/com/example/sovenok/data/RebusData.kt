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
    
    private val letterToWord: Map<Char, String> = mapOf(
        'А' to "Арбуз", 'Б' to "Бабочка", 'В' to "Велосипед",
        'Г' to "Гриб", 'Д' to "Дом", 'Е' to "Ель",
        'Ё' to "Ёжик", 'Ж' to "Жук", 'З' to "Зебра",
        'И' to "Игрушка", 'Й' to "Йод", 'К' to "Кот",
        'Л' to "Лимон", 'М' to "Мяч", 'Н' to "Носки",
        'О' to "Облако", 'П' to "Пингвин", 'Р' to "Рыба",
        'С' to "Слон", 'Т' to "Торт", 'У' to "Утка",
        'Ф' to "Флаг", 'Х' to "Хлеб", 'Ц' to "Цветок",
        'Ч' to "Часы", 'Ш' to "Шар", 'Щ' to "Щётка",
        'Ъ' to "Ъ", 'Ы' to "Ы", 'Ь' to "Ь",
        'Э' to "Экскаватор", 'Ю' to "Юла", 'Я' to "Яблоко"
    )
    
    private val readyLetters = setOf('Й', 'Ъ', 'Ы', 'Ь')

    fun getParsedWords(input: String): List<String> {
        return input.split("\n")
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() && it.length <= 18 }
    }

    fun getRebusWordsForWord(word: String): List<RebusWord?> {
        val result = mutableListOf<RebusWord?>()
        val usedWords = mutableSetOf<String>()
        val random = kotlin.random.Random(randomSeed)
        
        for (char in word) {
            if (char == ' ') {
                result.add(null)
                continue
            }
            
            val fileName = letterToFile[char]
            val wordName = letterToWord[char] ?: char.toString()
            val isReady = char in readyLetters
            
            if (fileName == null) {
                result.add(null)
                continue
            }
            
            val packNum = when {
                currentPack in 1..4 -> currentPack
                currentPack == 5 -> random.nextInt(1, 5) 
                else -> 1
            }
            
            val assetPath = "Alfavit$packNum/$fileName.png"
            
            val ok = wordName !in usedWords
            if (ok) usedWords.add(wordName)
            
            result.add(RebusWord(wordName, assetPath, isReady))
        }
        return result
    }

    fun getAnswersForWord(word: String): String {
        val rebuses = getRebusWordsForWord(word)
        return rebuses.mapIndexed { index, rebus ->
            val char = word[index]
            if (rebus != null) rebus.word else "буква $char"
        }.joinToString(", ")
    }
    
    fun loadBitmap(context: Context, assetPath: String): Bitmap? {
        return try {
            context.assets.open(assetPath).use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            null
        }
    }
}
