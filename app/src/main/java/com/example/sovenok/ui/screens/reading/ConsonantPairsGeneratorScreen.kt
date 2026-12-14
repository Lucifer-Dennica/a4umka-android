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
                        "Генератор составляет карточки для 2–3 класса: слово с пропущенной парной согласной, " +
                        "клетка для буквы и линия для проверочного слова. Сверху листа — памятка с парами, " +
                        "последним листом — ответы.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Что умеет генератор", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Шесть пар: Б/П, В/Ф, Г/К, Д/Т, Ж/Ш, З/С — можно выбрать любые.\n" +
                        "• Позиция пропуска: вперемешку, на конце слова (проще) или в середине (сложнее).\n" +
                        "• Два задания: «вставь букву и запиши проверочное слово» или «только вставь букву».\n" +
                        "• От 12 до 24 слов на лист, от 1 до 6 листов.\n" +
                        "• Ответы идут сразу после каждого листа задания.\n" +
                        "• Словарных слов, которые проверить нельзя, здесь нет.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как проверить", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Нужно изменить слово или подобрать однокоренное так, чтобы после проверяемой согласной " +
                        "стояла гласная — тогда оглушение пропадает и слышно, что писать: голубь — голуби, " +
                        "гриб — грибы, ложка — ложечка.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Начните с конца слова — там оглушение слышно лучше всего.\n" +
                        "• Проговаривайте проверку вслух: «гриб — грибы, значит, б».\n" +
                        "• Берите одну-две пары за занятие, потом смешивайте.\n" +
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
