package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.WordTransferPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordTransferGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(WordTransferConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = WordTransferPdfDrawer.generatePreview(config, context)
    }
    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })
    val availableCount = WordTransferData.countAvailable(config.taskMode)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Перенос слов") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад") } },
                actions = {
                    IconButton(onClick = { config = config.copy(randomSeed = System.currentTimeMillis()); refreshTrigger++ }) { Icon(Icons.Default.Refresh, contentDescription = "Обновить") }
                    IconButton(onClick = { showInfoSheet = true }) { Icon(Icons.Default.Info, contentDescription = "Справка") }
                    IconButton(onClick = {
                        val result = PdfExporter.exportWordTransfer(context, config)
                        scope.launch { snackbarHostState.showSnackbar(if (result != null) "Сохранено: $result" else "Ошибка сохранения") }
                    }) { Icon(Icons.Default.Save, contentDescription = "Сохранить в PDF") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                OutlinedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Что тренируем", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        var taskModeExpanded by remember { mutableStateOf(false) }
                        Text("Задания", fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        ExposedDropdownMenuBox(expanded = taskModeExpanded, onExpandedChange = { taskModeExpanded = !taskModeExpanded }) {
                            OutlinedTextField(
                                value = config.taskMode.title,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = taskModeExpanded) }
                            )
                            ExposedDropdownMenu(expanded = taskModeExpanded, onDismissRequest = { taskModeExpanded = false }) {
                                WordTransferTaskMode.values().forEach { m ->
                                    DropdownMenuItem(text = { Text(m.title) }, onClick = { config = config.copy(taskMode = m); taskModeExpanded = false })
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        var exerciseExpanded by remember { mutableStateOf(false) }
                        Text("Вид упражнения", fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        ExposedDropdownMenuBox(expanded = exerciseExpanded, onExpandedChange = { exerciseExpanded = !exerciseExpanded }) {
                            OutlinedTextField(
                                value = config.exercise.title,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = exerciseExpanded) }
                            )
                            ExposedDropdownMenu(expanded = exerciseExpanded, onDismissRequest = { exerciseExpanded = false }) {
                                WordTransferExercise.values().forEach { e ->
                                    DropdownMenuItem(text = { Text(e.title) }, onClick = { config = config.copy(exercise = e); exerciseExpanded = false })
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Набор листов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Заданий на листе", fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(4, 6, 8, 10).forEach { count ->
                                FilterChip(selected = config.tasksCount == count, onClick = { config = config.copy(tasksCount = count) }, label = { Text("$count") })
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Вариантов", fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..6).forEach { count ->
                                FilterChip(selected = config.variantsCount == count, onClick = { config = config.copy(variantsCount = count) }, label = { Text("$count") })
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("В наборе: $availableCount. На листе: ${minOf(config.tasksCount, availableCount)}, без повторов.", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Подпись на листе", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(value = config.sheetLabel, onValueChange = { config = config.copy(sheetLabel = it) }, placeholder = { Text("Например: Повторяем перед уроком") }, modifier = Modifier.fillMaxWidth())

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showAnswers, onCheckedChange = { config = config.copy(showAnswers = it) })
                            Text("Добавить отдельные листы с ответами")
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                }
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = Color.Gray)
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().aspectRatio(WordTransferPdfDrawer.PAGE_WIDTH / WordTransferPdfDrawer.PAGE_HEIGHT)) { page ->
                        if (page < previewPages.size) ZoomableImage(bitmap = previewPages[page], modifier = Modifier.fillMaxSize())
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        if (showInfoSheet) {
            ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Перенос слов", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Простые слова, буквы й и ь, удвоенные согласные и слова, которые нельзя переносить. Задания для 1–2 класса: " +
                        "выберите ответ или запишите допустимый перенос самостоятельно. Кнопка ↻ выдаёт новый набор.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Правила переноса", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Нельзя оставлять или переносить одну букву: «коза» — ко-за, но не к-оза.\n" +
                        "• В обеих частях должна быть гласная: «ворона» — во-рона, воро-на.\n" +
                        "• Ь и ъ не отрываются от предыдущей согласной: «зайка» — зай-ка, не за-йка.\n" +
                        "• Й не отрывается от предыдущей гласной: «майка» — май-ка, не ма-йка.\n" +
                        "• Удвоенную согласную разделяют между буквами: «ванна» — ван-на, «шоссе» — шосс-е.\n" +
                        "• Односложные слова не переносятся: «стол», «волк», «дом».",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Что можно выбрать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Задания: все правила, только простые слова, только с й и ь, только с удвоенными согласными или «Можно ли перенести?».\n" +
                        "• Вид упражнения: записать допустимый перенос или выбрать правильный из вариантов.\n" +
                        "• 4, 6, 8 или 10 заданий на листе и от 1 до 6 вариантов.\n" +
                        "• Отдельные листы с ответами для взрослого.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как работать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Начните с простых слов и режима «Все правила». Прочитайте слово вслух, назовите гласные, затем предложите перенос. " +
                        "Если ребёнок отрывает й или ь от нужной буквы — напомните правило и разберите слово вместе. " +
                        "Режим «Можно ли перенести?» полезен для односложных слов: ребёнок учится отличать переносимые слова от тех, что пишутся на одной строке. " +
                        "На листе ответов приведён один или несколько допустимых переносов — другие верные варианты тоже возможны.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
