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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.window.Dialog
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.FunnyStoryPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FunnyStoryGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (FunnyStory) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(FunnyStoryConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var editorStory by remember { mutableStateOf<FunnyStory?>(null) }
    var editorIndex by remember { mutableStateOf<Int?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    LaunchedEffect(config.theme, config.count, config.customStories, config.includeCustom) {
        config = config.copy(
            currentStories = FunnyStoryData.getStoriesForTheme(
                config.theme, config.count, config.customStories, config.includeCustom
            )
        )
    }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = FunnyStoryPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Весёлые истории") },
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
                        val result = PdfExporter.exportFunnyStory(context, config)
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
            // БЛОК: Тема и количество
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Тема и количество", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)

                        var themeExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = themeExpanded, onExpandedChange = { themeExpanded = it }) {
                            OutlinedTextField(
                                value = when (config.theme) {
                                    FunnyStoryTheme.ALL -> "Все темы вперемешку"
                                    FunnyStoryTheme.FAIRY_TALE -> "Сказка наизнанку"
                                    FunnyStoryTheme.ABOUT_ME -> "Про меня"
                                    FunnyStoryTheme.ADVENTURE -> "Приключения"
                                    FunnyStoryTheme.ANIMALS -> "Животные и зоопарк"
                                },
                                onValueChange = {}, readOnly = true,
                                label = { Text("Тема историй") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = themeExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = themeExpanded, onDismissRequest = { themeExpanded = false }) {
                                FunnyStoryTheme.entries.forEach { theme ->
                                    DropdownMenuItem(
                                        text = { Text(when (theme) {
                                            FunnyStoryTheme.ALL -> "Все темы"
                                            FunnyStoryTheme.FAIRY_TALE -> "Сказка наизнанку"
                                            FunnyStoryTheme.ABOUT_ME -> "Про меня"
                                            FunnyStoryTheme.ADVENTURE -> "Приключения"
                                            FunnyStoryTheme.ANIMALS -> "Животные"
                                        }) },
                                        onClick = { config = config.copy(theme = theme); themeExpanded = false }
                                    )
                                }
                            }
                        }

                        var countExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = countExpanded, onExpandedChange = { countExpanded = it }) {
                            OutlinedTextField(
                                value = "Историй: ${config.count}",
                                onValueChange = {}, readOnly = true,
                                label = { Text("Количество") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = countExpanded, onDismissRequest = { countExpanded = false }) {
                                (1..8).forEach { num ->
                                    DropdownMenuItem(text = { Text("$num") }, onClick = { config = config.copy(count = num); countExpanded = false })
                                }
                            }
                        }
                    }
                }
            }

            // БЛОК: Кто вписывает слова
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Кто вписывает слова", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.writer == FunnyStoryWriter.ADULT, onClick = { config = config.copy(writer = FunnyStoryWriter.ADULT) })
                            Text("Взрослый")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.writer == FunnyStoryWriter.CHILD, onClick = { config = config.copy(writer = FunnyStoryWriter.CHILD) })
                            Text("Ребёнок сам")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.isBlackAndWhite, onCheckedChange = { config = config.copy(isBlackAndWhite = it) })
                            Text("Чёрно-белая печать")
                        }
                    }
                }
            }

            // БЛОК: Свои истории
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Свои истории", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Button(onClick = {
                                val q = listOf("животное", "цвет", "еда")
                                editorStory = FunnyStory("Моя история", config.theme, q, q, "Жил-был {1}. Он был {2} цвета и любил есть {3}.")
                                editorIndex = null
                                showEditor = true
                            }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Новая")
                            }
                        }
                        if (config.customStories.isEmpty()) {
                            Text("Пока нет своих историй. Нажмите «Новая», чтобы придумать свою: заголовок, вопросы и текст с пропусками {1}, {2}...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        } else {
                            config.customStories.forEachIndexed { idx, story ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(story.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("вопросов: ${story.questions.size}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                    IconButton(onClick = {
                                        editorStory = story
                                        editorIndex = idx
                                        showEditor = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                                    }
                                    IconButton(onClick = {
                                        val list = config.customStories.toMutableList()
                                        list.removeAt(idx)
                                        config = config.copy(customStories = list)
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.includeCustom, onCheckedChange = { config = config.copy(includeCustom = it) })
                                Text("Добавлять свои к готовым", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // БЛОК: Действия
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Действия", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { if (config.currentStories.isNotEmpty()) onPlayInteractive(config.currentStories.first()) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Играть")
                            }
                            OutlinedButton(
                                onClick = { config = config.copy(currentStories = FunnyStoryData.getStoriesForTheme(config.theme, config.count, config.customStories, config.includeCustom)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Другие")
                            }
                        }
                    }
                }
            }

            // БЛОК: Что попадёт на листы
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Что попадёт на листы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        config.currentStories.forEachIndexed { i, story ->
                            val customMark = if (config.customStories.contains(story)) " ★" else ""
                            Text("${i + 1}. ${story.title}$customMark — вопросов: ${story.questions.size}", fontSize = 14.sp)
                        }
                    }
                }
            }

            // ПРЕДПРОСМОТР
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр листов A4 (4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(FunnyStoryPdfDrawer.PAGE_WIDTH / FunnyStoryPdfDrawer.PAGE_HEIGHT)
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
                    Text("Весёлые истории", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Взрослый спрашивает слова — «животное», «цвет», «еда» — а ребёнок отвечает наугад, не видя текста. Потом слова вписываются в пропуски на листе, и история читается вслух. Получается смешно: «Слон красит хобот в цвет: тапок».",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        // Диалог редактора
        if (showEditor && editorStory != null) {
            StoryEditorDialog(
                initial = editorStory!!,
                isNew = editorIndex == null,
                onDismiss = { showEditor = false; editorStory = null; editorIndex = null },
                onSave = { saved ->
                    val list = config.customStories.toMutableList()
                    val idx = editorIndex
                    if (idx != null && idx < list.size) list[idx] = saved
                    else list.add(saved)
                    config = config.copy(customStories = list, includeCustom = true)
                    showEditor = false; editorStory = null; editorIndex = null
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoryEditorDialog(
    initial: FunnyStory,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (FunnyStory) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var theme by remember { mutableStateOf(initial.theme) }
    var questions by remember { mutableStateOf(initial.questions.joinToString("\n")) }
    var template by remember { mutableStateOf(initial.template) }

    val qList = questions.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    val maxNum = Regex("\\{(\\d+)\\}").findAll(template).map { it.groupValues[1].toIntOrNull() ?: 0 }.maxOrNull() ?: 0
    val mismatch = qList.isNotEmpty() && maxNum != qList.size

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.92f)) {
            Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isNew) "Новая история" else "Редактирование", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Заголовок") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                var themeExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = themeExpanded, onExpandedChange = { themeExpanded = it }) {
                    OutlinedTextField(
                        value = when (theme) {
                            FunnyStoryTheme.ALL -> "Все темы"; FunnyStoryTheme.FAIRY_TALE -> "Сказка наизнанку"
                            FunnyStoryTheme.ABOUT_ME -> "Про меня"; FunnyStoryTheme.ADVENTURE -> "Приключения"
                            FunnyStoryTheme.ANIMALS -> "Животные"
                        },
                        onValueChange = {}, readOnly = true,
                        label = { Text("Тема") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = themeExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = themeExpanded, onDismissRequest = { themeExpanded = false }) {
                        listOf(FunnyStoryTheme.FAIRY_TALE, FunnyStoryTheme.ABOUT_ME, FunnyStoryTheme.ADVENTURE, FunnyStoryTheme.ANIMALS).forEach { t ->
                            DropdownMenuItem(
                                text = { Text(when (t) {
                                    FunnyStoryTheme.FAIRY_TALE -> "Сказка наизнанку"
                                    FunnyStoryTheme.ABOUT_ME -> "Про меня"
                                    FunnyStoryTheme.ADVENTURE -> "Приключения"
                                    FunnyStoryTheme.ANIMALS -> "Животные"
                                    FunnyStoryTheme.ALL -> "Все"
                                }) },
                                onClick = { theme = t; themeExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = questions, onValueChange = { questions = it },
                    label = { Text("Вопросы — по одному на строку") },
                    placeholder = { Text("животное\ncвет\neда") },
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                )

                OutlinedTextField(
                    value = template, onValueChange = { template = it },
                    label = { Text("Текст с пропусками {1}, {2}...") },
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )

                Text("Вопросов: ${qList.size} · Макс. номер в тексте: $maxNum", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                if (mismatch) {
                    Text("⚠ Число вопросов и пропусков не совпадает — история будет печататься с пустыми номерами", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Отмена") }
                    Button(
                        onClick = {
                            onSave(FunnyStory(title.ifBlank { "Моя история" }, theme, qList, qList, template))
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Сохранить") }
                }
            }
        }
    }
}
