package com.example.sovenok.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

object AlphabetByData {
    data class AlphabetByLetter(
        val uppercase: String,
        val lowercase: String,
        val word: String,
        val emoji: String,
        val packNum: Int
    )

    val belarusianAlphabet = listOf(
        "А", "Б", "В", "Г", "Д", "Е", "Ё", "Ж", "З", "І", "Й", "К", "Л", "М", "Н", "О", "П", "Р", "С", "Т", "У", "Ў", "Ф", "Х", "Ц", "Ч", "Ш", "Ы", "Ь", "Э", "Ю", "Я"
    )

    private val letterToFile: Map<Char, String> = mapOf(
        'А' to "ic_rebus_a", 'Б' to "ic_rebus_b", 'В' to "ic_rebus_v",
        'Г' to "ic_rebus_g", 'Д' to "ic_rebus_d", 'Е' to "ic_rebus_e",
        'Ё' to "ic_rebus_yo", 'Ж' to "ic_rebus_zh", 'З' to "ic_rebus_z",
        'І' to "ic_rebus_i", 'Й' to "ic_rebus_ik", 'К' to "ic_rebus_k",
        'Л' to "ic_rebus_l", 'М' to "ic_rebus_m", 'Н' to "ic_rebus_n",
        'О' to "ic_rebus_o", 'П' to "ic_rebus_p", 'Р' to "ic_rebus_r",
        'С' to "ic_rebus_s", 'Т' to "ic_rebus_t", 'У' to "ic_rebus_u",
        'Ў' to "ic_rebus_u_short", 'Ф' to "ic_rebus_f", 'Х' to "ic_rebus_h",
        'Ц' to "ic_rebus_c", 'Ч' to "ic_rebus_ch", 'Ш' to "ic_rebus_sh",
        'Ы' to "ic_rebus_1", 'Ь' to "ic_rebus_2", 'Э' to "ic_rebus_e2",
        'Ю' to "ic_rebus_yu", 'Я' to "ic_rebus_ya"
    )

    private val letterToWordByPack: Map<Int, Map<Char, String>> = mapOf(
        1 to mapOf(
            'А' to "Аўтобус", 'Б' to "Барабан", 'В' to "Вавёрка", 'Г' to "Груша",
            'Д' to "Дом", 'Е' to "Елка", 'Ё' to "Ёжык", 'Ж' to "Жаба", 'З' to "Заяц",
            'І' to "Ігла", 'Й' to "Ёгурт", 'К' to "Кот", 'Л' to "Ліса", 'М' to "Мыш",
            'Н' to "Нож", 'О' to "Ордэн", 'П' to "Птушка", 'Р' to "Рыба", 'С' to "Сонца",
            'Т' to "Тыгр", 'У' to "Утка", 'Ў' to "Воўк", 'Ф' to "Флаг", 'Х' to "Хата",
            'Ц' to "Цукерка", 'Ч' to "Чайка", 'Ш' to "Шары", 'Ы' to "Ы", 'Ь' to "Мяккі знак",
            'Э' to "Экран", 'Ю' to "Юла", 'Я' to "Яблык"
        ),
        2 to mapOf(
            'А' to "Антылопа", 'Б' to "Бусел", 'В' to "Воўк", 'Г' to "Гусь",
            'Д' to "Дэльфін", 'Е' to "Енот", 'Ё' to "Ёж", 'Ж' to "Жаба", 'З' to "Заяц",
            'І' to "Ігуана", 'Й' to "Ёркшыр", 'К' to "Кот", 'Л' to "Леў", 'М' to "Мядзведзь",
            'Н' to "Нарвал", 'О' to "Ордэн", 'П' to "Папугай", 'Р' to "Рыба", 'С' to "Слон",
            'Т' to "Тыгр", 'У' to "Уліт", 'Ў' to "Воўк", 'Ф' to "Фламінга", 'Х' to "Хамяк",
            'Ц' to "Цыплё", 'Ч' to "Чарапаха", 'Ш' to "Шымпанзэ", 'Ы' to "Ы", 'Ь' to "Мяккі знак",
            'Э' to "Эму", 'Ю' to "Юла", 'Я' to "Ягуар"
        ),
        3 to mapOf(
            'А' to "Ананас", 'Б' to "Банан", 'В' to "Вінаград", 'Г' to "Груша",
            'Д' to "Дыня", 'Е' to "Ежывіца", 'Ё' to "Ягады", 'Ж' to "Жыта", 'З' to "Зямляніца",
            'І' to "Інжыр", 'Й' to "Ёгурт", 'К' to "Ківі", 'Л' to "Лімон", 'М' to "Маліна",
            'Н' to "Нектарын", 'О' to "Ордэн", 'П' to "Персік", 'Р' to "Рэдька", 'С' to "Сліва",
            'Т' to "Тыква", 'У' to "Урюк", 'Ў' to "Воўк", 'Ф' to "Фейхоа", 'Х' to "Хурма",
            'Ц' to "Цыбуля", 'Ч' to "Чарніца", 'Ш' to "Шыпшына", 'Ы' to "Ы", 'Ь' to "Мяккі знак",
            'Э' to "Экзатыка", 'Ю' to "Юзу", 'Я' to "Яблык"
        ),
        4 to mapOf(
            'А' to "Аўтобус", 'Б' to "Барабан", 'В' to "Веласіпед", 'Г' to "Гармонік",
            'Д' to "Домік", 'Е' to "Ёлачцая цацка", 'Ё' to "Ёжык-цацка", 'Ж' to "Жалуд", 'З' to "Зонтык",
            'І' to "Іграшка", 'Й' to "Ёгурт", 'К' to "Кубікі", 'Л' to "Лапата", 'М' to "Машынка",
            'Н' to "Нажніцы", 'О' to "Ордэн", 'П' to "Пірамідка", 'Р' to "Рэзінавая цацка", 'С' to "Савок",
            'Т' to "Талерка", 'У' to "Ўцюг", 'Ў' to "Воўк-цацка", 'Ф' to "Флажок", 'Х' to "Хлапушка",
            'Ц' to "Цявяткі", 'Ч' to "Чашка", 'Ш' to "Шарык", 'Ы' to "Ы", 'Ь' to "Мяккі знак",
            'Э' to "Экскаватар", 'Ю' to "Юла", 'Я' to "Якар"
        )
    )

