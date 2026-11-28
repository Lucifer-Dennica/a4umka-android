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
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.SyllableTablePdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SyllableTableGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(SyllableTableConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = SyllableTablePdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Слоговые таблицы") },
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
                        val result = PdfExporter.exportSyllableTable(context, config)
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
            // БЛОК: Вид работы
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Вид работы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.workType == SyllableWorkType.TABLE, onClick = { config = config.copy(workType = SyllableWorkType.TABLE) }, label = { Text("Таблица") })
                            FilterChip(selected = config.workType == SyllableWorkType.CARDS, onClick = { config = config.copy(workType = SyllableWorkType.CARDS) }, label = { Text("Карточки") })
                        }
                        if (config.workType == SyllableWorkType.CARDS) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "В карточках доступны открытые (МА) и обратные (АМ) слоги. По 4 карточки на лист, листы для вырезания.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            // БЛОК: Согласные / Сочетания
            item {
                val useClusters = config.workType == SyllableWorkType.TABLE && config.syllableType == SyllableType.CLUSTER
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (useClusters) "Сочетания согласных (до 8)" else "Согласные (до 8)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                if (useClusters) config = config.copy(clusters = SyllableTableData.firstClusters.toSet())
                                else config = config.copy(consonants = SyllableTableData.firstConsonants.toSet())
                            }) { Text("первые", fontSize = 10.sp) }
                            TextButton(onClick = {
                                if (useClusters) config = config.copy(clusters = SyllableTableData.allClusters.take(8).toSet())
                                else config = config.copy(consonants = SyllableTableData.allConsonants.take(8).toSet())
                            }) { Text("первые 8", fontSize = 10.sp) }
                            TextButton(onClick = {
                                if (useClusters) config = config.copy(clusters = emptySet())
                                else config = config.copy(consonants = emptySet())
                            }) { Text("снять", fontSize = 10.sp) }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val source = if (useClusters) SyllableTableData.allClusters else SyllableTableData.allConsonants
                            source.forEach { item ->
                                val selectedSet = if (useClusters) config.clusters else config.consonants
                                val isSelected = selectedSet.contains(item)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        val newSet = selectedSet.toMutableSet()
                                        if (isSelected) newSet.remove(item) else {
                                            if (newSet.size < 8) newSet.add(item)
                                        }
                                        config = if (useClusters) config.copy(clusters = newSet) else config.copy(consonants = newSet)
                                    },
                                    label = { Text(item) },
                                    modifier = if (useClusters) Modifier else Modifier.width(40.dp)
                                )
                            }
                        }
                    }
                }
            }

            // БЛОК: Гласные
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Гласные", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.vowelStep == SyllableVowelStep.FIRST, onClick = { config = config.copy(vowelStep = SyllableVowelStep.FIRST) })
                                Text("Первая ступень — А О У Ы И")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.vowelStep == SyllableVowelStep.ALL, onClick = { config = config.copy(vowelStep = SyllableVowelStep.ALL) })
                                Text("Все 10 — А О У Ы Э Я Ё Ю И Е")
                            }
                        }
                    }
                }
            }

            // БЛОК: Тип слога
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Тип слога", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.syllableType == SyllableType.OPEN, onClick = { config = config.copy(syllableType = SyllableType.OPEN) })
                                Text("Открытый — МА МО МУ")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.syllableType == SyllableType.REVERSE, onClick = { config = config.copy(syllableType = SyllableType.REVERSE) })
                                Text("Обратный — АМ ОМ УМ")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.syllableType == SyllableType.CLOSED, onClick = { config = config.copy(syllableType = SyllableType.CLOSED) })
                                Text("Закрытый — МАМ ЛАМ САМ")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.syllableType == SyllableType.CLUSTER, onClick = { config = config.copy(syllableType = SyllableType.CLUSTER) })
                                Text("Со стечением — СТА ТРА КРО")
                            }
                        }
                        // Конечная буква — только для закрытых слогов
                        if (config.syllableType == SyllableType.CLOSED) {
                            Spacer(modifier = Modifier.height(12.dp))
                            var suffixExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = suffixExpanded, onExpandedChange = { suffixExpanded = it }) {
                                OutlinedTextField(
                                    value = config.closedSuffix,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Конечная буква") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = suffixExpanded) },
                                    modifier = Modifier.menuAnchor().width(180.dp)
                                )
                                ExposedDropdownMenu(expanded = suffixExpanded, onDismissRequest = { suffixExpanded = false }) {
                                    SyllableTableData.allConsonants.forEach { letter ->
                                        DropdownMenuItem(
                                            text = { Text(letter) },
                                            onClick = { config = config.copy(closedSuffix = letter); suffixExpanded = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // БЛОК: Дополнительно
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Дополнительно", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.shuffle, onCheckedChange = { config = config.copy(shuffle = it) })
                            Text("Вперемешку (слоги вразброс)")
                        }
                        // Игра и слог дня — только для таблицы
                        if (config.workType == SyllableWorkType.TABLE) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.findGame, onCheckedChange = { config = config.copy(findGame = it) })
                                Text("Игра «найди слог» — 3 слога-цели внизу листа", modifier = Modifier.weight(1f))
                                if (config.findGame) {
                                    IconButton(onClick = { config = config.copy(findSeed = config.findSeed + 1) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Обновить слоги", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.syllableOfTheDay, onCheckedChange = { config = config.copy(syllableOfTheDay = it) })
                                Text("«Слог дня» (выделяется рамкой)")
                            }
                        }
                        // Цвет рамки карточек — только для карточек
                        if (config.workType == SyllableWorkType.CARDS) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Цвет рамки карточек", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = config.cardFrameColor == CardFrameColor.NEUTRAL, onClick = { config = config.copy(cardFrameColor = CardFrameColor.NEUTRAL) }, label = { Text("Бежевый") })
                                FilterChip(selected = config.cardFrameColor == CardFrameColor.GREEN, onClick = { config = config.copy(cardFrameColor = CardFrameColor.GREEN) }, label = { Text("Зелёный") })
                                FilterChip(selected = config.cardFrameColor == CardFrameColor.BLUE, onClick = { config = config.copy(cardFrameColor = CardFrameColor.BLUE) }, label = { Text("Синий") })
                                FilterChip(selected = config.cardFrameColor == CardFrameColor.RED, onClick = { config = config.copy(cardFrameColor = CardFrameColor.RED) }, label = { Text("Красный") })
                            }
                        }
                    }
                }
            }

            // ПРЕДПРОСМОТР (4K)
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр листа A4 (4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) {
                        Text("Страница ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(SyllableTablePdfDrawer.PAGE_WIDTH / SyllableTablePdfDrawer.PAGE_HEIGHT)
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
                    Text("Слоговые таблицы", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Чтение начинается не с букв, а со слогов. Ребёнок может бойко называть все буквы алфавита, но застывать на месте, когда нужно соединить «М» и «А» в живое «МА».\n\n" +
                        "Наш генератор создаёт готовые листы для такой тренировки. Вы выбираете согласные и гласные — и получаете новую таблицу.\n\n" +
                        "Почему в таблице бывают пустые клетки? Сочетаний ЖЫ, ЩЮ, ЧЯ в русском языке не существует — это правила «жи-ши», «ча-ща», «чу-щу».",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
