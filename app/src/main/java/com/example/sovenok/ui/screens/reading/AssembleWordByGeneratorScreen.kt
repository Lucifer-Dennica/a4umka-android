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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Refresh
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
import com.example.sovenok.util.AssembleWordByPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AssembleWordByGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentLang by LocaleManager.getSectionUiLanguage("reading-by").collectAsState()

    var config by remember { mutableStateOf(AssembleWordByConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = AssembleWordByPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LocalizedStrings.get(currentLang, "assemble_title")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = LocalizedStrings.get(currentLang, "back"))
                    }
                },
                actions = {
                    IconButton(onClick = { config = config.copy(seed = System.currentTimeMillis()) }) {
                        Icon(Icons.Default.Refresh, contentDescription = LocalizedStrings.get(currentLang, "refresh"))
                    }
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = LocalizedStrings.get(currentLang, "info"))
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportAssembleWordBy(context, config, currentLang)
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
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(LocalizedStrings.get(currentLang, "assemble_task_type"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.taskType == AssembleByTaskType.CONNECT,
                                    onClick = { 
                                        val newMax = config.copy(taskType = AssembleByTaskType.CONNECT).maxWordCount()
                                        config = config.copy(taskType = AssembleByTaskType.CONNECT, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text(LocalizedStrings.get(currentLang, "assemble_connect"))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.taskType == AssembleByTaskType.PICTURE,
                                    onClick = { 
                                        val newMax = config.copy(taskType = AssembleByTaskType.PICTURE).maxWordCount()
                                        config = config.copy(taskType = AssembleByTaskType.PICTURE, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text(LocalizedStrings.get(currentLang, "assemble_picture"))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.taskType == AssembleByTaskType.CARDS,
                                    onClick = { 
                                        val newMax = config.copy(taskType = AssembleByTaskType.CARDS).maxWordCount()
                                        config = config.copy(taskType = AssembleByTaskType.CARDS, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text(LocalizedStrings.get(currentLang, "assemble_cards"))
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
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(LocalizedStrings.get(currentLang, "assemble_difficulty"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.difficulty == AssembleByDifficulty.EASY,
                                    onClick = {
                                        val newMax = config.copy(difficulty = AssembleByDifficulty.EASY).maxWordCount()
                                        config = config.copy(difficulty = AssembleByDifficulty.EASY, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text(LocalizedStrings.get(currentLang, "assemble_easy"))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.difficulty == AssembleByDifficulty.MEDIUM,
                                    onClick = {
                                        val newMax = config.copy(difficulty = AssembleByDifficulty.MEDIUM).maxWordCount()
                                        config = config.copy(difficulty = AssembleByDifficulty.MEDIUM, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text(LocalizedStrings.get(currentLang, "assemble_medium"))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.difficulty == AssembleByDifficulty.HARD,
                                    onClick = {
                                        val newMax = config.copy(difficulty = AssembleByDifficulty.HARD).maxWordCount()
                                        config = config.copy(difficulty = AssembleByDifficulty.HARD, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text(LocalizedStrings.get(currentLang, "assemble_hard"))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = config.difficulty == AssembleByDifficulty.SUPER_HARD,
                                    onClick = {
                                        val newMax = config.copy(difficulty = AssembleByDifficulty.SUPER_HARD).maxWordCount()
                                        config = config.copy(difficulty = AssembleByDifficulty.SUPER_HARD, wordCount = minOf(config.wordCount, newMax))
                                    }
                                )
                                Text(LocalizedStrings.get(currentLang, "assemble_super_hard"))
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
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(LocalizedStrings.get(currentLang, "assemble_options"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.colorSyllables, onCheckedChange = { config = config.copy(colorSyllables = it) })
                            Text(LocalizedStrings.get(currentLang, "assemble_color_syllables"), fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.firstStepVowelsOnly, onCheckedChange = { config = config.copy(firstStepVowelsOnly = it) })
                            Text(LocalizedStrings.get(currentLang, "assemble_first_vowels"), fontSize = 14.sp)
                        }
                        if (config.taskType == AssembleByTaskType.CONNECT) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.emojiHints, onCheckedChange = { config = config.copy(emojiHints = it) })
                                Text(LocalizedStrings.get(currentLang, "assemble_emoji_hints"), fontSize = 14.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            var sheetsExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = sheetsExpanded, onExpandedChange = { sheetsExpanded = it }, modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = "${LocalizedStrings.get(currentLang, "assemble_sheets")}: ${config.sheetCount}",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(LocalizedStrings.get(currentLang, "assemble_sheets")) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sheetsExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = sheetsExpanded, onDismissRequest = { sheetsExpanded = false }) {
                                    (1..6).toList().forEach { count ->
                                        DropdownMenuItem(text = { Text("$count") }, onClick = { config = config.copy(sheetCount = count); sheetsExpanded = false })
                                    }
                                }
                            }
                            var countExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = countExpanded, onExpandedChange = { countExpanded = it }, modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = "${LocalizedStrings.get(currentLang, "assemble_word_count")}: ${config.wordCount}",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(LocalizedStrings.get(currentLang, "assemble_word_count")) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(expanded = countExpanded, onDismissRequest = { countExpanded = false }) {
                                    val maxCount = config.maxWordCount()
                                    (minOf(5, maxCount)..maxCount).toList().forEach { count ->
                                        DropdownMenuItem(text = { Text("$count") }, onClick = { config = config.copy(wordCount = count); countExpanded = false })
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        var countExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = countExpanded, onExpandedChange = { countExpanded = it }) {
                            OutlinedTextField(
                                value = "Слоў: ${config.wordCount}",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(LocalizedStrings.get(currentLang, "assemble_word_count")) },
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
                        if (config.taskType != AssembleByTaskType.CARDS) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.addAnswerSheet, onCheckedChange = { config = config.copy(addAnswerSheet = it) })
                                Text(LocalizedStrings.get(currentLang, "assemble_answer_sheet"), fontSize = 14.sp)
                            }
                            if (config.addAnswerSheet) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = config.compactAnswers, onCheckedChange = { config = config.copy(compactAnswers = it) })
                                    Column {
                                        Text(LocalizedStrings.get(currentLang, "assemble_compact"), fontSize = 14.sp)
                                        Text(LocalizedStrings.get(currentLang, "assemble_compact_sub"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(LocalizedStrings.get(currentLang, "assemble_preview"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                if (previewPages.size > 1) {
                    Text("${LocalizedStrings.get(currentLang, "page")} ${pagerState.currentPage + 1} ${LocalizedStrings.get(currentLang, "of")} ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                }
                Text(LocalizedStrings.get(currentLang, "zoom_hint"), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(AssembleWordByPdfDrawer.PAGE_WIDTH / AssembleWordByPdfDrawer.PAGE_HEIGHT)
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
                    Text(LocalizedStrings.get(currentLang, "assemble_info_title"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_1"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_2_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_2"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_2_1"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "assemble_info_2_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "assemble_info_2_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "assemble_info_2_4"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_3_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_3"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_4_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_4"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_5_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_5"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_6_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "assemble_info_6"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
