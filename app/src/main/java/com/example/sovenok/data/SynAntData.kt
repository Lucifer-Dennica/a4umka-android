package com.example.sovenok.data

import kotlin.random.Random

enum class WordClass { NOUN, VERB, ADJ }

data class SynAntItem(val word: String, val context: String, val isSynonym: Boolean, val answer: String, val pos: WordClass)

data class PreparedItem(val item: SynAntItem, val options: List<String>, val correctIndex: Int)

object SynAntData {

    private val items = listOf(
        SynAntItem("открывать", "открывать дверь", false, "закрывать", WordClass.VERB),
        SynAntItem("красивый", "красивый цветок", true, "прекрасный", WordClass.ADJ),
        SynAntItem("тяжёлый", "тяжёлый рюкзак", false, "лёгкий", WordClass.ADJ),
        SynAntItem("верный", "верный друг", true, "преданный", WordClass.ADJ),
        SynAntItem("большой", "большой дом", true, "огромный", WordClass.ADJ),
        SynAntItem("узкая", "узкая тропа", false, "широкая", WordClass.ADJ),
        SynAntItem("быстрый", "быстрый поезд", true, "скорый", WordClass.ADJ),
        SynAntItem("холодная", "холодная зима", false, "жаркая", WordClass.ADJ),
        SynAntItem("смелый", "смелый воин", true, "храбрый", WordClass.ADJ),
        SynAntItem("старый", "старый друг", false, "новый", WordClass.ADJ),
        SynAntItem("громкий", "громкий голос", true, "звонкий", WordClass.ADJ),
        SynAntItem("тихая", "тихая ночь", false, "шумная", WordClass.ADJ),
        SynAntItem("трудная", "трудная задача", true, "сложная", WordClass.ADJ),
        SynAntItem("добрый", "добрый человек", true, "отзывчивый", WordClass.ADJ),
        SynAntItem("злой", "злой волк", false, "добрый", WordClass.ADJ),
        SynAntItem("чистая", "чистая вода", true, "прозрачная", WordClass.ADJ),
        SynAntItem("грязный", "грязный пол", false, "чистый", WordClass.ADJ),
        SynAntItem("весёлый", "весёлый праздник", true, "радостный", WordClass.ADJ),
        SynAntItem("грустный", "грустный взгляд", false, "весёлый", WordClass.ADJ),
        SynAntItem("умный", "умный ученик", true, "сообразительный", WordClass.ADJ),
        SynAntItem("глупый", "глупый поступок", false, "умный", WordClass.ADJ),
        SynAntItem("высокая", "высокая гора", false, "низкая", WordClass.ADJ),
        SynAntItem("низкий", "низкий стул", false, "высокий", WordClass.ADJ),
        SynAntItem("далёкая", "далёкая страна", false, "близкая", WordClass.ADJ),
        SynAntItem("близкий", "близкий друг", false, "далёкий", WordClass.ADJ),
        SynAntItem("богатый", "богатый купец", true, "состоятельный", WordClass.ADJ),
        SynAntItem("бедный", "бедный крестьянин", false, "богатый", WordClass.ADJ),
        SynAntItem("светлая", "светлая комната", true, "яркая", WordClass.ADJ),
        SynAntItem("тёмная", "тёмная ночь", false, "светлая", WordClass.ADJ),
        SynAntItem("сильный", "сильный ветер", true, "могучий", WordClass.ADJ),
        SynAntItem("слабый", "слабый сигнал", false, "сильный", WordClass.ADJ),
        SynAntItem("острый", "острый нож", false, "тупой", WordClass.ADJ),
        SynAntItem("тупой", "тупой карандаш", false, "острый", WordClass.ADJ),
        SynAntItem("спешить", "спешить на урок", true, "торопиться", WordClass.VERB),
        SynAntItem("находить", "находить ключи", false, "терять", WordClass.VERB),
        SynAntItem("день", "светлый день", false, "ночь", WordClass.NOUN),
        SynAntItem("начало", "начало рассказа", false, "конец", WordClass.NOUN),
        SynAntItem("плакать", "горько плакать", true, "рыдать", WordClass.VERB),
        SynAntItem("горячий", "горячий чай", false, "холодный", WordClass.ADJ),
        SynAntItem("знойный", "знойный день", true, "жаркий", WordClass.ADJ),
        SynAntItem("поднимать", "поднимать флажок", false, "опускать", WordClass.VERB),
        SynAntItem("мягкий", "мягкий пластилин", false, "твёрдый", WordClass.ADJ),
        SynAntItem("высокий", "высокий забор", false, "низкий", WordClass.ADJ),
        SynAntItem("утро", "раннее утро", false, "вечер", WordClass.NOUN),
        SynAntItem("широкий", "широкий проход", false, "узкий", WordClass.ADJ),
        SynAntItem("огромный", "огромный дом", true, "громадный", WordClass.ADJ),
        SynAntItem("аккуратный", "аккуратный ученик", true, "опрятный", WordClass.ADJ),
        SynAntItem("сиять", "ярко сиять", true, "светиться", WordClass.VERB),
        SynAntItem("молодой", "молодой человек", false, "старый", WordClass.ADJ),
        SynAntItem("зябкий", "зябкий вечер", true, "холодный", WordClass.ADJ),
        SynAntItem("вход", "вход в здание", false, "выход", WordClass.NOUN),
        SynAntItem("сухой", "сухой плащ", false, "мокрый", WordClass.ADJ),
        SynAntItem("трудиться", "усердно трудиться", true, "работать", WordClass.VERB),
        SynAntItem("трудный", "трудный вопрос", true, "сложный", WordClass.ADJ),
        SynAntItem("быстрый", "быстрый шаг", false, "медленный", WordClass.ADJ)
    )

    private val noiseVerb = listOf("плавать", "рисовать", "стучать", "шуметь", "лежать", "шептать", "считать", "читать", "петь", "спать")
    private val noiseAdj = listOf("колючий", "пустой", "круглый", "длинный", "зелёный", "сладкий", "кислый", "громкий", "деревянный", "синий")
    private val noiseNoun = listOf("книга", "школа", "стол", "окно", "берег", "яблоко", "ручка", "дом", "мяч", "лес")

    private fun filtered(mode: SynAntTaskMode): List<SynAntItem> = when (mode) {
        SynAntTaskMode.BOTH -> items
        SynAntTaskMode.ONLY_SYN -> items.filter { it.isSynonym }
        SynAntTaskMode.ONLY_ANT -> items.filter { !it.isSynonym }
    }

    fun countAvailable(mode: SynAntTaskMode): Int = filtered(mode).size

    fun getPrepared(count: Int, mode: SynAntTaskMode, exercise: SynAntExercise, seed: Long): List<PreparedItem> {
        val pool = filtered(mode)
        val random = Random(seed)
        val chosen = pool.shuffled(random).take(minOf(count, pool.size))
        if (exercise == SynAntExercise.WRITE) {
            return chosen.map { PreparedItem(it, emptyList(), -1) }
        }
        return chosen.mapIndexed { idx, it ->
            val noise = when (it.pos) {
                WordClass.VERB -> noiseVerb
                WordClass.ADJ -> noiseAdj
                WordClass.NOUN -> noiseNoun
            }.filter { n -> n != it.answer && n != it.word }.shuffled(Random(seed + idx))
            val distractors = noise.take(2)
            val opts = (distractors + it.answer).shuffled(Random(seed + idx + 7))
            PreparedItem(it, opts, opts.indexOf(it.answer))
        }
    }
}
