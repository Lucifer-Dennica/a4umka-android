package com.example.sovenok.data

import kotlin.random.Random

object CustomCrosswordData {

    private const val MAX_DIM = 13

    val themes = mapOf(
        "Животные" to """
            КОРОВА — Даёт молоко и говорит «му»
            СОБАКА — Самый верный друг человека
            КОШКА — Мурлычет и умывается лапкой
            БАРСУК — Роет нору, на морде белые полосы
            СОВА — Ночная птица, которая ухает
            ОСА — Полосатая, лучше её не трогать
            ВОРОНА — Чёрная птица, любит всё блестящее
            КРОТ — Живёт под землёй и роет ходы
            БОБР — Строит плотину на реке
            ЛОСЬ — Лесной великан с большими рогами
            КАБАН — Дикий лесной родственник свиньи
            ХОМЯК — Прячет зёрнышки за щёки
        """.trimIndent(),
        "Школа" to """
            ТЕТРАДЬ — В ней пишут в клетку или в линейку
            ПЕНАЛ — Домик для ручек и карандашей
            ЛИНЕЙКА — Ей чертят прямые и меряют длину
            УРОК — Длится сорок пять минут
            ПАРТА — За ней сидят ученики
            ДОСКА — На ней пишут мелом
            РАНЕЦ — Носят на спине, в нём учебники
            АЛЬБОМ — Для рисования красками
            КРАСКИ — Ими рисуют кисточкой
            ЗВОНОК — Зовёт на урок и с урока
            ПЕРЕМЕНА — Отдых между уроками
            КАРАНДАШ — Пишет грифелем, стирается ластиком
        """.trimIndent(),
        "Еда" to """
            КАРТОШКА — Растёт в земле, из неё делают пюре
            МОРКОВЬ — Оранжевая, её любит заяц
            КОМПОТ — Сладкий напиток из ягод
            БАТОН — Длинный белый хлеб
            КАША — Её варят утром на завтрак
            СМЕТАНА — Белая и густая, кладут в борщ
            ОГУРЕЦ — Зелёный и хрустящий
            МАЛИНА — Сладкая красная ягода
            КОТЛЕТА — Круглая, жарят на сковороде
            СЫР — Жёлтый, с дырочками
            ТОРТ — Сладкий, со свечками на день рождения
            СУП — Его едят ложкой из тарелки
        """.trimIndent(),
        "Транспорт" to """
            АВТОБУС — Возит людей по городу
            ТРАМВАЙ — Едет по рельсам и звенит
            РАКЕТА — На ней летят в космос
            КАТЕР — Быстрая лодка с мотором
            ПОЕЗД — Много вагонов друг за другом
            САМОЛЕТ — У него крылья, летает высоко
            МАШИНА — У неё четыре колеса и руль
            ТРАКТОР — Работает в поле, пашет землю
            МЕТРО — Поезд под землёй
            ЛОДКА — Плывёт по воде, гребут вёслами
            КОРАБЛЬ — Большой, плавает по морю
            САМОКАТ — Отталкиваешься ногой и катишься
        """.trimIndent(),
        "Времена года" to """
            ЗИМА — Время года со снегом и морозом
            ВЕСНА — Тает снег и прилетают птицы
            ЛЕТО — Самое тёплое время года
            ОСЕНЬ — Жёлтые листья и дожди
            СНЕГ — Белый, падает с неба зимой
            МОРОЗ — От него щиплет щёки
            ГРОЗА — Гром и молния
            РАДУГА — Разноцветная дуга после дождя
            СОСУЛЬКА — Ледяная, висит на крыше
            ЛИСТОПАД — Когда с деревьев летят листья
            ЖАРА — Очень тепло, хочется в тень
            ЛУЖА — Появляется после дождя
        """.trimIndent(),
        "Профессии" to """
            ВРАЧ — Лечит людей и слушает трубочкой
            ПОВАР — Готовит еду в белом колпаке
            ПИЛОТ — Управляет самолётом
            УЧИТЕЛЬ — Ведёт урок в школе
            САДОВНИК — Ухаживает за деревьями и цветами
            ХУДОЖНИК — Рисует картины красками
            ВОДИТЕЛЬ — Сидит за рулём машины
            СТРОИТЕЛЬ — Строит дома в каске
            АКТЕР — Играет роли в театре
            ПЕВЕЦ — Поёт песни на сцене
            ПОЧТАЛЬОН — Приносит письма и газеты
            ПАРИКМАХЕР — Делает стрижку и причёску
        """.trimIndent(),
        "Сказки" to """
            КОЛОБОК — Круглый, укатился от бабушки
            РЕПКА — Её тянули всей семьёй
            ТЕРЕМОК — Домик, где поселились звери
            ЗОЛУШКА — Потеряла туфельку на балу
            КОРОЛЬ — Главный в сказочном королевстве
            ДРАКОН — Огромный, дышит огнём
            ЗАМОК — Дворец с башнями и рвом
            КОВЕР — Сказочный, умеет летать
            СУНДУК — В нём прячут сокровища
            РУСАЛКА — Живёт в море, вместо ног хвост
            ВОЛШЕБНИК — Умеет колдовать
            КАРЕТА — В ней Золушка поехала на бал
        """.trimIndent(),
        "Новый год" to """
            ЕЛКА — Её наряжают под Новый год
            ПОДАРОК — Лежит под ёлкой в красивой бумаге
            СНЕГУРОЧКА — Внучка Деда Мороза
            МОРОЗ — Дед с посохом и мешком подарков
            ГИРЛЯНДА — Светится разноцветными огоньками
            МИШУРА — Блестящая, вешают на ветки
            ХЛОПУШКА — Хлопает, из неё летит конфетти
            САНКИ — На них катаются с горки
            ЗВЕЗДА — Её ставят на макушку ёлки
            СНЕГОВИК — Три снежных кома и морковка
            КОНФЕТА — Сладкая, в фантике
            ШАРИК — Стеклянный, висит на ёлке
        """.trimIndent()
    )

