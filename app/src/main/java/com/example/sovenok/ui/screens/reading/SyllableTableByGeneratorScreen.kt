package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.SyllableTablePdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SyllableTableGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(SyllableTableConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = SyllableTablePdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Слоговые таблицы") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportSyllableTable(context, config)
                        scope.launch {
                            if (result != null) snackbarHostState.showSnackbar("Сохранено: $result")
                            else snackbarHostState.showSnackbar("Ошибка сохранения")
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Сохранить в PDF")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // БЛОК: Вид работы
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Вид работы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.workType == SyllableWorkType.TABLE, onClick = { config = config.copy(workType = SyllableWorkType.TABLE) }, label = { Text("Таблица") })
                            FilterChip(
                                selected = config.workType == SyllableWorkType.CARDS,
                                onClick = {
                                    val newType = if (config.syllableType == SyllableType.CLOSED || config.syllableType == SyllableType.CLUSTER)
                                        SyllableType.OPEN else config.syllableType
                                    config = config.copy(workType = SyllableWorkType.CARDS, syllableType = newType)
                                },
                                label = { Text("Карточки") }
                            )
                        }
                        if (config.workType == SyllableWorkType.CARDS) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "В карточках доступны открытые (МА) и обратные (АМ) слоги. По 4 карточки на лист, листы для вырезания.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            // БЛОК: Согласные / Сочетания
            item {
                val useClusters = config.workType == SyllableWorkType.TABLE && config.syllableType == SyllableType.CLUSTER
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (useClusters) "Сочетания согласных (до 8)" else "Согласные (до 8)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                if (useClusters) config = config.copy(clusters = SyllableTableData.firstClusters.toSet())
                                else config = config.copy(consonants = SyllableTableData.firstConsonants.toSet())
                            }) { Text("первые", fontSize = 10.sp) }
                            TextButton(onClick = {
                                if (useClusters) config = config.copy(clusters = SyllableTableData.allClusters.take(8).toSet())
                                else config = config.copy(consonants = SyllableTableData.allConsonants.take(8).toSet())
                            }) { Text("первые 8", fontSize = 10.sp) }
                            TextButton(onClick = {
                                if (useClusters) config = config.copy(clusters = emptySet())
                                else config = config.copy(consonants = emptySet())
                            }) { Text("снять", fontSize = 10.sp) }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val source = if (useClusters) SyllableTableData.allClusters else SyllableTableData.allConsonants
                            source.forEach { item ->
                                val selectedSet = if (useClusters) config.clusters else config.consonants
                                val isSelected = selectedSet.contains(item)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        val newSet = selectedSet.toMutableSet()
                                        if (isSelected) newSet.remove(item) else {
                                            if (newSet.size < 8) newSet.add(item)
                                        }
                                        config = if (useClusters) config.copy(clusters = newSet) else config.copy(consonants = newSet)
                                    },
                                    label = { Text(item) },
                                    modifier = if (useClusters) Modifier else Modifier.width(40.dp)
                                )
                            }
                        }
                    }
                }
            }

            // БЛОК: Гласные
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Гласные", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.vowelStep == SyllableVowelStep.FIRST, onClick = { config = config.copy(vowelStep = SyllableVowelStep.FIRST) })
                                Text("Первая ступень — А О У Ы И")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.vowelStep == SyllableVowelStep.ALL, onClick = { config = config.copy(vowelStep = SyllableVowelStep.ALL) })
                                Text("Все 10 — А О У Ы Э Я Ё Ю И Е")
                            }
                        }
                    }
                }
            }

            // БЛОК: Тип слога
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Тип слога", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.syllableType == SyllableType.OPEN, onClick = { config = config.copy(syllableType = SyllableType.OPEN) })
                                Text("Открытый — МА МО МУ")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.syllableType == SyllableType.REVERSE, onClick = { config = config.copy(syllableType = SyllableType.REVERSE) })
                            Text("Обратный — АМ ОМ УМ")
                        }
                        val cardsBlocked = config.workType == SyllableWorkType.CARDS
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.alpha(if (cardsBlocked) 0.4f else 1f)
                        ) {
                           RadioButton(
                                selected = config.syllableType == SyllableType.CLOSED,
                                onClick = { if (!cardsBlocked) config = config.copy(syllableType = SyllableType.CLOSED) }
                            )
                            Text("Закрытый — МАМ ЛАМ САМ")
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.alpha(if (cardsBlocked) 0.4f else 1f)
                        ) {
                            RadioButton(
                                selected = config.syllableType == SyllableType.CLUSTER,
                                onClick = { if (!cardsBlocked) config = config.copy(syllableType = SyllableType.CLUSTER) }
                            )
                            Text("Со стечением — СТА ТРА КРО")
                        }
                        if (cardsBlocked) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "В карточках доступны только открытые и обратные слоги.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                        // Конечная буква — только для закрытых слогов
                        if (config.syllableType == SyllableType.CLOSED) {
                            Spacer(modifier = Modifier.height(12.dp))
                            var suffixExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = suffixExpanded, onExpandedChange = { suffixExpanded = it }) {
                                OutlinedTextField(
                                    value = config.closedSuffix,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Конечная буква") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = suffixExpanded) },
                                    modifier = Modifier.menuAnchor().width(180.dp)
                                )
                                ExposedDropdownMenu(expanded = suffixExpanded, onDismissRequest = { suffixExpanded = false }) {
                                    SyllableTableData.allConsonants.forEach { letter ->
                                        DropdownMenuItem(
                                            text = { Text(letter) },
                                            onClick = { config = config.copy(closedSuffix = letter); suffixExpanded = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // БЛОК: Дополнительно
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Дополнительно", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.shuffle, onCheckedChange = { config = config.copy(shuffle = it) })
                            Text("Вперемешку (слоги вразброс)")
                        }
                        // Игра и слог дня — только для таблицы
                        if (config.workType == SyllableWorkType.TABLE) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.findGame, onCheckedChange = { config = config.copy(findGame = it) })
                                Text("Игра «найди слог» — 3 слога-цели внизу листа", modifier = Modifier.weight(1f))
                                if (config.findGame) {
                                    IconButton(onClick = { config = config.copy(findSeed = config.findSeed + 1) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Обновить слоги", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.syllableOfTheDay, onCheckedChange = { config = config.copy(syllableOfTheDay = it) })
                                Text("«Слог дня» (выделяется рамкой)")
                            }
                        }
                        // Цвет рамки карточек — только для карточек
                        if (config.workType == SyllableWorkType.CARDS) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Цвет рамки карточек", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = config.cardFrameColor == CardFrameColor.NEUTRAL, onClick = { config = config.copy(cardFrameColor = CardFrameColor.NEUTRAL) }, label = { Text("Бежевый") })
                                FilterChip(selected = config.cardFrameColor == CardFrameColor.GREEN, onClick = { config = config.copy(cardFrameColor = CardFrameColor.GREEN) }, label = { Text("Зелёный") })
                                FilterChip(selected = config.cardFrameColor == CardFrameColor.BLUE, onClick = { config = config.copy(cardFrameColor = CardFrameColor.BLUE) }, label = { Text("Синий") })
                                FilterChip(selected = config.cardFrameColor == CardFrameColor.RED, onClick = { config = config.copy(cardFrameColor = CardFrameColor.RED) }, label = { Text("Красный") })
                            }
                        }
                    }
                }
            }

            // ПРЕДПРОСМОТР (4K)
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр листа A4 (4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) {
                        Text("Страница ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(SyllableTablePdfDrawer.PAGE_WIDTH / SyllableTablePdfDrawer.PAGE_HEIGHT)
                    ) { page ->
                        if (page < previewPages.size) {
                            ZoomableImage(
                                bitmap = previewPages[page],
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        if (showInfoSheet) {
            ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Слоговые таблицы для чтения", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Чтение начинается не с букв, а со слогов. Ребёнок может бойко называть все буквы алфавита, но застывать на месте, когда нужно соединить «М» и «А» в живое «МА». Именно слияние двух звуков в один слог — самый сложный и самый важный шаг на пути к чтению. И тренируется этот навык повторением: чем чаще малыш видит слог и произносит его слитно, тем быстрее чтение становится автоматическим.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Когда ребёнок уже читает слова и начинает писать, отдельно разберите перенос слов со строки на строку. Это следующий письменный навык: слоговое чтение само по себе не объясняет запрет оставлять на строке одну букву.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Наше приложение создаёт готовые листы для такой тренировки. Вы выбираете согласные и гласные, нажимаете «Сохранить в PDF» — и получаете новую таблицу на A4. Каждая генерация даёт новый вариант, поэтому занятия не превращаются в зубрёжку одной и той же странички. Это удобный домашний тренажёр чтения слогов, который заменяет десятки страниц из букварей и не требует регистрации.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что такое слоговые таблицы и чем они полезны", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Слоговая таблица — это сетка, в которой согласная буква сочетается со всеми основными гласными по очереди: МА, МО, МУ, МЫ, МИ. Ребёнок читает строки и столбцы, привыкая мгновенно узнавать сочетания. Постепенно он перестаёт «складывать» буквы по одной и начинает видеть слог целиком — как единый знак.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Автоматизация слияния — довести чтение слога до автоматизма, чтобы малыш не задумывался над каждой буквой", style = MaterialTheme.typography.bodySmall)
                    Text("• Расширение поля зрения — глаз учится охватывать не одну букву, а сразу две", style = MaterialTheme.typography.bodySmall)
                    Text("• Систематичность — все слоги с одной согласной собраны вместе, ребёнок видит закономерность: меняется только гласная", style = MaterialTheme.typography.bodySmall)
                    Text("• Уверенность — знакомые таблицы дают ощущение «я умею», и страх перед текстом уходит", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В отличие от чтения сразу слов, таблица убирает лишнюю нагрузку: не нужно одновременно следить за смыслом и за техникой. Сначала отрабатываем механику слияния, и только потом переходим к словам и предложениям.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Только те буквы, которые вы уже прошли", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Почти все готовые слоговые таблицы напечатаны сразу на все двадцать согласных. Ребёнку, который выучил четыре буквы, такой лист не помогает, а мешает: вместо задания он видит стену незнакомых значков и заранее сдаётся.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Здесь наоборот. Вы отмечаете от одной до восьми согласных — ровно те, которые уже знакомы, — и на листе не будет ничего лишнего. Прошли М и Л, значит, в таблице только МА, МО, МУ, ЛА, ЛО, ЛУ и так далее. На следующей неделе добавили Р — отметили и её.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Гласные на листе печатаются красным, согласные синим, как в букварях: так ребёнку легче видеть, что в каждом слоге ровно один гласный звук. И чем меньше букв вы выбрали, тем крупнее выходят слоги — размер подбирается сам.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Открытые, обратные, закрытые слоги и слоги со стечением", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Чтение по слогам осваивают ступенями, и на каждой нужен свой лист. Приложение закрывает все четыре ступени, а тип выбирается одной кнопкой.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Открытый слог — МА, МО, МУ. Слияние согласной с гласной, с него начинают все. Самый частый лист в первые месяцы.", style = MaterialTheme.typography.bodySmall)
                    Text("• Обратный слог — АМ, ОМ, УМ. Гласная впереди. Многим детям он даётся раньше открытого.", style = MaterialTheme.typography.bodySmall)
                    Text("• Закрытый слог — МАМ, ЛАМ, САМ. Слог из трёх букв, третья согласная в конце. Конечную букву вы выбираете сами, и она общая на весь лист.", style = MaterialTheme.typography.bodySmall)
                    Text("• Слог со стечением согласных — СТА, ТРА, КРО. Самая трудная ступень: две согласные подряд, и ребёнок должен прочитать их слитно, не вставляя между ними гласную.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Отдельная галочка «вперемешку» работает с любым из четырёх типов: слоги перемешиваются внутри строки, и таблицу нельзя выучить наизусть как песенку — приходится читать каждый слог.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Почему в таблице бывают пустые клетки", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Если выбрать Ж, Ш, Ч или Щ вместе с гласными Ы, Я, Ю, часть клеток останется пустой. Так и должно быть: сочетаний ЖЫ, ЩЮ, ЧЯ в русском языке не существует — это правила «жи-ши пиши с И», «ча-ща с А», «чу-щу с У». По той же причине не бывает ГЫ, КЫ и ХЫ. Приложение такие слоги не печатает, но клетку оставляет — чтобы сетка не съезжала и ребёнок видел, что там ничего быть не может.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Слоговые таблицы для 1 класса", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В первом классе задача меняется: буквы уже знакомы, и нужна не тренировка слияния, а техника чтения — скорость и автоматизм. Поэтому первокласснику берите сразу восемь согласных и все десять гласных, включая мягкие: получится большая плотная таблица, которую можно читать по строкам, по столбцам и наискосок.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Кружочек рядом с каждой строкой — чтобы ребёнок закрашивал прочитанное и видел, сколько сделал. Это заметно помогает там, где чтение идёт с трудом и нужен видимый результат.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Слоговые таблицы для скорочтения", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Когда ребёнок читает таблицу по порядку — МА, МО, МУ, МЫ, МИ — он быстро запоминает строку наизусть и начинает не читать, а рассказывать по памяти. Выглядит как успех, а навык не растёт. Для этого есть режим «вперемешку»: те же самые слоги, но расставленные вразброс. Заучить такую таблицу невозможно, каждый слог приходится действительно прочитывать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Ещё один приём — обратные слоги (АМ, ОМ, УМ). Их дают в самом начале, до прямых: некоторым детям слить гласный с согласным проще, чем наоборот. Если прямые слоги не идут совсем — начните с обратных и вернитесь к прямым через неделю.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как получить лист", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Всё в одном окне. Настройте буквы, тип слога и опции — предпросмотр листа обновляется сам. Нажмите «Сохранить в PDF» вверху экрана: файл попадёт в папку Документы на телефоне. Откройте его и печатайте на A4, масштаб 100%, без «вписать в страницу». Если вариант не понравился — поменяйте буквы или обновите игру «найди слог» кнопкой 🔄: приложение соберёт новую таблицу.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Лист рассчитан на формат A4 и печатается на обычном принтере. Цветной картридж не обязателен: на чёрно-белом принтере красные гласные выйдут серыми, но структура таблицы останется читаемой.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста подходят слоговые таблицы", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Слоги для дошкольников обычно начинают осваивать в 5–6 лет, когда ребёнок уже знает большинство букв и хочет читать «как взрослый». Ориентируйтесь не на цифру в паспорте, а на готовность:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 4–5 лет. Если буквы уже знакомы — начинайте с таблиц на 2–3 согласных и твёрдые гласные.", style = MaterialTheme.typography.bodySmall)
                    Text("• 5–6 лет. Базовый возраст: ребёнок осваивает слияние, читает слоги по порядку и вперемешку.", style = MaterialTheme.typography.bodySmall)
                    Text("• 6–7 лет. Перед школой добавляем обратные слоги и мягкие гласные, ускоряем темп.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Таблицы пригодятся и младшим школьникам, которые читают медленно или по буквам: возврат к слогам помогает «починить» технику чтения.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как пользоваться приложением", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Работа занимает меньше минуты. Порядок действий простой:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("1. Выберите согласные буквы, которые хотите отработать (до восьми за раз).", style = MaterialTheme.typography.bodySmall)
                    Text("2. Выберите ступень гласных — твёрдые или все десять.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Выберите тип слога: открытый, обратный, закрытый или со стечением.", style = MaterialTheme.typography.bodySmall)
                    Text("4. При желании включите «вперемешку», игру «найди слог» и «слог дня».", style = MaterialTheme.typography.bodySmall)
                    Text("5. Нажмите «Сохранить в PDF» и распечатайте лист на A4.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Режимы и настройки", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Выбор согласных — до 8 букв; новичкам лучше брать 2–3, опытным добавлять по одной", style = MaterialTheme.typography.bodySmall)
                    Text("• Две ступени гласных — твёрдые (А О У Ы И) и все десять с мягкими", style = MaterialTheme.typography.bodySmall)
                    Text("• Слоги по порядку — классическая таблица для самого начала", style = MaterialTheme.typography.bodySmall)
                    Text("• Слоги вперемешку — порядок перемешан, чтобы ребёнок узнавал слог, а не заучивал его место", style = MaterialTheme.typography.bodySmall)
                    Text("• Обратные слоги — АМ, ОМ, где гласная стоит первой", style = MaterialTheme.typography.bodySmall)
                    Text("• Закрытые слоги — МАМ, ЛАМ с выбором конечной буквы", style = MaterialTheme.typography.bodySmall)
                    Text("• Слог со стечением — СТА, ТРА, КРО из настоящего набора сочетаний", style = MaterialTheme.typography.bodySmall)
                    Text("• «Слог дня» — выделенный слог для ежедневной короткой тренировки", style = MaterialTheme.typography.bodySmall)
                    Text("• Игра «найди слог» — ребёнок ищет в таблице названный слог, это превращает чтение в игру", style = MaterialTheme.typography.bodySmall)
                    Text("• Слоговые карточки — крупные слоги на 4 карточки на лист, для вырезания и составления слов", style = MaterialTheme.typography.bodySmall)
                    Text("• Кружочки прогресса — поля для отметок, чтобы видеть, какие строки уже освоены", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как слоговые таблицы помогают развитию навыка чтения", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Чтение — это сложный навык, который складывается из нескольких операций: узнать букву, вспомнить звук, слить звуки, понять смысл. У начинающего читателя на каждую операцию уходит время и силы. Таблица слогов разгружает этот процесс, тренируя отдельно самый узкий участок — слияние.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Когда ребёнок десятки раз читает МА, МО, МУ, в его памяти формируется устойчивый образ слога. В следующий раз он узнаёт это сочетание мгновенно, не разбирая по буквам. Так работает переход от побуквенного чтения к слоговому, а затем — к чтению целыми словами.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Параллельно развиваются и сопутствующие способности:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Фонематический слух — умение различать звуки и соотносить их с буквами", style = MaterialTheme.typography.bodySmall)
                    Text("• Зрительное внимание — глаз учится двигаться по строке слева направо без перескоков", style = MaterialTheme.typography.bodySmall)
                    Text("• Память и темп — регулярные таблицы заметно ускоряют скорость чтения", style = MaterialTheme.typography.bodySmall)
                    Text("• Артикуляция — проговаривание слогов вслух тренирует чёткую речь", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Важно, что мягкие гласные второй ступени показывают ребёнку: одна и та же согласная звучит по-разному (МА и МЯ). Это закладывает основу грамотного чтения и письма.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Умение читать по слогам — одно из ключевых ожиданий начальной школы. От будущего первоклассника обычно не требуют беглого чтения, но слияние слогов и чтение коротких слов сильно облегчают первые месяцы учёбы. Ребёнок, который пришёл в класс с этим навыком, спокойнее воспринимает буквенный период и не отстаёт.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Слоговые таблицы готовят к школе сразу по нескольким направлениям:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• формируют технику чтения, на которой потом строятся слова и тексты", style = MaterialTheme.typography.bodySmall)
                    Text("• приучают к работе с печатным листом A4 — таким же, как школьные карточки и прописи", style = MaterialTheme.typography.bodySmall)
                    Text("• развивают усидчивость и привычку заниматься регулярно", style = MaterialTheme.typography.bodySmall)
                    Text("• дают ребёнку опыт маленьких побед, отмеченных в кружочках прогресса", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы родителям и как часто заниматься", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Чтобы учиться читать по слогам было в радость, держите занятия короткими и регулярными. Лучше 5–10 минут каждый день, чем полчаса раз в неделю. Дошкольник быстро устаёт, и перегруз отбивает желание читать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Начинайте с малого: 1–2 согласных и только твёрдые гласные", style = MaterialTheme.typography.bodySmall)
                    Text("• Читайте вслух вместе: сначала называете вы, потом ребёнок повторяет, затем читает сам", style = MaterialTheme.typography.bodySmall)
                    Text("• Ведите пальцем или указкой — это помогает не терять строку", style = MaterialTheme.typography.bodySmall)
                    Text("• Используйте «слог дня» — один слог в день складывается в результат", style = MaterialTheme.typography.bodySmall)
                    Text("• Превращайте в игру — режим «найди слог» снимает напряжение", style = MaterialTheme.typography.bodySmall)
                    Text("• Хвалите за процесс, а не только за скорость", style = MaterialTheme.typography.bodySmall)
                    Text("• Не торопите: если слог даётся трудно, вернитесь к нему завтра", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Оптимальный режим для 5–7 лет — одна-две таблицы в день. Печатайте новый лист, когда предыдущий освоен, чтобы поддерживать интерес новизной.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где использовать слоговые таблицы", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Дома — основное место ежедневных занятий за столом", style = MaterialTheme.typography.bodySmall)
                    Text("• В детском саду — на занятиях по подготовке к школе", style = MaterialTheme.typography.bodySmall)
                    Text("• У логопеда и репетитора — как раздаточный материал для отработки слияния", style = MaterialTheme.typography.bodySmall)
                    Text("• В дороге и в поездках — лист бумаги не разрядится и не отвлечёт мультиками", style = MaterialTheme.typography.bodySmall)
                    Text("• В группах развития — одно приложение обеспечивает таблицами целую группу детей", style = MaterialTheme.typography.bodySmall)
                    Text("• Как плакат на стену — большую таблицу на восемь согласных можно повесить над столом", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Поскольку каждый лист печатается заново, можно раздать разным детям разные варианты или собрать целую папку тренировок на месяц вперёд.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
