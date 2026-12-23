package com.example.sovenok.ui.screens.reading

import android.graphics.Bitmap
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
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
import com.example.sovenok.util.AlphabetByPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlphabetByGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentLang by LocaleManager.getLanguageFlow(context).collectAsState(initial = LocaleManager.Language.RU)

    var config by remember { mutableStateOf(AlphabetByConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        previewPages = AlphabetByPdfDrawer.getPreviewPages(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LocalizedStrings.get(currentLang, "alphabet_title")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = LocalizedStrings.get(currentLang, "back"))
                    }
                },
                actions = {
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = LocalizedStrings.get(currentLang, "info"))
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportAlphabetByPoster(context, config)
                        scope.launch {
                            if (result != null) snackbarHostState.showSnackbar("${LocalizedStrings.get(currentLang, "saved")}: $result")
                            else snackbarHostState.showSnackbar(LocalizedStrings.get(currentLang, "save_error"))
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = LocalizedStrings.get(currentLang, "save_pdf"))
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
                        Text(LocalizedStrings.get(currentLang, "sheet_type"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.layoutType == AlphabetByLayoutType.POSTER, onClick = { config = config.copy(layoutType = AlphabetByLayoutType.POSTER) }, label = { Text(LocalizedStrings.get(currentLang, "poster")) })
                            FilterChip(selected = config.layoutType == AlphabetByLayoutType.FLASHCARDS, onClick = { config = config.copy(layoutType = AlphabetByLayoutType.FLASHCARDS) }, label = { Text(LocalizedStrings.get(currentLang, "flashcards")) })
                            FilterChip(selected = config.layoutType == AlphabetByLayoutType.COLORING, onClick = { config = config.copy(layoutType = AlphabetByLayoutType.COLORING) }, label = { Text(LocalizedStrings.get(currentLang, "coloring")) })
                            FilterChip(selected = config.layoutType == AlphabetByLayoutType.FULL_PAGE_LETTER, onClick = { config = config.copy(layoutType = AlphabetByLayoutType.FULL_PAGE_LETTER) }, label = { Text(LocalizedStrings.get(currentLang, "full_page_letter")) })
                        }

                        if (config.layoutType == AlphabetByLayoutType.FLASHCARDS) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(LocalizedStrings.get(currentLang, "cards_per_sheet"), style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 2, 4, 6).forEach { count ->
                                    FilterChip(selected = config.cardsPerPage == count, onClick = { config = config.copy(cardsPerPage = count) }, label = { Text("$count") })
                                }
                            }
                        }

                        if (config.layoutType == AlphabetByLayoutType.FULL_PAGE_LETTER) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                LocalizedStrings.get(currentLang, "full_page_desc"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                LocalizedStrings.get(currentLang, "preview_only_first"),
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
                        Text(LocalizedStrings.get(currentLang, "letter_range"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            LetterByDropdown(
                                label = LocalizedStrings.get(currentLang, "from"), selectedIndex = config.startLetterIndex,
                                onSelect = { config = config.copy(startLetterIndex = it.coerceAtMost(config.endLetterIndex)) },
                                modifier = Modifier.weight(1f)
                            )
                            LetterByDropdown(
                                label = LocalizedStrings.get(currentLang, "to"), selectedIndex = config.endLetterIndex,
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
                            Text(LocalizedStrings.get(currentLang, "which_letters"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = config.filter == AlphabetByFilter.ALL, onClick = { config = config.copy(filter = AlphabetByFilter.ALL) }, label = { Text(LocalizedStrings.get(currentLang, "all")) })
                                FilterChip(selected = config.filter == AlphabetByFilter.VOWELS, onClick = { config = config.copy(filter = AlphabetByFilter.VOWELS) }, label = { Text(LocalizedStrings.get(currentLang, "vowels")) })
                                FilterChip(selected = config.filter == AlphabetByFilter.CONSONANTS, onClick = { config = config.copy(filter = AlphabetByFilter.CONSONANTS) }, label = { Text(LocalizedStrings.get(currentLang, "consonants")) })
                            }
                        }
                        Column {
                            Text(LocalizedStrings.get(currentLang, "letter_case"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = config.case == AlphabetByCase.UPPERCASE, onClick = { config = config.copy(case = AlphabetByCase.UPPERCASE) }, label = { Text(LocalizedStrings.get(currentLang, "uppercase")) })
                                FilterChip(selected = config.case == AlphabetByCase.LOWERCASE, onClick = { config = config.copy(case = AlphabetByCase.LOWERCASE) }, label = { Text(LocalizedStrings.get(currentLang, "lowercase")) })
                                FilterChip(selected = config.case == AlphabetByCase.BOTH, onClick = { config = config.copy(case = AlphabetByCase.BOTH) }, label = { Text(LocalizedStrings.get(currentLang, "both")) })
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
                        Text(LocalizedStrings.get(currentLang, "design"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.color == PosterByColor.WHITE, onClick = { config = config.copy(color = PosterByColor.WHITE) }, label = { Text(LocalizedStrings.get(currentLang, "white")) })
                            FilterChip(selected = config.color == PosterByColor.GREEN, onClick = { config = config.copy(color = PosterByColor.GREEN) }, label = { Text(LocalizedStrings.get(currentLang, "green")) })
                            FilterChip(selected = config.color == PosterByColor.BLUE, onClick = { config = config.copy(color = PosterByColor.BLUE) }, label = { Text(LocalizedStrings.get(currentLang, "blue")) })
                            FilterChip(selected = config.color == PosterByColor.BLACK_WHITE, onClick = { config = config.copy(color = PosterByColor.BLACK_WHITE) }, label = { Text(LocalizedStrings.get(currentLang, "bw")) })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(LocalizedStrings.get(currentLang, "cursive"), modifier = Modifier.weight(1f))
                            Switch(checked = config.isCursive, onCheckedChange = { config = config.copy(isCursive = it) })
                        }

                        if (config.layoutType != AlphabetByLayoutType.COLORING) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(LocalizedStrings.get(currentLang, "print_image"), modifier = Modifier.weight(1f))
                                Switch(checked = config.showImage, onCheckedChange = { config = config.copy(showImage = it) })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(LocalizedStrings.get(currentLang, "print_word"), modifier = Modifier.weight(1f))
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
                        Text(LocalizedStrings.get(currentLang, "icon_pack"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        var packExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = packExpanded, onExpandedChange = { packExpanded = it }) {
                            OutlinedTextField(
                                value = when(config.iconPack) {
                                    1 -> LocalizedStrings.get(currentLang, "pack_1")
                                    2 -> LocalizedStrings.get(currentLang, "pack_2")
                                    3 -> LocalizedStrings.get(currentLang, "pack_3")
                                    4 -> LocalizedStrings.get(currentLang, "pack_4")
                                    5 -> LocalizedStrings.get(currentLang, "random")
                                    else -> LocalizedStrings.get(currentLang, "pack_1")
                                },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(LocalizedStrings.get(currentLang, "select_pack")) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = packExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = packExpanded, onDismissRequest = { packExpanded = false }) {
                                listOf(
                                    1 to LocalizedStrings.get(currentLang, "pack_1"),
                                    2 to LocalizedStrings.get(currentLang, "pack_2"),
                                    3 to LocalizedStrings.get(currentLang, "pack_3"),
                                    4 to LocalizedStrings.get(currentLang, "pack_4"),
                                    5 to LocalizedStrings.get(currentLang, "random")
                                ).forEach { (num, text) ->
                                    DropdownMenuItem(
                                        text = { Text(text) },
                                        onClick = { config = config.copy(iconPack = num); packExpanded = false }
                                    )
                                }
                            }
                        }
                        if (config.iconPack == 5) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    previewPages = AlphabetByPdfDrawer.getPreviewPages(config, context)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(LocalizedStrings.get(currentLang, "refresh_images"))
                            }
                        }
                    }
                }
            }

            // СОВЕТ
            item {
                Text(
                    text = LocalizedStrings.get(currentLang, "tip"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            // ПРЕДПРОСМОТР
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(LocalizedStrings.get(currentLang, "preview"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) {
                        Text("${LocalizedStrings.get(currentLang, "page")} ${pagerState.currentPage + 1} ${LocalizedStrings.get(currentLang, "of")} ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
                Text(LocalizedStrings.get(currentLang, "zoom_hint"), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(AlphabetByPdfDrawer.PAGE_WIDTH / AlphabetByPdfDrawer.PAGE_HEIGHT)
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
                                    text = LocalizedStrings.get(currentLang, "how_to_learn"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = LocalizedStrings.get(currentLang, "tips_for_parents"),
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
                    Text(LocalizedStrings.get(currentLang, "how_to_learn"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        LocalizedStrings.get(currentLang, "tip_1") + "\n\n" +
                        LocalizedStrings.get(currentLang, "tip_2") + "\n\n" +
                        LocalizedStrings.get(currentLang, "tip_3") + "\n\n" +
                        LocalizedStrings.get(currentLang, "tip_4") + "\n\n" +
                        LocalizedStrings.get(currentLang, "tip_5"),
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Text(LocalizedStrings.get(currentLang, "hard_letters"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        LocalizedStrings.get(currentLang, "hard_letters_desc"),
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Text(LocalizedStrings.get(currentLang, "sheet_types"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        LocalizedStrings.get(currentLang, "sheet_types_desc"),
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
    val letters = AlphabetByData.belarusianAlphabet

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = letters[selectedIndex].uppercase(), onValueChange = {}, readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            letters.forEachIndexed { index, letter ->
                DropdownMenuItem(
                    text = { Text(letter.uppercase()) },
                    onClick = { onSelect(index); expanded = false }
                )
            }
        }
    }
}
