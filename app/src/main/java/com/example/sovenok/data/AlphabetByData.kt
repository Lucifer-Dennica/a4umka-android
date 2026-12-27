package com.example.sovenok.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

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
            'А' to "Аловак", 'Б' to "Бусел", 'В' to "Вожык", 'Г' to "Гусак",
            'Д' to "Дрэва", 'Е' to "Елка", 'Ё' to "Ёрш", 'Ж' to "Жаба", 'З' to "Зубр",
            'І' to "Ігла", 'Й' to "Й", 'К' to "Кот", 'Л' to "Ліса", 'М' to "Малпа",
            'Н' to "Нож", 'О' to "Ордэн", 'П' to "Птушка", 'Р' to "Рыба", 'С' to "Сонца",
            'Т' to "Трус", 'У' to "Указка", 'Ў' to "Воўк", 'Ф' to "Фарба", 'Х' to "Хата",
            'Ц' to "Цукерка", 'Ч' to "Чашка", 'Ш' to "Шарык", 'Ы' to "Ы", 'Ь' to "Мяккі знак",
            'Э' to "Экскаватар", 'Ю' to "Юла", 'Я' to "Яблык"
        ),
        2 to mapOf(
            'А' to "Аўтобус", 'Б' to "Барабан", 'В' to "Вавёрка", 'Г' to "Груша",
            'Д' to "Дом", 'Е' to "Елка", 'Ё' to "Ёгурт", 'Ж' to "Жалуд", 'З' to "Замак",
            'І' to "Іграшка", 'Й' to "Й", 'К' to "Кубікі", 'Л' to "Лампа", 'М' to "Машынка",
            'Н' to "Нажніцы", 'О' to "Ордэн", 'П' to "Парасон", 'Р' to "Ракета", 'С' to "Слон",
            'Т' to "Талерка", 'У' to "Уліт", 'Ў' to "Воўк", 'Ф' to "Флейта", 'Х' to "Хамяк",
            'Ц' to "Цыбуля", 'Ч' to "Чайка", 'Ш' to "Шапка", 'Ы' to "Ы", 'Ь' to "Мяккі знак",
            'Э' to "Экран", 'Ю' to "Юбка", 'Я' to "Якорь"
        )
    )

    private const val TARGET_SIZE = 256
    private const val PADDING_RATIO = 0.06f
    private val normalizedCache = mutableMapOf<String, Bitmap>()

    fun effectivePack(packNum: Int, seed: Long, letter: Char): Int {
        if (packNum in 1..2) return packNum
        if (packNum == 3) {
            val x = (seed * 31L + letter.code.toLong())
            return (1 + ((x % 2).toInt() + 2) % 2) + 1
        }
        return 1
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
        val cacheKey = "${eff}_${fileName}"
        normalizedCache[cacheKey]?.let { return it }

        val raw = openBitmap(context, "Alfavit${eff}By/$fileName.png")
            ?: openBitmap(context, "Alfavit1By/$fileName.png")
            ?: return null

        val trimmed = trimWhite(raw) ?: raw
        val result = normalizeToSquare(trimmed, TARGET_SIZE)
        if (trimmed != raw) trimmed.recycle()
        if (result != raw) raw.recycle()
        normalizedCache[cacheKey] = result
        return result
    }

    private fun openBitmap(context: Context, path: String): Bitmap? = try {
        context.assets.open(path).use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) { null }

    private fun trimWhite(src: Bitmap): Bitmap? {
        val w = src.width
        val h = src.height
        if (w == 0 || h == 0) return null

        var minX = w; var minY = h; var maxX = -1; var maxY = -1
        val px = IntArray(w)

        for (y in 0 until h) {
            src.getPixels(px, 0, w, 0, y, w, 1)
            for (x in 0 until w) {
                val c = px[x]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                if (r < 245 || g < 245 || b < 245) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }

        if (maxX < minX || maxY < minY) return null
        val cw = maxX - minX + 1
        val ch = maxY - minY + 1
        if (cw >= w * 0.95 && ch >= h * 0.95) return null
        return Bitmap.createBitmap(src, minX, minY, cw, ch)
    }

    private fun normalizeToSquare(src: Bitmap, size: Int): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)
        val usable = (size * (1f - PADDING_RATIO)).toInt()
        val scale = minOf(usable.toFloat() / src.width, usable.toFloat() / src.height)
        val w = (src.width * scale).toInt()
        val h = (src.height * scale).toInt()
        val left = (size - w) / 2
        val top = (size - h) / 2
        val rect = RectF(left.toFloat(), top.toFloat(), (left + w).toFloat(), (top + h).toFloat())
        canvas.drawBitmap(src, null, rect, Paint(Paint.FILTER_BITMAP_FLAG))
        return out
    }
}
