package com.example.sovenok.data

import kotlin.random.Random

data class AutoWord(val word: String, val emoji: String, val highlightIndex: Int, val position: Int)

data class SoundData(
    val syllables: List<Pair<String, Int>>,
    val wordsStart: List<AutoWord>,
    val wordsMiddle: List<AutoWord>,
    val wordsEnd: List<AutoWord>,
    val phrases: List<Pair<String, Int>>,
    val whereIsSound: List<AutoWord>
)

data class PairWord(val word: String, val emoji: String, val correctSound: String)

data class PairData(
    val syllables: List<String>,
    val words: List<PairWord>
)

object SoundAutomationData {
    private val rData = SoundData(
        syllables = listOf(
            Pair("РА", 0), Pair("РО", 0), Pair("РУ", 0), Pair("РЫ", 0),
            Pair("АР", 1), Pair("ОР", 1), Pair("УР", 1), Pair("ЫР", 1),
            Pair("АРА", 1), Pair("ОРО", 1), Pair("УРУ", 1), Pair("ЫРЫ", 1),
            Pair("ТРА",1),Pair("ТРО",1),Pair("ТРУ",1),Pair("ТРЫ",1),
            Pair("КРА",1),Pair("КРО",1),Pair("КРУ",1),Pair("КРЫ",1),
            Pair("РА-РО-РУ",0),Pair("РО-РУ-РЫ",0),Pair("РУ-РЫ-РА",0),Pair("РЫ-РА-РО",0)
        ),
        wordsStart = listOf(
            AutoWord("РАК", "🦞", 0, 0), AutoWord("РУЧКА", "🖊️", 0, 0), 
            AutoWord("РУКА", "✋", 0, 0), AutoWord("РАКУШКА", "🐚", 0, 0),
            AutoWord("РОЗА", "🌹", 0, 0), AutoWord("РАДУГА", "🌈", 0, 0),
            AutoWord("РАКЕТА", "🚀", 0, 0), AutoWord("РОМАШКА", "🌼", 0, 0),
            AutoWord("РУБАШКА", "👔", 0, 0), AutoWord("РАДИО", "📻", 0, 0)
        ),
        wordsMiddle = listOf(
            AutoWord("ЗЕБРА", "🦓", 3, 1), AutoWord("ШОРТЫ", "🩳", 2, 1), 
            AutoWord("ШАРФ", "🧣", 2, 1), AutoWord("ГРУША", "🍐", 1, 1),
            AutoWord("КОРОВА", "🐄", 2, 1), AutoWord("МОРОЗ", "🥶", 2, 1),
            AutoWord("ГРУЗОВИК", "🚛", 1, 1), AutoWord("КРОВАТЬ", "🛏️", 1, 1),
            AutoWord("ВЕДРО", "🪣", 1, 1), AutoWord("КРАН", "🏗️", 1, 1),
            AutoWord("МОРКОВЬ", "🥕", 2, 1), AutoWord("БАРАБАН", "🥁", 2, 1),
            AutoWord("КЕНГУРУ", "🦘", 5, 1), AutoWord("ПАРОВОЗ", "🚂", 2, 1),
            AutoWord("БАРАН", "🐏", 2, 1), AutoWord("КОРОНА", "👑", 2, 1),
            AutoWord("ДРАКОН", "🐉", 1, 1), AutoWord("ПАРАШЮТ", "🪂", 2, 1),
            AutoWord("ВОРОТА", "⚽", 2, 1), AutoWord("ГРУША", "🍐", 1, 1)
        ),
        wordsEnd = listOf(
            AutoWord("ПОВАР", "👨‍🍳", 4, 2), AutoWord("ТОПОР", "🪓", 4, 2), 
            AutoWord("ТИГР", "🐯", 3, 2), AutoWord("СЫР", "🧀", 2, 2),
            AutoWord("СВЕТОФОР", "🚦", 7, 2), AutoWord("КОМАР", "🦟", 4, 2),
            AutoWord("МУХОМОР", "🍄", 6, 2), AutoWord("ПОМИДОР", "🍅", 6, 2),
            AutoWord("ВЕЧЕР", "🌆", 4, 2), AutoWord("ПАР", "💨", 2, 2)
        ),
        phrases = listOf(
            Pair("Ра-ра-ра — начинается игра.", 0),
            Pair("Ар-ар-ар — закипает самовар.", 0),
            Pair("Ур-ур-ур — у бабушки много кур.", 0),
            Pair("Ор-ор-ор — вот высокий забор.", 0),
            Pair("Ру-ру-ру — мы играем в кенгуру.", 0),
            Pair("Ры-ры-ры — у Тамары шары.", 0),
            Pair("Ыр-ыр-ыр — это вкусный сыр.", 0),
            Pair("Тра-тра-тра — у ворот трава.", 0),
            Pair("Ро-ро-ро — у Романа ведро.", 0),
            Pair("Жираф высокий.", 0),
            Pair("У Тамары красный шар.", 0),
            Pair("Вот вкусный торт.", 0),
            Pair("Корова ест траву.", 0),
            Pair("Тигр рычит: р-р-р!", 0),
            Pair("У Романа ракета.", 0),
            Pair("Мы едим морковку.", 0),
            Pair("Паровоз гудит: ту-ту!", 0),
            Pair("Комар жужжит над ухом.", 0),
            Pair("У рыбака рыба.", 0)
        ),
        whereIsSound = listOf(
            AutoWord("ПОМИДОР", "🍅", 6, 2), AutoWord("КОМПЬЮТЕР", "💻", 8, 2), 
            AutoWord("ДРАКОН", "🐉", 1, 1), AutoWord("РАДУГА", "🌈", 0, 0),
            AutoWord("БОБР", "🦫", 3, 2), AutoWord("КОРОВА", "🐄", 2, 1), 
            AutoWord("РОЗА", "🌹", 0, 0), AutoWord("РАК", "🦞", 0, 0),
            AutoWord("РУЧКА", "🖊️", 0, 0), AutoWord("СВЕТОФОР", "🚦", 7, 2), 
            AutoWord("КРАБ", "🦀", 1, 1), AutoWord("КОРОНА", "👑", 2, 1),
            AutoWord("ТИГР", "🐯", 3, 2), AutoWord("ПАНДА", "🐼", 4, 1),
            AutoWord("КРОТ", "🦫", 1, 1), AutoWord("КРЫСА", "🐀", 2, 1)
        )
    )

