package com.example.sovenok.ui.screens.reading

import android.graphics.Bitmap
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.data.LocaleManager
import com.example.sovenok.data.LocalizedStrings
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.AlphabetPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlphabetByGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(AlphabetConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    // ПРЕДПРОСМОТР — список страниц (для FULL_PAGE_LETTER — несколько, для остальных — одна)
    var previewPages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        previewPages = AlphabetPdfDrawer.getPreviewPages(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Генератор Алфавита") },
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
                        val result = PdfExporter.exportAlphabetPoster(context, config)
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
            // БЛОК: Вид листа
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Вид листа", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.layoutType == AlphabetLayoutType.POSTER, onClick = { config = config.copy(layoutType = AlphabetLayoutType.POSTER) }, label = { Text("Плакат") })
                            FilterChip(selected = config.layoutType == AlphabetLayoutType.FLASHCARDS, onClick = { config = config.copy(layoutType = AlphabetLayoutType.FLASHCARDS) }, label = { Text("Карточки") })
                            FilterChip(selected = config.layoutType == AlphabetLayoutType.COLORING, onClick = { config = config.copy(layoutType = AlphabetLayoutType.COLORING) }, label = { Text("Раскраска") })
                            FilterChip(selected = config.layoutType == AlphabetLayoutType.FULL_PAGE_LETTER, onClick = { config = config.copy(layoutType = AlphabetLayoutType.FULL_PAGE_LETTER) }, label = { Text("Буква") })
                        }

                        if (config.layoutType == AlphabetLayoutType.FLASHCARDS) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Карточек на лист:", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 2, 4, 6).forEach { count ->
                                    FilterChip(selected = config.cardsPerPage == count, onClick = { config = config.copy(cardsPerPage = count) }, label = { Text("$count") })
                                }
                            }
                        }

                        if (config.layoutType == AlphabetLayoutType.FULL_PAGE_LETTER) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Каждая буква печатается на отдельном листе — контуром, чтобы обвести, раскрасить или вырезать.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "В предпросмотре показан только первый лист (образец). В PDF сохранятся все выбранные буквы, по одной на лист.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            // БЛОК: Диапазон букв
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Диапазон букв", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            LetterDropdown(
                                label = "От", selectedIndex = config.startLetterIndex,
                                onSelect = { config = config.copy(startLetterIndex = it.coerceAtMost(config.endLetterIndex)) },
                                modifier = Modifier.weight(1f)
                            )
                            LetterDropdown(
                                label = "До", selectedIndex = config.endLetterIndex,
                                onSelect = { config = config.copy(endLetterIndex = it.coerceAtLeast(config.startLetterIndex)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // БЛОК: Фильтр и регистр
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column {
                            Text("Какие буквы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = config.filter == AlphabetFilter.ALL, onClick = { config = config.copy(filter = AlphabetFilter.ALL) }, label = { Text("Все") })
                                FilterChip(selected = config.filter == AlphabetFilter.VOWELS, onClick = { config = config.copy(filter = AlphabetFilter.VOWELS) }, label = { Text("Гласные") })
                                FilterChip(selected = config.filter == AlphabetFilter.CONSONANTS, onClick = { config = config.copy(filter = AlphabetFilter.CONSONANTS) }, label = { Text("Согласные") })
                            }
                        }
                        Column {
                            Text("Регистр букв", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = config.case == AlphabetCase.UPPERCASE, onClick = { config = config.copy(case = AlphabetCase.UPPERCASE) }, label = { Text("АБВ") })
                                FilterChip(selected = config.case == AlphabetCase.LOWERCASE, onClick = { config = config.copy(case = AlphabetCase.LOWERCASE) }, label = { Text("абв") })
                                FilterChip(selected = config.case == AlphabetCase.BOTH, onClick = { config = config.copy(case = AlphabetCase.BOTH) }, label = { Text("АаБб") })
                            }
                        }
                    }
                }
            }

            // БЛОК: Оформление
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Оформление", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.color == PosterColor.WHITE, onClick = { config = config.copy(color = PosterColor.WHITE) }, label = { Text("Белый") })
                            FilterChip(selected = config.color == PosterColor.GREEN, onClick = { config = config.copy(color = PosterColor.GREEN) }, label = { Text("Зеленый") })
                            FilterChip(selected = config.color == PosterColor.BLUE, onClick = { config = config.copy(color = PosterColor.BLUE) }, label = { Text("Синий") })
                            FilterChip(selected = config.color == PosterColor.BLACK_WHITE, onClick = { config = config.copy(color = PosterColor.BLACK_WHITE) }, label = { Text("Ч/Б") })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Прописные буквы", modifier = Modifier.weight(1f))
                            Switch(checked = config.isCursive, onCheckedChange = { config = config.copy(isCursive = it) })
                        }

                        if (config.layoutType != AlphabetLayoutType.COLORING) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Печатать картинку", modifier = Modifier.weight(1f))
                                Switch(checked = config.showImage, onCheckedChange = { config = config.copy(showImage = it) })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Печатать слово", modifier = Modifier.weight(1f))
                                Switch(checked = config.showWord, onCheckedChange = { config = config.copy(showWord = it) })
                            }
                        }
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
                                value = when(config.iconPack) {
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
                                        onClick = { config = config.copy(iconPack = num); packExpanded = false }
                                    )
                                }
                            }
                        }
                        // Кнопка "Обновить" только для рандомного набора
                        if (config.iconPack == 5) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    // Пересоздаём превью с новым рандомным seed
                                    previewPages = AlphabetPdfDrawer.getPreviewPages(config, context)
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

            // СОВЕТ
            item {
                Text(
                    text = "Совет: не учите больше 1–2 букв за раз.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            // ПРЕДПРОСМОТР
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр листа A4 (4K):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(AlphabetPdfDrawer.PAGE_WIDTH / AlphabetPdfDrawer.PAGE_HEIGHT)
                    ) { page ->
                        if (page < previewPages.size) {
                            ZoomableImage(
                                bitmap = previewPages[page],
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ElevatedCard(
                        onClick = { showInfoSheet = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Как заниматься по этим листам",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Советы для родителей и педагогов",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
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
                    Text("Как заниматься по этим листам", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "• Не больше одной-двух букв за раз. Плакат целиком хорош как украшение и повод поговорить, а учить по нему все 33 сразу не нужно.\n\n" +
                        "• Называйте звук, а не название буквы. «м», а не «эм»: со звуками слоги складываются сами.\n\n" +
                        "• Ищите буквы вокруг. Вывеска, упаковка, номер дома — узнавание в жизни закрепляет лучше любого листа.\n\n" +
                        "• Играйте карточками. Разложить, найти, перевернуть, собрать своё имя — буквы запоминаются в игре быстрее.\n\n" +
                        "• Вешайте плакат на уровне глаз ребёнка.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Буквы Ъ, Ы и Ь", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "С этих букв не начинается ни одно слово, и в азбуках их обычно неловко пропускают. Здесь для них печатается слово, где буква стоит внутри, и сама буква выделена заглавной: подЪезд, сЫр, медведЬ. Ребёнок видит, что буква существует и работает, просто иначе.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Виды листов", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "• Плакат: Все выбранные буквы на одном листе. Сетка подстраивается автоматически.\n\n" +
                        "• Карточки: По 1, 2, 4 или 6 карточек на лист с пунктиром под разрез. Из них получаются лото, мемори, «найди букву».\n\n" +
                        "• Раскраска: Буквы контуром плюс пустое окошко с заданием нарисовать то, что на неё начинается.\n\n" +
                        "• Буква на лист: каждая буква печатается на отдельном листе — огромным контуром, чтобы обвести, раскрасить или вырезать.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LetterByDropdown(label: String, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val letters = AlphabetData.russianAlphabet

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = letters[selectedIndex].uppercase, onValueChange = {}, readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            letters.forEachIndexed { index, letter ->
                DropdownMenuItem(
                    text = { Text(letter.uppercase) },
                    onClick = { onSelect(index); expanded = false }
                )
            }
        }
    }
}
