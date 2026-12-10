package com.example.sovenok.data

data class SimpleRebusWord(val word: String, val emojis: List<String>)

object SimpleRebusData {
    val threeLetters = listOf(
        SimpleRebusWord("КОТ", listOf("🐱", "☁️", "🐯")),
        SimpleRebusWord("ДОМ", listOf("🏠", "☁️", "🐭")),
        SimpleRebusWord("ЛУК", listOf("🦊", "🦆", "🐱")),
        SimpleRebusWord("СОН", listOf("🐘", "☁️", "🦏")),
        SimpleRebusWord("МАК", listOf("🐭", "🚌", "🐱")),
        SimpleRebusWord("РАК", listOf("🐟", "🚌", "🐱")),
        SimpleRebusWord("МЁД", listOf("🐭", "🦔", "🏠")),
        SimpleRebusWord("ЛЕС", listOf("🦊", "🌲", "🐘")),
        SimpleRebusWord("ЖУК", listOf("🦒", "🦆", "🐱")),
        SimpleRebusWord("НОС", listOf("🦏", "☁️", "🐘")),
        SimpleRebusWord("РОТ", listOf("🐟", "🌰", "🐯")),
        SimpleRebusWord("СОК", listOf("🧀", "👓", "🐱")),
        SimpleRebusWord("МИР", listOf("🐭", "🧸", "🐟")),
        SimpleRebusWord("ДУБ", listOf("🏠", "🦆", "🦋")),
        SimpleRebusWord("ХОД", listOf("🍞", "☁️", "🏠")),
        SimpleRebusWord("ЧАС", listOf("⏰", "🍉", "🐘")),
        SimpleRebusWord("ШАГ", listOf("🎈", "🍉", "🍄")),
        SimpleRebusWord("ПЁС", listOf("🐧", "🦔", "🐘")),
        SimpleRebusWord("ЯМА", listOf("🍎", "🐭", "🍉")),
        SimpleRebusWord("ДУШ", listOf("🏠", "🦆", "🎈")),
        SimpleRebusWord("КОМ", listOf("🐱", "☁️", "🐭")),
        SimpleRebusWord("ЛАК", listOf("🦊", "🍉", "🐱")),
        SimpleRebusWord("КИТ", listOf("🐱", "🧸", "🐯")),
        SimpleRebusWord("СОМ", listOf("🧀", "☁️", "🐭")),
        SimpleRebusWord("ЛЕВ", listOf("🦊", "🦔", "🐺")),
        SimpleRebusWord("РОГ", listOf("🐟", "🌰", "🍄")),
        SimpleRebusWord("НОЖ", listOf("🦏", "☁️", "🦒")),
        SimpleRebusWord("ПАР", listOf("🐧", "🍉", "🦞")),
        SimpleRebusWord("ШАР", listOf("🎈", "🍉", "🦞")),
        SimpleRebusWord("ЭХО", listOf("🍦", "🍞", "☁️"))  
    )