    private val lData = SoundData(
        syllables = listOf(
            Pair("ЛА", 0), Pair("ЛО", 0), Pair("ЛУ", 0), Pair("ЛЫ", 0),
            Pair("АЛ", 1), Pair("ОЛ", 1), Pair("УЛ", 1), Pair("ЫЛ", 1),
            Pair("АЛА", 1), Pair("ОЛО", 1), Pair("УЛУ", 1), Pair("ЫЛЫ", 1),
            Pair("ПЛА",1),Pair("ПЛО",1),Pair("ПЛУ",1),Pair("ПЛЫ",1),
            Pair("КЛА",1),Pair("КЛО",1),Pair("КЛУ",1),Pair("КЛЫ",1),
            Pair("ЛА-ЛО-ЛУ",0),Pair("ЛО-ЛУ-ЛЫ",0),Pair("ЛУ-ЛЫ-ЛА",0),Pair("ЛЫ-ЛА-ЛО",0)
        ),
        wordsStart = listOf(
            AutoWord("ЛУК", "🧅", 0, 0), AutoWord("ЛАМПА", "💡", 0, 0), 
            AutoWord("ЛОЖКА", "🥄", 0, 0), AutoWord("ЛОДКА", "🛶", 0, 0),
            AutoWord("ЛАК", "💅", 0, 0), AutoWord("ЛЫЖИ", "🎿", 0, 0),
            AutoWord("ЛАМА", "🦙", 0, 0), AutoWord("ЛЕВ", "🦁", 0, 0),
            AutoWord("ЛИСА", "🦊", 0, 0), AutoWord("ЛУНА", "🌙", 0, 0),
            AutoWord("ЛЕС", "🌲", 0, 0)
        ),
        wordsMiddle = listOf(
            AutoWord("ПИЛА", "🪚", 2, 1), AutoWord("ЮЛА", "🪀", 1, 1), 
            AutoWord("КУКЛА", "🪆", 3, 1), AutoWord("ХАЛАТ", "🥼", 2, 1),
            AutoWord("МОЛОКО", "🥛", 2, 1), AutoWord("КОЛЕСО", "🎡", 2, 1),
            AutoWord("МАЛИНА", "🫐", 2, 1), AutoWord("ТУЛЬПАН", "🌷", 2, 1),
            AutoWord("ПОЛИЦА", "🚓", 2, 1), AutoWord("КОЛЬЦО", "💍", 2, 1),
            AutoWord("ПАЛЬТО", "🧥", 2, 1), AutoWord("ФИЛИН", "🦉", 2, 1)
        ),
        wordsEnd = listOf(
            AutoWord("СТОЛ", "🪵", 3, 2), AutoWord("СТУЛ", "🪑", 3, 2), 
            AutoWord("ФУТБОЛ", "⚽", 5, 2), AutoWord("ОСЁЛ", "🐴", 3, 2),
            AutoWord("ПЕНАЛ", "👝", 4, 2), AutoWord("БОКАЛ", "🍷", 4, 2)
        ),
        phrases = listOf(
            Pair("Лы-лы-лы — моем чистые полы.", 0),
            Pair("Лу-лу-лу — стол стоит в углу.", 0),
            Pair("Ол-ол-ол — мы садимся за стол.", 0),
            Pair("Ыл-ыл-ыл — мишка лапы мыл.", 0),
            Pair("Ла-ла-ла — наша Мила весела.", 0),
            Pair("Ло-ло-ло — в доме стало тепло.", 0),
            Pair("Ул-ул-ул — вот высокий стул.", 0),
            Pair("Пла-пла-пла — лодка по воде уплыла.", 0),
            Pair("Гла-гла-гла — вот какая игла.", 0),
            Pair("Ал-ал-ал — кот клубок укатал.", 0),
            Pair("Слон пьёт воду.", 0),
            Pair("Над домом плывут облака.", 0),
            Pair("Волк воет на луну.", 0),
            Pair("Вот сочное яблоко.", 0),
            Pair("Белка ест шишку.", 0),
            Pair("Котёнок пьёт молоко.", 0),
            Pair("У Володи лодка.", 0),
            Pair("Мила моет ложку.", 0),
            Pair("Клоун смешит малышей.", 0)
        ),
        whereIsSound = listOf(
            AutoWord("ЛИМОН", "🍋", 0, 0), AutoWord("ЮЛА", "🪀", 1, 1), 
            AutoWord("СТОЛ", "🪵", 3, 2), AutoWord("ПАЛАТКА", "⛺", 3, 1),
            AutoWord("ЛУНА", "🌙", 0, 0), AutoWord("КУКЛА", "🪆", 3, 1), 
            AutoWord("ДЯТЕЛ", "🐦", 3, 2), AutoWord("ЛЫЖИ", "🎿", 0, 0),
            AutoWord("МОЛОКО", "🥛", 2, 1), AutoWord("ЛОШАДЬ", "🐎", 0, 0), 
            AutoWord("ОСЁЛ", "🐴", 3, 2), AutoWord("БУЛКА", "🥖", 2, 1),
            AutoWord("СТУЛ", "🪑", 3, 2), AutoWord("ЗЕРКАЛО", "🪞", 4, 1),
            AutoWord("ПАЗЛ", "🧩", 2, 1), AutoWord("ИГЛА", "🪡", 3, 2)
        )
    )

