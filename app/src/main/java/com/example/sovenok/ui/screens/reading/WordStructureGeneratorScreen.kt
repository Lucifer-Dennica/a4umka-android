package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.clickable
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
import com.example.sovenok.util.WordStructurePdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordStructureGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(WordStructureConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = WordStructurePdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })
    val availableCount = WordStructureData.countFor(config.taskTypes, config.difficulty)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Состав слова") },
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
                        val result = PdfExporter.exportWordStructure(context, config)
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
                        Text("Какие задания", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        WordStructureTaskType.values().forEach { type ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { config = config.copy(taskTypes = setOf(type)) }
                                    .padding(vertical = 0.dp)
                            ) {
                                RadioButton(
                                    selected = type in config.taskTypes,
                                    onClick = { config = config.copy(taskTypes = setOf(type)) }
                                )
                                Column(modifier = Modifier.padding(top = 2.dp)) {
                                    Text(type.title, fontWeight = FontWeight.Bold)
                                    Text(type.desc, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        val showDifficulty = WordStructureTaskType.PARSE in config.taskTypes || WordStructureTaskType.MIXED in config.taskTypes
                        if (showDifficulty) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Сложность разбора", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            WordStructureDifficulty.values().forEach { diff ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { config = config.copy(difficulty = diff) }
                                    .padding(vertical = 0.dp)
                                ) {
                                    RadioButton(
                                        selected = config.difficulty == diff,
                                        onClick = { config = config.copy(difficulty = diff) }
                                    )
                                Column(modifier = Modifier.padding(top = 2.dp)) {
                                        Text(diff.title, fontWeight = FontWeight.Bold)
                                        Text(diff.desc, fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            }
                            Text("Сложность выбирается для разбора по составу. Классы изучают темы в разном порядке — ориентируйтесь на пройденный материал.", fontSize = 11.sp, color = Color.Gray)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Сколько заданий", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(6, 9, 12).forEach { count ->
                                FilterChip(
                                    selected = config.tasksCount == count,
                                    onClick = { config = config.copy(tasksCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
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
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("В наборе: $availableCount. На листе: ${minOf(config.tasksCount, availableCount)}, без повторов.", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = config.showMemo,
                                onCheckedChange = { config = config.copy(showMemo = it) }
                            )
                            Text("Добавить памятку на лист")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = config.showAnswers,
                                onCheckedChange = { config = config.copy(showAnswers = it) }
                            )
                            Text("Добавить лист ответов с обозначениями морфем")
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(WordStructurePdfDrawer.PAGE_WIDTH / WordStructurePdfDrawer.PAGE_HEIGHT)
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
                    Text("Состав слова", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Здесь можно составить задания по составу слова с ответами для домашней практики и занятий в классе. " +
                        "Ребёнок отмечает корень, приставку, суффикс, окончание и основу школьными значками, сравнивает однокоренные слова " +
                        "или находит лишнее в ряду. Каждый новый лист собирается из выбранного набора без повторения одного задания. " +
                        "Кнопка ↻ вверху выдаёт новый набор.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Что можно выбрать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Разбери по составу. Над словом оставлено место для обозначений: корень — дугой, приставка — уголком, " +
                        "суффикс — «крышей», окончание — квадратом; основа отмечается снизу. На отдельном листе ответов даны " +
                        "образец и подпись основы.\n" +
                        "• Однокоренные слова. Сравните три слова, выделите общий корень и запишите своё родственное слово. " +
                        "Например, «гора — горка — горный». Собственный пример ребёнка проверьте отдельно: возможны разные верные ответы.\n" +
                        "• Найди лишнее. Из четырёх слов три родственны по смыслу и корню. Нужно зачеркнуть четвёртое. " +
                        "В ответах есть короткое объяснение.\n" +
                        "• Вперемешку. На одном листе чередуются задания трёх видов — подходит для повторения.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как выполнить разбор слова по составу", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Сначала измените форму слова, чтобы найти окончание: «гора — горы», «дом — дома». " +
                        "Остальная часть существительного или прилагательного — основа. Затем сравните слово с родственными по смыслу, " +
                        "определите словообразующие части и корень. Важно учитывать не только похожие буквы: «гора» и «город» " +
                        "не являются однокоренными словами. Памятка напоминает порядок работы прямо на листе.\n\n" +
                        "В слове «дом» окончание нулевое: при изменении появляется выраженное окончание, например в форме «дома». " +
                        "На образце нулевое окончание показано пустым квадратом. Это отличается от неизменяемого слова без окончания. " +
                        "Такие неизменяемые слова, сложные глагольные формы и спорные разборы в текущий банк не входят.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("О родственных словах", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Родственные слова тоже могут выглядеть немного по-разному. В ряду «снег — снежок — снежный» в корне " +
                        "чередуются г и ж; это не делает слова неродственными. А «сад» и «сады» — формы одного слова, " +
                        "поэтому для задания «продолжи ряд однокоренных» лучше подобрать новое слово, например «садовый».",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Настройки листа", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Для разбора доступны три сложности: корень и окончание, слова с суффиксами без приставок и полный набор. " +
                        "Для однокоренных рядов и поиска лишнего используется отдельный банк из десяти семейств. " +
                        "Выберите 6, 9 или 12 заданий и от 1 до 6 листов. Если в выбранном наборе меньше заданий, " +
                        "генератор выдаст доступное количество; оно показано в форме. Памятку и ответы можно отключить.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как использовать карточки на занятии", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Для первого знакомства возьмите шесть простых слов и памятку. Попросите ребёнка сначала объяснить, " +
                        "как он нашёл окончание или родство слов, затем поставить значки. При проверке сопоставляйте не только " +
                        "рисунок, но и объяснение. Для повторения включите смешанный режим; отдельные ответы оставьте взрослому.\n\n" +
                        "Продолжить практику можно с безударными гласными в корне, парными согласными, словарными словами " +
                        "и заданиями на падежи. Для звуков и букв есть отдельный звуко-буквенный анализ: это другая задача, " +
                        "его не следует смешивать с выделением морфем.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
