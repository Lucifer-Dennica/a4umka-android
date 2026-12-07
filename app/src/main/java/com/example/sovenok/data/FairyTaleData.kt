package com.example.sovenok.data

data class FairyTale(val title: String, val emojis: String, val cover: String)

data class FixNameTask(val brokenName: String, val correctName: String)
data class ConnectHalvesTask(
    val starts: List<String>,
    val ends: List<String>,
    val answers: List<Pair<String, String>>,
    val fullNames: List<String> = emptyList()
)

data class FairyTaleTask(
    val fixNames: List<FixNameTask> = emptyList(),
    val guessPictures: List<FairyTale> = emptyList(),
    val connectHalves: ConnectHalvesTask? = null
)

object FairyTaleData {
    private val easyTales = listOf(
        FairyTale("Репка", "👴👵👧🐶🐱🐭", "🥕"),
        FairyTale("Колобок", "👴👵🥯🦊🌲", "🥯"),
        FairyTale("Теремок", "🏠🐭🐸🐰🦊🐺🐻", "🏠"),
        FairyTale("Курочка Ряба", "👴👵🐔🥚🐭", "🐔"),
        FairyTale("Красная Шапочка", "👧🔴🧺🐺🌲", "🧺"),
        FairyTale("Кот в сапогах", "🐈👢👑🏰", "👢"),
        FairyTale("Маша и медведь", "👧🐻🧺🥧🌲", "🐻"),
        FairyTale("Три медведя", "👧🐻🐻🐻🥣", "🥣"),
        FairyTale("Гуси-лебеди", "🦢🦢👦👧🏠", "🦢"),
        FairyTale("Заюшкина избушка", "🐰🦊🏠🧊🌲", "🐰"),
        FairyTale("Лиса и волк", "🦊🐺🌲🎣", "🦊"),
        FairyTale("Лиса и журавль", "🦊🐦🍲🥣", "🦊"),
        FairyTale("Волк и семеро козлят", "🐺🐐🐐🐐🐐🐐🐐", "🐐"),
        FairyTale("Кот, петух и лиса", "🐱🐓🦊🌲", "🐓"),
        FairyTale("Малыш и Карлсон", "👦🧸🏠🎈🍰", "🚁"),
        FairyTale("Маша и заяц", "👧🐰🌲🥕", "🐰"),
        FairyTale("Сестрица Алёнушка и братец Иванушка", "👧👦🦌💧", "🦌"),
        FairyTale("Лисичка-сестричка и волк", "🦊🐺🛷🌲", "🦊"),
        FairyTale("Каша из топора", "🥣🪓👨🏠", "🥣"),
        FairyTale("Мальчик с пальчик", "👦🤏🌲👑", "🤏"),
        FairyTale("Лисичка со скалочкой", "🦊🥖🏠🧺", "🥖"),
        FairyTale("Доктор Айболит", "💊🩺🐘🦁🐒", "💊"),
        FairyTale("Кощей Бессмертный", "💀👑🗡️🏰", "💀"),
        FairyTale("Царевна Несмеяна", "👸😢👑🏰", "😢"),
        FairyTale("Золотая антилопа", "🦌✨🌲👑", "🦌"),
        FairyTale("Лев и мышь", "🦁🐭🕸️🌲", "🦁"),
        FairyTale("Тетерев и лиса", "🐦🦊🌲🥚", "🐦"),
        FairyTale("Мужик и медведь", "👨🐻🌾🌲", "🐻"),
        FairyTale("Рукавичка", "🧤🐰🐍🐯🐒🌴", "🧤"),
        FairyTale("Кот и лиса", "🐱🦊🌲🥛", "🐱"),
        FairyTale("Петух и собака", "🐓🐶🏠🌲", "🐓"),
        FairyTale("Журавль и цапля", "🐦🦆💧🌾", "🐦"),
        FairyTale("Зимовье зверей", "🏠🐴🐄🐖🐑", "🏠"),
        FairyTale("Как мужик корову продавал", "🐄👨🐺🛒", "🐄"),
        FairyTale("Сказка про козла", "🐐🐺🐶🐱", "🐐"),
        FairyTale("Сказка о глупом мышонке", "🐭🐱🐶🐮", "🐭"),
        FairyTale("Багаж", "🧳🐻👧🚂", "🧳"),
        FairyTale("Рассеянный", "🧦👓👦🚂", "🧦"),
        FairyTale("Мойдодыр", "🧼🛁🪥🧽", "🧼"),
        FairyTale("Муха-Цокотуха", "🦟🎂🕷️🕸️", "🎂"),
        FairyTale("Тараканище", "🪳🐊🐻🐦🐸🏹", "🐘"),
        FairyTale("Бармалей", "🦁🐒🌴🏝️", "🦁"),
        FairyTale("Федорино горе", "🍽️🧹🐱🥣", "🍽️"),
        FairyTale("Три поросёнка", "🐷🐷🐷🐺🏠", "🐷"),
        FairyTale("Винни-Пух", "🐻🍯🎈🐷", "🍯"),
        FairyTale("Крокодил Гена", "🐊🎩🐒🎭", "🐊"),
        FairyTale("Чебурашка", "🐭🍊🐊📦", "🍊"),
        FairyTale("Домовёнок Кузя", "🏠🧹👦🥞", "🧹"),
        FairyTale("Незнайка", "🚀👒👦🔨", "🚀"),
        FairyTale("Снегурочка", "❄️👧🌲👴", "❄️"),
        FairyTale("Морозко", "❄️👴👧🌲", "❄️"),
        FairyTale("Хаврошечка", "🐄🧵👧🧹", "🧵"),
        FairyTale("Лиса и заяц", "🦊🐰🏠🌲", "🐰"),
        FairyTale("Кошкин дом", "🏠🐱🔥🐭", "🐱"),
        FairyTale("Двенадцать месяцев", "🗓️❄️👧🌲", "🗓️"),
        FairyTale("Снеговик-почтовик", "⛄📮❄️🎁", "⛄"),
        FairyTale("Котёнок по имени Гав", "🐱🐶🏠🥛", "🐱"),
        FairyTale("Сказка о потерянном времени", "⏰👦👵🌲", "⏰"),
        FairyTale("Маша и каша", "👧🥣🐻🌲", "🥣"),
        FairyTale("Козлёнок, считавший до десяти", "🐐🔢🌲👦", "🐐")
    )

