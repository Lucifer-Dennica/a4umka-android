package com.example.sovenok.data

data class CrosswordWord(val word: String, val emoji: String)
data class PlacedWord(val word: String, val emoji: String, val x: Int, val y: Int, val isAcross: Boolean, val num: Int)
data class CrosswordGrid(val cells: Map<Pair<Int, Int>, Char>, val words: List<PlacedWord>, val failedWords: List<String> = emptyList())

object CrosswordData {

    private const val MAX_DIM = 18

    private val easyWords = listOf(
        CrosswordWord("КОТ", "🐱"), CrosswordWord("ПЁС", "🐶"), CrosswordWord("РАК", "🦀"),
        CrosswordWord("ДОМ", "🏠"), CrosswordWord("ЛЕС", "🌲"), CrosswordWord("СЫР", "🧀"),
        CrosswordWord("МЯЧ", "⚽"), CrosswordWord("СОН", "😴"), CrosswordWord("НОС", "👃"),
        CrosswordWord("РОТ", "👄"), CrosswordWord("ОСА", "🐝"), CrosswordWord("УХО", "👂"),
        CrosswordWord("ЗУБ", "🦷"), CrosswordWord("МАК", "🌺"), CrosswordWord("ДУБ", "🌳"),
        CrosswordWord("РЕКА", "🏞️"), CrosswordWord("ГОРА", "⛰️"), CrosswordWord("МОРЕ", "🌊"),
        CrosswordWord("УТКА", "🦆"), CrosswordWord("ЛИСА", "🦊"), CrosswordWord("РЫБА", "🐟"),
        CrosswordWord("КОЗА", "🐐"), CrosswordWord("КОСА", "💇"), CrosswordWord("СЛОН", "🐘"),
        CrosswordWord("ТИГР", "🐯"), CrosswordWord("МЫЛО", "🧼"), CrosswordWord("ЛОПА", "🥄"),
        CrosswordWord("МУХА", "🪰"), CrosswordWord("ПЕРО", "🪶"), CrosswordWord("ВЕЕР", "🪭"),
        CrosswordWord("ОКНО", "🪟"), CrosswordWord("ИГЛА", "🪡"), CrosswordWord("ЛЫЖИ", "🎿"),
        CrosswordWord("СТУЛ", "🪑"), CrosswordWord("ЗУБ", "🦷")         
    ).filter { it.word.length in 3..4 }

    private val mediumWords = listOf(
        CrosswordWord("ЛИСА", "🦊"), CrosswordWord("РЫБА", "🐟"), CrosswordWord("СНЕГ", "❄️"),
        CrosswordWord("МЯЧ", "⚽"), CrosswordWord("СЫР", "🧀"), CrosswordWord("КОЗА", "🐐"),
        CrosswordWord("УТКА", "🦆"), CrosswordWord("РЕКА", "🏞️"), CrosswordWord("МОРЕ", "🌊"),
        CrosswordWord("ГОРА", "⛰️"), CrosswordWord("ШАРФ", "🧣"), CrosswordWord("КАША", "🥣"),
        CrosswordWord("КЛЮЧ", "🔑"), CrosswordWord("МЯСО", "🍖"), CrosswordWord("БАНАН", "🍌"),
        CrosswordWord("ЛИМОН", "🍋"), CrosswordWord("АРБУЗ", "🍉"), CrosswordWord("ГРУША", "🍐"),
        CrosswordWord("СЛИВА", "🍑"), CrosswordWord("ВИШНЯ", "🍒"), CrosswordWord("ТОМАТ", "🍅"),
        CrosswordWord("САЛАТ", "🥗"), CrosswordWord("РЕПКА", "🥕"), CrosswordWord("ТЫКВА", "🎃"),
        CrosswordWord("ЛАМПА", "💡"), CrosswordWord("МЫЛО", "🧼"), CrosswordWord("СЛОН", "🐘"),
        CrosswordWord("ПЁС", "🐶"), CrosswordWord("КОТ", "🐱"), CrosswordWord("ДОМ", "🏠"),
        CrosswordWord("ПЕРЕЦ", "🫑"), CrosswordWord("БАНКА", "🫙"), CrosswordWord("ГУСЬ", "🪿"),
        CrosswordWord("ГОРОХ", "🫛"), CrosswordWord("ЛОТОС", "🪷"), CrosswordWord("ЦВЕТОК", "🪴"), 
        CrosswordWord("КРЫЛО", "🪽"), CrosswordWord("МЕДУЗА", "🪼")
        
    ).filter { it.word.length <= 5 }

