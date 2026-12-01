package com.example.sovenok.data

enum class FunnyStoryTheme { ALL, FAIRY_TALE, ABOUT_ME, ADVENTURE, ANIMALS }
enum class FunnyStoryWriter { ADULT, CHILD }

data class FunnyStory(
    val title: String,
    val theme: FunnyStoryTheme,
    val questions: List<String>,       
    val childQuestions: List<String>,   
    val template: String
) {
    fun questionsFor(writer: FunnyStoryWriter): List<String> =
        if (writer == FunnyStoryWriter.CHILD && childQuestions.isNotEmpty()) childQuestions else questions
}

data class FunnyStoryConfig(
    val theme: FunnyStoryTheme = FunnyStoryTheme.ALL,
    val count: Int = 3,
    val writer: FunnyStoryWriter = FunnyStoryWriter.ADULT,
    val isBlackAndWhite: Boolean = false,
    val currentStories: List<FunnyStory> = emptyList(),
    val customStories: List<FunnyStory> = emptyList(),
    val includeCustom: Boolean = false
)