    private val hardTales = listOf(
        FairyTale("Снежная королева", "❄️👑🪞👦👧", "❄️"),
        FairyTale("Дюймовочка", "🌷👧🐸🐭🐝", "🌸"),
        FairyTale("Русалочка", "🧜‍♀️🌊🤴👑", "🌊"),
        FairyTale("Бременские музыканты", "🐴🐶🐱🐓🏰", "🎵"),
        FairyTale("Дикие лебеди", "🦢🦢👧👑🌙", "🦢"),
        FairyTale("Сказка о рыбаке и рыбке", "👴🎣🐟👵", "🐟"),
        FairyTale("Золушка", "👠🎃🕛👑", "👠"),
        FairyTale("Буратино", "🔑🪵👃🐢🦊", "🔑"),
        FairyTale("Карлик Нос", "🧙‍♂️👃👑🍎", "👃"),
        FairyTale("Сказка о царе Салтане", "👑⚓🐿️🦢", "👑"),
        FairyTale("Принцесса на горошине", "👸🛏️🫘👑", "🛏️"),
        FairyTale("Гадкий утёнок", "🦢🐤🏠🌊", "🐤"),
        FairyTale("Стойкий оловянный солдатик", "🎖️👦👸💃", "🎖️"),
        FairyTale("Оле-Лукойе", "🌙☂️👴👧", "🌙"),
        FairyTale("Свинопас", "🐷👑👴🏰", "🐷"),
        FairyTale("Сказка о мёртвой царевне и о семи богатырях", "👸🍎🪞👑", "🍎"),
        FairyTale("Сказка о золотом петушке", "🐓✨👑🏰", "🐓"),
        FairyTale("Щелкунчик", "🌰🐭👑🎄", "🎄"),
        FairyTale("Белоснежка и семь гномов", "👸🍎🏔️🪞", "🍎"),
        FairyTale("Гензель и Гретель", "🍞🍭🌲🏠", "🍭"),
        FairyTale("Рапунцель", "🏰💇👧🌿", "💇"),
        FairyTale("Новое платье короля", "👑👗👨🪞", "👗"),
        FairyTale("Волшебник Изумрудного города", "🌪️🏙️👧🦁", "🌪️"),
        FairyTale("Чиполлино", "🧅🍋🍇👦", "🧅"),
        FairyTale("Маленький Мук", "👟👦👑🏰", "👟"),
        FairyTale("Сказка о попе и Балде", "👨🐴👑🌊", "👨"),
        FairyTale("Конёк-Горбунок", "🐴👦👑🔥", "🐴"),
        FairyTale("Аленький цветочек", "🌺👹👧🏰", "🌺"),
        FairyTale("Серебряное копытце", "🐐✨👴💎", "🐐"),
        FairyTale("Малахитовая шкатулка", "💚📦👩💎", "💎"),
        FairyTale("Каменный цветок", "🌸⛰️👨🔨", "🌸"),
        FairyTale("Хозяйка Медной горы", "👩⛏️👧💎", "⛏️"),
        FairyTale("Огниво", "🔥👴🐕🪣", "🔥"),
        FairyTale("Спящая красавица", "👸💤🌹🏰", "👸"),
        FairyTale("Краденое солнце", "☀️🐻👦🌙", "☀️"),
        FairyTale("Телефон", "☎️🐘🐊🐸🐭🐦", "☎️"),
        FairyTale("Пеппи", "🐒👧🏠🎩", "🐒"),
        FairyTale("Синяя птица", "🐦👧🌙🏰", "🐦"),
        FairyTale("Волшебное кольцо", "💍🐴👦🐕", "💍"),
        FairyTale("Летучий корабль", "🚢👦👑🌙", "🚢"),
        FairyTale("Царевна-лягушка", "👸🐸👑🏹", "🐸"),
        FairyTale("Марья Моревна", "👩🐴⚔️🏰", "👩"),
        FairyTale("Молодильные яблоки", "🍎👴👵👑", "🍎"),
        FairyTale("Кощеева смерть", "💀🌷🦆🥚", "💀"),
        FairyTale("Илья Муромец", "🛡️👨🐴🏰", "🛡️"),
        FairyTale("Алёша Попович", "🏹👨🐴🏰", "🏹"),
        FairyTale("Добрыня Никитич", "🐍👨🛡️🏰", "🐍"),
        FairyTale("Три толстяка", "👑👨👨👨", "👑"),
        FairyTale("Красные башмачки", "👠👧💃🌹", "👠")
    )

