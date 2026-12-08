package com.example.sovenok.data

data class CrosswordWord(val word: String, val emoji: String)
data class PlacedWord(val word: String, val emoji: String, val x: Int, val y: Int, val isAcross: Boolean, val num: Int)
data class CrosswordGrid(val cells: Map<Pair<Int, Int>, Char>, val words: List<PlacedWord>, val failedWords: List<String> = emptyList())

object CrosswordData {

    private val easyWords = listOf(
        CrosswordWord("КОТ", "🐱"), CrosswordWord("РАК", "🦀"), CrosswordWord("ДОМ", "🏠"),
        CrosswordWord("ЛЕС", "🌲"), CrosswordWord("СЫР", "🧀"), CrosswordWord("МЯЧ", "⚽"),
        CrosswordWord("ЛУК", "🧅"), CrosswordWord("СОН", "😴"), CrosswordWord("ТОК", "⚡"),
        CrosswordWord("НОС", "👃"), CrosswordWord("РОТ", "👄"), CrosswordWord("ЛЫЖ", "🎿"),
        CrosswordWord("РЫБА", "🐟"), CrosswordWord("ЛИСА", "🦊"), CrosswordWord("МЫЛО", "🧼"),
        CrosswordWord("ЛОПА", "🥄"), CrosswordWord("ТАЗО", "🪣"), CrosswordWord("КОМА", "🦟")
    )

    private val mediumWords = listOf(
        CrosswordWord("ЛИСА", "🦊"), CrosswordWord("РЫБА", "🐟"), CrosswordWord("СНЕГ", "❄️"),
        CrosswordWord("МЯЧ", "⚽"), CrosswordWord("СЫР", "🧀"), CrosswordWord("ЛОШ", "🐴"),
        CrosswordWord("КОЗА", "🐐"), CrosswordWord("ОСА", "🐝"), CrosswordWord("УТКА", "🦆"),
        CrosswordWord("РЕКА", "🏞️"), CrosswordWord("МОРЕ", "🌊"), CrosswordWord("ГОРА", "⛰️"),
        CrosswordWord("ПАРТА", "🪑"), CrosswordWord("ТАРЕЛ", "🍽️"), CrosswordWord("КРОВА", "🛏️"),
        CrosswordWord("ШАРФ", "🧣"), CrosswordWord("КАША", "🥣"), CrosswordWord("МАК", "🌺"),
        CrosswordWord("КЛЮЧ", "🔑"), CrosswordWord("МЯСО", "🍖"), CrosswordWord("СОКИ", "🥤")
    )

    private val hardWords = listOf(
        CrosswordWord("БАНАН", "🍌"), CrosswordWord("ЛИМОН", "🍋"), CrosswordWord("АРБУЗ", "🍉"),
        CrosswordWord("ЯБЛОКО", "🍎"), CrosswordWord("ГРУША", "🍐"), CrosswordWord("СЛИВА", "🍑"),
        CrosswordWord("ВИШНЯ", "🍒"), CrosswordWord("МОРКОВЬ", "🥕"), CrosswordWord("КАПУСТА", "🥬"),
        CrosswordWord("ОГУРЕЦ", "🥒"), CrosswordWord("ТЫКВА", "🎃"), CrosswordWord("РЕПКА", "🥕"),
        CrosswordWord("МАЛИНА", "🍓"), CrosswordWord("СМОРОД", "🫐"), CrosswordWord("КРЫЖА", "🥝"),
        CrosswordWord("АНАНАС", "🍍"), CrosswordWord("АПЕЛЬ", "🍊"), CrosswordWord("КЛУБНИ", "🍓"),
        CrosswordWord("ТОМАТ", "🍅"), CrosswordWord("КАРТО", "🥔"), CrosswordWord("ПЕРЦЫ", "🌶️"),
        CrosswordWord("БАКЛА", "🍆"), CrosswordWord("САЛАТ", "🥗"), CrosswordWord("ЩИ", "🥣")
    )

