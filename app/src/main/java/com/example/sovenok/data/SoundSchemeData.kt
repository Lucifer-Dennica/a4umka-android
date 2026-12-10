package com.example.sovenok.data

enum class SoundType { VOWEL, HARD, SOFT }

data class SoundWord(
    val word: String,
    val emoji: String,
    val sounds: List<SoundType>
)

object SoundSchemeData {

    private val H = SoundType.HARD
    private val V = SoundType.VOWEL
    private val S = SoundType.SOFT

    private val words3 = listOf(
        SoundWord("КОТ", "🐱", listOf(H, V, H)),
        SoundWord("ДОМ", "🏠", listOf(H, V, H)),
        SoundWord("СУП", "🥣", listOf(H, V, H)),
        SoundWord("ШАР", "🎈", listOf(H, V, H)),
        SoundWord("РАК", "🦀", listOf(H, V, H)),
        SoundWord("СЫР", "🧀", listOf(H, V, H)),
        SoundWord("КИТ", "🐋", listOf(S, V, H)),
        SoundWord("МИР", "🌍", listOf(S, V, H)),
        SoundWord("НОС", "👃", listOf(H, V, H)),
        SoundWord("РОТ", "👄", listOf(H, V, H)),
        SoundWord("УХО", "👂", listOf(V, H, V)),
        SoundWord("ОСА", "🐝", listOf(V, H, V)),
        SoundWord("ДУШ", "🚿", listOf(H, V, H)),
        SoundWord("ТОК", "⚡", listOf(H, V, H)),
        SoundWord("ЛАК", "💅", listOf(H, V, H)),
        SoundWord("МАК", "🌺", listOf(H, V, H)),
        SoundWord("ДУБ", "🌳", listOf(H, V, H)),
        SoundWord("СОН", "😴", listOf(H, V, H)),
        SoundWord("СОК", "🥤", listOf(H, V, H)),
        SoundWord("МОР", "🌊", listOf(H, V, H)),
        SoundWord("БОР", "🌲", listOf(H, V, H)),
        SoundWord("ДЫМ", "🌫️", listOf(H, V, H)),
        SoundWord("ПАР", "💨", listOf(H, V, H)),
        SoundWord("СЫН", "👦", listOf(H, V, H)),
        SoundWord("ЧАС", "🕐", listOf(S, V, H)),
        SoundWord("ГОД", "📅", listOf(H, V, H)),
        SoundWord("РИС", "🍙", listOf(S, V, H)),
        SoundWord("РОГ", "📯", listOf(H, V, H)),
        SoundWord("НОЖ", "🔪", listOf(H, V, H)),
        SoundWord("СОМ", "🐠", listOf(H, V, H)),
        SoundWord("ЗУБ", "🦷", listOf(H, V, H)),
        SoundWord("ЖУК", "🪲", listOf(H, V, H))
    )

    private val words4 = listOf(
        SoundWord("ЛУНА", "🌙", listOf(H, V, H, V)),
        SoundWord("ЛИСА", "🦊", listOf(S, V, H, V)),
        SoundWord("КРОТ", "🦫", listOf(H, H, V, H)),
        SoundWord("ВОЛК", "🐺", listOf(H, V, H, H)),
        SoundWord("СЛОН", "🐘", listOf(H, H, V, H)),
        SoundWord("ЗИМА", "❄️", listOf(S, V, H, V)),
        SoundWord("РОЗА", "🌹", listOf(H, V, H, V)),
        SoundWord("КОЗА", "🐐", listOf(H, V, H, V)),
        SoundWord("УТКА", "🦆", listOf(V, H, H, V)),
        SoundWord("МЫЛО", "🧼", listOf(H, V, H, V)),
        SoundWord("ГОРА", "⛰️", listOf(H, V, H, V)),
        SoundWord("ДАЧА", "🏡", listOf(H, V, S, V)),
        SoundWord("КАША", "🍲", listOf(H, V, H, V)),
        SoundWord("ГРОМ", "🌩️", listOf(H, H, V, H)),
        SoundWord("ЛАПА", "🐾", listOf(H, V, H, V)),
        SoundWord("НОГА", "🦵", listOf(H, V, H, V)),
        SoundWord("ГЛАЗ", "👁️", listOf(H, H, V, H)),
        SoundWord("ЛИСТ", "🍃", listOf(S, V, H, H)),
        SoundWord("СОБА", "🐕", listOf(H, V, H, V)),
        SoundWord("ТУЧА", "🌥️", listOf(H, V, S, V)),
        SoundWord("ФЛАГ", "🚩", listOf(H, H, V, H)),
        SoundWord("ТОРТ", "🎂", listOf(H, V, H, H)),
        SoundWord("ПЛОВ", "🍚", listOf(H, H, V, H)),
        SoundWord("СУШИ", "🍣", listOf(H, V, H, V)),
        SoundWord("МУКА", "🌾", listOf(H, V, H, V)),
        SoundWord("ЛЫЖИ", "🎿", listOf(H, V, H, V)),
        SoundWord("ТИГР", "🐯", listOf(S, V, H, H)),
        SoundWord("ЩУКА", "🐟", listOf(S, V, H, V)),
        SoundWord("КАРП", "🐡", listOf(H, V, H, V)),
        SoundWord("ПАУК", "🕷️", listOf(H, V, H, V)),
        SoundWord("СТУЛ", "🪑", listOf(H, H, V, H)),
        SoundWord("ОКНО", "🪟", listOf(V, H, H, V)),
        SoundWord("ИГЛА", "🪡", listOf(V, H, H, V)),
        SoundWord("МУХА", "🪰", listOf(H, V, H, V)),
        SoundWord("ПЕРО", "🪶", listOf(H, V, H, V))
    )

