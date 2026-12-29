package com.example.sovenok.data

enum class RibbonByColor { RED, BLUE, GREEN, BOTH, WHITE }

data class RibbonByLetter(val char: String, val color: RibbonByColor)

object RibbonByData {
    val topVowels = listOf(
        RibbonByLetter("Аа", RibbonByColor.RED),
        RibbonByLetter("Оо", RibbonByColor.RED),
        RibbonByLetter("Уу", RibbonByColor.RED),
        RibbonByLetter("Ыы", RibbonByColor.RED),
        RibbonByLetter("Ээ", RibbonByColor.RED)
    )

    val bottomVowels = listOf(
        RibbonByLetter("Яя", RibbonByColor.RED),
        RibbonByLetter("Ёё", RibbonByColor.RED),
        RibbonByLetter("Юю", RibbonByColor.RED),
        RibbonByLetter("Іі", RibbonByColor.RED),
        RibbonByLetter("Ее", RibbonByColor.RED)
    )

    val topConsonants = listOf(
        RibbonByLetter("Лл", RibbonByColor.BOTH),
        RibbonByLetter("Мм", RibbonByColor.BOTH),
        RibbonByLetter("Нн", RibbonByColor.BOTH),
        RibbonByLetter("Рр", RibbonByColor.BLUE),
        RibbonByLetter("Йй", RibbonByColor.GREEN),
        RibbonByLetter("Ўў", RibbonByColor.BLUE),
        RibbonByLetter("Бб", RibbonByColor.BOTH),
        RibbonByLetter("Вв", RibbonByColor.BOTH),
        RibbonByLetter("Гг", RibbonByColor.BOTH),
        RibbonByLetter("Дд", RibbonByColor.BLUE),
        RibbonByLetter("Дз", RibbonByColor.GREEN),
        RibbonByLetter("Дж", RibbonByColor.BLUE),
        RibbonByLetter("Зз", RibbonByColor.BOTH),
        RibbonByLetter("Жж", RibbonByColor.BLUE)
    )

    val bottomConsonants = listOf(
        RibbonByLetter("Пп", RibbonByColor.BOTH),
        RibbonByLetter("Фф", RibbonByColor.BOTH),
        RibbonByLetter("Кк", RibbonByColor.BOTH),
        RibbonByLetter("Тт", RibbonByColor.BLUE),
        RibbonByLetter("Цц", RibbonByColor.GREEN),
        RibbonByLetter("Чч", RibbonByColor.GREEN),
        RibbonByLetter("Сс", RibbonByColor.BOTH),
        RibbonByLetter("Шш", RibbonByColor.BLUE),
        RibbonByLetter("Хх", RibbonByColor.BOTH)
    )

    val signs = listOf(
        RibbonByLetter("Ьь", RibbonByColor.WHITE)
    )
}
