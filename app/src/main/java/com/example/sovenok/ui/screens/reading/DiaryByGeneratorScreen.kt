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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.DiaryByPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiaryByGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentLang by LocaleManager.getSectionUiLanguage("reading-by").collectAsState()

    var config by remember { mutableStateOf(DiaryByConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    val expandedBooks = remember { mutableStateMapOf<Int, Boolean>() }

    LaunchedEffect(config) {
        delay(300)
        previewPages = DiaryByPdfDrawer.generatePreview(config, context)
    }
    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    fun updateBook(index: Int, update: (DiaryByBook) -> DiaryByBook) {
        val newList = config.books.toMutableList()
        newList[index] = update(newList[index])
        config = config.copy(books = newList)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LocalizedStrings.get(currentLang, "diary_title")) },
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
                        val result = PdfExporter.exportDiaryBy(context, config, currentLang)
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
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(LocalizedStrings.get(currentLang, "diary_page_type"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.pageType == DiaryByPageType.SCHOOL, onClick = { config = config.copy(pageType = DiaryByPageType.SCHOOL) }, label = { Text(LocalizedStrings.get(currentLang, "diary_school")) })
                            FilterChip(selected = config.pageType == DiaryByPageType.PICTURES, onClick = { config = config.copy(pageType = DiaryByPageType.PICTURES) }, label = { Text(LocalizedStrings.get(currentLang, "diary_pictures")) })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = config.childName,
                                onValueChange = { config = config.copy(childName = it) },
                                label = { Text(LocalizedStrings.get(currentLang, "diary_name")) },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = config.childGrade,
                                onValueChange = { config = config.copy(childGrade = it) },
                                label = { Text(LocalizedStrings.get(currentLang, "diary_grade")) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = config.academicYear,
                            onValueChange = { config = config.copy(academicYear = it) },
                            label = { Text(LocalizedStrings.get(currentLang, "diary_year")) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(LocalizedStrings.get(currentLang, "diary_pages_design"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            var pagesExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = pagesExpanded, onExpandedChange = { pagesExpanded = it }, modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = "Стр: ${config.bookPagesCount}", onValueChange = {}, readOnly = true,
                                    label = { Text(LocalizedStrings.get(currentLang, "diary_pages_for_books"), fontSize = 12.sp) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pagesExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = pagesExpanded, onDismissRequest = { pagesExpanded = false }) {
                                    (1..16).toList().forEach { count ->
                                        DropdownMenuItem(text = { Text("$count") }, onClick = { config = config.copy(bookPagesCount = count); pagesExpanded = false })
                                    }
                                }
                            }
                            var rulingExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = rulingExpanded, onExpandedChange = { rulingExpanded = it }, modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = when(config.ruling) {
                                        DiaryByRuling.STANDARD -> LocalizedStrings.get(currentLang, "diary_ruling_standard")
                                        DiaryByRuling.WIDE -> LocalizedStrings.get(currentLang, "diary_ruling_wide")
                                        DiaryByRuling.NONE -> LocalizedStrings.get(currentLang, "diary_ruling_none")
                                    }, onValueChange = {}, readOnly = true,
                                    label = { Text(LocalizedStrings.get(currentLang, "diary_ruling"), fontSize = 12.sp) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = rulingExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = rulingExpanded, onDismissRequest = { rulingExpanded = false }) {
                                    listOf(
                                        DiaryByRuling.STANDARD to LocalizedStrings.get(currentLang, "diary_ruling_standard"),
                                        DiaryByRuling.WIDE to LocalizedStrings.get(currentLang, "diary_ruling_wide"),
                                        DiaryByRuling.NONE to LocalizedStrings.get(currentLang, "diary_ruling_none")
                                    ).forEach { (type, name) ->
                                        DropdownMenuItem(text = { Text(name) }, onClick = { config = config.copy(ruling = type); rulingExpanded = false })
                                    }
                                }
                            }
                        }
                        var colorExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = colorExpanded, onExpandedChange = { colorExpanded = it }) {
                            OutlinedTextField(
                                value = when(config.color) {
                                    DiaryByColor.GREEN -> LocalizedStrings.get(currentLang, "diary_color_green")
                                    DiaryByColor.ORANGE -> LocalizedStrings.get(currentLang, "diary_color_orange")
                                    DiaryByColor.BLUE -> LocalizedStrings.get(currentLang, "diary_color_blue")
                                    DiaryByColor.PINK -> LocalizedStrings.get(currentLang, "diary_color_pink")
                                    DiaryByColor.BLACK_WHITE -> LocalizedStrings.get(currentLang, "diary_color_bw")
                                }, onValueChange = {}, readOnly = true,
                                label = { Text(LocalizedStrings.get(currentLang, "diary_color")) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = colorExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = colorExpanded, onDismissRequest = { colorExpanded = false }) {
                                listOf(
                                    DiaryByColor.GREEN to LocalizedStrings.get(currentLang, "diary_color_green"),
                                    DiaryByColor.ORANGE to LocalizedStrings.get(currentLang, "diary_color_orange"),
                                    DiaryByColor.BLUE to LocalizedStrings.get(currentLang, "diary_color_blue"),
                                    DiaryByColor.PINK to LocalizedStrings.get(currentLang, "diary_color_pink"),
                                    DiaryByColor.BLACK_WHITE to LocalizedStrings.get(currentLang, "diary_color_bw")
                                ).forEach { (type, name) ->
                                    DropdownMenuItem(text = { Text(name) }, onClick = { config = config.copy(color = type); colorExpanded = false })
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            var listExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = listExpanded, onExpandedChange = { listExpanded = it }, modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = "Строк: ${config.listRowsCount}", onValueChange = {}, readOnly = true,
                                    label = { Text(LocalizedStrings.get(currentLang, "diary_list_rows"), fontSize = 12.sp) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = listExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = listExpanded, onDismissRequest = { listExpanded = false }) {
                                    (8..18).toList().forEach { count ->
                                        DropdownMenuItem(text = { Text("$count") }, onClick = { config = config.copy(listRowsCount = count); listExpanded = false })
                                    }
                                }
                            }
                        }
                        Text(LocalizedStrings.get(currentLang, "diary_title_font"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.titleFont == DiaryByFont.SYSTEM, onClick = { config = config.copy(titleFont = DiaryByFont.SYSTEM) }, label = { Text(LocalizedStrings.get(currentLang, "diary_font_system")) })
                            FilterChip(selected = config.titleFont == DiaryByFont.CAVEAT, onClick = { config = config.copy(titleFont = DiaryByFont.CAVEAT) }, label = { Text(LocalizedStrings.get(currentLang, "diary_font_hand")) })
                        }
                        Text(LocalizedStrings.get(currentLang, "diary_label_font"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.labelFont == DiaryByFont.SYSTEM, onClick = { config = config.copy(labelFont = DiaryByFont.SYSTEM) }, label = { Text(LocalizedStrings.get(currentLang, "diary_font_system")) })
                            FilterChip(selected = config.labelFont == DiaryByFont.CAVEAT, onClick = { config = config.copy(labelFont = DiaryByFont.CAVEAT) }, label = { Text(LocalizedStrings.get(currentLang, "diary_font_hand")) })
                        }
                        Text(LocalizedStrings.get(currentLang, "diary_value_font"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.valueFont == DiaryByFont.SYSTEM, onClick = { config = config.copy(valueFont = DiaryByFont.SYSTEM) }, label = { Text(LocalizedStrings.get(currentLang, "diary_font_system")) })
                            FilterChip(selected = config.valueFont == DiaryByFont.CAVEAT, onClick = { config = config.copy(valueFont = DiaryByFont.CAVEAT) }, label = { Text(LocalizedStrings.get(currentLang, "diary_font_hand")) })
                        }
                    }
                }
            }

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(LocalizedStrings.get(currentLang, "diary_extras"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.includeTitlePage, onCheckedChange = { config = config.copy(includeTitlePage = it) })
                            Text(LocalizedStrings.get(currentLang, "diary_title_page"), fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.includeBookList, onCheckedChange = { config = config.copy(includeBookList = it) })
                            Text(LocalizedStrings.get(currentLang, "diary_book_list"), fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.includeSpeedTest, onCheckedChange = { config = config.copy(includeSpeedTest = it) })
                            Text(LocalizedStrings.get(currentLang, "diary_speed_test"), fontSize = 14.sp)
                        }
                    }
                }
            }

            if (config.pageType == DiaryByPageType.SCHOOL) {
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(LocalizedStrings.get(currentLang, "diary_fields"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val fields = listOf(
                                    LocalizedStrings.get(currentLang, "diary_field_author") to config.showAuthor,
                                    LocalizedStrings.get(currentLang, "diary_field_title") to config.showTitle,
                                    LocalizedStrings.get(currentLang, "diary_field_genre") to config.showGenre,
                                    LocalizedStrings.get(currentLang, "diary_field_pages") to config.showPages,
                                    LocalizedStrings.get(currentLang, "diary_field_dates") to config.showDates,
                                    LocalizedStrings.get(currentLang, "diary_field_characters") to config.showCharacters,
                                    LocalizedStrings.get(currentLang, "diary_field_plot") to config.showPlot,
                                    LocalizedStrings.get(currentLang, "diary_field_memorable") to config.showMemorable,
                                    LocalizedStrings.get(currentLang, "diary_field_lesson") to config.showLesson,
                                    LocalizedStrings.get(currentLang, "diary_field_newwords") to config.showNewWords,
                                    LocalizedStrings.get(currentLang, "diary_field_drawing") to config.showDrawing,
                                    LocalizedStrings.get(currentLang, "diary_field_rating") to config.showRating
                                )
                                fields.forEachIndexed { index, (name, checked) ->
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.widthIn(max = 200.dp)) {
                                        Checkbox(checked = checked, onCheckedChange = {
                                            config = when(index) {
                                                0 -> config.copy(showAuthor = it)
                                                1 -> config.copy(showTitle = it)
                                                2 -> config.copy(showGenre = it)
                                                3 -> config.copy(showPages = it)
                                                4 -> config.copy(showDates = it)
                                                5 -> config.copy(showCharacters = it)
                                                6 -> config.copy(showPlot = it)
                                                7 -> config.copy(showMemorable = it)
                                                8 -> config.copy(showLesson = it)
                                                9 -> config.copy(showNewWords = it)
                                                10 -> config.copy(showDrawing = it)
                                                11 -> config.copy(showRating = it)
                                                else -> config
                                            }
                                        })
                                        Text(name, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(LocalizedStrings.get(currentLang, "diary_books"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                config = config.copy(books = List(16) { DiaryByBook() })
                                expandedBooks.clear()
                                scope.launch { snackbarHostState.showSnackbar(LocalizedStrings.get(currentLang, "diary_cleared")) }
                            }) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(LocalizedStrings.get(currentLang, "diary_clear"))
                            }
                        }
                        Text(
                            LocalizedStrings.get(currentLang, "diary_books_hint"),
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        for (i in 0 until config.bookPagesCount) {
                            val book = config.books[i]
                            val expanded = expandedBooks[i] ?: false
                            OutlinedCard(
                                onClick = { expandedBooks[i] = !expanded },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            modifier = Modifier.rotate(if (expanded) 90f else 0f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("${LocalizedStrings.get(currentLang, "diary_book")} ${i + 1}", fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.width(8.dp))
                                        Text(book.statusText(), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                    }
                                    if (expanded) {
                                        Spacer(Modifier.height(12.dp))
                                        BookByForm(
                                            book = book,
                                            config = config,
                                            isPicturesMode = (config.pageType == DiaryByPageType.PICTURES),
                                            currentLang = currentLang,
                                            onUpdate = { newBook -> updateBook(i) { newBook } }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(LocalizedStrings.get(currentLang, "diary_preview"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(DiaryByPdfDrawer.PAGE_WIDTH / DiaryByPdfDrawer.PAGE_HEIGHT)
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
                    Text(LocalizedStrings.get(currentLang, "diary_info_title"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_1"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_2_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_2"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_2_1"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_2_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_2_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_2_4"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_2_5"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_3_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_3"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_3_2"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_3_3"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_4_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_4"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_5_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_5"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_5_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_5_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_5_4"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_6_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_6"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_7_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_7"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_8_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_8"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_8_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_8_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_8_4"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_8_5"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_8_6"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_9_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "diary_info_9"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_9_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_9_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_9_4"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "diary_info_9_5"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BookByForm(
    book: DiaryByBook,
    config: DiaryByConfig,
    isPicturesMode: Boolean,
    currentLang: LocaleManager.Language,
    onUpdate: (DiaryByBook) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isPicturesMode) {
            OutlinedTextField(
                value = book.title,
                onValueChange = { onUpdate(book.copy(title = it)) },
                label = { Text(LocalizedStrings.get(currentLang, "diary_form_title_pic")) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = book.plot,
                onValueChange = { onUpdate(book.copy(plot = it)) },
                label = { Text(LocalizedStrings.get(currentLang, "diary_form_plot_pic")) },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (config.showAuthor) {
                        OutlinedTextField(value = book.author, onValueChange = { onUpdate(book.copy(author = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_author")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                    if (config.showGenre) {
                        OutlinedTextField(value = book.genre, onValueChange = { onUpdate(book.copy(genre = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_genre")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                    if (config.showDates) {
                        OutlinedTextField(value = book.dates, onValueChange = { onUpdate(book.copy(dates = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_dates")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                    if (config.showCharacters) {
                        OutlinedTextField(value = book.characters, onValueChange = { onUpdate(book.copy(characters = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_characters")) }, modifier = Modifier.fillMaxWidth())
                    }
                    if (config.showPlot) {
                        OutlinedTextField(value = book.plot, onValueChange = { onUpdate(book.copy(plot = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_plot")) }, modifier = Modifier.fillMaxWidth())
                    }
                    if (config.showLesson) {
                        OutlinedTextField(value = book.lesson, onValueChange = { onUpdate(book.copy(lesson = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_lesson")) }, modifier = Modifier.fillMaxWidth())
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (config.showTitle) {
                        OutlinedTextField(value = book.title, onValueChange = { onUpdate(book.copy(title = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_title")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                    if (config.showPages) {
                        OutlinedTextField(value = book.pages, onValueChange = { onUpdate(book.copy(pages = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_pages")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                    if (config.showMemorable) {
                        OutlinedTextField(value = book.memorable, onValueChange = { onUpdate(book.copy(memorable = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_memorable")) }, modifier = Modifier.fillMaxWidth())
                    }
                    if (config.showNewWords) {
                        OutlinedTextField(value = book.newWords, onValueChange = { onUpdate(book.copy(newWords = it)) }, label = { Text(LocalizedStrings.get(currentLang, "diary_field_newwords")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                }
            }
            if (config.showRating) {
                var ratingExpanded by remember { mutableStateOf(false) }
                val ratingLabels = listOf(
                    LocalizedStrings.get(currentLang, "diary_rating_0"),
                    LocalizedStrings.get(currentLang, "diary_rating_1"),
                    LocalizedStrings.get(currentLang, "diary_rating_2"),
                    LocalizedStrings.get(currentLang, "diary_rating_3"),
                    LocalizedStrings.get(currentLang, "diary_rating_4"),
                    LocalizedStrings.get(currentLang, "diary_rating_5")
                )
                ExposedDropdownMenuBox(expanded = ratingExpanded, onExpandedChange = { ratingExpanded = it }) {
                    OutlinedTextField(
                        value = ratingLabels[book.rating],
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(LocalizedStrings.get(currentLang, "diary_field_rating")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ratingExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = ratingExpanded, onDismissRequest = { ratingExpanded = false }) {
                        ratingLabels.forEachIndexed { index, label ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = { onUpdate(book.copy(rating = index)); ratingExpanded = false }
                            )
                        }
                    }
                }
            }
        }
    }
}