    private val words5 = listOf(
        SoundWord("ЗАБОР", "🚧", listOf(H, V, H, V, H)),
        SoundWord("БАНАН", "🍌", listOf(H, V, H, V, H)),
        SoundWord("ТРАВА", "🌿", listOf(H, H, V, H, V)),
        SoundWord("КОШКА", "🐈", listOf(H, V, H, H, V)),
        SoundWord("ПЛИТА", "🍳", listOf(H, S, V, H, V)),
        SoundWord("ЛИМОН", "🍋", listOf(S, V, H, V, H)),
        SoundWord("РУЧКА", "🖊️", listOf(H, V, S, H, V)),
        SoundWord("ЛОЖКА", "🥄", listOf(H, V, H, H, V)),
        SoundWord("ВИЛКА", "🍴", listOf(S, V, H, H, V)),
        SoundWord("ЧАШКА", "☕", listOf(S, V, H, H, V)),
        SoundWord("ТРУБА", "🎺", listOf(H, V, H, V, H)),
        SoundWord("АРБУЗ", "🍉", listOf(V, H, H, V, H)),
        SoundWord("ТОМАТ", "🍅", listOf(H, V, H, V, H)),
        SoundWord("ГРУША", "🍐", listOf(H, H, V, H, V)),
        SoundWord("СЛИВА", "🍑", listOf(H, S, V, H, V)),
        SoundWord("ПИРОГ", "🥧", listOf(S, V, H, V, H)),
        SoundWord("ПИЦЦА", "🍕", listOf(S, V, H, H, V)),
        SoundWord("ЛАПША", "🍜", listOf(H, V, H, H, V)),
        SoundWord("САЛАТ", "🥗", listOf(H, V, H, V, H)),
        SoundWord("МАСЛО", "🧈", listOf(H, V, H, H, V)),
        SoundWord("БАТОН", "🥖", listOf(H, V, H, V, H)),
        SoundWord("БОКАЛ", "🍷", listOf(H, V, H, V, H)),
        SoundWord("РАДИО", "📻", listOf(H, V, H, V, V)),
        SoundWord("ЭКРАН", "🖥️", listOf(V, H, H, V, H)),
        SoundWord("ПАПКА", "📁", listOf(H, V, H, H, V)),
        SoundWord("МЫШКА", "🐭", listOf(H, V, H, H, V)),
        SoundWord("АКУЛА", "🦈", listOf(V, H, H, H, V)),
        SoundWord("САНКИ", "🛷", listOf(H, V, H, H, S)),
        SoundWord("ГРОЗА", "⛈️", listOf(H, H, V, H, V)),
        SoundWord("НИТКА", "🧵", listOf(S, V, H, H, V)),
        SoundWord("КУКЛА", "🪆", listOf(H, V, H, H, V)),
        SoundWord("ДРОВА", "🪵", listOf(H, H, V, H, V)),
        SoundWord("ПЕРЕЦ", "🫑", listOf(H, V, H, V, H)),
        SoundWord("БАНКА", "🫙", listOf(H, V, H, H, V)),
        SoundWord("ГОРОХ", "🫛", listOf(H, V, H, V, H)),
        SoundWord("ЛОТОС", "🪷", listOf(H, V, H, V, H)),
        SoundWord("КРЫЛО", "🪽", listOf(H, H, V, H, V))
    ).filter { it.sounds.size == 5 }

    private fun poolFor(l: SoundSchemeLength) = when (l) {
        SoundSchemeLength.THREE -> words3
        SoundSchemeLength.FOUR -> words4
        SoundSchemeLength.FIVE -> words5
        SoundSchemeLength.MIX -> words3 + words4 + words5
    }

    fun getWords(config: SoundSchemeConfig, count: Int): List<SoundWord> {
        val pool = poolFor(config.length)
        if (pool.isEmpty()) return emptyList()
        val result = mutableListOf<SoundWord>()
        while (result.size < count) {
            result.addAll(pool.shuffled())
        }
        return result.take(count)
    }
}