    private fun poolFor(d: CrosswordDifficulty) = when (d) {
        CrosswordDifficulty.EASY -> easyWords
        CrosswordDifficulty.MEDIUM -> mediumWords
        CrosswordDifficulty.HARD -> hardWords
    }

    private fun minTarget(d: CrosswordDifficulty) = when (d) {
        CrosswordDifficulty.EASY -> 4
        CrosswordDifficulty.MEDIUM -> 5
        CrosswordDifficulty.HARD -> 6
    }

    /** Строит сетку из конкретного порядка слов (greedy по пересечениям). */
    private fun buildFrom(words: List<CrosswordWord>): CrosswordGrid {
        val placed = mutableListOf<PlacedWord>()
        val cells = mutableMapOf<Pair<Int, Int>, Char>()
        var numCounter = 1
        if (words.isEmpty()) return CrosswordGrid(cells, placed)

        val first = words.first()
        placed.add(PlacedWord(first.word, first.emoji, 5, 5, true, numCounter++))
        for (i in first.word.indices) cells[Pair(5 + i, 5)] = first.word[i]

        for (wordObj in words.drop(1)) {
            var found = false
            val snapshot = placed.toList()
            outer@ for (pw in snapshot) {
                for (i in pw.word.indices) {
                    val ch = pw.word[i]
                    val inter = wordObj.word.indexOf(ch)
                    if (inter == -1) continue
                    if (pw.isAcross) {
                        val nx = pw.x + i; val ny = pw.y - inter
                        if (isValidPlacement(cells, wordObj.word, nx, ny, false)) {
                            placed.add(PlacedWord(wordObj.word, wordObj.emoji, nx, ny, false, numCounter++))
                            for (j in wordObj.word.indices) cells[Pair(nx, ny + j)] = wordObj.word[j]
                            found = true; break@outer
                        }
                    } else {
                        val nx = pw.x - inter; val ny = pw.y + i
                        if (isValidPlacement(cells, wordObj.word, nx, ny, true)) {
                            placed.add(PlacedWord(wordObj.word, wordObj.emoji, nx, ny, true, numCounter++))
                            for (j in wordObj.word.indices) cells[Pair(nx + j, ny)] = wordObj.word[j]
                            found = true; break@outer
                        }
                    }
                }
            }
        }
        return CrosswordGrid(cells, placed)
    }

    fun generateGrid(difficulty: CrosswordDifficulty): CrosswordGrid {
        val pool = poolFor(difficulty)
        val min = minTarget(difficulty)
        var best = CrosswordGrid(emptyMap(), emptyList())
        repeat(80) {
            val grid = buildFrom(pool.shuffled())
            if (grid.words.size >= min && grid.words.size >= best.words.size) {
                best = grid
                if (grid.words.size >= min) return grid
            }
        }
        return best
    }

    private fun isValidPlacement(cells: Map<Pair<Int, Int>, Char>, word: String, x: Int, y: Int, isAcross: Boolean): Boolean {
        for (i in word.indices) {
            val cx = if (isAcross) x + i else x
            val cy = if (isAcross) y else y + i
            val existing = cells[Pair(cx, cy)]
            if (existing != null && existing != word[i]) return false
        }
        return true
    }

    fun measureGrid(grid: CrosswordGrid): Pair<Int, Int> {
        if (grid.cells.isEmpty()) return Pair(0, 0)
        val minX = grid.cells.keys.minOf { it.first }
        val maxX = grid.cells.keys.maxOf { it.first }
        val minY = grid.cells.keys.minOf { it.second }
        val maxY = grid.cells.keys.maxOf { it.second }
        return Pair(maxX - minX + 1, maxY - minY + 1)
    }

    fun willFitTwo(difficulty: CrosswordDifficulty): Boolean =
        difficulty != CrosswordDifficulty.HARD
}
