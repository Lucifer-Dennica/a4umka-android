package com.example.sovenok.data

import kotlin.random.Random

data class AlphabetLetter(
    val char: Char,
    val uppercase: String,
    val lowercase: String,
    val word: String
)

object AlphabetData {
    // Статичный список для UI (выбор диапазона букв) — не меняется
    val russianAlphabet = listOf(
        AlphabetLetter('А', "А", "а", "Арбуз"),
        AlphabetLetter('Б', "Б", "б", "Бабочка"),
        AlphabetLetter('В', "В", "в", "Виноград"),
        AlphabetLetter('Г', "Г", "г", "Гриб"),
        AlphabetLetter('Д', "Д", "д", "Дом"),
        AlphabetLetter('Е', "Е", "е", "Ель"),
        AlphabetLetter('Ё', "Ё", "ё", "Ёжик"),
        AlphabetLetter('Ж', "Ж", "ж", "Жук"),
        AlphabetLetter('З', "З", "з", "Зебра"),
        AlphabetLetter('И', "И", "и", "Игрушка"),
        AlphabetLetter('Й', "Й", "й", "Йогурт"),
        AlphabetLetter('К', "К", "к", "Кот"),
        AlphabetLetter('Л', "Л", "л", "Лиса"),
        AlphabetLetter('М', "М", "м", "Мяч"),
        AlphabetLetter('Н', "Н", "н", "Носорог"),
        AlphabetLetter('О', "О", "о", "Облако"),
        AlphabetLetter('П', "П", "п", "Пингвин"),
        AlphabetLetter('Р', "Р", "р", "Рыба"),
        AlphabetLetter('С', "С", "с", "Слон"),
        AlphabetLetter('Т', "Т", "т", "Тигр"),
        AlphabetLetter('У', "У", "у", "Утка"),
        AlphabetLetter('Ф', "Ф", "ф", "Фонарь"),
        AlphabetLetter('Х', "Х", "х", "Хлеб"),
        AlphabetLetter('Ц', "Ц", "ц", "Цветок"),
        AlphabetLetter('Ч', "Ч", "ч", "Часы"),
        AlphabetLetter('Ш', "Ш", "ш", "Шар"),
        AlphabetLetter('Щ', "Щ", "щ", "Щенок"),
        AlphabetLetter('Ъ', "Ъ", "ъ", "подЪезд"),
        AlphabetLetter('Ы', "Ы", "ы", "сЫр"),
        AlphabetLetter('Ь', "Ь", "ь", "медведЬ"),
        AlphabetLetter('Э', "Э", "э", "Эскимо"),
        AlphabetLetter('Ю', "Ю", "ю", "Юбка"),
        AlphabetLetter('Я', "Я", "я", "Якорь")
    )

    // Динамические слова по наборам (те же что в ребусе)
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
        'Ш' to "Шимпанзе", 'Щ' to "Щука", 'Э' to "Эму", 'Ю' to "Юла",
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
        'Ю' to "Юзу", 'Я' to "Яблоко"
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

    fun getLettersByRange(startIndex: Int, endIndex: Int, filter: AlphabetFilter): List<AlphabetLetter> {
        val safeStart = startIndex.coerceIn(0, russianAlphabet.size - 1)
        val safeEnd = endIndex.coerceIn(safeStart, russianAlphabet.size - 1)
        
        return russianAlphabet.subList(safeStart, safeEnd + 1).filter {
            when (filter) {
                AlphabetFilter.ALL -> true
                AlphabetFilter.VOWELS -> it.char in listOf('А', 'Е', 'Ё', 'И', 'О', 'У', 'Ы', 'Э', 'Ю', 'Я')
                AlphabetFilter.CONSONANTS -> it.char !in listOf('А', 'Е', 'Ё', 'И', 'О', 'У', 'Ы', 'Э', 'Ю', 'Я', 'Ъ', 'Ь')
            }
        }
    }

    // Новый метод: возвращает буквы со словами из выбранного набора
    fun getLettersByRangeWithPack(startIndex: Int, endIndex: Int, filter: AlphabetFilter, iconPack: Int): List<AlphabetLetter> {
        val baseLetters = getLettersByRange(startIndex, endIndex, filter)
        
        return baseLetters.map { letter ->
            val packNum = if (iconPack in 1..4) iconPack else Random.nextInt(1, 5)
            val word = packs[packNum]?.get(letter.char) ?: letter.word
            AlphabetLetter(letter.char, letter.uppercase, letter.lowercase, word)
        }
    }
}
