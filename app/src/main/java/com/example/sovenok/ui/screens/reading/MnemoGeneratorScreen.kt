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
import android.content.Context
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.MnemoPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MnemoGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mnemo_prefs", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var config by remember { mutableStateOf(MnemoConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var textDropdownExpanded by remember { mutableStateOf(false) }
    var schemeDropdownExpanded by remember { mutableStateOf(false) }
    var scheme2DropdownExpanded by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        val savedAges = prefs.getStringSet("enabled_ages", null)
        if (savedAges != null) {
            val ages = savedAges.mapNotNull { ageStr -> MnemoAge.values().find { it.name == ageStr } }.toSet()
            if (ages.isNotEmpty()) {
                config = config.copy(enabledAges = ages)
            }
        }
    }
    
    LaunchedEffect(config.enabledAges) {
        prefs.edit().putStringSet("enabled_ages", config.enabledAges.map { it.name }.toSet()).apply()
    }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = MnemoPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мнемотаблицы") },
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
                        val result = PdfExporter.exportMnemo(context, config)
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
            // ====== Карточка 1: Режим ======
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Вид листа", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        ModeRadioButton(
                            title = "Готовая мнемотаблица",
                            desc = "картинки-подсказки в клеточках с номерами и текст под ними",
                            selected = config.mode == MnemoMode.READY_TABLE,
                            onClick = { config = config.copy(mode = MnemoMode.READY_TABLE) }
                        )
                        ModeRadioButton(
                            title = "Нарисуй сам",
                            desc = "пустые пронумерованные клеточки и текст: ребёнок сам рисует подсказки",
                            selected = config.mode == MnemoMode.DRAW_YOURSELF,
                            onClick = { config = config.copy(mode = MnemoMode.DRAW_YOURSELF) }
                        )
                        ModeRadioButton(
                            title = "Описательный рассказ",
                            desc = "картинка и шесть вопросов по плану — для овощей, животных, игрушек",
                            selected = config.mode == MnemoMode.DESCRIPTIVE_STORY,
                            onClick = { config = config.copy(mode = MnemoMode.DESCRIPTIVE_STORY) }
                        )
                    }
                }
            }

            // ====== Карточка 2: Тема и текст ======
            item {
                if (config.mode != MnemoMode.DESCRIPTIVE_STORY) {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Тема", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MnemoTheme.values().forEach { theme ->
                                    FilterChip(
                                        selected = config.theme == theme,
                                        onClick = { 
                                            val validIds = config.selectedTextIds.filter { id ->
                                                MnemoData.getTextById(id)?.theme == theme
                                            }.toSet()
                                            config = config.copy(theme = theme, selectedText = null, selectedTextIds = validIds)
                                        },
                                        label = { Text(theme.title) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Стих или рассказ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))

                            val availableTexts = remember(config.theme, config.enabledAges) { 
                                MnemoData.getTextsByTheme(config.theme).filter { it.age in config.enabledAges }
                            }

                            if (!config.multiSelectMode) {
                                ExposedDropdownMenuBox(
                                    expanded = textDropdownExpanded,
                                    onExpandedChange = { textDropdownExpanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = config.selectedText?.title ?: "Любой из темы",
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = textDropdownExpanded) },
                                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                                        label = { Text("Текст") }
                                    )
                                    ExposedDropdownMenu(
                                        expanded = textDropdownExpanded,
                                        onDismissRequest = { textDropdownExpanded = false },
                                        modifier = Modifier.heightIn(max = 350.dp)
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Любой из темы (случайный)", fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                config = config.copy(selectedText = null)
                                                textDropdownExpanded = false
                                            }
                                        )
                                        availableTexts.forEach { text ->
                                            DropdownMenuItem(
                                                text = {
                                                    Column {
                                                        Text(text.title, fontWeight = FontWeight.Bold)
                                                        Text(
                                                            "${text.age.title} · ${text.cellsCount} клеток · ${text.type.title}",
                                                            fontSize = 12.sp, color = Color.Gray
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    config = config.copy(selectedText = text)
                                                    textDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text("Выберите тексты (до 10)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 280.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    availableTexts.forEach { text ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                        ) {
                                            Checkbox(
                                                checked = text.id in config.selectedTextIds,
                                                onCheckedChange = { checked ->
                                                    val newSet = if (checked) config.selectedTextIds + text.id else config.selectedTextIds - text.id
                                                    if (newSet.size <= 10) {
                                                        config = config.copy(selectedTextIds = newSet)
                                                    }
                                                }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Text(
                                                    "${text.age.title} · ${text.cellsCount} клеток · ${text.type.title}",
                                                    fontSize = 11.sp, color = Color.Gray
                                                )
                                            }
                                        }
                                    }
                                }
                                if (config.selectedTextIds.isEmpty()) {
                                    Text(
                                        "Выберите хотя бы один текст",
                                        fontSize = 12.sp, color = Color.Red, modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Фильтр карточек", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                MnemoAge.values().forEach { age ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = age in config.enabledAges,
                                            onCheckedChange = { checked ->
                                                val newSet = if (checked) config.enabledAges + age else config.enabledAges - age
                                                if (newSet.isNotEmpty()) {
                                                    val validIds = config.selectedTextIds.filter { id ->
                                                        MnemoData.getTextById(id)?.age in newSet
                                                    }.toSet()
                                                    config = config.copy(
                                                        enabledAges = newSet, 
                                                        selectedText = null,
                                                        selectedTextIds = validIds
                                                    )
                                                }
                                            }
                                        )
                                        Text(age.title, fontSize = 14.sp)
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = config.showText,
                                    onCheckedChange = { config = config.copy(showText = it) }
                                )
                                Column {
                                    Text("Печатать текст под таблицей", fontWeight = FontWeight.Bold)
                                    Text("для взрослого — с номерами строк", fontSize = 12.sp, color = Color.Gray)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FilterChip(
                                    selected = !config.multiSelectMode,
                                    onClick = { config = config.copy(multiSelectMode = false, selectedTextIds = emptySet()) },
                                    label = { Text("Один текст") }
                                )
                                FilterChip(
                                    selected = config.multiSelectMode,
                                    onClick = { config = config.copy(multiSelectMode = true, selectedText = null) },
                                    label = { Text("Несколько (до 10)") }
                                )
                            }
                        }
                    }
                } else {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Категория", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DescriptiveCategory.values().forEach { category ->
                                    FilterChip(
                                        selected = config.descriptiveCategory == category,
                                        onClick = { 
                                            config = config.copy(
                                                descriptiveCategory = category, 
                                                selectedSchemeId = null, 
                                                selectedSchemeId2 = null,
                                                selectedSchemeIds = emptySet(),
                                                multiSelectSchemes = false
                                            )
                                        },
                                        label = { Text("${category.emoji} ${category.title}") }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Конкретный предмет", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))

                            val availableSchemes = remember(config.descriptiveCategory) {
                                MnemoData.getSchemesByCategory(config.descriptiveCategory)
                            }

                            if (!config.multiSelectSchemes) {
                                ExposedDropdownMenuBox(
                                    expanded = schemeDropdownExpanded,
                                    onExpandedChange = { schemeDropdownExpanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = config.selectedSchemeId?.let { MnemoData.getSchemeById(it)?.title } ?: "Любой из категории",
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = schemeDropdownExpanded) },
                                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                                        label = { Text("Предмет") }
                                    )
                                    ExposedDropdownMenu(
                                        expanded = schemeDropdownExpanded,
                                        onDismissRequest = { schemeDropdownExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Любой из категории (случайный)", fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                config = config.copy(selectedSchemeId = null)
                                                schemeDropdownExpanded = false
                                            }
                                        )
                                        availableSchemes.forEach { scheme ->
                                            DropdownMenuItem(
                                                text = { Text("${scheme.emoji} ${scheme.title}") },
                                                onClick = {
                                                    config = config.copy(selectedSchemeId = scheme.id)
                                                    schemeDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                if (config.selectedSchemeId != null) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("Второй предмет (необязательно)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    ExposedDropdownMenuBox(
                                        expanded = scheme2DropdownExpanded,
                                        onExpandedChange = { scheme2DropdownExpanded = it }
                                    ) {
                                        OutlinedTextField(
                                            value = config.selectedSchemeId2?.let { MnemoData.getSchemeById(it)?.title } ?: "Не добавлять",
                                            onValueChange = {},
                                            readOnly = true,
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = scheme2DropdownExpanded) },
                                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                                            label = { Text("Предмет") }
                                        )
                                        ExposedDropdownMenu(
                                            expanded = scheme2DropdownExpanded,
                                            onDismissRequest = { scheme2DropdownExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Не добавлять", fontWeight = FontWeight.Bold) },
                                                onClick = {
                                                    config = config.copy(selectedSchemeId2 = null)
                                                    scheme2DropdownExpanded = false
                                                }
                                            )
                                            availableSchemes.filter { it.id != config.selectedSchemeId }.forEach { scheme ->
                                                DropdownMenuItem(
                                                    text = { Text("${scheme.emoji} ${scheme.title}") },
                                                    onClick = {
                                                        config = config.copy(selectedSchemeId2 = scheme.id)
                                                        scheme2DropdownExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text("Выберите предметы (до 10)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 280.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    availableSchemes.forEach { scheme ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                        ) {
                                            Checkbox(
                                                checked = scheme.id in config.selectedSchemeIds,
                                                onCheckedChange = { checked ->
                                                    val newSet = if (checked) config.selectedSchemeIds + scheme.id else config.selectedSchemeIds - scheme.id
                                                    if (newSet.size <= 10) {
                                                        config = config.copy(selectedSchemeIds = newSet)
                                                    }
                                                }
                                            )
                                            Text("${scheme.emoji} ${scheme.title}", fontSize = 14.sp)
                                        }
                                    }
                                }
                                if (config.selectedSchemeIds.isEmpty()) {
                                    Text(
                                        "Выберите хотя бы один предмет",
                                        fontSize = 12.sp, color = Color.Red, modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FilterChip(
                                    selected = !config.multiSelectSchemes,
                                    onClick = { 
                                        config = config.copy(
                                            multiSelectSchemes = false, 
                                            selectedSchemeIds = emptySet(),
                                            selectedSchemeId = null,
                                            selectedSchemeId2 = null
                                        )
                                    },
                                    label = { Text("Случайный набор") }
                                )
                                FilterChip(
                                    selected = config.multiSelectSchemes,
                                    onClick = { 
                                        config = config.copy(
                                            multiSelectSchemes = true,
                                            selectedSchemeId = null,
                                            selectedSchemeId2 = null
                                        )
                                    },
                                    label = { Text("Выбрать предметы") }
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Сколько листов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = config.descriptiveSheetsCount == 1,
                                    onClick = { config = config.copy(descriptiveSheetsCount = 1) },
                                    label = { Text("1 лист — 2 картинки") }
                                )
                                FilterChip(
                                    selected = config.descriptiveSheetsCount == 2,
                                    onClick = { config = config.copy(descriptiveSheetsCount = 2) },
                                    label = { Text("2 листа — 4 картинки") }
                                )
                                FilterChip(
                                    selected = config.descriptiveSheetsCount == 3,
                                    onClick = { config = config.copy(descriptiveSheetsCount = 3) },
                                    label = { Text("3 листа — 6 картинок") }
                                )
                                FilterChip(
                                    selected = config.descriptiveSheetsCount == 4,
                                    onClick = { config = config.copy(descriptiveSheetsCount = 4) },
                                    label = { Text("4 листа — 8 картинок") }
                                )
                                FilterChip(
                                    selected = config.descriptiveSheetsCount == 5,
                                    onClick = { config = config.copy(descriptiveSheetsCount = 5) },
                                    label = { Text("5 листов — 10 картинок") }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "На каждом листе 2 описательные схемы с 6 вопросами по плану",
                                fontSize = 12.sp, color = Color.Gray
                            )
                        }
                    }
                }
            }

            // ====== Превью ======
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(MnemoPdfDrawer.PAGE_WIDTH / MnemoPdfDrawer.PAGE_HEIGHT)
                    ) { page ->
                        if (page < previewPages.size) {
                            ZoomableImage(
                                bitmap = previewPages[page],
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                } else {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Нет текста для выбранной темы",
                            modifier = Modifier.padding(16.dp),
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        if (showInfoSheet) {
            ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Мнемотаблицы", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Мнемотаблица — это стих, сказка или рассказ, разложенный по клеточкам. В каждой клеточке — картинка-подсказка к одной строчке. Ребёнок смотрит на картинки по порядку и рассказывает текст сам, без заучивания «с голоса».",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Как пользоваться", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "1. Выберите вид листа и тему (или «Все темы»).\n" +
                        "2. Укажите текст — или оставьте «любой из темы», и генератор подберёт сам.\n" +
                        "3. Кнопка ↻ меняет случайный текст или набор схем.\n" +
                        "4. Нажмите «Сохранить в PDF» — лист готов к печати на A4.\n" +
                        "5. Текст с номерами строк печатается под таблицей (для взрослого). Чтобы ребёнок рассказывал только по картинкам — снимите галочку.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Режимы заданий", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• Готовая мнемотаблица — картинки-подсказки в клеточках с номерами и текст под ними.\n" +
                        "• Нарисуй сам — пустые пронумерованные клеточки и текст: ребёнок сам рисует подсказку к каждой строчке.\n" +
                        "• Описательный рассказ — картинка и шесть вопросов по порядку (что это, какого цвета, какой формы, где растёт, что из него готовят). По две схемы на листе, можно выбрать 1–5 листов.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Какой возраст — столько клеток", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• 4–5 лет — 4 клетки: короткие потешки.\n" +
                        "• 5–6 лет — 6 клеток: рассказы о временах года, сказки, схемы описательного рассказа.\n" +
                        "• 6–7 лет — 9 клеток и лист «Нарисуй сам», где подсказки рисует сам ребёнок.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("В чём польза", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• связная речь — пересказ по порядку, без пропусков;\n" +
                        "• память — стихи учатся быстрее и держатся дольше;\n" +
                        "• словарь — новые слова закрепляются вместе с картинкой;\n" +
                        "• образное мышление — на листе «Нарисуй сам» ребёнок придумывает свои подсказки;\n" +
                        "• умение рассказывать по плану — основа школьных пересказов.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Советы взрослому", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• Сначала прочитайте текст сами, показывая пальцем на клеточки по порядку.\n" +
                        "• Потом попросите ребёнка рассказать вместе с вами, затем самостоятельно.\n" +
                        "• Начинайте с таблиц на 4 клетки, к 9 переходите, когда станет легко.\n" +
                        "• Не требуйте дословного пересказа — свои слова только приветствуются.\n" +
                        "• Одна таблица за раз, 5–10 минут; к знакомой полезно вернуться через пару дней.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun ModeRadioButton(
    title: String,
    desc: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column(modifier = Modifier.padding(top = 10.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            if (desc.isNotEmpty()) {
                Text(desc, style = MaterialTheme.typography.bodySmall, color = Color.Gray, lineHeight = 14.sp)
            }
        }
    }
}
