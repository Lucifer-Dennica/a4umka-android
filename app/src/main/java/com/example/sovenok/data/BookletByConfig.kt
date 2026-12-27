package com.example.sovenok.data

import kotlin.random.Random

enum class BookletByType { STORY, ABOUT_ME, FAMILY, GRANDMA, GRANDPA, FRIENDS, DREAMS, RIDDLES, BLANK }
enum class BookletByRuling { LINE_8MM, WIDE_10MM, GRID_5MM, NONE }
enum class BookletByCharacter { NONE, BOY, GIRL }
enum class BookletByFont { SYSTEM, CAVEAT }

data class BookletByConfig(
    val type: BookletByType = BookletByType.STORY,
    val title: String = "Мая казка",
    val author: String = "",
    val character: BookletByCharacter = BookletByCharacter.GIRL,
    val ruling: BookletByRuling = BookletByRuling.LINE_8MM,
    val showFoldLines: Boolean = true,
    val isBlackAndWhite: Boolean = false,
    val showDrawing: Boolean = true,
    val drawingOffPages: String = "",
    val titleFont: BookletByFont = BookletByFont.SYSTEM,
    val riddleSeed: Int = 0,
    val customTitles: List<String> = emptyList(),
    val customRiddles: List<Pair<String, String>> = emptyList(),
    val customCoverImage: String? = null,
)

data class PageByContent(
    val title: String? = null,
    val prompt: String? = null,
    val previousAnswer: String? = null,
    val endAnswer: String? = null,
    val riddleAnswers: List<String>? = null,
    val isCover: Boolean = false,
    val isEnd: Boolean = false,
    val showLines: Boolean = true,
    val showDrawingBox: Boolean = true,
    val fullPageLines: Boolean = false
)

object BookletByData {
    val defaultTitles = mapOf(
        BookletByType.STORY to "Мая казка",
        BookletByType.ABOUT_ME to "Усё пра мяне",
        BookletByType.FAMILY to "Мая сям'я",
        BookletByType.GRANDMA to "Для бабулі",
        BookletByType.GRANDPA to "Падарунак дзядулю",
        BookletByType.FRIENDS to "Мае сябры",
        BookletByType.DREAMS to "Мае мары",
        BookletByType.RIDDLES to "Загадкі",
        BookletByType.BLANK to "Мая кніжка"
    )

    private fun applyDrawingRules(pages: MutableList<PageByContent>, config: BookletByConfig): List<PageByContent> {
        val offPages = config.drawingOffPages
            .split(",", ";", " ")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
        for (idx in pages.indices) {
            val p = pages[idx]
            if (p.isCover || p.isEnd) continue
            val pageNum = idx + 1
            val mustHide = !config.showDrawing || (pageNum in offPages && p.showDrawingBox)
            if (mustHide && p.showDrawingBox) {
                pages[idx] = p.copy(showDrawingBox = false, fullPageLines = true)
            }
        }
        return pages
    }