    private val sData = SoundData(
        syllables = listOf(
            Pair("СА", 0), Pair("СО", 0), Pair("СУ", 0), Pair("СЫ", 0),
            Pair("АС", 1), Pair("ОС", 1), Pair("УС", 1), Pair("ЫС", 1),
            Pair("АСА", 1), Pair("ОСО", 1), Pair("УСУ", 1), Pair("ЫСЫ", 1),
            Pair("СТА",0),Pair("СТО",0),Pair("СТУ",0),Pair("СТЫ",0),
            Pair("СКА",0),Pair("СКО",0),Pair("СКУ",0),Pair("СКЫ",0),
            Pair("СА-СО-СУ",0),Pair("СО-СУ-СЫ",0),Pair("СУ-СЫ-СА",0),Pair("СЫ-СА-СО",0)
        ),
        wordsStart = listOf(
            AutoWord("СОБАКА", "🐕", 0, 0), AutoWord("СЛОН", "🐘", 0, 0), 
            AutoWord("СЫР", "🧀", 0, 0), AutoWord("САМОЛЁТ", "✈️", 0, 0),
            AutoWord("СОВА", "🦉", 0, 0), AutoWord("САМОКАТ", "🛴", 0, 0),
            AutoWord("СОЛНЦЕ", "☀️", 0, 0), AutoWord("САНКИ", "🛷", 0, 0),
            AutoWord("СТУЛ", "🪑", 0, 0)
        ),
        wordsMiddle = listOf(
            AutoWord("ЛИСА", "🦊", 2, 1), AutoWord("ОСА", "🐝", 1, 1), 
            AutoWord("КОСА", "🌾", 2, 1), AutoWord("ВЕСЫ", "⚖️", 2, 1),
            AutoWord("РОСА", "💧", 2, 1), AutoWord("МЫСОК", "🏔️", 2, 1),
            AutoWord("ЛОСЬ", "🫎", 2, 1), AutoWord("НОСКИ", "🧦", 2, 1),
            AutoWord("ПОСОХ", "🦯", 2, 1)
        ),
        wordsEnd = listOf(
            AutoWord("НОС", "👃", 2, 2), AutoWord("ЛЕС", "🌲", 2, 2), 
            AutoWord("ПЁС", "🐕", 2, 2), AutoWord("АВТОБУС", "🚌", 6, 2),
            AutoWord("ПОЯС", "🎽", 3, 2), AutoWord("ВКУС", "👅", 3, 2),
            AutoWord("КОМПАС", "🧭", 5, 2), AutoWord("ГЛОБУС", "🌐", 5, 2)
        ),
        phrases = listOf(
            Pair("Со-со-со — у Сони колесо.", 0),
            Pair("Ас-ас-ас — в вазе сочный ананас.", 0),
            Pair("Су-су-су — было холодно в лесу.", 0),
            Pair("Ско-ско-ско — нам налили молоко.", 0),
            Pair("Ос-ос-ос — у собаки мокрый нос.", 0),
            Pair("Са-са-са — в лесу бегает лиса.", 0),
            Pair("Ста-ста-ста — в доме чистота.", 0),
            Pair("Сы-сы-сы — у кота усы.", 0),
            Pair("Ус-ус-ус — едет к нам автобус.", 0),
            Pair("У кота усы.", 0),
            Pair("Самолёт в небе.", 0),
            Pair("Катя кусает ананас.", 0),
            Pair("У Сони сок.", 0),
            Pair("Лиса в лесу.", 0),
            Pair("У собаки косточка.", 0),
            Pair("Сова ухает: у-у!", 0),
            Pair("Вкусный сыр.", 0),
            Pair("Автобус едет по мосту.", 0)
        ),
        whereIsSound = listOf(
            AutoWord("САМОЛЁТ", "✈️", 0, 0), AutoWord("ЛИСА", "🦊", 2, 1), 
            AutoWord("АНАНАС", "🍍", 5, 2), AutoWord("ВЕСЫ", "⚖️", 2, 1),
            AutoWord("СЛОН", "🐘", 0, 0), AutoWord("ОСА", "🐝", 1, 1), 
            AutoWord("ПЫЛЕСОС", "🧹", 7, 2), AutoWord("СЫР", "🧀", 0, 0),
            AutoWord("КОСА", "🌾", 2, 1), AutoWord("СОВА", "🦉", 0, 0), 
            AutoWord("НОС", "👃", 2, 2), AutoWord("БУСЫ", "📿", 2, 1),
            AutoWord("СТУЛ", "🪑", 0, 0), AutoWord("ПАЗЛ", "🧩", 2, 1),
            AutoWord("СКОРПИОН", "🦂", 0, 0), AutoWord("АНТЕННА", "📡", 4, 1)
        )
    )