    private fun poolFor(age: FairyTaleAge) = if (age == FairyTaleAge.AGE_5_6) easyTales else hardTales

    fun coverForTitle(title: String): String =
        (easyTales + hardTales).firstOrNull { it.title == title }?.cover ?: "📖"

    fun emojiForTitle(title: String): String =
        (easyTales + hardTales).firstOrNull { it.title == title }?.emojis ?: "📖"

    private fun splitName(title: String): Pair<String, String> {
        val words = title.split(" ")
        return if (words.size > 1) Pair(words.first(), words.drop(1).joinToString(" "))
        else Pair(words.first().take(3), words.first().drop(3))
    }

    fun fixNamesFor(config: FairyTaleConfig): List<FixNameTask> {
        val tales = poolFor(config.age).shuffled()
        val count = if (config.age == FairyTaleAge.AGE_5_6) 4 else 6
        val selected = tales.take(count)
        val halves = selected.map { splitName(it.title) }
        val shuffledSeconds = halves.map { it.second }.shuffled()
        val result = mutableListOf<FixNameTask>()
        for (i in selected.indices) {
            val broken = if (halves[i].second != shuffledSeconds[i])
                "${halves[i].first} ${shuffledSeconds[i]}"
            else
                "${halves[(i + 1) % count].first} ${halves[i].second}"
            result.add(FixNameTask(broken, selected[i].title))
        }
        return result
    }

    fun guessFor(config: FairyTaleConfig): List<FairyTale> {
        val count = if (config.age == FairyTaleAge.AGE_5_6) 5 else 6
        return poolFor(config.age).shuffled().take(count)
    }

    fun connectFor(config: FairyTaleConfig): ConnectHalvesTask? {
        val count = if (config.age == FairyTaleAge.AGE_5_6) 5 else 7
        val selected = poolFor(config.age).shuffled().take(count)
        val pairs = selected.map { splitName(it.title) }
        return ConnectHalvesTask(
            starts = pairs.map { it.first }.shuffled(),
            ends = pairs.map { it.second }.shuffled(),
            answers = pairs,
            fullNames = selected.map { it.title }
        )
    }

    fun generateTask(config: FairyTaleConfig): FairyTaleTask {
        return FairyTaleTask(
            fixNames = if (config.taskTypes.contains(FairyTaleTaskType.FIX_NAMES)) fixNamesFor(config) else emptyList(),
            guessPictures = if (config.taskTypes.contains(FairyTaleTaskType.GUESS_PICTURES)) guessFor(config) else emptyList(),
            connectHalves = if (config.taskTypes.contains(FairyTaleTaskType.CONNECT_HALVES)) connectFor(config) else null
        )
    }
}
