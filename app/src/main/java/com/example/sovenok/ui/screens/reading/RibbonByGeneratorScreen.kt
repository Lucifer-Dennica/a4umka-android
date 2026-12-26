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
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.RibbonByPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RibbonByGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentLang by LocaleManager.getSectionUiLanguage("reading-by").collectAsState()

    var config by remember { mutableStateOf(RibbonByConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    
    LaunchedEffect(config) {
        delay(300)
        previewPages = RibbonByPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LocalizedStrings.get(currentLang, "ribbon_title")) },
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
                        val result = PdfExporter.exportRibbonBy(context, config, currentLang)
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
                        Text(LocalizedStrings.get(currentLang, "ribbon_print_title"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.mode == RibbonByMode.DESK, onClick = { config = config.copy(mode = RibbonByMode.DESK) })
                                Column {
                                    Text(LocalizedStrings.get(currentLang, "ribbon_desk"))
                                    Text(LocalizedStrings.get(currentLang, "ribbon_desk_sub"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.mode == RibbonByMode.BOARD, onClick = { config = config.copy(mode = RibbonByMode.BOARD) })
                                Column {
                                    Text(LocalizedStrings.get(currentLang, "ribbon_board"))
                                    Text(LocalizedStrings.get(currentLang, "ribbon_board_sub"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.mode == RibbonByMode.COLORING, onClick = { config = config.copy(mode = RibbonByMode.COLORING) })
                                Column {
                                    Text(LocalizedStrings.get(currentLang, "ribbon_coloring"))
                                    Text(LocalizedStrings.get(currentLang, "ribbon_coloring_sub"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.mode == RibbonByMode.MISSING, onClick = { config = config.copy(mode = RibbonByMode.MISSING) })
                                Column {
                                    Text(LocalizedStrings.get(currentLang, "ribbon_missing"))
                                    Text(LocalizedStrings.get(currentLang, "ribbon_missing_sub"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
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
                        Text(LocalizedStrings.get(currentLang, "ribbon_letters"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.case == RibbonByCase.BOTH, onClick = { config = config.copy(case = RibbonByCase.BOTH) }, label = { Text("Аа") })
                            FilterChip(selected = config.case == RibbonByCase.UPPERCASE, onClick = { config = config.copy(case = RibbonByCase.UPPERCASE) }, label = { Text("А") })
                            FilterChip(selected = config.case == RibbonByCase.LOWERCASE, onClick = { config = config.copy(case = RibbonByCase.LOWERCASE) }, label = { Text("а") })
                        }
                    }
                }
            }

            if (config.mode == RibbonByMode.MISSING || config.mode == RibbonByMode.COLORING) {
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(LocalizedStrings.get(currentLang, "ribbon_answers"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.showAnswers, onCheckedChange = { config = config.copy(showAnswers = it) })
                                Text(LocalizedStrings.get(currentLang, "ribbon_add_answers"))
                            }

                            if (config.mode == RibbonByMode.MISSING) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(LocalizedStrings.get(currentLang, "ribbon_how_many"), style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = config.missingCount == MissingByCount.EIGHT, onClick = { config = config.copy(missingCount = MissingByCount.EIGHT) }, label = { Text("8") })
                                    FilterChip(selected = config.missingCount == MissingByCount.SIXTEEN, onClick = { config = config.copy(missingCount = MissingByCount.SIXTEEN) }, label = { Text("16") })
                                    FilterChip(selected = config.missingCount == MissingByCount.ALL, onClick = { config = config.copy(missingCount = MissingByCount.ALL) }, label = { Text(LocalizedStrings.get(currentLang, "ribbon_all")) })
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = config.showHint, onCheckedChange = { config = config.copy(showHint = it) })
                                    Text(LocalizedStrings.get(currentLang, "ribbon_hint"))
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        config = config.copy(seed = System.currentTimeMillis())
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(LocalizedStrings.get(currentLang, "ribbon_new_variant"))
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
                        Text(LocalizedStrings.get(currentLang, "ribbon_bg"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = config.bgColor == RibbonBgByColor.WHITE, 
                                onClick = { config = config.copy(bgColor = RibbonBgByColor.WHITE) }, 
                                label = { Text(LocalizedStrings.get(currentLang, "ribbon_bg_white")) }
                            )
                            FilterChip(
                                selected = config.bgColor == RibbonBgByColor.PEACH, 
                                onClick = { config = config.copy(bgColor = RibbonBgByColor.PEACH) }, 
                                label = { Text(LocalizedStrings.get(currentLang, "ribbon_bg_color")) }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = LocalizedStrings.get(currentLang, "ribbon_landscape_tip"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Button(
                    onClick = onPlayInteractive,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_play"))
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(LocalizedStrings.get(currentLang, "ribbon_preview"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(RibbonByPdfDrawer.PAGE_WIDTH / RibbonByPdfDrawer.PAGE_HEIGHT)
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
                                    text = LocalizedStrings.get(currentLang, "ribbon_how_to"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = LocalizedStrings.get(currentLang, "ribbon_tips"),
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
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_title"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_1"), style = MaterialTheme.typography.bodyLarge)

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_2_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_2"), style = MaterialTheme.typography.bodyLarge)

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_3_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_3"), style = MaterialTheme.typography.bodyLarge)

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_4_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_4"), style = MaterialTheme.typography.bodyLarge)

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_5_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "ribbon_info_5"), style = MaterialTheme.typography.bodyLarge)

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
