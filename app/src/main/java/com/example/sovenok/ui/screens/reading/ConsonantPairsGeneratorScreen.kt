package com.example.sovenok.ui.screens.reading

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.ConsonantPairsPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConsonantPairsGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(ConsonantPairsConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = ConsonantPairsPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })
    val availableCount = ConsonantPairsData.countFor(config.groups, config.position)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Парные согласные") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        config = config.copy(randomSeed = System.currentTimeMillis())
                        refreshTrigger++
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportConsonantPairs(context, config)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Какие пары повторяем", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PairGroup.values().forEach { group ->
                                val selected = group in config.groups
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        val newGroups = if (selected) config.groups - group else config.groups + group
                                        if (newGroups.isNotEmpty()) config = config.copy(groups = newGroups)
                                    },
                                    label = { Text(pairChipLabel(group)) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Где пропущена буква", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        PositionRadio("Вперемешку — повторение правила", ConsonantPosition.MIXED, config.position) { config = config.copy(position = it) }
                        PositionRadio("На конце слова — первые задания", ConsonantPosition.END, config.position) { config = config.copy(position = it) }
                        PositionRadio("В середине слова — сложнее", ConsonantPosition.MIDDLE, config.position) { config = config.copy(position = it) }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Задание", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = config.taskType == ConsonantTaskType.INSERT_AND_CHECK,
                                onClick = { config = config.copy(taskType = ConsonantTaskType.INSERT_AND_CHECK) }
                            )
                            Text("Вставь букву и запиши проверочное слово")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = config.taskType == ConsonantTaskType.INSERT_ONLY,
                                onClick = { config = config.copy(taskType = ConsonantTaskType.INSERT_ONLY) }
                            )
                            Text("Только вставь букву")
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Сколько слов на листе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(12, 16, 20, 24, 26).forEach { count ->
                                FilterChip(
                                    selected = config.wordsCount == count,
                                    onClick = { config = config.copy(wordsCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "В выбранном наборе: $availableCount слов. На листе: ${minOf(config.wordsCount, availableCount)}, без повторов.",
                            fontSize = 12.sp, color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Сколько листов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..6).forEach { count ->
                                FilterChip(
                                    selected = config.sheetsCount == count,
                                    onClick = { config = config.copy(sheetsCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = config.showAnswers,
                                onCheckedChange = { config = config.copy(showAnswers = it) }
                            )
                            Text("Добавить лист ответов с проверочными словами")
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) {
                        Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(ConsonantPairsPdfDrawer.PAGE_WIDTH / ConsonantPairsPdfDrawer.PAGE_HEIGHT)
                    ) { page ->
                        if (page < previewPages.size) {
                            ZoomableImage(bitmap = previewPages[page], modifier = Modifier.fillMaxSize())
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        if (showInfoSheet) {
            ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Парные согласные", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Парные согласные в корне слова — одна из тем русского языка во 2–3 классе. " +
                        "Ребёнок слышит один звук, а написать иногда нужно другую букву: на конце слова и перед согласной " +
                        "звук может оглушаться. Генератор собирает карточки A4: вставить букву и записать проверочное слово, " +
                        "где согласная слышна отчётливо.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Что можно выбрать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Шесть пар: Б/П, В/Ф, Г/К, Д/Т, Ж/Ш, З/С — одну пару или несколько.\n" +
                        "• Позицию буквы: на конце слова, в середине слова или вперемешку.\n" +
                        "• Задание: вставить согласную или дополнительно написать проверочное слово.\n" +
                        "• От 12 до 26 слов на листе и от 1 до 6 листов.\n" +
                        "• Ответы идут сразу после каждого листа задания.\n" +
                        "Если выбран узкий набор и слов меньше, чем нужно, генератор покажет доступное количество и напечатает его без повторов внутри листа.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как проверить парную согласную", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Измените слово или подберите однокоренное, чтобы после проверяемой согласной стояла гласная: " +
                        "дуб — дубы, лодка — лодочка, гриб — грибы. Памятка с правилом есть на каждом листе заданий. " +
                        "Если после пропуска можно вставить две буквы и получить разные слова, рядом дана подсказка по смыслу: " +
                        "«поймать», «зелёная поляна», «горючее». Это помогает понять нужное слово и избежать угадывания.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("На конце и в середине слова", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "На конце слова: гриб — грибы, мороз — морозы, зуб — зубы. В середине слова перед другой согласной: " +
                        "лодка — лодочка, шубка — шуба, берёзка — берёза. Прочитайте проверочное слово, найдите гласную после " +
                        "нужной согласной, затем вернитесь к слову с пропуском и вставьте ту же букву. Для упражнений только на " +
                        "одну позицию выберите «На конце слова» или «В середине слова»; режим «Вперемешку» объединяет оба вида.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Для 2 и 3 класса", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Для 2 класса начните с 12 слов с пропуском на конце и одной пары букв. Сначала разбирайте проверочные " +
                        "слова вместе, затем предложите ребёнку записать их самостоятельно. Для 3 класса подойдут пропуски в середине, " +
                        "смешанные пары и листы на 16–26 слов. Подбирайте сложность по тому, как ребёнок освоил правило.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Советы родителям и учителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Сначала попросите ребёнка прочитать слово и назвать проверочную форму вслух, затем он вписывает букву.\n" +
                        "• На листе ответов приведён один вариант проверки; другое однокоренное слово тоже верно, если согласная в сильной позиции.\n" +
                        "• Учитель может составить несколько листов для самостоятельной работы, родитель — возвращаться к трудным парам постепенно.\n" +
                        "• Понемногу и часто: 12 слов в день полезнее, чем 50 в выходные.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun PositionRadio(label: String, value: ConsonantPosition, current: ConsonantPosition, onSelect: (ConsonantPosition) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = current == value, onClick = { onSelect(value) })
        Text(label)
    }
}

private fun pairChipLabel(group: PairGroup): AnnotatedString = when (group) {
    PairGroup.BP -> buildAnnotatedString { append("Б/П — ду"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("б") }; append(", су"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("п") } }
    PairGroup.VF -> buildAnnotatedString { append("В/Ф — рука"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("в") }; append(", шка"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("ф") } }
    PairGroup.GK -> buildAnnotatedString { append("Г/К — сне"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("г") }; append(", жу"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("к") } }
    PairGroup.DT -> buildAnnotatedString { append("Д/Т — са"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("д") }; append(", ко"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("т") } }
    PairGroup.JSH -> buildAnnotatedString { append("Ж/Ш — ё"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("ж") }; append(", мы"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("ш") } }
    PairGroup.ZS -> buildAnnotatedString { append("З/С — моро"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("з") }; append(", ле"); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("с") } }
}