    private val zData = SoundData(
        syllables = listOf(
            Pair("ЗА", 0), Pair("ЗО", 0), Pair("ЗУ", 0), Pair("ЗЫ", 0),
            Pair("АЗ", 1), Pair("ОЗ", 1), Pair("УЗ", 1), Pair("ЫЗ", 1),
            Pair("АЗА", 1), Pair("ОЗО", 1), Pair("УЗУ", 1), Pair("ЫЗЫ", 1),
            Pair("ЗВА",0),Pair("ЗВО",0),Pair("ЗВУ",0),Pair("ЗВЫ",0),
            Pair("ЗНА",0),Pair("ЗНО",0),Pair("ЗНУ",0),Pair("ЗНЫ",0),
            Pair("ЗА-ЗО-ЗУ",0),Pair("ЗО-ЗУ-ЗЫ",0),Pair("ЗУ-ЗЫ-ЗА",0),Pair("ЗЫ-ЗА-ЗО",0)
        ),
        wordsStart = listOf(
            AutoWord("ЗАМОК", "🏰", 0, 0), AutoWord("ЗАЯЦ", "🐇", 0, 0), 
            AutoWord("ЗУБЫ", "🦷", 0, 0), AutoWord("ЗОНТ", "☂️", 0, 0),
            AutoWord("ЗЕБРА", "🦓", 0, 0), AutoWord("ЗИМА", "❄️", 0, 0),
            AutoWord("ЗМЕЯ", "🐍", 0, 0), AutoWord("ЗЕРКАЛО", "🪞", 0, 0)
        ),
        wordsMiddle = listOf(
            AutoWord("РОЗА", "🌹", 2, 1), AutoWord("КОЗА", "🐐", 2, 1), 
            AutoWord("ВАЗА", "🏺", 2, 1), AutoWord("ГРОЗА", "⛈️", 2, 1),
            AutoWord("БИЗОН", "🦬", 2, 1), AutoWord("ПОЕЗД", "🚂", 3, 1)
        ),
        wordsEnd = listOf(
            AutoWord("ТАЗ", "🥣", 2, 2), AutoWord("ГЛАЗ", "👁️", 3, 2), 
            AutoWord("АРБУЗ", "🍉", 4, 2), AutoWord("ПАРОВОЗ", "🚂", 6, 2),
            AutoWord("ВЫВОЗ", "🚛", 4, 2), AutoWord("ПОЕЗД", "🚂", 4, 2),
            AutoWord("КЛЮЗ", "🗝️", 3, 2)
        ),
        phrases = listOf(
            Pair("Зу-зу-зу — мы помоем козу.", 0),
            Pair("Зы-зы-зы — колокольчик у козы.", 0),
            Pair("За-за-за — вот рогатая коза.", 0),
            Pair("Зна-зна-зна — наступила тишина.", 0),
            Pair("Зо-зо-зо — Зоя едет на авто.", 0),
            Pair("Аза-аза — у Лизы голубые глаза.", 0),
            Pair("Вот ваза и роза.", 0),
            Pair("Коза в загоне.", 0),
            Pair("Звучит музыка.", 0),
            Pair("У зайца морковка.", 0),
            Pair("Большой грузовик.", 0),
            Pair("У Зои замок.", 0),
            Pair("У Зои зонт.", 0)
        ),
        whereIsSound = listOf(
            AutoWord("ЗАМОК", "🏰", 0, 0), AutoWord("КОЗА", "🐐", 2, 1), 
            AutoWord("АРБУЗ", "🍉", 4, 2), AutoWord("РОЗА", "🌹", 2, 1),
            AutoWord("ЗЕБРА", "🦓", 0, 0), AutoWord("ВАЗА", "🏺", 2, 1), 
            AutoWord("ПАРОВОЗ", "🚂", 6, 2), AutoWord("ЗОНТ", "☂️", 0, 0),
            AutoWord("БИЗОН", "🦬", 2, 1), AutoWord("ЗАЯЦ", "🐇", 0, 0), 
            AutoWord("ГЛАЗ", "👁️", 3, 2), AutoWord("ГРОЗА", "⛈️", 2, 1),
            AutoWord("ЗУБР", "🦬", 0, 0), AutoWord("ПОЕЗД", "🚂", 3, 1),
            AutoWord("ВЫВОЗ", "🚛", 4, 2), AutoWord("ЗЕРКАЛО", "🪞", 0, 0)
        )
    )

