package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.text.style.TextAlign
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.MissingLetterPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MissingLetterGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(MissingLetterConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(250)
        previewPages = MissingLetterPdfDrawer.generatePreview(config, context)
    }
    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Пропущенная буква") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = { config = config.copy(randomSeed = System.currentTimeMillis()) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Другие слова")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportMissingLetter(context, config)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Блок: что пропускаем
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Что пропускаем", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        GapMode.values().forEach { mode ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = mode == config.mode, onClick = { config = config.copy(mode = mode) })
                                Column {
                                    Text(mode.title, fontWeight = FontWeight.Bold)
                                    Text(mode.desc, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // Блок: листы
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Листы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        var wordsExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = wordsExpanded, onExpandedChange = { wordsExpanded = it }) {
                            OutlinedTextField(
                                value = "Слов на листе: ${config.wordsPerSheet}",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = wordsExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = wordsExpanded, onDismissRequest = { wordsExpanded = false }) {
                                listOf(6, 8, 10, 12).forEach { n ->
                                    DropdownMenuItem(text = { Text("$n слов") }, onClick = { config = config.copy(wordsPerSheet = n); wordsExpanded = false })
                                }
                            }
                        }
                        Text("Листов", fontSize = 12.sp, color = Color.Gray)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..6).forEach { n ->
                                FilterChip(
                                    selected = config.sheetsCount == n,
                                    onClick = { config = config.copy(sheetsCount = n) },
                                    label = { Text("$n") }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.addAnswers, onCheckedChange = { config = config.copy(addAnswers = it) })
                            Text("Добавить вторым листом ответ")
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
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(MissingLetterPdfDrawer.PAGE_WIDTH / MissingLetterPdfDrawer.PAGE_HEIGHT)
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("Пропущенная буква", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Когда ребёнок уже знает буквы и делает первые шаги в чтении, полезно дать ему слово, в котором не хватает одной или двух букв, и попросить их вписать. Генератор делает готовые листы A4: под картинкой-подсказкой стоит слово с пустой клеткой вместо буквы — К_Т, ДО_, _ЫБА. Ребёнок узнаёт предмет по картинке, проговаривает слово и вписывает недостающую букву. Нажмите ↻ — получите новый лист, который сразу можно распечатать.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Что это такое и в чём польза", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Задание тоньше простого узнавания букв: ребёнок удерживает в голове целое слово, соотносит его со звуками, находит место «дырки» и подбирает нужную букву. Так тренируется звукобуквенный анализ — основа грамотного чтения и письма. Листы развивают:\n" +
                        "• звукобуквенный анализ — слышит слово, делит на звуки, находит пропущенный;\n" +
                        "• навык чтения — читает оставшиеся буквы и достраивает слово;\n" +
                        "• словарный запас — каждое слово закрепляется вместе с образом;\n" +
                        "• внимание и зрительную память — замечает, какой буквы не хватает;\n" +
                        "• мелкую моторику — аккуратно вписывает букву в клетку.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Для какого возраста", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Задания рассчитаны на детей 5–7 лет. Ориентируйтесь не только на возраст, но и на готовность:\n" +
                        "• 5 лет — начинайте с уровня «пропущена гласная»: гласные тянутся, их легко услышать (Р_БА, К_Т);\n" +
                        "• 6 лет — переходите к пропуску любой буквы, включая согласные;\n" +
                        "• 7 лет — давайте уровень с двумя пропусками: это мини-головоломка, где слово достраивается в нескольких местах.\n" +
                        "Если ребёнок младше, но уже узнаёт буквы — занимайтесь вместе, проговаривая слово вслух.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Уровни сложности", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• «Гласную — проще» — дырка всегда на месте гласной (Р_БА, К_Т). Самый простой вход в тему.\n" +
                        "• «Любую букву — средне» — пропуск на месте согласной или гласной, в начале, середине или конце (КО_, _ОМ). Требует полного анализа слова.\n" +
                        "• «Две буквы — сложнее» — в слове пустуют сразу две клетки (_О_А). Самый сложный уровень: ребёнок читает обрывок и достраивает слово в нескольких местах.\n" +
                        "Чередуйте уровни — так занятие не надоедает, а навык закрепляется с разных сторон.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как пользоваться генератором", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Выберите уровень, укажите слов на листе и число листов (1–6), при желании включите галочку «Добавить вторым листом ответ». Нажмите «Сохранить в PDF» и печатайте на A4. Кнопка ↻ выдаёт новый лист: другой набор слов и другие позиции пропусков. Один ребёнок может заниматься много раз без повторов, а воспитатель — распечатать разные листы на всю группу.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Проговаривайте слово вслух: попросите назвать картинку и протянуть слово по звукам — пропуск найдётся сам.\n" +
                        "• Начинайте с гласных — это лучший вход в тему.\n" +
                        "• Не торопите: подсказывайте наводящими вопросами («какой звук слышишь после К?»).\n" +
                        "• Хвалите за рассуждение, даже если буква неверна.\n" +
                        "• После листа попросите написать целое слово рядом — закрепляется и чтение, и почерк.\n" +
                        "Оптимально 2–3 коротких занятия в неделю по 10–15 минут.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Где пригодится", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Дома для регулярных занятий по чтению; в детском саду и на развивающих занятиях как раздаточный материал; в дороге и на даче — распечатанные листы не требуют интернета и экрана; на каникулах, чтобы поддерживать навык в игровой форме.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