    val threeFourLetters = listOf(
        SimpleRebusWord("ЛИСА", listOf("🦊", "🧸", "🐘", "🍉")),
        SimpleRebusWord("ЛУНА", listOf("🦊", "🦆", "🦏", "🍉")),
        SimpleRebusWord("РОЗА", listOf("🐟", "☁️", "🦓", "🍉")),
        SimpleRebusWord("ЗИМА", listOf("🦓", "🧸", "🐭", "🍉")),
        SimpleRebusWord("КОЗА", listOf("🐱", "☁️", "🦓", "🍉")),
        SimpleRebusWord("СЛОН", listOf("🐘", "🦊", "☁️", "🦏")),
        SimpleRebusWord("ТИГР", listOf("🐯", "🧸", "🍄", "🐟")),
        SimpleRebusWord("ГРИБ", listOf("🍄", "🐟", "🧸", "🦋")),
        SimpleRebusWord("МОРЕ", listOf("🐭", "☁️", "🐟", "🌲")),
        SimpleRebusWord("НОГИ", listOf("🦏", "☁️", "🍄", "🧸")),
        SimpleRebusWord("ОКНО", listOf("☁️", "🐱", "🦏", "☁️")),
        SimpleRebusWord("ПАРК", listOf("🐧", "🍉", "🐟", "🐱")),
        SimpleRebusWord("РЕКА", listOf("🐟", "🌲", "🐱", "🍉")),
        SimpleRebusWord("СТУЛ", listOf("🐘", "🐯", "🦆", "🦊")),
        SimpleRebusWord("ВЕЕР", listOf("🚲", "🌲", "🌲", "🐟")),
        SimpleRebusWord("КАША", listOf("🐱", "🍉", "🎈", "🍉")),
        SimpleRebusWord("МАМА", listOf("🐭", "🍉", "🐭", "🍉")),
        SimpleRebusWord("ПАПА", listOf("🐧", "🍉", "🐧", "🍉")),
        SimpleRebusWord("САНИ", listOf("🐘", "🍉", "🦏", "🧸")),
    
        SimpleRebusWord("КРОТ", listOf("🐱", "🐟", "☁️", "🐯")),
        SimpleRebusWord("СЛОН", listOf("🧀", "🦊", "☁️", "🦏")),
        SimpleRebusWord("ТИГР", listOf("🐯", "🧸", "🍄", "🐟")),
        SimpleRebusWord("ВОЛК", listOf("🐺", "☁️", "🦊", "🐱")),
        SimpleRebusWord("УТКА", listOf("🦆", "🐯", "🐱", "🍎")),
        SimpleRebusWord("ЛИСА", listOf("🦊", "🧸", "🧀", "🍎")),
        SimpleRebusWord("КОЗА", listOf("🐱", "☁️", "🦓", "🍎")),
        SimpleRebusWord("ЗИМА", listOf("🦓", "🧸", "🐭", "🍎")),
        SimpleRebusWord("ЛЕТО", listOf("🦊", "🦔", "🐯", "☁️")),
        SimpleRebusWord("МОРЕ", listOf("🐭", "☁️", "🐟", "🦔")),
        SimpleRebusWord("ГОРА", listOf("🍄", "☁️", "🐟", "🍎")),
        SimpleRebusWord("НЕБО", listOf("🦏", "🦔", "🐝", "☁️")),
        SimpleRebusWord("ВОДА", listOf("🐺", "☁️", "🏠", "🍎")),
        SimpleRebusWord("РУКА", listOf("🐟", "🦆", "🐱", "🍎")),
        SimpleRebusWord("НОГА", listOf("🦏", "☁️", "🍄", "🍎")),
        SimpleRebusWord("СТУЛ", listOf("🧀", "🐯", "🦆", "🦊")),
        SimpleRebusWord("ОКНО", listOf("☁️", "🐱", "🦏", "☁️")),
        SimpleRebusWord("ИГЛА", listOf("🧸", "🍄", "🦊", "🍎")),
        SimpleRebusWord("ПАЗЛ", listOf("🐧", "🍎", "🦓", "🦊")),
        SimpleRebusWord("ВЕЕР", listOf("🚲", "🦔", "🌲", "🐟")),
        SimpleRebusWord("КАША", listOf("🐱", "🍉", "🎈", "🍉")),
        SimpleRebusWord("МАМА", listOf("🐭", "🍉", "🐭", "🍉")),
        SimpleRebusWord("ПАПА", listOf("🐧", "🍉", "🐧", "🍉")),
        SimpleRebusWord("САНИ", listOf("🐘", "🍉", "🦏", "🧸"))
    )

    fun getRandomWords(length: SimpleRebusLength, count: Int): List<SimpleRebusWord> {
        val source = if (length == SimpleRebusLength.THREE) threeLetters else threeFourLetters
        return source.shuffled().take(count)
    }
}