    private val shData = SoundData(
        syllables = listOf(
            Pair("ША", 0), Pair("ШО", 0), Pair("ШУ", 0), Pair("ШИ", 0),
            Pair("АШ", 1), Pair("ОШ", 1), Pair("УШ", 1), Pair("ЫШ", 1),
            Pair("АША", 1), Pair("ОШО", 1), Pair("УШУ", 1), Pair("ЫШИ", 1),
            Pair("ШКА",0),Pair("ШКО",0),Pair("ШКУ",0),Pair("ШКИ",0),
            Pair("ШТА",0),Pair("ШТО",0),Pair("ШТУ",0),Pair("ШТИ",0),
            Pair("ША-ШО-ШУ",0),Pair("ШО-ШУ-ШИ",0),Pair("ШУ-ШИ-ША",0),Pair("ШИ-ША-ШО",0)
        ),
        wordsStart = listOf(
            AutoWord("ШАР", "🎈", 0, 0), AutoWord("ШАПКА", "🧢", 0, 0), 
            AutoWord("ШУБА", "🧥", 0, 0), AutoWord("ШКОЛА", "🏫", 0, 0),
            AutoWord("ШИШКА", "🌰", 0, 0), AutoWord("ШТАНЫ", "👖", 0, 0),
            AutoWord("ШКАФ", "🚪", 0, 0)
        ),
        wordsMiddle = listOf(
            AutoWord("МАШИНА", "🚗", 2, 1), AutoWord("МЫШКА", "🐭", 2, 1), 
            AutoWord("КОШКА", "🐈", 2, 1), AutoWord("ЛОШАДЬ", "🐎", 2, 1),
            AutoWord("ДУШ", "🚿", 2, 2), AutoWord("КАМЫШ", "🌾", 4, 2)
        ),
        wordsEnd = listOf(
            AutoWord("ДУШ", "🚿", 2, 2), AutoWord("МЫШЬ", "🐭", 3, 2), 
            AutoWord("КАМЫШ", "🌾", 4, 2), AutoWord("ЛАНДЫШ", "🌼", 5, 2),
            AutoWord("МАЛЫШ", "👶", 4, 2), AutoWord("ФИНИШ", "🏁", 4, 2),
            AutoWord("КАРАНДАШ", "✏️", 7, 2)
        ),
        phrases = listOf(
            Pair("Аш-аш-аш — где же мой карандаш?", 0),
            Pair("Ши-ши-ши — вот идут малыши.", 0),
            Pair("Ша-ша-ша — мама моет малыша.", 0),
            Pair("Шка-шка-шка — вот на крыше кошка.", 0),
            Pair("Ош-ош-ош — этот мячик хорош.", 0),
            Pair("Шо-шо-шо — дома очень хорошо.", 0),
            Pair("Шу-шу-шу — я котёнка чешу.", 0),
            Pair("Уш-уш-уш — мы идём в тёплый душ.", 0),
            Pair("Лошадь шагает.", 0),
            Pair("У Миши шорты.", 0),
            Pair("Бабушка вяжет шарф.", 0),
            Pair("Шарик у малыша.", 0),
            Pair("Мышка шуршит.", 0),
            Pair("У Маши кошка.", 0),
            Pair("Мама купила чашку.", 0),
            Pair("Паша любит кашу.", 0)
        ),
        whereIsSound = listOf(
            AutoWord("ШАР", "🎈", 0, 0), AutoWord("МАШИНА", "🚗", 2, 1), 
            AutoWord("ЛАНДЫШ", "🌼", 5, 2), AutoWord("МЫШКА", "🐭", 2, 1),
            AutoWord("ШАПКА", "🧢", 0, 0), AutoWord("КОШКА", "🐈", 2, 1), 
            AutoWord("МАЛЫШ", "👶", 4, 2), AutoWord("ШУБА", "🧥", 0, 0),
            AutoWord("ВИШНЯ", "🍒", 2, 1), AutoWord("ШКОЛА", "🏫", 0, 0), 
            AutoWord("ФИНИШ", "🏁", 4, 2), AutoWord("ПОДУШКА", "🛏️", 4, 1),
            AutoWord("ШИШКА", "🌰", 0, 0), AutoWord("ШТАНЫ", "👖", 0, 0),
            AutoWord("ДУШ", "🚿", 2, 2), AutoWord("КАМЫШ", "🌾", 4, 2)
        )
    )

