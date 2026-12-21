package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.VocabPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(VocabConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = VocabPdfDrawer.generatePreview(config, context)
    }
    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    LaunchedEffect(Unit) {
        val saved = VocabPrefs.readConfusingOnce(context)
        if (saved.isNotEmpty()) config = config.copy(confusingWords = saved)
    }

    fun toggleConfusing(word: String) {
        val newSet = if (word in config.confusingWords) config.confusingWords - word else config.confusingWords + word
        config = config.copy(confusingWords = newSet)
        scope.launch { VocabPrefs.writeConfusing(context, newSet) }
    }

    val availableWords = VocabData.getWords(config)
    val selectedCount = config.selectedWords.count { id -> availableWords.any { it.word == id } }

    val whiteField = TextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        disabledContainerColor = Color.White,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent
    )
    val anchorBorder = Modifier.border(1.dp, Color(0xFF9E9E9E), RoundedCornerShape(8.dp))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Словарные слова") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { config = config.copy(randomSeed = System.currentTimeMillis()); refreshTrigger++ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportVocab(context, config)
                        scope.launch { snackbarHostState.showSnackbar(if (result != null) "Сохранено: $result" else "Ошибка") }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Блок 1: тип листа
            item {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("1. Какой лист сделать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        VocabSheetType.values().forEach { type ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = type == config.sheetType, onClick = {
                                    config = if (type == VocabSheetType.MEMORY)
                                        config.copy(sheetType = type, showImages = true)
                                    else config.copy(sheetType = type)
                                })
                                Column(modifier = Modifier.padding(start = 8.dp)) {
                                    Text(type.title, fontWeight = FontWeight.Bold)
                                    Text(type.desc, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // Блок 2: выбор слов
            item {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("2. Какие слова повторить", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = !config.useCustomWords, onClick = { config = config.copy(useCustomWords = false) })
                            Text("Готовые подборки", modifier = Modifier.padding(end = 16.dp))
                            RadioButton(selected = config.useCustomWords, onClick = { config = config.copy(useCustomWords = true) })
                            Text("Свои слова")
                        }

                        if (!config.useCustomWords) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Класс", fontSize = 12.sp)
                                    var expanded by remember { mutableStateOf(false) }
                                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                                        TextField(
                                            value = config.clazz.title,
                                            onValueChange = {},
                                            readOnly = true,
                                            modifier = Modifier.menuAnchor().then(anchorBorder),
                                            textStyle = TextStyle(fontSize = 14.sp),
                                            colors = whiteField,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                                        )
                                        ExposedDropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = { expanded = false },
                                            containerColor = Color.White
                                        ) {
                                            VocabClass.values().forEach { vc ->
                                                DropdownMenuItem(
                                                    text = { Text(vc.title) },
                                                    onClick = { config = config.copy(clazz = vc); expanded = false }
                                                )
                                            }
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Тема", fontSize = 12.sp)
                                    var expanded by remember { mutableStateOf(false) }
                                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                                        TextField(
                                            value = config.theme.title,
                                            onValueChange = {},
                                            readOnly = true,
                                            modifier = Modifier.menuAnchor().then(anchorBorder),
                                            textStyle = TextStyle(fontSize = 14.sp),
                                            colors = whiteField,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                                        )
                                        ExposedDropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = { expanded = false },
                                            containerColor = Color.White
                                        ) {
                                            VocabTheme.values().forEach { vt ->
                                                DropdownMenuItem(
                                                    text = { Text(vt.title) },
                                                    onClick = { config = config.copy(theme = vt); expanded = false }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = config.searchQuery,
                                    onValueChange = { q -> config = config.copy(searchQuery = q) },
                                    modifier = Modifier.weight(0.72f),
                                    placeholder = { Text("Найти слово") },
                                    singleLine = true,
                                    textStyle = TextStyle(fontSize = 14.sp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = config.onlyConfusing,
                                        onCheckedChange = { config = config.copy(onlyConfusing = it) }
                                    )
                                    Column {
                                        Text("Только", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("«Ещё путаю»", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { config = config.copy(selectedWords = availableWords.map { it.word }.toSet()) }) {
                                    Text("Выбрать показанные")
                                }
                                TextButton(onClick = { config = config.copy(selectedWords = emptySet()) }) {
                                    Text("Снять показанные")
                                }
                            }
                            Text("Выбрано слов: $selectedCount", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            Text(
                                "Звёздочка ☆ отмечает «Ещё путаю». В своих словах нажимайте на буквы, которые нужно запомнить.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(modifier = Modifier.height(240.dp)) {
                                items(availableWords.chunked(2)) { pair ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        pair.forEach { w ->
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Checkbox(
                                                    checked = w.word in config.selectedWords,
                                                    onCheckedChange = { checked ->
                                                        config = config.copy(
                                                            selectedWords = if (checked) config.selectedWords + w.word else config.selectedWords - w.word
                                                        )
                                                    }
                                                )
                                                Text(w.word, modifier = Modifier.weight(1f), fontSize = 14.sp)
                                                IconButton(onClick = { toggleConfusing(w.word) }) {
                                                    Text(
                                                        if (w.word in config.confusingWords) "★" else "☆",
                                                        color = if (w.word in config.confusingWords) Color(0xFFFFC107) else Color.Gray
                                                    )
                                                }
                                            }
                                        }
                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Слова — по одному на строке, через запятую или точку с запятой", fontSize = 12.sp)
                            Text("Выделяй буквы в скобках: м[о]локо, м(о)локо или м{о}локо", fontSize = 12.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = config.customWordsText,
                                onValueChange = { t -> config = config.copy(customWordsText = t) },
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                placeholder = { Text("м[о]локо\nс[о]бака") }
                            )
                        }
                    }
                }
            }

            // Блок 3: оформление
            item {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("3. Оформление и печать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(modifier = Modifier.width(110.dp)) {
                                Text("Слов на странице", fontSize = 12.sp)
                                var expanded by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                                    TextField(
                                        value = config.wordsPerPage.title,
                                        onValueChange = {},
                                        readOnly = true,
                                        modifier = Modifier.menuAnchor().fillMaxWidth().then(anchorBorder),
                                        textStyle = TextStyle(fontSize = 14.sp),
                                        colors = whiteField,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                                    )
                                    ExposedDropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false },
                                        containerColor = Color.White
                                    ) {
                                        VocabWordsPerPage.values().forEach { v ->
                                            DropdownMenuItem(
                                                text = { Text(v.title) },
                                                onClick = { config = config.copy(wordsPerPage = v); expanded = false }
                                            )
                                        }
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Заголовок", fontSize = 12.sp)
                                OutlinedTextField(
                                    value = config.title,
                                    onValueChange = { t -> config = config.copy(title = t) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    placeholder = { Text("Необязательно", fontSize = 12.sp) },
                                    textStyle = TextStyle(fontSize = 14.sp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Имя на листе", fontSize = 12.sp)
                                OutlinedTextField(
                                    value = config.nameOnSheet,
                                    onValueChange = { n -> config = config.copy(nameOnSheet = n) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    placeholder = { Text("Необязательно", fontSize = 12.sp) },
                                    textStyle = TextStyle(fontSize = 14.sp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val isMemory = config.sheetType == VocabSheetType.MEMORY
                            Checkbox(
                                checked = if (isMemory) true else config.showImages,
                                enabled = !isMemory,
                                onCheckedChange = { config = config.copy(showImages = it) }
                            )
                            Text("Картинки-подсказки")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.shuffle, onCheckedChange = { config = config.copy(shuffle = it) })
                            Text("Перемешать порядок слов")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showDate, onCheckedChange = { config = config.copy(showDate = it) })
                            Text("Поле для даты")
                        }
                        if (config.sheetType == VocabSheetType.MEMORY) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "На листе для письма по памяти картинок нет: образец находится в первой колонке. Прикройте её полоской бумаги.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        if (config.sheetType == VocabSheetType.DICTATION) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.printAnswers, onCheckedChange = { config = config.copy(printAnswers = it) })
                                Text("Отдельный лист ответов")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.skipAllMarked, onCheckedChange = { config = config.copy(skipAllMarked = it) })
                                Text("Пропустить все отмеченные буквы")
                            }
                        }
                    }
                }
            }

            // Предпросмотр
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) {
                        Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(VocabPdfDrawer.PAGE_WIDTH / VocabPdfDrawer.PAGE_HEIGHT)
                    ) { page ->
                        if (page < previewPages.size) {
                            ZoomableImage(bitmap = previewPages[page], modifier = Modifier.fillMaxSize())
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                } else {
                    OutlinedCard(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "Выберите хотя бы одно слово,\nчтобы появился лист",
                                textAlign = TextAlign.Center,
                                color = Color.Gray,
                                fontSize = 14.sp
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
                    Text("Словарные слова", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Выберите слова, которые ребёнок сейчас изучает, и подготовьте комплект для повторения. " +
                        "Генератор делает словарные слова четырьмя способами: карточками, диктантом с пропусками, листом для письма по памяти или плакатом. " +
                        "Формат А4. Можно взять готовую подборку, оставить несколько трудных слов или добавить собственный список из учебника.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Что можно сделать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Карточки со словарными словами. На каждой карточке — одно слово, буквы для запоминания выделены цветом и подчёркиванием. Карточки размещены под вырезание; для части слов есть картинки-подсказки.\n" +
                        "• Словарный диктант с пропусками. Ребёнок вписывает отмеченные буквы. Можно скрыть первую отмеченную букву или все выделенные позиции. Отдельный лист ответов сохраняет тот же порядок слов.\n" +
                        "• «Посмотри — закрой — напиши». Слева образец, рядом две колонки для письма и поле проверки. Прикройте образец полоской бумаги, предложите написать слово по памяти и затем сравнить.\n" +
                        "• Плакат-памятка. Крупные слова с выделенными буквами для рабочего стола или стены. Заголовок можно изменить, например на «Слова этой недели».",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Словарные слова для 1, 2, 3 и 4 класса", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "В банке 120 слов: по 30 в каждой примерной подборке. В 1 классе можно начать со знакомых коротких слов и карточек. " +
                        "Во 2 классе — чередовать показ образца и письмо по памяти. Для 3–4 классов подойдут более длинные слова и диктант без картинок. " +
                        "Это варианты использования, а не обязательная последовательность: ориентируйтесь на текущие задания учителя.\n\n" +
                        "Подборки не заявлены как точный словарь конкретной программы. В разных учебниках порядок и состав слов отличаются. " +
                        "Если нужны именно слова из вашей тетради, переключитесь на «Свои слова». Класс здесь помогает выбрать стартовый набор; взрослый решает, какие слова ребёнку повторять.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как пользоваться генератором", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Выберите вид листа: карточки, диктант, письмо по памяти или плакат.\n" +
                        "• Укажите класс и при желании тему. Найдите нужные слова поиском и отметьте их галочками.\n" +
                        "• Звёздочкой отметьте «Ещё путаю». Фильтр показывает такие слова, после чего можно выбрать их для следующего занятия.\n" +
                        "• Укажите 6, 8, 10 или 12 слов на странице. Все выбранные слова попадут в комплект: большой список разбивается на несколько страниц.\n" +
                        "• Настройте картинки, порядок слов, заголовок и имя. При необходимости добавьте поле для даты.\n" +
                        "• Нажмите кнопку сохранения в верхнем меню, выберите А4 и масштаб 100%. Кнопка ↻ выдаёт новый порядок слов.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как добавить свои слова и выбрать буквы", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Введите слова по одному на строке, через запятую или точку с запятой. Буквы для запоминания можно заключить в скобки: " +
                        "м[о]локо, к[а]р[а]ндаш, кла[сс] — работают и квадратные, и круглые, и фигурные скобки. " +
                        "Для слова из готового банка генератор предложит сохранённую разметку. Если слово новое, нажмите на нужные буквы после добавления. " +
                        "Генератор не выбирает случайную гласную и не проверяет орфографию введённого слова: правильный образец нужно взять из учебника или словаря.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как повторять трудные слова", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Для короткого занятия выберите небольшой набор, например три–пять слов. Сначала рассмотрите правильное написание, " +
                        "затем предложите воспроизвести его без образца. При ошибке сравните записи и вернитесь к слову позднее. " +
                        "Не обязательно заново печатать полный список класса: отметки «Ещё путаю» помогают собрать персональное повторение.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
