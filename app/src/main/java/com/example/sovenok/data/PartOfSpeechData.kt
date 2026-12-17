package com.example.sovenok.data

import kotlin.random.Random

object PartOfSpeechData {

    private val words = listOf(
        // Существительные одушевлённые
        PartOfSpeechWord("мальчик", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("лиса", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("кот", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("птица", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("ученик", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("учитель", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("врач", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("повар", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("собака", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("медведь", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("девочка", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("бабочка", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        PartOfSpeechWord("заяц", PartOfSpeech.NOUN, animacy = Animacy.ANIMATE),
        
        // Существительные неодушевлённые
        PartOfSpeechWord("лодка", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("звезда", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("река", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("будильник", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("поезд", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("книга", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("стол", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("дом", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("дерево", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("солнце", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("луна", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("облако", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("ветер", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("цветок", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("снег", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("яблоко", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        PartOfSpeechWord("ручей", PartOfSpeech.NOUN, animacy = Animacy.INANIMATE),
        
        // Прилагательные мужской род
        PartOfSpeechWord("быстрый", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("большой", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("добрый", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("пушистый", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("рыжий", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("новый", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("старый", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("умный", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("сильный", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("красивый", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("старательный", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("белый", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        PartOfSpeechWord("весенний", PartOfSpeech.ADJECTIVE, gender = Gender.MASCULINE),
        
        // Прилагательные женский род
        PartOfSpeechWord("рыжая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("маленькая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("новая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("добрая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("красивая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("высокая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("низкая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("тихая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("молодая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("весёлая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("яркая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        PartOfSpeechWord("лёгкая", PartOfSpeech.ADJECTIVE, gender = Gender.FEMININE),
        
        // Прилагательные средний род
        PartOfSpeechWord("спелое", PartOfSpeech.ADJECTIVE, gender = Gender.NEUTER),
        PartOfSpeechWord("большое", PartOfSpeech.ADJECTIVE, gender = Gender.NEUTER),
        PartOfSpeechWord("маленькое", PartOfSpeech.ADJECTIVE, gender = Gender.NEUTER),
        PartOfSpeechWord("доброе", PartOfSpeech.ADJECTIVE, gender = Gender.NEUTER),
        PartOfSpeechWord("красивое", PartOfSpeech.ADJECTIVE, gender = Gender.NEUTER),
        PartOfSpeechWord("высокое", PartOfSpeech.ADJECTIVE, gender = Gender.NEUTER),
        PartOfSpeechWord("низкое", PartOfSpeech.ADJECTIVE, gender = Gender.NEUTER),
        PartOfSpeechWord("тихое", PartOfSpeech.ADJECTIVE, gender = Gender.NEUTER),
        PartOfSpeechWord("тёплое", PartOfSpeech.ADJECTIVE, gender = Gender.NEUTER),
        
        // Прилагательные множественное число
        PartOfSpeechWord("быстрые", PartOfSpeech.ADJECTIVE, gender = Gender.PLURAL),
        PartOfSpeechWord("большие", PartOfSpeech.ADJECTIVE, gender = Gender.PLURAL),
        PartOfSpeechWord("добрые", PartOfSpeech.ADJECTIVE, gender = Gender.PLURAL),
        PartOfSpeechWord("пушистые", PartOfSpeech.ADJECTIVE, gender = Gender.PLURAL),
        PartOfSpeechWord("рыжие", PartOfSpeech.ADJECTIVE, gender = Gender.PLURAL),
        PartOfSpeechWord("новые", PartOfSpeech.ADJECTIVE, gender = Gender.PLURAL),
        PartOfSpeechWord("старые", PartOfSpeech.ADJECTIVE, gender = Gender.PLURAL),
        PartOfSpeechWord("умные", PartOfSpeech.ADJECTIVE, gender = Gender.PLURAL),
        
        // Глаголы
        PartOfSpeechWord("летает", PartOfSpeech.VERB),
        PartOfSpeechWord("едет", PartOfSpeech.VERB),
        PartOfSpeechWord("дует", PartOfSpeech.VERB),
        PartOfSpeechWord("поёт", PartOfSpeech.VERB),
        PartOfSpeechWord("падает", PartOfSpeech.VERB),
        PartOfSpeechWord("светит", PartOfSpeech.VERB),
        PartOfSpeechWord("плывёт", PartOfSpeech.VERB),
        PartOfSpeechWord("пишет", PartOfSpeech.VERB),
        PartOfSpeechWord("улыбается", PartOfSpeech.VERB),
        PartOfSpeechWord("лает", PartOfSpeech.VERB),
        PartOfSpeechWord("бежит", PartOfSpeech.VERB),
        PartOfSpeechWord("идёт", PartOfSpeech.VERB),
        PartOfSpeechWord("читает", PartOfSpeech.VERB),
        PartOfSpeechWord("рисует", PartOfSpeech.VERB),
        PartOfSpeechWord("звонит", PartOfSpeech.VERB),
        PartOfSpeechWord("растёт", PartOfSpeech.VERB),
        PartOfSpeechWord("течёт", PartOfSpeech.VERB),
        PartOfSpeechWord("мерцает", PartOfSpeech.VERB),
        PartOfSpeechWord("прячется", PartOfSpeech.VERB),
        PartOfSpeechWord("журчит", PartOfSpeech.VERB),
        PartOfSpeechWord("смеётся", PartOfSpeech.VERB),
        PartOfSpeechWord("мурлычет", PartOfSpeech.VERB),
        PartOfSpeechWord("искрится", PartOfSpeech.VERB),
        PartOfSpeechWord("прыгает", PartOfSpeech.VERB)
    )

    fun getRandomWords(count: Int, seed: Long): List<PartOfSpeechWord> {
        val random = Random(seed)
        return words.shuffled(random).take(minOf(count, words.size))
    }

    fun countAvailable(): Int = words.size

    fun getRandomTriples(count: Int, seed: Long): List<PartOfSpeechTriple> {
        val random = Random(seed)
        val nouns = words.filter { it.partOfSpeech == PartOfSpeech.NOUN }.shuffled(random)
        val adjectives = words.filter { it.partOfSpeech == PartOfSpeech.ADJECTIVE }.shuffled(random)
        val verbs = words.filter { it.partOfSpeech == PartOfSpeech.VERB }.shuffled(random)
        val n = minOf(count, nouns.size, adjectives.size, verbs.size)
        return (0 until n).map {
            PartOfSpeechTriple(nouns[it], adjectives[it], verbs[it])
        }
    }

    fun getRandomSentences(count: Int, seed: Long): List<PartOfSpeechSentence> {
        val random = Random(seed)
        val nouns = words.filter { it.partOfSpeech == PartOfSpeech.NOUN }.shuffled(random)
        val adjectives = words.filter { it.partOfSpeech == PartOfSpeech.ADJECTIVE }.shuffled(random)
        val verbs = words.filter { it.partOfSpeech == PartOfSpeech.VERB }.shuffled(random)
        val n = minOf(count, nouns.size, adjectives.size, verbs.size)
        return (0 until n).map {
            PartOfSpeechSentence(adjectives[it], nouns[it], verbs[it])
        }
    }

    fun getRandomMixed(count: Int, seed: Long): List<Any> {
        val random = Random(seed)
        val wordsList = getRandomWords(count, seed)
        val triples = getRandomTriples(count, seed + 1)
        val sentences = getRandomSentences(count, seed + 2)
        val all = mutableListOf<Any>()
        all.addAll(wordsList)
        all.addAll(triples)
        all.addAll(sentences)
        return all.shuffled(random).take(minOf(count, all.size))
    }
}
