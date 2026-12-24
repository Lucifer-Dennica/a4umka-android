package com.example.sovenok.data

enum class RibbonByColor { RED, BLUE, GREEN, BOTH, WHITE }

data class RibbonByLetter(val char: String, val color: RibbonByColor)

object RibbonByData {
    val topVowels = listOf(
        RibbonLetter("Аа", RibbonByColor.RED),
        RibbonLetter("Оо", RibbonByColor.RED),
        RibbonLetter("Уу", RibbonByColor.RED),
        RibbonLetter("Ыы", RibbonByColor.RED),
        RibbonLetter("Ээ", RibbonByColor.RED)
    )
    
    val bottomVowels = listOf(
        RibbonLetter("Яя", RibbonByColor.RED),
        RibbonLetter("Ёё", RibbonByColor.RED),
        RibbonLetter("Юю", RibbonByColor.RED),
        RibbonLetter("Ии", RibbonByColor.RED),
        RibbonLetter("Ее", RibbonByColor.RED)
    )

    val topConsonants = listOf(
        RibbonLetter("Лл", RibbonByColor.BOTH),
        RibbonLetter("Мм", RibbonByColor.BOTH),
        RibbonLetter("Нн", RibbonByColor.BOTH),
        RibbonLetter("Рр", RibbonByColor.BOTH),
        RibbonLetter("Йй", RibbonByColor.GREEN),
        RibbonLetter("Бб", RibbonByColor.BOTH),
        RibbonLetter("Вв", RibbonByColor.BOTH),
        RibbonLetter("Гг", RibbonByColor.BOTH),
        RibbonLetter("Дд", RibbonByColor.BOTH),
        RibbonLetter("Жж", RibbonByColor.BLUE),
        RibbonLetter("Зз", RibbonByColor.BOTH)
    )
    
    val bottomConsonants = listOf(
        RibbonLetter("Пп", RibbonByColor.BOTH),
        RibbonLetter("Фф", RibbonByColor.BOTH),
        RibbonLetter("Кк", RibbonByColor.BOTH),
        RibbonLetter("Тт", RibbonByColor.BOTH),
        RibbonLetter("Шш", RibbonByColor.BLUE),
        RibbonLetter("Сс", RibbonByColor.BOTH),
        RibbonLetter("Хх", RibbonByColor.BOTH),
        RibbonLetter("Цц", RibbonByColor.BLUE),
        RibbonLetter("Чч", RibbonByColor.GREEN),
        RibbonLetter("Щщ", RibbonByColor.GREEN)
    )

    val signs = listOf(
        RibbonLetter("Ьь", RibbonByColor.WHITE),
        RibbonLetter("Ъъ", RibbonByColor.WHITE)
    )
}
