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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.SentenceMembersPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SentenceMembersGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(SentenceMembersConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = SentenceMembersPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Члены предложения") },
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
                        val result = PdfExporter.exportSentenceMembers(context, config)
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
                        Text("Что тренируем", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Задания", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = config.taskType.title,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    disabledContainerColor = Color.White,
                                    errorContainerColor = Color.White
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                SentenceTaskType.values().forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type.title) },
                                        onClick = {
                                            var tc = config.tasksCount
                                            if (type == SentenceTaskType.FIND_BASE && tc > 8) tc = 8
                                            config = config.copy(taskType = type, tasksCount = tc)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Набор листов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text("Заданий на листе", fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val counts = if (config.taskType == SentenceTaskType.FIND_BASE) listOf(4, 6, 8) else listOf(4, 6, 8, 10)
                            counts.forEach { count ->
                                FilterChip(
                                    selected = config.tasksCount == count,
                                    onClick = { config = config.copy(tasksCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Вариантов", fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..6).forEach { count ->
                                FilterChip(
                                    selected = config.variantsCount == count,
                                    onClick = { config = config.copy(variantsCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Подпись на листе", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = config.sheetLabel,
                            onValueChange = { config = config.copy(sheetLabel = it) },
                            placeholder = { Text("Например: Повторяем перед уроком") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = config.showAnswers,
                                onCheckedChange = { config = config.copy(showAnswers = it) }
                            )
                            Text("Добавить отдельные листы с ответами")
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
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = Color.Gray)
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(SentenceMembersPdfDrawer.PAGE_WIDTH / SentenceMembersPdfDrawer.PAGE_HEIGHT)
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
                    Text("Члены предложения", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Подлежащее, сказуемое и второстепенные члены. Выберите задания для 2–4 класса — " +
                        "получите листы A4 и отдельные ответы с подчёркиваниями.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Что ребёнок делает на листе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "В режиме главных членов ребёнок находит подлежащее и сказуемое и подчёркивает их одной и двумя чертами. " +
                        "Для подробного разбора добавляются определение, дополнение и обстоятельство. " +
                        "Третий режим предлагает схему расположения основы: она помогает проверить, где стоят главные слова. " +
                        "Все предложения имеют одну основу с подлежащим и простым глагольным сказуемым. " +
                        "Безличные предложения и составные сказуемые в этот начальный набор не включены.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как выбрать сложность", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Во втором классе начинайте с грамматической основы. Прочитайте предложение вслух, назовите, о ком или о чём " +
                        "говорится, затем задайте вопрос к действию. В третьем и четвёртом классе переходите к остальным членам, " +
                        "когда ребёнок уже знает их названия и вопросы. Ориентируйтесь на программу своего учебника: очередность " +
                        "знакомства с дополнением, определением и обстоятельством может различаться. Не требуйте подробного разбора " +
                        "раньше объяснения темы.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Пример разбора", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "В предложении «Маленькая девочка читает книгу» девочка — подлежащее, читает — сказуемое, маленькая — " +
                        "определение, книгу — дополнение. Сначала найдите девочку и действие, затем задайте вопросы: " +
                        "девочка какая? читает что? Для определения используется волнистая линия, для дополнения — пунктир, " +
                        "для обстоятельства — штрихпунктир. В листе с ответами есть подчёркивания и словесное пояснение, " +
                        "поэтому взрослый может разобрать ошибку по шагам.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Члены предложения и части речи", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Существительное — часть речи, а подлежащее — роль слова в конкретном предложении. " +
                        "Существительное может быть и дополнением: в нашем примере «книгу» не является подлежащим. " +
                        "Не предлагайте правило «найди все существительные и подчеркни одной чертой». Каждый раз проверяйте связь " +
                        "слов вопросом. При затруднении сначала вернитесь к коротким предложениям и устному объяснению, " +
                        "а уже затем увеличивайте число заданий.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Настройки листа", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Выберите режим и настройки, затем нажмите ↻ для нового набора. Доступны четыре, шесть или восемь заданий " +
                        "на листе. Четыре оставляют больше места для ответа; шесть и восемь удобны для повторения уже знакомой темы. " +
                        "Поле подписи позволяет добавить короткое название занятия: до 60 знаков. " +
                        "Можно подготовить от одного до шести вариантов — для каждого подбирается новый набор заданий. " +
                        "После каждого рабочего листа можно добавить отдельный лист с ответами взрослому.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как распечатать или сохранить PDF", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Нажмите кнопку сохранения в верхнем меню. Выберите бумагу A4 и масштаб 100%. " +
                        "Перед массовой печатью полезно проверить один лист: хорошо ли читается текст, удобно ли писать " +
                        "и совпадает ли размер шаблонов.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
