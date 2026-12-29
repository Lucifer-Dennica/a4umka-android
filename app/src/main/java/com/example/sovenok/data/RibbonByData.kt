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
        RibbonByLetter("Вв", RibbonByColor.BOTH),
        RibbonByLetter("Йй", RibbonByColor.GREEN),
        RibbonByLetter("Лл", RibbonByColor.BOTH),
        RibbonByLetter("Мм", RibbonByColor.BOTH),
        RibbonByLetter("Нн", RibbonByColor.BOTH),
        RibbonByLetter("Рр", RibbonByColor.BLUE),
        RibbonByLetter("Ўў", RibbonByColor.BLUE),
        RibbonByLetter("Бб", RibbonByColor.BOTH),
        RibbonByLetter("Гг", RibbonByColor.BOTH),
        RibbonByLetter("Дд", RibbonByColor.BOTH),
        RibbonByLetter("Дз", RibbonByColor.GREEN),
        RibbonByLetter("Дж", RibbonByColor.BLUE),
        RibbonByLetter("Зз", RibbonByColor.BOTH),
        RibbonByLetter("Жж", RibbonByColor.BLUE)
    )

    val bottomConsonants = listOf(
        RibbonByLetter("Пп", RibbonByColor.BOTH),
        RibbonByLetter("Хх", RibbonByColor.BOTH),
        RibbonByLetter("Тт", RibbonByColor.BLUE),
        RibbonByLetter("Цц", RibbonByColor.BOTH),
        RibbonByLetter("Чч", RibbonByColor.GREEN),
        RibbonByLetter("Сс", RibbonByColor.BOTH),
        RibbonByLetter("Шш", RibbonByColor.BLUE),
        RibbonByLetter("Кк", RibbonByColor.BOTH),
        RibbonByLetter("Фф", RibbonByColor.BOTH)
    )

    val signs = listOf(
        RibbonByLetter("Ьь", RibbonByColor.WHITE)
    )
}