    private val zhData = SoundData(
        syllables = listOf(
            Pair("ЖА", 0), Pair("ЖО", 0), Pair("ЖУ", 0), Pair("ЖИ", 0),
            Pair("АЖ", 1), Pair("ОЖ", 1), Pair("УЖ", 1), Pair("ИЖ", 1),
            Pair("АЖА", 1), Pair("ОЖО", 1), Pair("УЖУ", 1), Pair("ИЖИ", 1),
            Pair("ЖНА",0),Pair("ЖНО",0),Pair("ЖНУ",0),Pair("ЖНИ",0),
            Pair("ЖДА",0),Pair("ЖДО",0),Pair("ЖДУ",0),Pair("ЖДИ",0),
            Pair("ЖА-ЖО-ЖУ",0),Pair("ЖО-ЖУ-ЖИ",0),Pair("ЖУ-ЖИ-ЖА",0),Pair("ЖИ-ЖА-ЖО",0)
        ),
        wordsStart = listOf(
            AutoWord("ЖУК", "🪲", 0, 0), AutoWord("ЖАБА", "🐸", 0, 0), 
            AutoWord("ЖИРАФ", "🦒", 0, 0), AutoWord("ЖЁЛУДЬ", "🌰", 0, 0),
            AutoWord("ЖИЗНЬ", "🌱", 0, 0), AutoWord("ЖУРНАЛ", "📖", 0, 0),
            AutoWord("ЖИЛЕТ", "🦺", 0, 0)
        ),
        wordsMiddle = listOf(
            AutoWord("ЛУЖА", "💧", 2, 1), AutoWord("НОЖИ", "🔪", 2, 1), 
            AutoWord("ЕЖИ", "🦔", 1, 1), AutoWord("ОДЕЖДА", "👗", 2, 1),
            AutoWord("ПИЖАМА", "🩳", 2, 1), AutoWord("ОБЕЗЬЯНА", "🐵", 4, 1)
        ),
        wordsEnd = listOf(
            AutoWord("НОЖ", "🔪", 2, 2), AutoWord("ЁЖ", "🦔", 1, 2), 
            AutoWord("ЧИЖ", "🐦", 2, 2), AutoWord("БАГАЖ", "🧳", 4, 2),
            AutoWord("СТРАЖ", "💂", 4, 2), AutoWord("ВРАЧ", "👨‍⚕️", 3, 2)
        ),
        phrases = listOf(
            Pair("Жи-жи-жи — в лесу бегают ежи.", 0),
            Pair("Же-же-же — мы на пятом этаже.", 0),
            Pair("Жу-жу-жу — молока дадим ежу.", 0),
            Pair("Жо-жо-жо — вот румяный пирожок.", 0),
            Pair("Жа-жа-жа — мы нашли в траве ежа.", 0),
            Pair("Жук жужжит.", 0),
            Pair("Женя на лыжах.", 0),
            Pair("Вот жёлтый жилет.", 0),
            Pair("Жираф жуёт листья.", 0),
            Pair("Снежинка тает на ладони.", 0),
            Pair("Вкусное мороженое.", 0),
            Pair("Художник рисует.", 0),
            Pair("У ежа иголки.", 0)
        ),
        whereIsSound = listOf(
            AutoWord("ЖУК", "🪲", 0, 0), AutoWord("ЛУЖА", "💧", 2, 1), 
            AutoWord("НОЖ", "🔪", 2, 2), AutoWord("ЕЖИ", "🦔", 1, 1),
            AutoWord("ЖАБА", "🐸", 0, 0), AutoWord("НОЖИ", "🔪", 2, 1), 
            AutoWord("ЁЖ", "🦔", 1, 2), AutoWord("ЖИРАФ", "🦒", 0, 0),
            AutoWord("ОДЕЖДА", "👗", 2, 1), AutoWord("ЖУРНАЛ", "📖", 0, 0), 
            AutoWord("БАГАЖ", "🧳", 4, 2), AutoWord("ПИЖАМА", "🩳", 2, 1),
            AutoWord("ЖЁЛУДЬ", "🌰", 0, 0), AutoWord("ОБЕЗЬЯНА", "🐵", 4, 1),
            AutoWord("СТРАЖ", "💂", 4, 2), AutoWord("ВРАЧ", "👨‍⚕️", 3, 2)
        )
    )

