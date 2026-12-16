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
        SynAntItem("сиять", "ярко сиять", true, "светиться"),
        SynAntItem("молодой", "молодой человек", false, "старый"),
        SynAntItem("зябкий", "зябкий вечер", true, "холодный"),
        SynAntItem("вход", "вход в здание", false, "выход"),
        SynAntItem("сухой", "сухой плащ", false, "мокрый"),
        SynAntItem("трудиться", "усердно трудиться", true, "работать"),
        SynAntItem("трудный", "трудный вопрос", true, "сложный"),
        SynAntItem("говорить", "тихо говорить", true, "разговаривать"),
        SynAntItem("крошечный", "крошечный жук", true, "маленький"),
        SynAntItem("светлый", "светлый коридор", false, "тёмный"),
        SynAntItem("сладкий", "сладкий вкус", false, "горький"),
        SynAntItem("отважный", "отважный спасатель", true, "смелый"),
        SynAntItem("длинный", "длинный шарф", false, "короткий"),
        SynAntItem("тихий", "тихий голос", true, "негромкий"),
        SynAntItem("быстрый бег", "быстрый бег", true, "стремительный"),
        SynAntItem("шагать", "шагать по дороге", true, "идти"),
        SynAntItem("глядеть", "глядеть на небо", true, "смотреть"),
        SynAntItem("смеяться", "весело смеяться", true, "хохотать"),
        SynAntItem("чистый", "чистый костюм", true, "опрятный"),
        SynAntItem("грустный", "грустный взгляд", true, "печальный"),
        SynAntItem("быстрый", "быстрый шаг", false, "медленный")
    )

    private val noiseMasc = listOf(
        "колючий", "пушистый", "гладкий", "липкий", "скользкий", "хрупкий", "крепкий",
        "прочный", "нежный", "резкий", "плотный", "рыхлый", "жидкий", "густой", "редкий",
        "частый", "круглый", "квадратный", "шерстяной", "бумажный", "стеклянный",
        "деревянный", "железный", "золотой", "серебряный", "цветной", "полосатый",
        "клетчатый", "пустой", "зелёный", "кислый", "синий", "тёплый", "красный", "белый",
        "чёрный", "серый", "розовый", "оранжевый", "фиолетовый", "голубой", "коричневый", "жёлтый"
    )
    private val noiseFem = listOf(
        "колючая", "пушистая", "гладкая", "липкая", "скользкая", "хрупкая", "крепкая",
        "прочная", "нежная", "резкая", "плотная", "рыхлая", "жидкая", "густая", "редкая",
        "частая", "круглая", "квадратная", "шерстяная", "бумажная", "стеклянная",
        "деревянная", "железная", "золотая", "серебряная", "цветная", "полосатая",
        "клетчатая", "пустая", "зелёная", "кислая", "синяя", "тёплая", "красная", "белая",
        "чёрная", "серая", "розовая", "оранжевая", "фиолетовая", "голубая", "коричневая", "жёлтая"
    )
    private val noiseVerb = listOf(
        "плавать", "рисовать", "стучать", "шуметь", "лежать", "шептать", "считать",
        "читать", "петь", "спать", "бегать", "прыгать", "строить", "копать", "мыть",
        "шить", "вязать", "пилить", "резать", "клеить", "красить", "летать", "кричать",
        "молчать", "слушать", "смотреть", "думать", "мечтать", "гулять", "отдыхать",
        "бежать", "ехать", "плыть", "лететь", "стоять", "сидеть", "танцевать", "играть", "писать"
    )
    private val noiseNoun = listOf(
        "книга", "школа", "стол", "окно", "берег", "яблоко", "ручка", "дом", "мяч", "лес",
        "река", "поле", "сад", "парк", "мост", "дорога", "гора", "озеро", "море", "луг",
        "улица", "двор", "стена", "крыша", "забор", "ворота", "скамейка", "велосипед",
        "помидор", "огурец", "картофель", "капуста", "морковь", "ромашка", "роза", "берёза",
        "дуб", "клён", "ель", "сосна", "яблоня", "груша", "вишня", "банан", "апельсин",
        "арбуз", "тыква", "перец", "редис", "репа", "свёкла", "лук", "чеснок", "укроп",
        "петрушка", "мята", "подорожник", "одуванчик", "тысячелистник", "полынь", "клевер"
    )

    private fun form(w: String): String {
        val s = w.lowercase()
        return when {
            s.endsWith("ая") || s.endsWith("яя") -> "fem"
            s.endsWith("ое") || s.endsWith("ее") -> "neut"
            s.endsWith("ый") || s.endsWith("ий") || s.endsWith("ой") -> "masc"
            s.endsWith("ть") || s.endsWith("ти") || s.endsWith("ся") || s.endsWith("сь") -> "verb"
            else -> "noun"
        }
    }

    private fun noiseFor(w: String): List<String> = when (form(w)) {
        "fem" -> noiseFem
        "masc", "neut" -> noiseMasc
        "verb" -> noiseVerb
        else -> noiseNoun
    }

    private fun filtered(mode: SynAntTaskMode): List<SynAntItem> = when (mode) {
        SynAntTaskMode.BOTH -> items
        SynAntTaskMode.ONLY_SYN -> items.filter { it.isSynonym }
        SynAntTaskMode.ONLY_ANT -> items.filter { !it.isSynonym }
    }

    fun countAvailable(mode: SynAntTaskMode): Int = filtered(mode).distinctBy { it.word to it.isSynonym }.size

    fun getPrepared(count: Int, mode: SynAntTaskMode, exercise: SynAntExercise, seed: Long): List<PreparedItem> {
        val pool = filtered(mode).distinctBy { it.word to it.isSynonym }
        val random = Random(seed)
        val chosen = pool.shuffled(random).take(minOf(count, pool.size))
        if (exercise == SynAntExercise.WRITE) {
            return chosen.map { PreparedItem(it, emptyList(), -1) }
        }
        return chosen.mapIndexed { idx, it ->
            val noise = noiseFor(it.word).filter { n -> n != it.answer && n != it.word }.shuffled(Random(seed + idx))
            val distractors = noise.take(2)
            val opts = (distractors + it.answer).shuffled(Random(seed + idx + 7))
            PreparedItem(it, opts, opts.indexOf(it.answer))
        }
    }
}
