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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.AssembleWordPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AssembleWordGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(AssembleWordConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = AssembleWordPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Собери слово") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { config = config.copy(seed = System.currentTimeMillis()) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportAssembleWord(context, config)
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
            // БЛОК: Тип задания
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Тип задания", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.taskType == AssembleTaskType.CONNECT,
                                    onClick = { 
                                        val newMax = config.copy(taskType = AssembleTaskType.CONNECT).maxWordCount()
                                        config = config.copy(taskType = AssembleTaskType.CONNECT, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text("Соедини слоги (проводим линии)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.taskType == AssembleTaskType.PICTURE,
                                    onClick = { 
                                        val newMax = config.copy(taskType = AssembleTaskType.PICTURE).maxWordCount()
                                        config = config.copy(taskType = AssembleTaskType.PICTURE, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text("Собери по картинке (эмодзи + клеточки)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.taskType == AssembleTaskType.CARDS,
                                    onClick = { 
                                        val newMax = config.copy(taskType = AssembleTaskType.CARDS).maxWordCount()
                                        config = config.copy(taskType = AssembleTaskType.CARDS, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text("Карточки-резалки")
                            }
                        }
                    }
                }
            }

            // БЛОК: Сложность
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Сложность", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.difficulty == AssembleDifficulty.EASY,
                                    onClick = {
                                        val newMax = config.copy(difficulty = AssembleDifficulty.EASY).maxWordCount()
                                        config = config.copy(difficulty = AssembleDifficulty.EASY, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text("Легко (2 слога)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.difficulty == AssembleDifficulty.MEDIUM,
                                    onClick = {
                                        val newMax = config.copy(difficulty = AssembleDifficulty.MEDIUM).maxWordCount()
                                        config = config.copy(difficulty = AssembleDifficulty.MEDIUM, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text("Средне (3 слога)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.difficulty == AssembleDifficulty.HARD,
                                    onClick = {
                                        val newMax = config.copy(difficulty = AssembleDifficulty.HARD).maxWordCount()
                                        config = config.copy(difficulty = AssembleDifficulty.HARD, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text("Сложно (2 и 3 вперемешку)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.difficulty == AssembleDifficulty.SUPER_HARD,
                                    onClick = {
                                        val newMax = config.copy(difficulty = AssembleDifficulty.SUPER_HARD).maxWordCount()
                                        config = config.copy(difficulty = AssembleDifficulty.SUPER_HARD, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text("Суперсложно (4 слога)")
                            }
                        }
                    }
                }
            }

            // БЛОК: Опции
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Опции", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.colorSyllables, onCheckedChange = { config = config.copy(colorSyllables = it) })
                            Text("Раскраска слогов (гласные красные)", fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.firstStepVowelsOnly, onCheckedChange = { config = config.copy(firstStepVowelsOnly = it) })
                            Text("Только гласные первой ступени (А О У Ы И)", fontSize = 14.sp)
                        }
                        if (config.taskType == AssembleTaskType.CONNECT) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.emojiHints, onCheckedChange = { config = config.copy(emojiHints = it) })
                                Text("Эмодзи-подсказки", fontSize = 14.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            var sheetsExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = sheetsExpanded, onExpandedChange = { sheetsExpanded = it }, modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = "${config.sheetCount}",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Листов") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sheetsExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = sheetsExpanded, onDismissRequest = { sheetsExpanded = false }) {
                                    (1..6).toList().forEach { count ->
                                        DropdownMenuItem(text = { Text("$count") }, onClick = { config = config.copy(sheetCount = count); sheetsExpanded = false })
                                    }
                                }
                            }
                            var countExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = countExpanded, onExpandedChange = { countExpanded = it }, modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = "${config.wordCount}",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Слов") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = countExpanded, onDismissRequest = { countExpanded = false }) {
                                    val maxCount = config.maxWordCount()
                                    (minOf(5, maxCount)..maxCount).toList().forEach { count ->
                                        DropdownMenuItem(text = { Text("$count") }, onClick = { config = config.copy(wordCount = count); countExpanded = false })
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))                        
                        if (config.taskType != AssembleTaskType.CARDS) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.addAnswerSheet, onCheckedChange = { config = config.copy(addAnswerSheet = it) })
                                Text("Добавить лист с ответами", fontSize = 14.sp)
                            }
                            if (config.addAnswerSheet) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = config.compactAnswers, onCheckedChange = { config = config.copy(compactAnswers = it) })
                                    Column {
                                        Text("Экономия листов", fontSize = 14.sp)
                                        Text("Все ответы на одном листе в 2 колонки", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
            }

            item {
                Text("Предпросмотр листа A4 (4K):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                if (previewPages.size > 1) {
                    Text("Страница ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                }
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(AssembleWordPdfDrawer.PAGE_WIDTH / AssembleWordPdfDrawer.PAGE_HEIGHT)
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
                    Text("Собери слово из слогов", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Чтение начинается не с целого слова, а с маленького кирпичика — слога. Когда ребёнок учится складывать КО и ЗА в понятное «коза», в его голове происходит важная работа: он перестаёт угадывать слова по первой букве и начинает читать осознанно.\n\n" +
                        "Приложение создаёт готовые печатные листы формата A4, где рассыпанные слоги нужно соединить в настоящие слова. Нажали «Сохранить в PDF» — получили новый лист с заданиями, распечатали, дали ребёнку. Никакой регистрации и оплаты.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Банк приложения — около 60 слов на открытых слогах, от простых двухсложных до сложных четырёхсложных вроде ЧЕ-РЕ-ПА-ХА. Вы выбираете тип задания и уровень сложности, а программа каждый раз перемешивает материал заново, поэтому один и тот же лист не повторяется. Ребёнок не запоминает ответы наизусть, а каждый раз действительно читает и думает.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что такое «собери слово из слогов» и в чём польза", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "«Собери слово из слогов» — это вид заданий, где слово разбито на отдельные слоги и перемешано, а задача ребёнка — восстановить его. В отличие от обычного чтения готового текста, здесь ребёнок работает активно: он сам пробует разные сочетания, проверяет, получается ли осмысленное слово, и закрепляет связь между звуком и буквой.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Формирует слоговое чтение — базовый навык, без которого невозможно перейти к беглому чтению целыми словами", style = MaterialTheme.typography.bodySmall)
                    Text("• Развивает фонематический слух: ребёнок учится слышать, из каких частей состоит слово", style = MaterialTheme.typography.bodySmall)
                    Text("• Тренирует внимание и зрительный анализ — нужно удержать в голове несколько слогов и найти правильный порядок", style = MaterialTheme.typography.bodySmall)
                    Text("• Мотивация: складывание слова из кусочков воспринимается как игра-головоломка, а не как скучный урок", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Карточки со слогами: распечатать и разрезать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Карточки со слогами — самый осязаемый из трёх режимов. На листе печатаются слоги в рамках, вы разрезаете их ножницами по линиям и получаете набор, из которого ребёнок складывает слова руками на столе.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Разница с чтением по таблице принципиальная. В таблице ребёнок только смотрит и произносит, а тут он берёт слог пальцами и переставляет. Ошибку видно сразу: «КО» и «ЗА» дают КОЗУ, а «ЗА» и «КО» — ничего. Слог перестаёт быть значком на бумаге и становится предметом, который можно подвинуть.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "На одном листе — от четырёх до семи слов, то есть 10–16 карточек: как раз столько, чтобы разложить на столе и не потеряться. Если печатаете надолго, есть смысл наклеить карточки на картон: бумажные после третьего занятия начинают мяться. И включите галочку «Раскраска слогов» — гласные выйдут красными, согласные синими, как в букварях.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Слоги для составления слов: от двух до четырёх", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Сложность задаётся длиной слова:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Легко — двусложные слова: КО-ЗА, ЛУ-НА, МА-МА, РЫ-БА. С них начинают все.", style = MaterialTheme.typography.bodySmall)
                    Text("• Средне — трёхсложные: МА-ШИ-НА, СО-БА-КА, КО-РО-ВА, МО-ЛО-КО.", style = MaterialTheme.typography.bodySmall)
                    Text("• Сложно — двух- и трёхсложные вперемешку, чтобы ребёнок не привыкал к одной длине.", style = MaterialTheme.typography.bodySmall)
                    Text("• Суперсложно — четырёхсложные: ЧЕ-РЕ-ПА-ХА, КУ-КУ-РУ-ЗА, ГУ-СЕ-НИ-ЦА, ПИ-РА-МИ-ДА.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Отдельно стоит галочка «только гласные первой ступени» — А, О, У, Ы, И. Если мягкие гласные ещё не прошли, включите её: из банка останутся слова без Я, Ё, Ю, и ребёнок не упрётся в букву, которой не знает.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Три типа заданий", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Соедини слоги линиями. Слоги расположены в двух столбцах, и ребёнку нужно провести линию от слога слева к подходящему слогу справа, чтобы получилось слово — например, КО соединить с ЗА. Самый спокойный режим: писать не нужно, достаточно карандаша и внимания.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("2. Собери по картинке. Рядом с заданием стоит эмодзи-подсказка, под ней — слоги вразброс и пустые клеточки. Ребёнок смотрит на картинку, понимает, какое слово зашифровано, и вписывает слоги в нужном порядке. Здесь подключается письмо и зрительная память.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("3. Карточки-резалки. Лист содержит слоги, которые нужно вырезать ножницами, а затем складывать из них слова на столе. Тактильный формат: ребёнок физически перемещает кусочки, что очень нравится детям.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста подходят задания", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 4–5 лет — если ребёнок уже знает большинство букв. Начинайте с двухсложных слов на открытых слогах и режима с картинкой-подсказкой.", style = MaterialTheme.typography.bodySmall)
                    Text("• 5–6 лет — основной возраст. Подходят все типы заданий, двух- и трёхсложные слова.", style = MaterialTheme.typography.bodySmall)
                    Text("• 6–7 лет — предшкольники и первоклассники. Можно подключать четырёхсложные слова и убирать подсказки.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главный ориентир — не возраст в годах, а навык: ребёнок должен узнавать буквы и уметь сливать хотя бы простые слоги вроде МА, ПА, ЛУ. Если слияние ещё не получается, начните с генератора слоговых таблиц, а потом возвращайтесь к сборке слов.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как пользоваться приложением", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Работа с листом устроена максимально просто. Выберите нужный тип задания и сложность, нажмите «Сохранить в PDF» вверху экрана и распечатайте результат на обычном принтере. При желании можно вывести вторым листом ответы — это удобно, когда занятие проводит не родитель, а, например, бабушка или старший брат.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Какой навык развивают задания", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главный навык — слоговое чтение, то есть умение быстро сливать буквы в слог, а слоги в слово. Это переходный этап между побуквенным чтением и чтением целыми словами. Сборка слов из готовых слогов ускоряет этот переход, потому что ребёнок работает уже не с буквами, а с готовыми звуковыми блоками.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Параллельно развиваются:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Фонематический слух — способность различать звуки и понимать слоговую структуру слова", style = MaterialTheme.typography.bodySmall)
                    Text("• Зрительное внимание — нужно найти нужные слоги среди других и не перепутать похожие", style = MaterialTheme.typography.bodySmall)
                    Text("• Мелкая моторика и координация — особенно в режимах с письмом в клеточки и вырезанием карточек", style = MaterialTheme.typography.bodySmall)
                    Text("• Логика и комбинаторика — ребёнок перебирает варианты, проверяет гипотезы, делает выводы", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Умение читать по слогам — одно из ключевых ожиданий школы от первоклассника. Задания «собери слово из слогов» готовят к школе сразу по нескольким направлениям: формируют сам навык чтения в игровой форме, приучают к работе с печатным листом, развивают усидчивость и умение доводить начатое до результата.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы родителям и частота занятий", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Короткие занятия чаще, чем длинные изредка. Оптимально 10–15 минут 4–5 раз в неделю.", style = MaterialTheme.typography.bodySmall)
                    Text("• Начинайте с лёгкого. Первые листы — двухсложные слова, режим «соедини линиями», включённый фильтр слогов первой ступени.", style = MaterialTheme.typography.bodySmall)
                    Text("• Проговаривайте вслух. Пусть ребёнок не просто соединяет слоги глазами, а произносит их: «КО… ЗА… коза!»", style = MaterialTheme.typography.bodySmall)
                    Text("• Хвалите за процесс, а не только за результат. Отмечайте попытки и рассуждения.", style = MaterialTheme.typography.bodySmall)
                    Text("• Не торопите и не подсказывайте сразу. Дайте время подумать.", style = MaterialTheme.typography.bodySmall)
                    Text("• Меняйте формат. Чередуйте три типа заданий, чтобы не было однообразия.", style = MaterialTheme.typography.bodySmall)
                    Text("• Печатайте свежий лист на каждое занятие — приложение создаёт новый набор бесплатно и за секунду.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где использовать задания", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Дома — для ежедневных коротких занятий с родителями", style = MaterialTheme.typography.bodySmall)
                    Text("• В детском саду — воспитателям для групповых и индивидуальных занятий", style = MaterialTheme.typography.bodySmall)
                    Text("• На занятиях с логопедом или репетитором — как раздаточный материал", style = MaterialTheme.typography.bodySmall)
                    Text("• В дороге и в очереди — распечатанный заранее лист займёт ребёнка и принесёт пользу", style = MaterialTheme.typography.bodySmall)
                    Text("• На развивающих кружках — особенно карточки-резалки, которые легко превратить в командную игру", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