    fun parseInput(input: String): List<CustomWordPair> {
        return input.lines().mapNotNull { line ->
            val parts = line.split("—", "-", ":").map { it.trim() }
            if (parts.size >= 2) {
                val word = parts[0].uppercase().replace("Ё", "Е").filter { it.isLetter() }
                val question = parts[1]
                if (word.length in 3..12) CustomWordPair(word, question) else null
            } else null
        }
    }

    fun generateGrid(words: List<CustomWordPair>, seed: Long): CrosswordGrid {
        val random = Random(seed)
        val placed = mutableListOf<PlacedWord>()
        val cells = mutableMapOf<Pair<Int, Int>, Char>()
        val failedWords = mutableListOf<String>()
        var numCounter = 1
        if (words.isEmpty()) return CrosswordGrid(cells, placed, failedWords)

        val sortedWords = words.sortedByDescending { it.word.length }
        val first = sortedWords.first()
        val fx = ((MAX_DIM - first.word.length) / 2).coerceAtLeast(0)
        val fy = MAX_DIM / 2
        placed.add(PlacedWord(first.word, "❓", fx, fy, true, numCounter++))
        for (i in first.word.indices) cells[Pair(fx + i, fy)] = first.word[i]

        for (wordObj in sortedWords.drop(1)) {
            var foundSpot = false
            val snapshot = placed.toList().shuffled(random)
            outer@ for (pw in snapshot) {
                for (i in pw.word.indices) {
                    val char = pw.word[i]
                    val intersectIndex = wordObj.word.indexOf(char)
                    if (intersectIndex == -1) continue
                    val nx: Int; val ny: Int; val across: Boolean
                    if (pw.isAcross) { nx = pw.x + i; ny = pw.y - intersectIndex; across = false }
                    else { nx = pw.x - intersectIndex; ny = pw.y + i; across = true }
                    if (isValidPlacement(cells, wordObj.word, nx, ny, across)) {
                        placed.add(PlacedWord(wordObj.word, "❓", nx, ny, across, numCounter++))
                        for (j in wordObj.word.indices) {
                            val cx = if (across) nx + j else nx
                            val cy = if (across) ny else ny + j
                            cells[Pair(cx, cy)] = wordObj.word[j]
                        }
                        foundSpot = true; break@outer
                    }
                }
            }
            if (!foundSpot) failedWords.add(wordObj.word)
        }
        return CrosswordGrid(cells, placed, failedWords)
    }

    private fun isValidPlacement(
        cells: Map<Pair<Int, Int>, Char>,
        word: String, x: Int, y: Int, isAcross: Boolean
    ): Boolean {
        val len = word.length
        for (i in 0 until len) {
            val cx = if (isAcross) x + i else x
            val cy = if (isAcross) y else y + i
            if (cx < 0 || cy < 0 || cx >= MAX_DIM || cy >= MAX_DIM) return false
        }
        val bx = if (isAcross) x - 1 else x
        val by = if (isAcross) y else y - 1
        val ax = if (isAcross) x + len else x
        val ay = if (isAcross) y else y + len
        if (cells.containsKey(Pair(bx, by))) return false
        if (cells.containsKey(Pair(ax, ay))) return false

        var intersections = 0
        for (i in 0 until len) {
            val cx = if (isAcross) x + i else x
            val cy = if (isAcross) y else y + i
            val existing = cells[Pair(cx, cy)]
            if (existing != null) {
                if (existing != word[i]) return false
                intersections++
            } else {
                if (isAcross) {
                    if (cells.containsKey(Pair(cx, cy - 1)) || cells.containsKey(Pair(cx, cy + 1))) return false
                } else {
                    if (cells.containsKey(Pair(cx - 1, cy)) || cells.containsKey(Pair(cx + 1, cy))) return false
                }
            }
        }
        return intersections >= 1
    }
}