    private val pairsData = mapOf(
        SoundPair.S_SH to PairData(
            syllables = listOf("СА-ША", "СО-ШО", "СУ-ШУ", "СЫ-ШИ", "АС-АШ", "ОС-ОШ", "УС-УШ", "АСА-АША"),
            words = listOf(
                PairWord("ГРУША", "🍐", "Ш"), PairWord("КОШКА", "🐈", "Ш"), 
                PairWord("КОМПАС", "🧭", "С"), PairWord("ПОДСОЛНУХ", "🌻", "С"),
                PairWord("БАБУШКА", "👵", "Ш"), PairWord("СОК", "🧃", "С"), 
                PairWord("РОМАШКА", "🌼", "Ш"), PairWord("АНАНАС", "🍍", "С"),
                PairWord("МОСТ", "🌉", "С"), PairWord("ШАРФ", "🧣", "Ш"), 
                PairWord("ШАХМАТЫ", "♟️", "Ш"), PairWord("СКРИПКА", "🎻", "С"),
                PairWord("СТУЛ", "🪑", "С"), PairWord("ШАПКА", "🧢", "Ш"),
                PairWord("СКОРПИОН", "🦂", "С"), PairWord("ШКОЛА", "🏫", "Ш"),
                PairWord("СОВА", "🦉", "С"), PairWord("МАШИНА", "🚗", "Ш"),
                PairWord("СОБАКА", "🐕", "С"), PairWord("МАЛЫШ", "👶", "Ш"),
                PairWord("СЫР", "🧀", "С"), PairWord("МАСКА", "🎭", "С"),
                PairWord("ШАР", "🎈", "Ш"), PairWord("КОЛОС", "🌾", "С"),
                PairWord("ШОРТЫ", "🩳", "Ш"), PairWord("ВИШНЯ", "🍒", "Ш"),
                PairWord("ШОКОЛАД", "🍫", "Ш"), PairWord("СУП", "🍲", "С"),
                PairWord("ЧАШКА", "☕", "Ш"), PairWord("НОС", "👃", "С"),
                PairWord("САМОКАТ", "🛴", "С"), PairWord("КАПУСТА", "🥬", "С"),
                PairWord("САМОЛЁТ", "✈️", "С"), PairWord("СОЛНЦЕ", "☀️", "С"),
                PairWord("РУБАШКА", "👔", "С"), PairWord("ДЕДУШКА", "👴", "Ш"),
                PairWord("МИШКА", "🧸", "Ш"), PairWord("БУСЫ", "📿", "С"),
                PairWord("РАКУШКА", "🐚", "Ш"), PairWord("МЫШКА", "🐭", "Ш"),
                PairWord("КАРАНДАШ", "✏️", "Ш"), PairWord("ШПРИЦ", "💉", "Ш"),
                PairWord("ШЛЯПА", "🎩", "Ш"), PairWord("САНИ", "🛷", "С"),
                PairWord("ПАРАШЮТ", "🪂", "Ш"), PairWord("ДУШ", "🚿", "Ш"),
                PairWord("АВТОБУС", "🚌", "С"), PairWord("КИСТОЧКА", "🖌️", "Ш"),
                PairWord("КАША", "🥣", "Ш"), PairWord("КОШЕЛЁК", "👛", "Ш"),
                PairWord("ЛЯГУШКА", "🐸", "Ш"), PairWord("НОСОК", "🧦", "С"),
                PairWord("САПОГИ", "👢", "С"), PairWord("СЛОН", "🐘", "С"),
                PairWord("КАКТУС", "🌵", "С"), PairWord("КЕКС", "🧁", "С")
            )
        ),
        SoundPair.R_L to PairData(
            syllables = listOf("РА-ЛА", "РО-ЛО", "РУ-ЛУ", "РЫ-ЛЫ", "АР-АЛ", "ОР-ОЛ", "УР-УЛ", "АРА-АЛА"),
            words = listOf(
                PairWord("ЖИРАФ", "🦒", "Р"), PairWord("ЛОДКА", "🛶", "Л"), 
                PairWord("ЛАМА", "🦙", "Л"), PairWord("ЁЛКА", "🎄", "Л"),
                PairWord("ОБЛАКО", "☁️", "Л"), PairWord("БАКЛАЖАН", "🍆", "Л"), 
                PairWord("РАК", "🦞", "Р"), PairWord("СЫР", "🧀", "Р"),
                PairWord("РУКА", "✋", "Р"), PairWord("ЛЫЖИ", "🎿", "Л"), 
                PairWord("КОРОНА", "👑", "Р"), PairWord("ПИРОЖНОЕ", "🍰", "Р"),
                PairWord("КРОТ", "🦫", "Р"), PairWord("СТУЛ", "🪑", "Л"),
                PairWord("КРЫСА", "🐀", "Р"), PairWord("ЗЕРКАЛО", "🪞", "Л"),
                PairWord("ВОРОТА", "🥅", "Р"), PairWord("ПОМИДОР", "🍅", "Р"),
                PairWord("РЫБА", "🐟", "Р"), PairWord("БАРАБАН", "🥁", "Р"),
                PairWord("КОРОВА", "🐄", "Р"), PairWord("БОБР", "🦫", "Р"),
                PairWord("КЕНГУРУ", "🦘", "Р"), PairWord("ГРУЗОВИК", "🚚", "Р"),
                PairWord("ШАРФ", "🧣", "Р"), PairWord("РАКЕТА", "🚀", "Р"),
                PairWord("РОЗА", "🌹", "Р"), PairWord("РОБОТ", "🤖", "Р"),
                PairWord("КУКУРУЗА", "🌽", "Р"), PairWord("КРОВАТЬ", "🛏️", "Р"),
                PairWord("КРАН", "🏗️", "Р"), PairWord("ТОРТ", "🎂", "Р"),
                PairWord("СВЕТОФОР", "🚦", "Р"), PairWord("ШАР", "🎈", "Р"),
                PairWord("ЗЕБРА", "🦓", "Р"), PairWord("ПАРОВОЗ", "🚂", "Р"),
                PairWord("ЧЕРЕПАХА", "🐢", "Р"), PairWord("ЕДИНОРОГ", "🦄", "Р"),
                PairWord("МОРКОВЬ", "🥕", "Р"), PairWord("НОСОРОГ", "🦏", "Р"),
                PairWord("ВЫДРА", "🦦", "Р"), PairWord("ДИНОЗАВР", "🦕", "Р"),
                PairWord("БАРАН", "🐏", "Р"), PairWord("ТИГР", "🐯", "Р"),
                PairWord("ПОВАР", "👨‍🍳", "Р"), PairWord("ВЕЧЕР", "🌆", "Р"),
                PairWord("ДРАКОН", "🐉", "Р"), PairWord("КРОТ", "🦫", "Р"),
                PairWord("КРЫСА", "🐀", "Р"), PairWord("УЛИТКА", "🐌", "Л"),
                PairWord("ШКОЛА", "🏫", "Л"), PairWord("ЛУНА", "🌙", "Л"),
                PairWord("ПАЗЛ", "🧩", "Л"), PairWord("ВИЛКА", "🍴", "Л"),
                PairWord("СЛОН", "🐘", "Л"), PairWord("ЛАМПОЧКА", "💡", "Л"),
                PairWord("МОЛОКО", "🥛", "Л"), PairWord("КЛОУН", "🤡", "Л"),
                PairWord("ВОЛК", "🐺", "Л"), PairWord("ЛУК", "🧅", "Л"),
                PairWord("ШОКОЛАД", "🍫", "Л"), PairWord("ПОДСОЛНУХ", "🌻", "Л"),
                PairWord("ПЧЕЛА", "🐝", "Л"), PairWord("ЛОШАДЬ", "🐎", "Л"),
                PairWord("ГОЛУБЬ", "🕊️", "Л"), PairWord("ЯБЛОКО", "🍎", "Л"),
                PairWord("МЫЛО", "🧼", "Л"), PairWord("ЛОЖКА", "🥄", "Л"),
                PairWord("ЛЕВ", "🦁", "Л"), PairWord("ФЛАЖОК", "🚩", "Л"),
                PairWord("КЛУБНИКА", "🍓", "Л"), PairWord("ТЮЛЕНЬ", "🦭", "Л"),
                PairWord("ЛЕНИВЕЦ", "🦥", "Л"), PairWord("ДЕЛЬФИН", "🐬", "Л"),
                PairWord("БЕЛКА", "🐿️", "Л"), PairWord("КОАЛА", "🐨", "Л"),
                PairWord("ОЛЕНЬ", "🦌", "Л"), PairWord("ЛАМА", "🦙", "Л"),
                PairWord("ЛОСЬ", "🫎", "Л"), PairWord("ЛИСА", "🦊", "Л")
            )
        ),
        SoundPair.Z_ZH to PairData(
            syllables = listOf("ЗА-ЖА", "ЗО-ЖО", "ЗУ-ЖУ", "ЗЫ-ЖИ", "АЗА-АЖА", "ОЗО-ОЖО", "УЗУ-УЖУ", "АЗА-АЖА"),
            words = listOf(
                PairWord("ЛЫЖИ", "🎿", "Ж"), PairWord("НОЖНИЦЫ", "✂️", "Ж"), 
                PairWord("ЖОНГЛЁР", "🤹", "Ж"), PairWord("РОЗА", "🌹", "З"),
                PairWord("ПАЗЛ", "🧩", "З"), PairWord("БАКЛАЖАН", "🍆", "Ж"), 
                PairWord("НОЖИК", "🔪", "Ж"), PairWord("ГРУЗОВИК", "🚚", "З"),
                PairWord("ВАЗА", "🏺", "З"), PairWord("ЗУБ", "🦷", "З"), 
                PairWord("ЗАЯЦ", "🐇", "З"), PairWord("ЖИЛЕТ", "🦺", "Ж"),
                PairWord("ЗЕБРА", "🦓", "З"), PairWord("ЖИРАФ", "🦒", "Ж"),
                PairWord("БИЗОН", "🦬", "З"), PairWord("ЖУК", "🪲", "Ж"),
                PairWord("КОЗА", "🐐", "З"), PairWord("КУКУРУЗА", "🌽", "З"),
                PairWord("ЗОНТ", "☂️", "З"), PairWord("ЗАМОК", "🏰", "З"),
                PairWord("МУЗЫКА", "🎵", "З"), PairWord("ГЛАЗА", "👀", "З"),
                PairWord("ЗМЕЯ", "🐍", "З"), PairWord("ПОЕЗД", "🚂", "З"),
                PairWord("ЗУБР", "🦬", "З"), PairWord("ВАЗА", "🏺", "З"),
                PairWord("РОЗА", "🌹", "З"), PairWord("АРБУЗ", "🍉", "З"),
                PairWord("ГРОЗА", "⛈️", "З"), PairWord("БИЗОН", "🦬", "З"),
                PairWord("ЗАЯЦ", "🐇", "З"), PairWord("ЗЕРКАЛО", "🪞", "З"),
                PairWord("ЗИМА", "❄️", "З"), PairWord("ЗЕБРА", "🦓", "З"),
                PairWord("ПИРОЖНОЕ", "🍰", "Ж"), PairWord("ЁЖИК", "🦔", "Ж"),
                PairWord("СНЕЖИНКА", "❄️", "Ж"), PairWord("МОРОЖЕНОЕ", "🍦", "Ж"),
                PairWord("ФЛАЖОК", "🚩", "Ж"), PairWord("ЖАБА", "🐸", "Ж"),
                PairWord("ЛУЖА", "💧", "Ж"), PairWord("ОДЕЖДА", "👗", "Ж"),
                PairWord("ПИЖАМА", "🩳", "Ж"), PairWord("ЧИЖ", "🐦", "Ж"),
                PairWord("БАГАЖ", "🧳", "Ж"), PairWord("СТРАЖ", "💂", "Ж"),
                PairWord("ЖУРНАЛ", "📖", "Ж"), PairWord("НОЖ", "🔪", "Ж"),
                PairWord("ЖЕЛУДЬ", "🌰", "Ж"), PairWord("ЖИРАФ", "🦒", "Ж"),
                PairWord("ЖУК", "🪲", "Ж")
            )
        )
    )

    fun getData(sound: SpeechSound): SoundData {
        return when (sound) {
            SpeechSound.R -> rData
            SpeechSound.L -> lData
            SpeechSound.S -> sData
            SpeechSound.Z -> zData
            SpeechSound.SH -> shData
            SpeechSound.ZH -> zhData
        }
    }

    fun getPairData(pair: SoundPair): PairData = pairsData[pair] ?: pairsData[SoundPair.S_SH]!!
}
