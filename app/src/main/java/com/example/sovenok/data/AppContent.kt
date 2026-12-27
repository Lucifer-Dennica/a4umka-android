package com.example.sovenok.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.sovenok.data.LocaleManager
import com.example.sovenok.data.LocalizedStrings

data class Category(val id: String, val title: String, val icon: ImageVector, val isReady: Boolean = true)
data class TaskItem(
    val id: String, 
    val title: String, 
    val description: String,
    val emoji: String = "",
    val isInteractive: Boolean = false
)

object AppContent {
    fun getCategories(lang: LocaleManager.Language): List<Category> = listOf(
        Category("reading", if (lang == LocaleManager.Language.RU) "Чтение (Русский язык)" else "Чытанне (Руская мова)", Icons.Default.MenuBook, isReady = true),
        Category("reading-by", if (lang == LocaleManager.Language.RU) "Чтение (Белорусский язык)" else "Чытанне (Беларуская мова)", Icons.Default.MenuBook, isReady = true),
        Category("hand", "Рука и моторика", Icons.Default.Edit, isReady = false),
        Category("logic", "Логика и внимание", Icons.Default.Extension, isReady = false),
        Category("math", "Математика", Icons.Default.Calculate, isReady = false),
        Category("world", "Окружающий мир", Icons.Default.Public, isReady = false),
        Category("english", "Английский", Icons.Default.Translate, isReady = false),
        Category("parents", "Родителям", Icons.Default.FamilyRestroom, isReady = false)
    )
    private val readingTasks = listOf(
        TaskItem("alphabet_poster", "Алфавит-плакат", "Генератор плакатов и карточек с буквами", "🔤"),
        TaskItem("letter_ribbon", "Лента букв", "Гласные и согласные, звонкие и глухие", "🏷️", isInteractive = true),
        TaskItem("syllables", "Слоги и слова", "Чтение по слогам с дугами и точками", "📖"),
        TaskItem("comprehension", "Чтение с вопросами", "Тексты для проверки понимания прочитанного", "📝"),
        TaskItem("copying", "Тексты для списывания", "Тексты и линованные листы для письма", "✍️"),
        TaskItem("diary", "Читательский дневник", "Шаблоны для заполнения после прочтения книг", "📚"),
        TaskItem("booklet", "Книжка-малышка", "Сложи лист А4 в мини-книжку на 8 страниц", "📕"),
        TaskItem("syllable_tables", "Слоговые таблицы", "Тренажёр для чтения слогов по строкам", "🔡"),
        TaskItem("assemble_word", "Собери слово", "Соедини слоги, картинки и карточки", "🧩"),
        TaskItem("fillword", "Филворд из своих слов", "Спрячь свои слова в сетке букв", "🔍", isInteractive = true),
        TaskItem("fillword_kids", "Филворд для малышей", "Готовый детский словарь с картинками", "🧸"),
        TaskItem("funny_stories", "Весёлые истории", "Игра в чепуху: впиши слова и читай", "🤪", isInteractive = true),
        TaskItem("rebus_custom", "Ребус из своего слова", "Зашифруй слово по первым буквам картинок", "🖼️", isInteractive = true),
        TaskItem("simple_rebus", "Ребусы", "Готовые ребусы по первым буквам", "🧩"),
        TaskItem("letter_math", "Сложи слово", "Примеры с буквами: прибавь и убери", "➕", isInteractive = true),
        TaskItem("proverb_order", "Собери пословицу", "Расставь месяцы и дни недели по порядку", "🗣️", isInteractive = true),
        TaskItem("fairy_tales", "Назови сказку правильно", "Викторина по перепутанным названиям", "🏰", isInteractive = true),
        TaskItem("anagrams", "Анаграммы", "Переставь слоги или буквы, чтобы получилось слово", "🔄", isInteractive = true),
        TaskItem("word_in_word", "Найди слово в слове", "Найди короткое слово внутри длинного", "🔤", isInteractive = true),
        TaskItem("crossword", "Кроссворд по картинкам", "Разгадай картинки и впиши слова в сетку", "🧩"),
        TaskItem("custom_crossword", "Кроссворд из своих слов", "Создай кроссворд с текстовыми вопросами", "🛠️", isInteractive = true),
        TaskItem("prepositions", "Предлоги в картинках", "Учимся говорить: на, под, в, за и другие", "🧭", isInteractive = true),
        TaskItem("sound_scheme", "Звуко-буквенный анализ", "Классическая звуковая схема слова по цветам", "🎨"),
        TaskItem("sound_automation", "Автоматизация звуков", "Логопедические листы: слоги, слова, фразы", "🦁", isInteractive = false),
        TaskItem("mnemo", "Мнемотаблицы", "Стихи и сказки по клеточкам: готовые, нарисуй сам и описательный рассказ", "🧩", isInteractive = false),
        TaskItem("stress_syllables", "Ударение и слоги", "Дели слова на слоги, считай и ставь ударение", "✏️", isInteractive = false),
        TaskItem("unstressed_vowels", "Безударные гласные", "Вставь букву и подбери проверочное слово", "🔤", isInteractive = false),
        TaskItem("consonant_pairs", "Парные согласные", "Вставь букву и подбери проверочное слово", "🔠", isInteractive = false),
        TaskItem("word_structure", "Состав слова", "Разбери слово по составу, найди однокоренные", "🌱", isInteractive = false),
        TaskItem("sentence_members", "Члены предложения", "Подлежащее, сказуемое и второстепенные члены", "✏️", isInteractive = false),
        TaskItem("syn_ant", "Синонимы и антонимы", "Синонимы и антонимы: подбери или выбери слово", "🔁", isInteractive = false),
        TaskItem("word_transfer", "Перенос слов", "Учимся переносить слова со строки на строку", "✂️", isInteractive = false),
        TaskItem("part_of_speech", "Части речи", "Существительное, прилагательное, глагол", "📝", isInteractive = false),
        TaskItem("cases", "Падежи", "Таблица падежей и задания к ней", "📋", isInteractive = false),
        TaskItem("vocab", "Словарные слова", "Карточки и диктанты со словарными словами", "📒", isInteractive = false),
        TaskItem("missing-letter", "Пропущенная буква", "Под картинкой слово с пропущенной буквой — впиши её", "🔤", isInteractive = false)
    )

