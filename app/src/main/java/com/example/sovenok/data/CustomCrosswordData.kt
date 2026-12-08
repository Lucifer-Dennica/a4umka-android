package com.example.sovenok.data

import kotlin.random.Random

object CustomCrosswordData {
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
                if (word.length >= 3 && word.length <= 12) {
                    CustomWordPair(word, question)
                } else null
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

        // Сортируем по длине (сначала длинные)
        val sortedWords = words.sortedByDescending { it.word.length }

        // Ставим первое слово
        val first = sortedWords.first()
        placed.add(PlacedWord(first.word, "❓", 10, 10, true, numCounter++))
        for (i in first.word.indices) {
            cells[Pair(10 + i, 10)] = first.word[i]
        }

        // Пытаемся пристроить остальные
        for (wordObj in sortedWords.drop(1)) {
            var foundSpot = false
            val placedSnapshot = placed.toList().shuffled(random)
            
            for (pw in placedSnapshot) {
                if (foundSpot) break
                for (i in pw.word.indices) {
                    val char = pw.word[i]
                    val intersectIndex = wordObj.word.indexOf(char)
                    if (intersectIndex != -1) {
                        if (pw.isAcross) {
                            val nx = pw.x + i
                            val ny = pw.y - intersectIndex
                            if (isValidPlacement(cells, wordObj.word, nx, ny, false)) {
                                placed.add(PlacedWord(wordObj.word, "❓", nx, ny, false, numCounter++))
                                for (j in wordObj.word.indices) {
                                    cells[Pair(nx, ny + j)] = wordObj.word[j]
                                }
                                foundSpot = true
                                break
                            }
                        } else {
                            val nx = pw.x - intersectIndex
                            val ny = pw.y + i
                            if (isValidPlacement(cells, wordObj.word, nx, ny, true)) {
                                placed.add(PlacedWord(wordObj.word, "❓", nx, ny, true, numCounter++))
                                for (j in wordObj.word.indices) {
                                    cells[Pair(nx + j, ny)] = wordObj.word[j]
                                }
                                foundSpot = true
                                break
                            }
                        }
                    }
                }
            }
            if (!foundSpot) {
                failedWords.add(wordObj.word)
            }
        }
        return CrosswordGrid(cells, placed, failedWords)
    }

    private fun isValidPlacement(cells: Map<Pair<Int, Int>, Char>, word: String, x: Int, y: Int, isAcross: Boolean): Boolean {
        for (i in word.indices) {
            val cx = if (isAcross) x + i else x
            val cy = if (isAcross) y else y + i
            val existing = cells[Pair(cx, cy)]
            
            if (existing != null && existing != word[i]) return false
            
            if (existing == null) {
                if (isAcross) {
                    if (cells[Pair(cx, cy - 1)] != null || cells[Pair(cx, cy + 1)] != null) return false
                } else {
                    if (cells[Pair(cx - 1, cy)] != null || cells[Pair(cx + 1, cy)] != null) return false
                }
            }
        }
        return true
    }
}