    private val hardWords = listOf(
        CrosswordWord("БАНАН", "🍌"), CrosswordWord("ЛИМОН", "🍋"), CrosswordWord("АРБУЗ", "🍉"),
        CrosswordWord("ЯБЛОКО", "🍎"), CrosswordWord("ГРУША", "🍐"), CrosswordWord("СЛИВА", "🍑"),
        CrosswordWord("ВИШНЯ", "🍒"), CrosswordWord("МОРКОВЬ", "🥕"), CrosswordWord("КАПУСТА", "🥬"),
        CrosswordWord("ОГУРЕЦ", "🥒"), CrosswordWord("ТЫКВА", "🎃"), CrosswordWord("РЕПКА", "🥕"),
        CrosswordWord("МАЛИНА", "🍓"), CrosswordWord("КЛУБНИКА", "🍓"), CrosswordWord("АПЕЛЬСИН", "🍊"),
        CrosswordWord("АНАНАС", "🍍"), CrosswordWord("ТОМАТ", "🍅"), CrosswordWord("САЛАТ", "🥗"),
        CrosswordWord("КАРТОШКА", "🥔"), CrosswordWord("АВОКАДО", "🥑"), CrosswordWord("МАНДАРИН", "🍊"),
        CrosswordWord("ВИНОГРАД", "🍇"), CrosswordWord("КРОКОДИЛ", "🐊"), CrosswordWord("ДЕЛЬФИН", "🐬"),
        CrosswordWord("БАБОЧКА", "🦋"), CrosswordWord("СТРЕКОЗА", "🦗"), CrosswordWord("СЛОНЁНОК", "🐘"),
        CrosswordWord("ЖИРАФ", "🦒"), CrosswordWord("ПИНГВИН", "🐧"), CrosswordWord("КЕНГУРУ", "🦘"),
        CrosswordWord("СМОРОДИНА", "🫐"), CrosswordWord("БАТАРЕЯ", "🪫"), CrosswordWord("ШИМПАНЗЕ", "🐒"),
        CrosswordWord("РАСЧЕСКА", "🪮"), CrosswordWord("ЧЕРВЯК", "🪱"), CrosswordWord("ХОМЯК", "🐹"),
        CrosswordWord("ТАРКАН", "🪳"), CrosswordWord("БРЕВНО", "🪵"), CrosswordWord("ЗЕБРА", "🦓"),
        CrosswordWord("ГНЕЗДО", "🪹"), CrosswordWord("ОЛИВКА", "🫒"), CrosswordWord("ДРАКОН", "🐉"),
        CrosswordWord("ЛЕПЁШКА", "🫓"), CrosswordWord("ЧАЙНИК", "🫖"), CrosswordWord("КИВИ", "🥝"),
        CrosswordWord("ФАСОЛЬ", "🫘"), CrosswordWord("ИМБИРЬ", "🫚"), CrosswordWord("НОСОРОГ", "🦏"),
        CrosswordWord("ЯГУАР", "🐆"), CrosswordWord("ЛАМА", "🦙")
    )

    private val veryHardWords = hardWords + listOf(
        CrosswordWord("ХОЛОДИЛЬНИК", "🧊"), CrosswordWord("ВЕЛОСИПЕД", "🚲"),
        CrosswordWord("АВТОМОБИЛЬ", "🚗"), CrosswordWord("ТЕЛЕВИЗОР", "📺"),
        CrosswordWord("КОМПЬЮТЕР", "💻"), CrosswordWord("ПУТЕШЕСТВИЕ", "🌍"),
        CrosswordWord("ГИПОПОТАМ", "🦛"), CrosswordWord("ОБЕЗЬЯНА", "🐵"),
        CrosswordWord("ЕХИДНА", "🦔"), CrosswordWord("БАКЛАЖАН", "🍆"),
        CrosswordWord("ОРАНГУТАН", "🦧"), CrosswordWord("КРОТ", "🦫"),
        CrosswordWord("ПАВЛИН", "🦚"), CrosswordWord("КРОКОДИЛ", "🐊")
    )

    private fun poolFor(d: CrosswordDifficulty) = when (d) {
        CrosswordDifficulty.EASY -> easyWords
        CrosswordDifficulty.MEDIUM -> mediumWords
        CrosswordDifficulty.HARD -> hardWords
        CrosswordDifficulty.VERY_HARD -> veryHardWords
    }

