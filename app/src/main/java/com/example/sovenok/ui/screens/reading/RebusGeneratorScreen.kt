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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.sovenok.data.RebusConfig
import com.example.sovenok.data.RebusData
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.RebusPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RebusGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (List<String>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(RebusConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    // синхронизируем выбранный набор картинок с генератором
    LaunchedEffect(config.iconPack) {
        RebusData.currentPack = config.iconPack
    }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = RebusPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })
    val words = RebusData.getParsedWords(config.wordsInput)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ребус из своего слова") },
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
                        val result = PdfExporter.exportRebus(context, config)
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
            // БЛОК: Заголовок листа
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Заголовок листа", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = config.title,
                            onValueChange = { config = config.copy(title = it) },
                            label = { Text("Заголовок листа") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // БЛОК: Слова
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Слова или короткие фразы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = config.wordsInput,
                            onValueChange = { config = config.copy(wordsInput = it) },
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            placeholder = { Text("ШКОЛА\nДРУЖБА") }
                        )
                        Text("Слов: ${words.size}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // БЛОК: Компоновка страницы
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Компоновка страницы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        var layoutExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = layoutExpanded, onExpandedChange = { layoutExpanded = it }) {
                            OutlinedTextField(
                                value = when (config.cardsPerRow) {
                                    6 -> "6 в ряд — компактно"
                                    5 -> "5 в ряд — просторнее"
                                    4 -> "4 в ряд — крупные"
                                    else -> "6 в ряд"
                                },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Картинок в ряду") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = layoutExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = layoutExpanded, onDismissRequest = { layoutExpanded = false }) {
                                listOf(
                                    6 to "6 в ряд — компактно",
                                    5 to "5 в ряд — просторнее",
                                    4 to "4 в ряд — крупные"
                                ).forEach { (num, text) ->
                                    DropdownMenuItem(
                                        text = { Text(text) },
                                        onClick = { config = config.copy(cardsPerRow = num); layoutExpanded = false }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Слова автоматически раскладываются по листам: сколько влезает — на одном, остальное на следующем.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // БЛОК: Набор картинок
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Набор картинок", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        var packExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = packExpanded, onExpandedChange = { packExpanded = it }) {
                            OutlinedTextField(
                                value = when (config.iconPack) {
                                    1 -> "Набор 1 (смешанный)"
                                    2 -> "Набор 2 (животные)"
                                    3 -> "Набор 3 (фрукты и овощи)"
                                    4 -> "Набор 4 (игрушки)"
                                    5 -> "Рандом (микс из всех)"
                                    else -> "Набор 1"
                                },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Выберите набор") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = packExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = packExpanded, onDismissRequest = { packExpanded = false }) {
                                listOf(
                                    1 to "Набор 1 (смешанный)",
                                    2 to "Набор 2 (животные)",
                                    3 to "Набор 3 (фрукты и овощи)",
                                    4 to "Набор 4 (игрушки)",
                                    5 to "Рандом (микс из всех)"
                                ).forEach { (num, text) ->
                                    DropdownMenuItem(
                                        text = { Text(text) },
                                        onClick = {
                                            config = config.copy(iconPack = num)
                                            if (num == 5) RebusData.randomSeed = System.currentTimeMillis()
                                            packExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        if (config.iconPack == 5) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    RebusData.randomSeed = System.currentTimeMillis()
                                    previewPages = RebusPdfDrawer.generatePreview(config, context)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Обновить картинки")
                            }
                        }
                    }
                }
            }

            // БЛОК: Параметры печати
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Параметры печати", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showHints, onCheckedChange = { config = config.copy(showHints = it) })
                            Text("Подписать названия картинок", fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.addAnswers, onCheckedChange = { config = config.copy(addAnswers = it) })
                            Text("Добавить листы ответов", fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.isBlackAndWhite, onCheckedChange = { config = config.copy(isBlackAndWhite = it) })
                            Text("Чёрно-белая печать", fontSize = 14.sp)
                        }
                    }
                }
            }

            // БЛОК: Интерактивный режим
            item {
                if (words.isNotEmpty()) {
                    Button(
                        onClick = { onPlayInteractive(words) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Решать на экране")
                    }
                }
            }

            // БЛОК: Предпросмотр
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Предпросмотр (4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            if (previewPages.size > 1) {
                                Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                        }
                        Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))
                        if (previewPages.isNotEmpty()) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxWidth().aspectRatio(RebusPdfDrawer.PAGE_WIDTH / RebusPdfDrawer.PAGE_HEIGHT)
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
            }
        }

        if (showInfoSheet) {
            ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Ребус из своего слова", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Введите слово или короткую фразу — и получите ребус на A4. Каждая картинка обозначает первую букву своего названия. Ребёнок называет картинки, записывает первые буквы в квадратики и читает получившееся слово по номерам.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Слова автоматически раскладываются по листам: сколько влезает при выбранной ширине ряда — на одном, остальное переносится на следующий. Буквы Ъ, Ы, Ь даются готовыми в рамке — их переписывают без изменений.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что можно настроить", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Картинок в ряду — 4, 5 или 6;", style = MaterialTheme.typography.bodySmall)
                    Text("• Набор картинок — 4 готовых или рандомный микс с кнопкой «Обновить»;", style = MaterialTheme.typography.bodySmall)
                    Text("• Подписи картинок — включить или убрать (сложнее);", style = MaterialTheme.typography.bodySmall)
                    Text("• Листы ответов — для взрослого, с вписанными буквами;", style = MaterialTheme.typography.bodySmall)
                    Text("• Чёрно-белая печать — для раскраски.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
