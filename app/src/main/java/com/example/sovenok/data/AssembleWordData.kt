package com.example.sovenok.data

import kotlin.random.Random

data class WordItem(
    val word: String,
    val syllables: List<String>,
    val emoji: String,
    val difficulty: AssembleDifficulty
)

object AssembleWordData {
    val allWords = listOf(
        
        WordItem("лиса", listOf("ли", "са"), "🦊", AssembleDifficulty.EASY),
        WordItem("коза", listOf("ко", "за"), "🐐", AssembleDifficulty.EASY),
        WordItem("луна", listOf("лу", "на"), "🌙", AssembleDifficulty.EASY),
        WordItem("мама", listOf("ма", "ма"), "👩", AssembleDifficulty.EASY),
        WordItem("рыба", listOf("ры", "ба"), "🐟", AssembleDifficulty.EASY),
        WordItem("вода", listOf("во", "да"), "💧", AssembleDifficulty.EASY),
        WordItem("рука", listOf("ру", "ка"), "✋", AssembleDifficulty.EASY),
        WordItem("нога", listOf("но", "га"), "🦵", AssembleDifficulty.EASY),
        WordItem("гора", listOf("го", "ра"), "⛰️", AssembleDifficulty.EASY),
        WordItem("зима", listOf("зи", "ма"), "❄️", AssembleDifficulty.EASY),
        WordItem("лето", listOf("ле", "то"), "☀️", AssembleDifficulty.EASY),
        WordItem("мыло", listOf("мы", "ло"), "🧼", AssembleDifficulty.EASY),
        WordItem("кино", listOf("ки", "но"), "🎬", AssembleDifficulty.EASY),
        WordItem("небо", listOf("не", "бо"), "☁️", AssembleDifficulty.EASY),
        WordItem("море", listOf("мо", "ре"), "🌊", AssembleDifficulty.EASY),
        WordItem("утка", listOf("ут", "ка"), "🦆", AssembleDifficulty.EASY),
        WordItem("гусь", listOf("гусь"), "🪿", AssembleDifficulty.EASY),
        WordItem("петух", listOf("пе", "тух"), "🐓", AssembleDifficulty.EASY),
        WordItem("сова", listOf("со", "ва"), "🦉", AssembleDifficulty.EASY),
        WordItem("жаба", listOf("жа", "ба"), "🐸", AssembleDifficulty.EASY),
        WordItem("рыба", listOf("ры", "ба"), "🐟", AssembleDifficulty.EASY),
        WordItem("краб", listOf("краб"), "🦀", AssembleDifficulty.EASY),
        WordItem("жук", listOf("жук"), "🪲", AssembleDifficulty.EASY),
        WordItem("муха", listOf("му", "ха"), "🪰", AssembleDifficulty.EASY),
        WordItem("пчела", listOf("пче", "ла"), "🐝", AssembleDifficulty.EASY),
        WordItem("муравей", listOf("му", "ра", "вей"), "🐜", AssembleDifficulty.EASY),
        WordItem("бабочка", listOf("ба", "боч", "ка"), "🦋", AssembleDifficulty.EASY),
        WordItem("улитка", listOf("у", "лит", "ка"), "🐌", AssembleDifficulty.EASY),
        WordItem("паук", listOf("па", "ук"), "🕷️", AssembleDifficulty.EASY),
        
        WordItem("машина", listOf("ма", "ши", "на"), "🚗", AssembleDifficulty.MEDIUM),
        WordItem("собака", listOf("со", "ба", "ка"), "🐶", AssembleDifficulty.MEDIUM),
        WordItem("корова", listOf("ко", "ро", "ва"), "🐮", AssembleDifficulty.MEDIUM),
        WordItem("молоко", listOf("мо", "ло", "ко"), "🥛", AssembleDifficulty.MEDIUM),
        WordItem("ворона", listOf("во", "ро", "на"), "🐦", AssembleDifficulty.MEDIUM),
        WordItem("береза", listOf("бе", "ре", "за"), "🌳", AssembleDifficulty.MEDIUM),
        WordItem("карета", listOf("ка", "ре", "та"), "🎠", AssembleDifficulty.MEDIUM),
        WordItem("бананы", listOf("ба", "на", "ны"), "🍌", AssembleDifficulty.MEDIUM),
        WordItem("помидор", listOf("по", "ми", "дор"), "🍅", AssembleDifficulty.MEDIUM),
        WordItem("огурец", listOf("о", "гу", "рец"), "🥒", AssembleDifficulty.MEDIUM),
        WordItem("телефон", listOf("те", "ле", "фон"), "📱", AssembleDifficulty.MEDIUM),
        WordItem("черепаха", listOf("че", "ре", "па", "ха"), "🐢", AssembleDifficulty.MEDIUM),
        WordItem("ящерица", listOf("я", "ще", "ри", "ца"), "🦎", AssembleDifficulty.MEDIUM),
        WordItem("попугай", listOf("по", "пу", "гай"), "🦜", AssembleDifficulty.MEDIUM),
        WordItem("павлин", listOf("пав", "лин"), "🦚", AssembleDifficulty.MEDIUM),
        WordItem("фламинго", listOf("фла", "мин", "го"), "🦩", AssembleDifficulty.MEDIUM),
        WordItem("жираф", listOf("жи", "раф"), "🦒", AssembleDifficulty.MEDIUM),
        WordItem("зебра", listOf("зе", "бра"), "🦓", AssembleDifficulty.MEDIUM),
        WordItem("кенгуру", listOf("кен", "гу", "ру"), "🦘", AssembleDifficulty.MEDIUM),
        WordItem("панда", listOf("пан", "да"), "🐼", AssembleDifficulty.MEDIUM),
        WordItem("коала", listOf("ко", "а", "ла"), "🐨", AssembleDifficulty.MEDIUM),

        WordItem("черепаха", listOf("че", "ре", "па", "ха"), "🐢", AssembleDifficulty.SUPER_HARD),
        WordItem("кукуруза", listOf("ку", "ку", "ру", "за"), "🌽", AssembleDifficulty.SUPER_HARD),
        WordItem("гусеница", listOf("гу", "се", "ни", "ца"), "🐛", AssembleDifficulty.SUPER_HARD),
        WordItem("пирамида", listOf("пи", "ра", "ми", "да"), "🔺", AssembleDifficulty.SUPER_HARD),
        WordItem("велосипед", listOf("ве", "ло", "си", "пед"), "🚲", AssembleDifficulty.SUPER_HARD),
        WordItem("мотоцикл", listOf("мо", "то", "цикл"), "🏍️", AssembleDifficulty.SUPER_HARD),
        WordItem("самолет", listOf("са", "мо", "лет"), "✈️", AssembleDifficulty.SUPER_HARD)
        WordItem("динозавр", listOf("ди", "но", "завр"), "🦕", AssembleDifficulty.SUPER_HARD),
        WordItem("крокодил", listOf("кро", "ко", "дил"), "🐊", AssembleDifficulty.SUPER_HARD),
        WordItem("бегемот", listOf("бе", "ге", "мот"), "🦛", AssembleDifficulty.SUPER_HARD),
        WordItem("носорог", listOf("но", "со", "рог"), "🦏", AssembleDifficulty.SUPER_HARD),
        WordItem("верблюд", listOf("вер", "блюд"), "🐪", AssembleDifficulty.SUPER_HARD),
        WordItem("обезьяна", listOf("о", "безь", "я", "на"), "🐵", AssembleDifficulty.SUPER_HARD),
    )

    private val firstStepVowels = setOf('а', 'о', 'у', 'ы', 'и')

    fun getWordsForTask(config: AssembleWordConfig): List<WordItem> {
        var filtered = allWords.filter {
            when (config.difficulty) {
                AssembleDifficulty.EASY -> it.difficulty == AssembleDifficulty.EASY
                AssembleDifficulty.MEDIUM -> it.difficulty == AssembleDifficulty.MEDIUM
                AssembleDifficulty.HARD -> it.difficulty == AssembleDifficulty.EASY || it.difficulty == AssembleDifficulty.MEDIUM
                AssembleDifficulty.SUPER_HARD -> it.difficulty == AssembleDifficulty.SUPER_HARD
            }
        }
        if (config.firstStepVowelsOnly) {
            filtered = filtered.filter { word ->
                word.word.all { char -> char !in "яёюе" }
            }
        }
        val limit = minOf(config.wordCount, config.maxWordCount())
        return filtered.shuffled().take(limit)
    }
}
