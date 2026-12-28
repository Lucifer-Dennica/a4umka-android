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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.SyllableTableByPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SyllableTableByGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentLang by LocaleManager.getSectionUiLanguage("reading-by").collectAsState()

    var config by remember { mutableStateOf(SyllableTableByConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = SyllableTableByPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LocalizedStrings.get(currentLang, "syllable_table_title")) },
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
                        val result = PdfExporter.exportSyllableTableBy(context, config, currentLang)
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
                        Text(LocalizedStrings.get(currentLang, "syllable_work_type"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.workType == SyllableByWorkType.TABLE, onClick = { config = config.copy(workType = SyllableByWorkType.TABLE) }, label = { Text(LocalizedStrings.get(currentLang, "syllable_table")) })
                            FilterChip(
                                selected = config.workType == SyllableByWorkType.CARDS,
                                onClick = {
                                    val newType = if (config.syllableType == SyllableByType.CLOSED || config.syllableType == SyllableByType.CLUSTER)
                                        SyllableByType.OPEN else config.syllableType
                                    config = config.copy(workType = SyllableByWorkType.CARDS, syllableType = newType)
                                },
                                label = { Text(LocalizedStrings.get(currentLang, "syllable_cards")) }
                            )
                        }
                        if (config.workType == SyllableByWorkType.CARDS) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                LocalizedStrings.get(currentLang, "syllable_cards_hint"),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            item {
                val useClusters = config.workType == SyllableByWorkType.TABLE && config.syllableType == SyllableByType.CLUSTER
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (useClusters) LocalizedStrings.get(currentLang, "syllable_clusters") else LocalizedStrings.get(currentLang, "syllable_consonants"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                if (useClusters) config = config.copy(clusters = SyllableTableByData.firstClusters.toSet())
                                else config = config.copy(consonants = SyllableTableByData.firstConsonants.toSet())
                            }) { Text(LocalizedStrings.get(currentLang, "syllable_first"), fontSize = 10.sp) }
                            TextButton(onClick = {
                                if (useClusters) config = config.copy(clusters = SyllableTableByData.allClusters.take(8).toSet())
                                else config = config.copy(consonants = SyllableTableByData.allConsonants.take(8).toSet())
                            }) { Text(LocalizedStrings.get(currentLang, "syllable_first8"), fontSize = 10.sp) }
                            TextButton(onClick = {
                                if (useClusters) config = config.copy(clusters = emptySet())
                                else config = config.copy(consonants = emptySet())
                            }) { Text(LocalizedStrings.get(currentLang, "syllable_clear"), fontSize = 10.sp) }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            val source = if (useClusters) SyllableTableByData.allClusters else SyllableTableByData.allConsonants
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

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(LocalizedStrings.get(currentLang, "syllable_vowels"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.vowelStep == SyllableByVowelStep.FIRST, onClick = { config = config.copy(vowelStep = SyllableByVowelStep.FIRST) })
                                Text(LocalizedStrings.get(currentLang, "syllable_vowels_first"))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.vowelStep == SyllableByVowelStep.ALL, onClick = { config = config.copy(vowelStep = SyllableByVowelStep.ALL) })
                                Text(LocalizedStrings.get(currentLang, "syllable_vowels_all"))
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
                        Text(LocalizedStrings.get(currentLang, "syllable_type"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.syllableType == SyllableByType.OPEN, onClick = { config = config.copy(syllableType = SyllableByType.OPEN) })
                                Text(LocalizedStrings.get(currentLang, "syllable_open"))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.syllableType == SyllableByType.REVERSE, onClick = { config = config.copy(syllableType = SyllableByType.REVERSE) })
                                Text(LocalizedStrings.get(currentLang, "syllable_reverse"))
                            }
                            val cardsBlocked = config.workType == SyllableByWorkType.CARDS
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.alpha(if (cardsBlocked) 0.4f else 1f)
                            ) {
                                RadioButton(
                                    selected = config.syllableType == SyllableByType.CLOSED,
                                    onClick = { if (!cardsBlocked) config = config.copy(syllableType = SyllableByType.CLOSED) }
                                )
                                Text(LocalizedStrings.get(currentLang, "syllable_closed"))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.alpha(if (cardsBlocked) 0.4f else 1f)
                            ) {
                                RadioButton(
                                    selected = config.syllableType == SyllableByType.CLUSTER,
                                    onClick = { if (!cardsBlocked) config = config.copy(syllableType = SyllableByType.CLUSTER) }
                                )
                                Text(LocalizedStrings.get(currentLang, "syllable_cluster"))
                            }
                            if (cardsBlocked) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    LocalizedStrings.get(currentLang, "syllable_cards_only"),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                        if (config.syllableType == SyllableByType.CLOSED) {
                            Spacer(modifier = Modifier.height(12.dp))
                            var suffixExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(expanded = suffixExpanded, onExpandedChange = { suffixExpanded = it }) {
                                OutlinedTextField(
                                    value = config.closedSuffix,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(LocalizedStrings.get(currentLang, "syllable_suffix")) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = suffixExpanded) },
                                    modifier = Modifier.menuAnchor().width(180.dp)
                                )
                                ExposedDropdownMenu(expanded = suffixExpanded, onDismissRequest = { suffixExpanded = false }) {
                                    SyllableTableByData.allConsonants.forEach { letter ->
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

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(LocalizedStrings.get(currentLang, "syllable_extra"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.shuffle, onCheckedChange = { config = config.copy(shuffle = it) })
                            Text(LocalizedStrings.get(currentLang, "syllable_shuffle"))
                        }
                        if (config.workType == SyllableByWorkType.TABLE) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.findGame, onCheckedChange = { config = config.copy(findGame = it) })
                                Text(LocalizedStrings.get(currentLang, "syllable_find"), modifier = Modifier.weight(1f))
                                if (config.findGame) {
                                    IconButton(onClick = { config = config.copy(findSeed = config.findSeed + 1) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = LocalizedStrings.get(currentLang, "syllable_refresh"), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.syllableOfTheDay, onCheckedChange = { config = config.copy(syllableOfTheDay = it) })
                                Text(LocalizedStrings.get(currentLang, "syllable_day"))
                            }
                        }
                        if (config.workType == SyllableByWorkType.CARDS) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(LocalizedStrings.get(currentLang, "syllable_frame_color"), style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = config.cardFrameColor == CardByFrameColor.NEUTRAL, onClick = { config = config.copy(cardFrameColor = CardByFrameColor.NEUTRAL) }, label = { Text(LocalizedStrings.get(currentLang, "syllable_frame_neutral")) })
                                FilterChip(selected = config.cardFrameColor == CardByFrameColor.GREEN, onClick = { config = config.copy(cardFrameColor = CardByFrameColor.GREEN) }, label = { Text(LocalizedStrings.get(currentLang, "syllable_frame_green")) })
                                FilterChip(selected = config.cardFrameColor == CardByFrameColor.BLUE, onClick = { config = config.copy(cardFrameColor = CardByFrameColor.BLUE) }, label = { Text(LocalizedStrings.get(currentLang, "syllable_frame_blue")) })
                                FilterChip(selected = config.cardFrameColor == CardByFrameColor.RED, onClick = { config = config.copy(cardFrameColor = CardByFrameColor.RED) }, label = { Text(LocalizedStrings.get(currentLang, "syllable_frame_red")) })
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(LocalizedStrings.get(currentLang, "syllable_preview"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(SyllableTableByPdfDrawer.PAGE_WIDTH / SyllableTableByPdfDrawer.PAGE_HEIGHT)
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
                    Text(LocalizedStrings.get(currentLang, "syllable_info_title"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_1"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_2_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_2"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_2_1"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "syllable_info_2_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "syllable_info_2_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "syllable_info_2_4"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_3_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_3"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_4_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_4"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_5_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_5"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_6_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "syllable_info_6"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
