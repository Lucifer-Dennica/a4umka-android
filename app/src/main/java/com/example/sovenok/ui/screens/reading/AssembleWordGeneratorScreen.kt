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
                        // Количество слов — dropdown от 5 до 10
                        Spacer(modifier = Modifier.height(8.dp))
                        var countExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = countExpanded, onExpandedChange = { countExpanded = it }) {
                            OutlinedTextField(
                                value = "Слов: ${config.wordCount}",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Количество слов") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countExpanded) },
                                modifier = Modifier.menuAnchor().width(180.dp)
                            )
                            ExposedDropdownMenu(expanded = countExpanded, onDismissRequest = { countExpanded = false }) {
                                val maxCount = config.maxWordCount()
                                (minOf(5, maxCount)..maxCount).toList().forEach { count ->
                                    DropdownMenuItem(
                                        text = { Text("$count") },
                                        onClick = { config = config.copy(wordCount = count); countExpanded = false }
                                    )
                                }
                            }
                        }
                        // Лист с ответами — только не для карточек (там ответы уже внизу)
                        if (config.taskType != AssembleTaskType.CARDS) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.addAnswerSheet, onCheckedChange = { config = config.copy(addAnswerSheet = it) })
                                Text("Добавить лист с ответами", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // ПРЕДПРОСМОТР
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
                        "Три типа заданий:\n" +
                        "1. Соедини слоги линиями.\n" +
                        "2. Собери по картинке.\n" +
                        "3. Карточки-резалки.\n\n" +
                        "Сложность задаётся длиной слова: от 2 до 4 слогов.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
