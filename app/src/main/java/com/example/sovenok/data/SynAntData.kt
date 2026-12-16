package com.example.sovenok.data

import kotlin.random.Random

data class SynAntItem(val word: String, val context: String, val isSynonym: Boolean, val answer: String)

data class PreparedItem(val item: SynAntItem, val options: List<String>, val correctIndex: Int)

object SynAntData {

    private val items = listOf(
        SynAntItem("открывать", "открывать дверь", false, "закрывать"),
        SynAntItem("красивый", "красивый цветок", true, "прекрасный"),
        SynAntItem("тяжёлый", "тяжёлый рюкзак", false, "лёгкий"),
        SynAntItem("верный", "верный друг", true, "преданный"),
        SynAntItem("большой", "большой дом", true, "огромный"),
        SynAntItem("узкая", "узкая тропа", false, "широкая"),
        SynAntItem("быстрый", "быстрый поезд", true, "скорый"),
        SynAntItem("холодная", "холодная зима", false, "жаркая"),
        SynAntItem("смелый", "смелый воин", true, "храбрый"),
        SynAntItem("старый", "старый друг", false, "новый"),
        SynAntItem("громкий", "громкий голос", true, "звонкий"),
        SynAntItem("тихая", "тихая ночь", false, "шумная"),
        SynAntItem("трудная", "трудная задача", true, "сложная"),
        SynAntItem("добрый", "добрый человек", true, "отзывчивый"),
        SynAntItem("злой", "злой волк", false, "добрый"),
        SynAntItem("чистая", "чистая вода", true, "прозрачная"),
        SynAntItem("грязный", "грязный пол", false, "чистый"),
        SynAntItem("весёлый", "весёлый праздник", true, "радостный"),
        SynAntItem("грустный", "грустный взгляд", false, "весёлый"),
        SynAntItem("умный", "умный ученик", true, "сообразительный"),
        SynAntItem("глупый", "глупый поступок", false, "умный"),
        SynAntItem("узкая", "узкая улочка", false, "широкая"),
        SynAntItem("высокая", "высокая гора", false, "низкая"),
        SynAntItem("низкий", "низкий стул", false, "высокий"),
        SynAntItem("далёкая", "далёкая страна", false, "близкая"),
        SynAntItem("близкий", "близкий друг", false, "далёкий"),
        SynAntItem("богатый", "богатый купец", true, "состоятельный"),
        SynAntItem("бедный", "бедный крестьянин", false, "богатый"),
        SynAntItem("светлая", "светлая комната", true, "яркая"),
        SynAntItem("тёмная", "тёмная ночь", false, "светлая"),
        SynAntItem("сильный", "сильный ветер", true, "могучий"),
        SynAntItem("слабый", "слабый сигнал", false, "сильный"),
        SynAntItem("острый", "острый нож", false, "тупой"),
        SynAntItem("тупой", "тупой карандаш", false, "острый"),
        SynAntItem("спешить", "спешить на урок", true, "торопиться"),
        SynAntItem("находить", "находить ключи", false, "терять"),
        SynAntItem("день", "светлый день", false, "ночь"),
        SynAntItem("начало", "начало рассказа", false, "конец"),
        SynAntItem("плакать", "горько плакать", true, "рыдать"),
        SynAntItem("горячий", "горячий чай", false, "холодный"),
        SynAntItem("знойный", "знойный день", true, "жаркий"),
        SynAntItem("поднимать", "поднимать флажок", false, "опускать"),
        SynAntItem("мягкий", "мягкий пластилин", false, "твёрдый"),
        SynAntItem("высокий", "высокий забор", false, "низкий"),
        SynAntItem("утро", "раннее утро", false, "вечер"),
        SynAntItem("широкий", "широкий проход", false, "узкий"),
        SynAntItem("огромный", "огромный дом", true, "громадный"),
        SynAntItem("аккуратный", "аккуратный ученик", true, "опрятный"),
        SynAntItem("быстрый бег", "быстрый бег", true, "стремительный"),
        SynAntItem("смелый поступок", "смелый поступок", true, "храбрый"),
        SynAntItem("добрый герой", "добрый герой", false, "злой")
    )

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
        val allAnswers = items.map { it.answer }.distinct()
        return chosen.mapIndexed { idx, it ->
            val distractors = allAnswers.filter { a -> a != it.answer }.shuffled(Random(seed + idx)).take(2)
            val opts = (distractors + it.answer).shuffled(Random(seed + idx + 7))
            PreparedItem(it, opts, opts.indexOf(it.answer))
        }
    }
}