    fun effectivePack(packNum: Int, seed: Long, letter: Char): Int {
        if (packNum in 1..4) return packNum
        val x = (seed * 31L + letter.code.toLong())
        return (1 + ((x % 4).toInt() + 4) % 4)
    }

    fun getLettersByRangeWithPack(
        startIndex: Int,
        endIndex: Int,
        filter: AlphabetByFilter,
        packNum: Int,
        seed: Long = 0L
    ): List<AlphabetByLetter> {
        val letters = belarusianAlphabet.filterIndexed { index, _ ->
            index in startIndex..endIndex
        }

        val filtered = when (filter) {
            AlphabetByFilter.ALL -> letters
            AlphabetByFilter.VOWELS -> letters.filter { it[0] in setOf('А', 'Е', 'Ё', 'І', 'О', 'У', 'Ў', 'Э', 'Ю', 'Я') }
            AlphabetByFilter.CONSONANTS -> letters.filter { it[0] !in setOf('А', 'Е', 'Ё', 'І', 'О', 'У', 'Ў', 'Э', 'Ю', 'Я', 'Ы', 'Ь') }
        }

        return filtered.map { letter ->
            val eff = effectivePack(packNum, seed, letter[0])
            AlphabetByLetter(
                uppercase = letter,
                lowercase = letter.lowercase(),
                word = letterToWordByPack[eff]?.get(letter[0]) ?: "",
                emoji = letterToFile[letter[0]] ?: "",
                packNum = eff
            )
        }
    }

    fun loadImageFromAssets(context: Context, letter: Char, packNum: Int, seed: Long = 0L): Bitmap? {
        val fileName = letterToFile[letter] ?: return null
        val eff = effectivePack(packNum, seed, letter)
        val primaryPath = "Alfavit${eff}By/$fileName.png"
        try {
            val inputStream = context.assets.open(primaryPath)
            return BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            if (eff != 1) {
                try {
                    val fallbackPath = "Alfavit1By/$fileName.png"
                    val inputStream = context.assets.open(fallbackPath)
                    return BitmapFactory.decodeStream(inputStream)
                } catch (e2: Exception) {
                    return null
                }
            }
            return null
        }
    }
}
