package com.example.sovenok.data

import kotlin.random.Random

object WordTransferData {

    private val items = listOf(
        // ПРОСТЫЕ
        WordTransferItem("коза", listOf("ко-за"), listOf("к-оза", "коз-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("погода", listOf("по-года", "пого-да"), listOf("п-огода", "погод-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("работа", listOf("ра-бота", "рабо-та"), listOf("р-абота", "работ-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("дорога", listOf("до-рога", "доро-га"), listOf("д-орога", "дорог-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("ворона", listOf("во-рона", "воро-на"), listOf("в-орона", "ворон-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("жирафы", listOf("жи-рафы", "жира-фы"), listOf("ж-ирафы", "жираф-ы"), WordTransferCategory.SIMPLE),
        WordTransferItem("мама", listOf("ма-ма"), listOf("м-ама", "мам-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("папа", listOf("па-па"), listOf("п-апа", "пап-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("ракета", listOf("ра-кета", "раке-та"), listOf("р-акета", "ракет-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("машина", listOf("ма-шина", "маши-на"), listOf("м-ашина", "машин-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("собака", listOf("со-бака", "соба-ка"), listOf("с-обака", "собак-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("корова", listOf("ко-рова", "коро-ва"), listOf("к-орова", "коров-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("вода", listOf("во-да"), listOf("в-ода", "вод-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("рыба", listOf("ры-ба"), listOf("р-ыба", "рыб-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("нога", listOf("но-га"), listOf("н-ога", "ног-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("рука", listOf("ру-ка"), listOf("р-ука", "рук-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("пила", listOf("пи-ла"), listOf("п-ила", "пил-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("луна", listOf("лу-на"), listOf("л-уна", "лун-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("каша", listOf("ка-ша"), listOf("к-аша", "каш-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("лиса", listOf("ли-са"), listOf("л-иса", "лис-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("молоко", listOf("мо-локо", "моло-ко"), listOf("м-олоко", "моло-к-о"), WordTransferCategory.SIMPLE),
        WordTransferItem("бумага", listOf("бу-мага", "бума-га"), listOf("б-умага", "бумаг-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("канава", listOf("ка-нава", "кана-ва"), listOf("к-анава", "канав-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("панама", listOf("па-нама", "пана-ма"), listOf("п-анама", "панам-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("малина", listOf("ма-лина", "мали-на"), listOf("м-алина", "малин-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("кабина", listOf("ка-бина", "каби-на"), listOf("к-абина", "кабин-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("монета", listOf("мо-нета", "моне-та"), listOf("м-онета", "монет-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("лопата", listOf("ло-пата", "лопа-та"), listOf("л-опата", "лопат-а"), WordTransferCategory.SIMPLE),
        WordTransferItem("пеналы", listOf("пе-налы", "пена-лы"), listOf("п-еналы", "пенал-ы"), WordTransferCategory.SIMPLE),
        WordTransferItem("томаты", listOf("то-маты", "тома-ты"), listOf("т-оматы", "томат-ы"), WordTransferCategory.SIMPLE),
        WordTransferItem("кубики", listOf("ку-бики", "куби-ки"), listOf("к-убики", "кубик-и"), WordTransferCategory.SIMPLE),
        WordTransferItem("сапоги", listOf("са-поги", "сапо-ги"), listOf("с-апоги", "сапог-и"), WordTransferCategory.SIMPLE),
        WordTransferItem("арбуз", listOf("ар-буз"), listOf("а-рбуз", "арбу-з"), WordTransferCategory.SIMPLE),
        WordTransferItem("банан", listOf("ба-нан"), listOf("б-анан", "бан-ан"), WordTransferCategory.SIMPLE),
        WordTransferItem("огурец", listOf("о-гурец", "огу-рец"), listOf("ог-урец", "о-г-урец"), WordTransferCategory.SIMPLE),
        WordTransferItem("помидор", listOf("по-мидор", "поми-дор"), listOf("п-омидор", "помид-ор"), WordTransferCategory.SIMPLE),

        // С Й И Ь
        WordTransferItem("зайка", listOf("зай-ка"), listOf("за-йка", "зай-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("майка", listOf("май-ка"), listOf("ма-йка", "май-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("лайка", listOf("лай-ка"), listOf("ла-йка", "лай-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("лейка", listOf("лей-ка"), listOf("ле-йка", "лей-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("гайка", listOf("гай-ка"), listOf("га-йка", "гай-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("чайка", listOf("чай-ка"), listOf("ча-йка", "чай-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("сойка", listOf("сой-ка"), listOf("со-йка", "сой-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("койка", listOf("кой-ка"), listOf("ко-йка", "кой-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("коньки", listOf("ко-ньки", "конь-ки"), listOf("конь-к-и", "ко-н-ьки"), WordTransferCategory.Y_SOFT),
        WordTransferItem("мальчик", listOf("маль-чик"), listOf("ма-льчик", "маль-ч-ик"), WordTransferCategory.Y_SOFT),
        WordTransferItem("подъезд", listOf("подъ-езд"), listOf("по-дъезд", "подъ-е-зд"), WordTransferCategory.Y_SOFT),
        WordTransferItem("грядка", listOf("гряд-ка"), listOf("за-рядка", "гряд-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("тетрадь", listOf("тет-радь"), listOf("те-традь", "тет-р-адь"), WordTransferCategory.Y_SOFT),
        WordTransferItem("пальто", listOf("па-льто", "паль-то"), listOf("па-л-ьто", "пальт-о"), WordTransferCategory.Y_SOFT),
        WordTransferItem("письмо", listOf("пи-сьмо", "пись-мо"), listOf("пи-с-ьмо", "письм-о"), WordTransferCategory.Y_SOFT),
        WordTransferItem("стройка", listOf("строй-ка"), listOf("стро-йка", "строй-к-а"), WordTransferCategory.Y_SOFT),
        WordTransferItem("крыльцо", listOf("кры-льцо", "крыль-цо"), listOf("кры-л-ьцо", "крыльц-о"), WordTransferCategory.Y_SOFT),
        WordTransferItem("площадь", listOf("пло-щадь"), listOf("пл-ощадь", "площ-адь"), WordTransferCategory.Y_SOFT),
        WordTransferItem("йогурт", listOf("йо-гурт"), listOf("й-огурт", "йогу-рт"), WordTransferCategory.Y_SOFT),

        // УДВОЕННЫЕ СОГЛАСНЫЕ
        WordTransferItem("ванна", listOf("ван-на"), listOf("в-анна", "ванн-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("гамма", listOf("гам-ма"), listOf("г-амма", "гамм-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("шоссе", listOf("шос-се"), listOf("шосс-е", "шо-ссе"), WordTransferCategory.DOUBLE),
        WordTransferItem("группа", listOf("груп-па"), listOf("гру-ппа", "групп-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("суббота", listOf("суб-бота"), listOf("су-ббота", "суббот-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("тонна", listOf("тон-на"), listOf("т-онна", "тонн-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("сумма", listOf("сум-ма"), listOf("су-мма", "сумм-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("масса", listOf("мас-са"), listOf("ма-сса", "масс-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("касса", listOf("кас-са"), listOf("ка-сса", "касс-а"), WordTransferCategory.DOUBLE),
        WordTransferItem("аллея", listOf("ал-лея"), listOf("а-ллея", "алле-я"), WordTransferCategory.DOUBLE),
        WordTransferItem("теннис", listOf("тен-нис"), listOf("те-ннис", "тенни-с"), WordTransferCategory.DOUBLE),
        WordTransferItem("классы", listOf("клас-сы"), listOf("кла-ссы", "класс-ы"), WordTransferCategory.DOUBLE),
        WordTransferItem("коллектив", listOf("кол-лектив"), listOf("ко-ллектив", "коллек-тив"), WordTransferCategory.DOUBLE),
        WordTransferItem("килограмм", listOf("кило-грамм", "ки-лограмм"), listOf("килогра-мм", "кило-г-рамм"), WordTransferCategory.DOUBLE),
        WordTransferItem("дилемма", listOf("ди-лемма"), listOf("д-илемма", "дилем-ма"), WordTransferCategory.DOUBLE),
        WordTransferItem("терраса", listOf("тер-раса"), listOf("те-рраса", "террас-а"), WordTransferCategory.DOUBLE),

        // НЕЛЬЗЯ ПЕРЕНЕСТИ (одна гласная / односложные)
        WordTransferItem("стол", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("волк", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("дом", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("мышь", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("хлеб", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("друг", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("ночь", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("день", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("лист", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("мяч", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("соль", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("ель", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("шар", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("кот", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("юла", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("яма", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("шея", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("сом", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("сон", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE), 
        WordTransferItem("душ", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),        
        WordTransferItem("аист", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("июнь", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("ёж", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE),
        WordTransferItem("осень", emptyList(), emptyList(), WordTransferCategory.NON_TRANSFERABLE)
    )

    private fun poolFor(mode: WordTransferTaskMode): List<WordTransferItem> = when (mode) {
        WordTransferTaskMode.ALL -> items
        WordTransferTaskMode.SIMPLE -> items.filter { it.category == WordTransferCategory.SIMPLE }
        WordTransferTaskMode.Y_SOFT -> items.filter { it.category == WordTransferCategory.Y_SOFT }
        WordTransferTaskMode.DOUBLE -> items.filter { it.category == WordTransferCategory.DOUBLE }
        WordTransferTaskMode.CAN_TRANSFER -> items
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
                val opts = listOf("можно", "нельзя")
                PreparedTransfer(it, opts, if (can) 0 else 1)
            } else if (it.validTransfers.isEmpty()) {
                val wrongs = it.wrongTransfers.shuffled(Random(seed + idx)).take(2)
                val opts = (wrongs + "Переносить нельзя").shuffled(Random(seed + idx + 7))
                PreparedTransfer(it, opts, opts.indexOf("Переносить нельзя"))
            } else {
                val correct = it.validTransfers.firstOrNull() ?: it.word
                val wrongs = it.wrongTransfers.shuffled(Random(seed + idx)).take(2)
                val opts = (wrongs + correct).shuffled(Random(seed + idx + 7))
                PreparedTransfer(it, opts, opts.indexOf(correct))
            }
        }
    }
}