    fun getPages(config: BookletByConfig): List<PageByContent> {
        val pages = mutableListOf<PageByContent>()
        pages.add(PageByContent(isCover = true, showLines = false, showDrawingBox = true))

        if (config.type == BookletByType.STORY && config.customTitles.isNotEmpty()) {
            config.customTitles.take(6).forEach { title ->
                pages.add(PageByContent(title = title, showLines = true, showDrawingBox = true))
            }
            val remaining = 6 - config.customTitles.size.coerceAtMost(6)
            for (i in 1..remaining) {
                pages.add(PageByContent(showLines = true, showDrawingBox = true))
            }
        } else {
            when (config.type) {
                BookletByType.STORY -> {
                    for (i in 1..6) pages.add(PageByContent(showLines = true, showDrawingBox = true))
                }
                BookletByType.ABOUT_ME -> {
                    val titles = listOf("Мяне завуць", "Мая сям'я", "Што я люблю есці", "Мой дзень", "Мая любімая гульня", "Кем я стану")
                    titles.forEach { pages.add(PageByContent(title = it, showLines = true, showDrawingBox = true)) }
                }
                BookletByType.FAMILY -> {
                    val titles = listOf("Гэта я", "Мая мама", "Мой тата", "Разам мы любім", "Наша любімае месца", "За што я люблю сям'ю")
                    titles.forEach { pages.add(PageByContent(title = it, showLines = true, showDrawingBox = true)) }
                }
                BookletByType.GRANDMA -> {
                    val titles = listOf("Мая бабуля", "За што я яе люблю", "Мы разам гуляем", "Яе любімая страва", "Мой падарунак", "Я жадаю бабулі")
                    titles.forEach { pages.add(PageByContent(title = it, showLines = true, showDrawingBox = true)) }
                }
                BookletByType.GRANDPA -> {
                    val titles = listOf("Мой дзядуля", "За што я яго люблю", "Мы разам гуляем", "Яго любімая страва", "Мой падарунак", "Я жадаю дзядулю")
                    titles.forEach { pages.add(PageByContent(title = it, showLines = true, showDrawingBox = true)) }
                }
                BookletByType.FRIENDS -> {
                    val titles = listOf("Мой лепшы сябар", "Як мы пазнаёміліся", "У што мы гуляем", "Што любім разам", "Я хачу яму пажадаць", "Наш сакрэт")
                    titles.forEach { pages.add(PageByContent(title = it, showLines = true, showDrawingBox = true)) }
                }
                BookletByType.DREAMS -> {
                    val titles = listOf("Кем я хачу стаць", "Дзе я хачу пабываць", "Чаму хачу навучыцца", "Мой хатні жывёла мары", "Што я падару свету", "Калі я вырасту")
                    titles.forEach { pages.add(PageByContent(title = it, showLines = true, showDrawingBox = true)) }
                }
                BookletByType.RIDDLES -> {
                    val baseRiddles = if (config.customRiddles.isNotEmpty()) {
                        config.customRiddles.take(6)
                    } else {
                        val allRiddles = listOf(
                            "Рудая, з пухнатым хвастом, жыве ў лесе, а кур лічыць лепш за ўсіх." to "ліса",
                            "Не кацяня, а мурлыча, любіць рыбу і цяпло." to "кот",
                            "Зімой ляжыць, вясной бяжыць, а летам яго не знойдзеш." to "снег",
                            "Днём свеціць, грэе, а ноччу спаць ідзе." to "сонца",
                            "Сам драўляны, а галоўка жалезная, цвікі забівае." to "малаток",
                            "Без крылаў ляціць, без ног бяжыць, без рук малюе на шкле." to "мароз",
                            "Не кравец, а ўсё жыццё з іголкамі ходзіць." to "вожык",
                            "Зімой спіць, летам вуллі варушыць." to "мядзведзь",
                            "Хто зімой халоднай ходзіць злы, галодны?" to "воўк",
                            "Чырвоная дзяўчына сядзіць у цямніцы, а каса на вуліцы." to "морква",
                            "Стаіць у лесе кудрашка — белая кашуля, сэрца залатое." to "рамонкі",
                            "Сядзіць дзед у сто шуб адзеты." to "цыбуля",
                            "Вісіць груша — нельга з'есці." to "лямпа",
                            "Шэсць ног, а не павук; ляціць, а не птушка." to "муха",
                            "Вісіць на назе, абцягнута скурай." to "барабан"
                        )
                        if (config.riddleSeed == 0) allRiddles.shuffled()
                        else allRiddles.shuffled(Random(config.riddleSeed))
                    }
                    val riddlesToUse = baseRiddles.take(6) +
                        List((6 - baseRiddles.size.coerceAtMost(6)).coerceAtLeast(0)) { "" to "" }

                    riddlesToUse.forEachIndexed { i, riddle ->
                        if (i == 0) {
                            pages.add(PageByContent(prompt = riddle.first, showLines = true, showDrawingBox = true))
                        } else {
                            pages.add(PageByContent(
                                prompt = riddle.first,
                                previousAnswer = riddlesToUse[i - 1].second,
                                showLines = true,
                                showDrawingBox = true
                            ))
                        }
                    }
                    pages.add(PageByContent(
                        isEnd = true,
                        showLines = false,
                        showDrawingBox = false,
                        riddleAnswers = riddlesToUse.map { it.second }
                    ))
                    return pages
                }
                BookletByType.BLANK -> {
                    for (i in 1..6) pages.add(PageByContent(showLines = true, showDrawingBox = true))
                }
                else -> {}
            }
        }

        pages.add(PageByContent(isEnd = true, showLines = false, showDrawingBox = true))
        return applyDrawingRules(pages, config)
    }
}
