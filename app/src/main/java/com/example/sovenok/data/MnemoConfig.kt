package com.example.sovenok.data

enum class MnemoMode {
    READY_TABLE,       
    DRAW_YOURSELF,      
    DESCRIPTIVE_STORY   
}

enum class MnemoTheme(val title: String) {
    ALL("Все темы"),
    AUTUMN("Осень"),
    WINTER("Зима"),
    SPRING("Весна"),
    SUMMER("Лето"),
    POTESHKI("Потешки"),
    SKAZKI("Сказки"),
    ANIMALS("Про животных"),
    PROFESSIONS("Профессии"),  
    MISC("Разное")
}

enum class MnemoAge(val title: String, val cellsCount: Int) {
    AGE_4_5("4–5 лет", 4),   
    AGE_5_6("5–6 лет", 6),    
    AGE_6_7("6–7 лет", 9)     
}

enum class MnemoType(val title: String) {
    POEM("Стих"),
    TALE("Сказка"),
    STORY("Рассказ"),
    POTESHKA("Потешка"),
    DESCRIPTIVE("Описательный рассказ")
}

enum class DescriptiveCategory(val title: String, val emoji: String) {
    VEGETABLES("Овощи", "🥕"),
    FRUITS("Фрукты", "🍎"),
    ANIMALS("Животные", "🐻"),
    BIRDS("Птицы", "🐦"),
    TOYS("Игрушки", "🧸"),
    TRANSPORT("Транспорт", "🚗"),
    CLOTHES("Одежда", "👕")
}

data class MnemoLine(
    val text: String,
    val emoji: String
)

data class MnemoText(
    val id: String,
    val title: String,
    val theme: MnemoTheme,
    val age: MnemoAge,
    val type: MnemoType,
    val lines: List<MnemoLine>
) {
    val cellsCount: Int get() = age.cellsCount
}

data class DescriptiveScheme(
    val id: String,
    val title: String,           
    val category: DescriptiveCategory,
    val emoji: String            
)

data class QuestionPlan(
    val questions: List<String>,
    val icons: List<String>
)

data class MnemoConfig(
    val mode: MnemoMode = MnemoMode.READY_TABLE,
    val theme: MnemoTheme = MnemoTheme.ALL,
    val selectedText: MnemoText? = null,
    val showText: Boolean = true,
    val descriptiveCategory: DescriptiveCategory = DescriptiveCategory.VEGETABLES,
    val selectedSchemeId: String? = null,
    val selectedSchemeId2: String? = null,
    val descriptiveSheetsCount: Int = 1,
    val randomSeed: Long = System.currentTimeMillis(),
    val enabledAges: Set<MnemoAge> = MnemoAge.values().toSet(),  
    val multiSelectMode: Boolean = false,  
    val selectedTextIds: Set<String> = emptySet(),
    val multiSelectSchemes: Boolean = false,
    val selectedSchemeIds: Set<String> = emptySet(),
    val imagesVersion: Int = 0
)
