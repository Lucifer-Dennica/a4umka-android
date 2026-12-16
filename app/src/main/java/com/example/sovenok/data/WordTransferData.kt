package com.example.sovenok.data

import kotlin.random.Random

object WordTransferData {

    private val items = listOf(
        // ПРОСТЫЕ
        WordTransferItem("коза", listOf("ко-за"), listOf("к-оза"), WordTransferCategory.SIMPLE),
        WordTransferItem("погода", listOf("по-года", "пого-да"), listOf("п-огода", "пого-д-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("работа", listOf("ра-бота", "рабо-та"), listOf("р-абота", "рабо-т-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("дорога", listOf("до-рога", "доро-га"), listOf("д-орога", "доро-г-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("ворона", listOf("во-рона", "воро-на"), listOf("в-орона", "воро-н-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("жирафы", listOf("жи-рафы", "жира-фы"), listOf("ж-ирафы", "жира-ф-ы"), WordTransferCategory.SIMPLE),
        WordTransferItem("мама", listOf("ма-ма"), listOf("м-ама"), WordTransferCategory.SIMPLE),
        WordTransferItem("папа", listOf("па-па"), listOf("п-апа"), WordTransferCategory.SIMPLE),
        WordTransferItem("ракета", listOf("ра-кета", "раке-та"), listOf("р-акета", "раке-т-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("машина", listOf("ма-шина", "маши-на"), listOf("м-ашина", "маши-н-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("собака", listOf("со-бака", "соба-ка"), listOf("с-обака", "соба-к-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("корова", listOf("ко-рова", "коро-ва"), listOf("к-орова", "коро-в-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("лимон", listOf("ли-мон"), listOf("л-имон"), WordTransferCategory.SIMPLE),
        WordTransferItem("арбуз", listOf("ар-буз"), listOf("а-рбуз"), WordTransferCategory.SIMPLE),
        WordTransferItem("банан", listOf("ба-нан"), listOf("б-анан"), WordTransferCategory.SIMPLE),
        WordTransferItem("помидор", listOf("по-мидор", "поми-дор"), listOf("п-омидор"), WordTransferCategory.SIMPLE),
        WordTransferItem("огурец", listOf("о-гурец"), listOf("ог-урец"), WordTransferCategory.SIMPLE),
        // С Й И Ь
        WordTransferItem("зайка", listOf("зай-ка"), listOf("за-йка", "зай-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("майка", listOf("май-ка"), listOf("ма-йка"), WordTransferCategory.Y_SOFT),
        WordTransferItem("койка", listOf("кой-ка"), listOf("ко-йка"), WordTransferCategory.Y_SOFT),
        WordTransferItem("чайка", listOf("чай-ка"), listOf("ча-йка"), WordTransferCategory.Y_SOFT),
        WordTransferItem("коньки", listOf("конь-ки"), listOf("ко-ньки", "конь-к-и"), WordTransferCategory.Y_SOFT),
        WordTransferItem("мальчик", listOf("маль-чик"), listOf("ма-льчик"), WordTransferCategory.Y_SOFT),
        WordTransferItem("подъезд", listOf("подъ-езд"), listOf("по-дъезд"), WordTransferCategory.Y_SOFT),
        WordTransferItem("грядка", listOf("гряд-ка"), listOf("за-рядка", "гряд-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("тетрадь", listOf("тет-радь"), listOf("те-т-радь"), WordTransferCategory.Y_SOFT),
        WordTransferItem("пальто", listOf("паль-то"), listOf("па-льто"), WordTransferCategory.Y_SOFT),
        WordTransferItem("письмо", listOf("пись-мо"), listOf("пи-сьмо"), WordTransferCategory.Y_SOFT),
        WordTransferItem("площадь", listOf("пло-щадь"), listOf("пл-ощадь"), WordTransferCategory.Y_SOFT),
        WordTransferItem("йогурт", listOf("йо-гурт"), listOf("й-огурт"), WordTransferCategory.Y_SOFT),
        // УДВОЕННЫЕ СОГЛАСНЫЕ
        WordTransferItem("ванна", listOf("ван-на"), listOf("в-анна", "ванн-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("гамма", listOf("гам-ма"), listOf("г-амма", "гамм-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("шоссе", listOf("шосс-е"), listOf("шо-ссе"), WordTransferCategory.DOUBLE),
        WordTransferItem("группа", listOf("групп-а"), listOf("гру-ппа"), WordTransferCategory.DOUBLE),
        WordTransferItem("суббота", listOf("суб-бота"), listOf("су-ббота"), WordTransferCategory.DOUBLE),
        WordTransferItem("тонна", listOf("тон-на"), listOf("т-онна"), WordTransferCategory.DOUBLE),
        WordTransferItem("сумма", listOf("сум-ма"), listOf("су-мма"), WordTransferCategory.DOUBLE),
        WordTransferItem("аллея", listOf("ал-лея"), listOf("а-ллея"), WordTransferCategory.DOUBLE),
        WordTransferItem("коллектив", listOf("кол-лектив"), listOf("ко-ллектив"), WordTransferCategory.DOUBLE),
        WordTransferItem("килограмм", listOf("ки-лограмм", "кило-грамм"), listOf("килогра-мм"), WordTransferCategory.DOUBLE),
        WordTransferItem("дилемма", listOf("ди-лемма"), listOf("д-илемма"), WordTransferCategory.DOUBLE),
        WordTransferItem("терраса", listOf("тер-раса"), listOf("те-рраса"), WordTransferCategory.DOUBLE),
        // НЕЛЬЗЯ ПЕРЕНЕСТИ
        WordTransferItem("стол", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("волк", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("дом", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("мышь", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("хлеб", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("друг", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("класс", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("ночь", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("день", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("лист", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("мяч", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("соль", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("ель", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("шар", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("кот", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE)
    )

    private fun poolFor(mode: WordTransferTaskMode): List<WordTransferItem> = when (mode) {
        WordTransferTaskMode.ALL -> items
        WordTransferTaskMode.SIMPLE -> items.filter { it.category == WordTransferCategory.SIMPLE }
        WordTransferTaskMode.Y_SOFT -> items.filter { it.category == WordTransferCategory.Y_SOFT }
        WordTransferTaskMode.DOUBLE -> items.filter { it.category == WordTransferCategory.DOUBLE }
        WordTransferTaskMode.CAN_TRANSFER -> items // и можно, и нельзя
    }

    fun countAvailable(mode: WordTransferTaskMode): Int = poolFor(mode).distinctBy { it.word }.size

    fun getPrepared(count: Int, mode: WordTransferTaskMode, exercise: WordTransferExercise, seed: Long): List<PreparedTransfer> {
        val pool = poolFor(mode).distinctBy { it.word }
        val random = Random(seed)
        val chosen = pool.shuffled(random).take(minOf(count, pool.size))
        if (exercise == WordTransferExercise.WRITE) {
            return chosen.map { PreparedTransfer(it, emptyList(), -1) }
        }
        return chosen.mapIndexed { idx, it ->
            if (mode == WordTransferTaskMode.CAN_TRANSFER) {
                val can = it.validTransfers.isNotEmpty()
                val opts = listOf("можно", "нельзяз")
                PreparedTransfer(it, opts, if (can) 0 else 1)
            } else {
                val correct = it.validTransfers.firstOrNull() ?: it.word
                val wrongs = it.wrongTransfers.shuffled(Random(seed + idx)).take(2)
                val opts = (wrongs + correct).shuffled(Random(seed + idx + 7))
                PreparedTransfer(it, opts, opts.indexOf(correct))
            }
        }
    }
}