    private val handTasks = listOf(
        TaskItem("prescriptions", "Прописи букв", "Обводка букв по пунктиру", "✏️"),
        TaskItem("neuro", "Нейропрописи", "Дорожки и лабиринты для рук", "🧠"),
        TaskItem("strokes", "Штриховки", "Обведи и заштрихуй фигуры", "✍️"),
        TaskItem("dictation", "Графические диктанты", "Рисуй по клеточкам", "📐")
    )

    private val logicTasks = listOf(
        TaskItem("sudoku", "Судоку", "Логические сетки для детей", "🔢"),
        TaskItem("differences", "Найди отличия", "Сравни две картинки", "👀"),
        TaskItem("sequence", "Продолжи ряд", "Найди закономерность", "➡️"),
        TaskItem("schulte", "Таблицы Шульте", "Тренировка внимания", "🧠")
    )

    private val mathTasks = listOf(
        TaskItem("examples", "Примеры", "Генератор примеров на сложение и вычитание", "➕"),
        TaskItem("multiply", "Таблица умножения", "Тренировка умножения", "✖️"),
        TaskItem("pyramids", "Числовые пирамиды", "Сложение по пирамиде", "🔺"),
        TaskItem("mazes", "Математические лабиринты", "Лабиринт с примерами", "🌽")
    )

    private val worldTasks = listOf(
        TaskItem("dinosaurs", "Динозавры", "Познавательные задания", "🦖"),
        TaskItem("body", "Тело человека", "Строение и органы", "🫀"),
        TaskItem("road", "ПДД", "Правила дорожного движения", "🚦"),
        TaskItem("animals", "Животные", "Кто где живёт", "🦁")
    )

    private val englishTasks = listOf(
        TaskItem("alphabet_en", "Алфавит", "Английский алфавит", "🇬🇧"),
        TaskItem("words", "Слова", "Первые английские слова", "📖"),
        TaskItem("colors", "Цвета", "Colours and numbers", "🎨")
    )

    private val parentsTasks = listOf(
        TaskItem("tips", "Советы", "Как заниматься с ребёнком", "💡"),
        TaskItem("about", "О приложении", "Информация и обратная связь", "ℹ️")
    )

        fun categoryById(id: String): Category? = getCategories(LocaleManager.Language.RU).find { it.id == id }

    private fun loc(lang: LocaleManager.Language, key: String, fallback: String): String {
        val v = LocalizedStrings.get(lang, key)
        return if (v == key) fallback else v
    }

    fun tasksFor(categoryId: String, lang: LocaleManager.Language = LocaleManager.Language.RU): List<TaskItem> {
        val base = when (categoryId) {
            "reading" -> readingTasks
            "reading-by" -> readingByTasks
            "hand" -> handTasks
            "logic" -> logicTasks
            "math" -> mathTasks
            "world" -> worldTasks
            "english" -> englishTasks
            "parents" -> parentsTasks
            else -> emptyList()
        }
        if (categoryId != "reading-by") return base
        return base.map { t ->
            TaskItem(
                id = t.id,
                title = loc(lang, "task_${t.id}_title", t.title),
                description = loc(lang, "task_${t.id}_desc", t.description),
                emoji = t.emoji,
                isInteractive = t.isInteractive
            )
        }
    }

    private fun loc(lang: LocaleManager.Language, key: String, fallback: String): String {
        val v = LocalizedStrings.get(lang, key)
        return if (v == key) fallback else v
    }

    private val readingByTasks = listOf(
        TaskItem("alphabet-by", "Алфавіт-плакат", "Генератар плакатаў і картак з літарамі", "🔤"),
        TaskItem("letter_ribbon-by", "Стужка літар", "Галосныя і зычныя, звонкія і глухія", "🏷️", isInteractive = true),
        TaskItem("diary-by", "Чытацкі дзённік", "Шаблоны для запаўнення пасля прачытання кніг", "📚")
        TaskItem("booklet-by", "Кніжка-малышка", "Складзі ліст А4 у міні-кніжку на 8 старонак", "📕")
    )
}