    private fun rangeFor(d: CrosswordDifficulty) = when (d) {
        CrosswordDifficulty.EASY -> 4..7
        CrosswordDifficulty.MEDIUM -> 5..8
        CrosswordDifficulty.HARD -> 6..9
        CrosswordDifficulty.VERY_HARD -> 7..12
    }

    private fun buildFrom(words: List<CrosswordWord>, target: Int): CrosswordGrid {
        val cells = mutableMapOf<Pair<Int, Int>, Char>()
        val placed = mutableListOf<PlacedWord>()
        val startNums = mutableMapOf<Pair<Int, Int>, Int>()
        var numCounter = 1
        if (words.isEmpty()) return CrosswordGrid(cells, placed)

        val first = words.first()
        val fx = (MAX_DIM - first.word.length) / 2
        val fy = MAX_DIM / 2
        val fnum = numCounter++
        startNums[Pair(fx, fy)] = fnum
        placed.add(PlacedWord(first.word, first.emoji, fx, fy, true, fnum))
        for (i in first.word.indices) cells[Pair(fx + i, fy)] = first.word[i]

        for (wordObj in words.drop(1)) {
            if (placed.size >= target) break
            var found = false
            val snapshot = placed.toList()
            outer@ for (pw in snapshot) {
                for (i in pw.word.indices) {
                    val ch = pw.word[i]
                    val inter = wordObj.word.indexOf(ch)
                    if (inter == -1) continue
                    val nx: Int; val ny: Int; val across: Boolean
                    if (pw.isAcross) { nx = pw.x + i; ny = pw.y - inter; across = false }
                    else { nx = pw.x - inter; ny = pw.y + i; across = true }
                    if (canPlace(cells, wordObj.word, nx, ny, across)) {
                        val num = startNums.getOrPut(Pair(nx, ny)) { numCounter++ }
                        placed.add(PlacedWord(wordObj.word, wordObj.emoji, nx, ny, across, num))
                        for (j in wordObj.word.indices) {
                            val cx = if (across) nx + j else nx
                            val cy = if (across) ny else ny + j
                            cells[Pair(cx, cy)] = wordObj.word[j]
                        }
                        found = true; break@outer
                    }
                }
            }
        }
        return CrosswordGrid(cells, placed)
    }

    private fun canPlace(
        cells: Map<Pair<Int, Int>, Char>,
        word: String,
        x: Int, y: Int, across: Boolean
    ): Boolean {
        val len = word.length
        for (i in 0 until len) {
            val cx = if (across) x + i else x
            val cy = if (across) y else y + i
            if (cx < 0 || cy < 0 || cx >= MAX_DIM || cy >= MAX_DIM) return false
        }
        val beforeX = if (across) x - 1 else x
        val beforeY = if (across) y else y - 1
        val afterX = if (across) x + len else x
        val afterY = if (across) y else y + len
        if (cells.containsKey(Pair(beforeX, beforeY))) return false
        if (cells.containsKey(Pair(afterX, afterY))) return false

        var intersections = 0
        for (i in 0 until len) {
            val cx = if (across) x + i else x
            val cy = if (across) y else y + i
            val existing = cells[Pair(cx, cy)]
            if (existing != null) {
                if (existing != word[i]) return false
                intersections++
            } else {
                val p1x = if (across) cx else cx - 1
                val p1y = if (across) cy - 1 else cy
                val p2x = if (across) cx else cx + 1
                val p2y = if (across) cy + 1 else cy
                if (cells.containsKey(Pair(p1x, p1y)) || cells.containsKey(Pair(p2x, p2y))) return false
            }
        }
        return intersections >= 1  
    }

    fun generateGrid(difficulty: CrosswordDifficulty): CrosswordGrid {
        val pool = poolFor(difficulty)
        val range = rangeFor(difficulty)
        val min = range.first
        var best = CrosswordGrid(emptyMap(), emptyList())
        repeat(200) {
            val target = range.random()
            val grid = buildFrom(pool.shuffled(), target)
            if (grid.words.size >= min && grid.words.size >= best.words.size) {
                best = grid
                if (grid.words.size >= target) return grid
            }
        }
        return best
    }

    fun measureGrid(grid: CrosswordGrid): Pair<Int, Int> {
        if (grid.cells.isEmpty()) return Pair(0, 0)
        val minX = grid.cells.keys.minOf { it.first }
        val maxX = grid.cells.keys.maxOf { it.first }
        val minY = grid.cells.keys.minOf { it.second }
        val maxY = grid.cells.keys.maxOf { it.second }
        return Pair(maxX - minX + 1, maxY - minY + 1)
    }
}
