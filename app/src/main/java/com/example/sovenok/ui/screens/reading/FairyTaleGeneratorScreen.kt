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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.FairyTaleAge
import com.example.sovenok.data.FairyTaleConfig
import com.example.sovenok.data.FairyTaleTaskType
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.FairyTalePdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FairyTaleGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (FairyTaleConfig) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(FairyTaleConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewKey by remember { mutableIntStateOf(0) }
    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, previewKey) {
        delay(300)
        previewPages = FairyTalePdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Назови сказку правильно") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { previewKey++ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportFairyTale(context, config)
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
            // БЛОК: Какие задания включить
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Какие задания включить", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.taskTypes.contains(FairyTaleTaskType.FIX_NAMES), onCheckedChange = {
                                val newSet = config.taskTypes.toMutableSet()
                                if (it) newSet.add(FairyTaleTaskType.FIX_NAMES) else newSet.remove(FairyTaleTaskType.FIX_NAMES)
                                config = config.copy(taskTypes = newSet)
                            })
                            Text("Исправь названия (перепутанные сказки)")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.taskTypes.contains(FairyTaleTaskType.CONNECT_HALVES), onCheckedChange = {
                                val newSet = config.taskTypes.toMutableSet()
                                if (it) newSet.add(FairyTaleTaskType.CONNECT_HALVES) else newSet.remove(FairyTaleTaskType.CONNECT_HALVES)
                                config = config.copy(taskTypes = newSet)
                            })
                            Text("Соедини половинки названий")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.taskTypes.contains(FairyTaleTaskType.GUESS_PICTURES), onCheckedChange = {
                                val newSet = config.taskTypes.toMutableSet()
                                if (it) newSet.add(FairyTaleTaskType.GUESS_PICTURES) else newSet.remove(FairyTaleTaskType.GUESS_PICTURES)
                                config = config.copy(taskTypes = newSet)
                            })
                            Text("Угадай сказку по картинкам")
                        }
                    }
                }
            }

            // БЛОК: Возраст
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Возраст", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.age == FairyTaleAge.AGE_5_6, onClick = { config = config.copy(age = FairyTaleAge.AGE_5_6) })
                            Text("5–6 лет (знакомые сказки)")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.age == FairyTaleAge.AGE_6_7, onClick = { config = config.copy(age = FairyTaleAge.AGE_6_7) })
                            Text("6–7 лет (Андерсен, Гримм, Пушкин)")
                        }
                    }
                }
            }

            // БЛОК: Сколько листов и интерактивный режим
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Сколько листов", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 3).forEach { count ->
                                FilterChip(
                                    selected = config.pagesCount == count,
                                    onClick = { config = config.copy(pagesCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }

                        Button(
                            onClick = { onPlayInteractive(config) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Играть на экране")
                        }
                    }
                }
            }

            // ПРЕДПРОСМОТР
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр (4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) {
                        Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(FairyTalePdfDrawer.PAGE_WIDTH / FairyTalePdfDrawer.PAGE_HEIGHT)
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Назови сказку правильно",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "«Принцесса в сапогах», «Снежная шапочка», «Кот на горошине», «Бременские лебеди» — кто-то перепутал названия сказок! Помочь их исправить может только тот, кто эти сказки знает. Приложение создаёт такие задания бесплатно: нажимаете «Сохранить в PDF» — и получаете готовый лист A4 с ответами, который остаётся только распечатать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Это весёлая викторина по сказкам для детей: смешные перепутанные названия читают вслух всей семьёй, а заодно ребёнок вспоминает, какие сказки знает. Кнопка ↻ вверху экрана пересобирает листы без выхода из раздела.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что это такое и в чём польза", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Задание пришло из пособий для развивающих занятий. Концы названий меняются местами только между похожими сказками: «Снежная королева» и «Красная Шапочка» дают «Снежную шапочку», а «Кот в сапогах» и «Принцесса на горошине» дают «Кота на горошине». Поэтому перепутанное название звучит правдоподобно, и его надо узнать, а не просто заметить нелепость. Задания тренируют:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• память: вспомнить сказку по половине названия;", style = MaterialTheme.typography.bodySmall)
                    Text("• чтение: названия короткие и знакомые, их приятно читать;", style = MaterialTheme.typography.bodySmall)
                    Text("• внимание: заметить, что в названии что-то не так;", style = MaterialTheme.typography.bodySmall)
                    Text("• кругозор: русские народные сказки, Пушкин, Чуковский, Андерсен, братья Гримм, Перро;", style = MaterialTheme.typography.bodySmall)
                    Text("• чувство юмора: «Доктор Иванович» и «Каша в сапогах» смешат и взрослых.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 5–6 лет: сказки, которые знает каждый дошкольник: «Маша и медведь», «Курочка Ряба», «Кот в сапогах», «Гуси-лебеди». В задании 4–5 названий.", style = MaterialTheme.typography.bodySmall)
                    Text("• 6–7 лет: добавляются Андерсен, Гауф, Гримм — «Дикие лебеди», «Карлик Нос», «Храбрый портняжка». В задании 6–7 названий.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как пользоваться приложением", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Отметьте виды заданий, выберите возраст и сколько листов.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Нажмите «Сохранить в PDF» — откроется документ для печати.", style = MaterialTheme.typography.bodySmall)
                    Text("3. На листе два задания, последним печатается лист ответов с картинками сказок.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Кнопка ↻ вверху пересобирает листы с теми же настройками, а «Играть на экране» превращает викторину в интерактив на телефоне.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Виды заданий", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Исправь названия: список перепутанных названий, рядом строка, куда написать правильное. Если ребёнок ещё не пишет, пусть назовёт сказку вслух.", style = MaterialTheme.typography.bodySmall)
                    Text("• Соедини половинки: начала названий слева, концы справа, нужно провести линии. Ни одно начало не стоит напротив своего конца.", style = MaterialTheme.typography.bodySmall)
                    Text("• Угадай сказку по картинкам: 👴👵👧🐶🐱🐭 — это «Репка», 🔑🪵👃🐢 — «Буратино». Здесь есть и сказки из одного слова: «Колобок», «Теремок», «Золушка», «Дюймовочка».", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В банке больше 100 сказок: русские народные, Пушкин, Чуковский, Андерсен, Гримм, Перро, Бажов. Перепутанное название никогда случайно не совпадает с настоящей сказкой, у «половинок» всегда один правильный ответ, а сказки на одном наборе листов не повторяются.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Какой навык развивает", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главное — умение вспоминать и узнавать. Ребёнок видит «Снежную шапочку» и должен понять, что тут смешались две сказки, и вспомнить обе. Это та же работа памяти, что нужна при пересказе и на уроках литературного чтения. А ещё задание показывает родителям, какие сказки ребёнок знает, а какие стоит прочитать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "На уроках литературного чтения в первом классе часто спрашивают названия сказок и их героев. Ребёнок, который знает много сказок и легко их вспоминает, чувствует себя увереннее. А игра с перепутанными названиями — хороший повод прочитать сказку, которую он не знает.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Читайте перепутанные названия вслух с выражением — ребёнок сам засмеётся и захочет исправить.", style = MaterialTheme.typography.bodySmall)
                    Text("• Если сказку он не знает, не расстраивайтесь: прочитайте её вечером.", style = MaterialTheme.typography.bodySmall)
                    Text("• Придумывайте свои перепутанные названия: «Маша и семеро козлят», «Курочка Айболит».", style = MaterialTheme.typography.bodySmall)
                    Text("• Устройте семейную викторину: кто быстрее исправит.", style = MaterialTheme.typography.bodySmall)
                    Text("• Одного листа за раз достаточно, раз-два в неделю.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где использовать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• дома, в дороге, на празднике;", style = MaterialTheme.typography.bodySmall)
                    Text("• в детском саду на литературной викторине;", style = MaterialTheme.typography.bodySmall)
                    Text("• на занятиях по развитию речи;", style = MaterialTheme.typography.bodySmall)
                    Text("• в первом классе на уроках литературного чтения.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
