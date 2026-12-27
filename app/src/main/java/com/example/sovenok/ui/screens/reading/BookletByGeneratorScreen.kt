package com.example.sovenok.ui.screens.reading

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import java.io.File
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextAlign
import com.example.sovenok.R
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.BookletByPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookletByGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentLang by LocaleManager.getSectionUiLanguage("reading-by").collectAsState()
    var config by remember { mutableStateOf(BookletByConfig()) }
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingCoverUri by remember { mutableStateOf<Uri?>(null) }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val name = "cover_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, name)
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            config = config.copy(customCoverImage = name, character = BookletByCharacter.NONE)
        }
    }
    var showInfoSheet by remember { mutableStateOf(false) }
    var showFoldInstructions by remember { mutableStateOf(false) }
    var zoomImageRes by remember { mutableStateOf<Int?>(null) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = BookletByPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LocalizedStrings.get(currentLang, "booklet_title")) },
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
                        val result = PdfExporter.exportBookletBy(context, config, currentLang)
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
                        Text(LocalizedStrings.get(currentLang, "booklet_inside"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                BookletByType.STORY to LocalizedStrings.get(currentLang, "booklet_type_story"),
                                BookletByType.ABOUT_ME to LocalizedStrings.get(currentLang, "booklet_type_about"),
                                BookletByType.FAMILY to LocalizedStrings.get(currentLang, "booklet_type_family"),
                                BookletByType.GRANDMA to LocalizedStrings.get(currentLang, "booklet_type_grandma"),
                                BookletByType.GRANDPA to LocalizedStrings.get(currentLang, "booklet_type_grandpa"),
                                BookletByType.FRIENDS to LocalizedStrings.get(currentLang, "booklet_type_friends"),
                                BookletByType.DREAMS to LocalizedStrings.get(currentLang, "booklet_type_dreams"),
                                BookletByType.RIDDLES to LocalizedStrings.get(currentLang, "booklet_type_riddles"),
                                BookletByType.BLANK to LocalizedStrings.get(currentLang, "booklet_type_blank")
                            ).forEach { (type, name) ->
                                FilterChip(
                                    selected = config.type == type,
                                    onClick = {
                                        val currentDefault = BookletByData.defaultTitles[config.type]
                                        val newDefault = BookletByData.defaultTitles[type]
                                        val newTitle = if (config.title == currentDefault || config.title == "Мая казка") {
                                            newDefault ?: config.title
                                        } else {
                                            config.title
                                        }
                                        config = config.copy(type = type, title = newTitle)
                                    },
                                    label = { Text(name) }
                                )
                            }
                        }
                        if (config.type == BookletByType.RIDDLES) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = {
                                config = config.copy(riddleSeed = config.riddleSeed + 1)
                            }) {
                                Text("🎲  " + LocalizedStrings.get(currentLang, "booklet_new_riddles"))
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
                        Text(LocalizedStrings.get(currentLang, "booklet_cover"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = config.title,
                                onValueChange = { config = config.copy(title = it) },
                                label = { Text(LocalizedStrings.get(currentLang, "booklet_title_field")) },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = config.author,
                                onValueChange = { config = config.copy(author = it) },
                                label = { Text(LocalizedStrings.get(currentLang, "booklet_author")) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            var charExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = charExpanded,
                                onExpandedChange = { charExpanded = it },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = when(config.character) {
                                        BookletByCharacter.NONE -> LocalizedStrings.get(currentLang, "booklet_char_none")
                                        BookletByCharacter.BOY -> LocalizedStrings.get(currentLang, "booklet_char_boy")
                                        BookletByCharacter.GIRL -> LocalizedStrings.get(currentLang, "booklet_char_girl")
                                    }, onValueChange = {}, readOnly = true,
                                    label = { Text(LocalizedStrings.get(currentLang, "booklet_char")) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = charExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth().fillMaxHeight()
                                )
                                ExposedDropdownMenu(expanded = charExpanded, onDismissRequest = { charExpanded = false }) {
                                    listOf(
                                        BookletByCharacter.NONE to LocalizedStrings.get(currentLang, "booklet_char_none"),
                                        BookletByCharacter.BOY to LocalizedStrings.get(currentLang, "booklet_char_boy"),
                                        BookletByCharacter.GIRL to LocalizedStrings.get(currentLang, "booklet_char_girl")
                                    ).forEach { (c, name) ->
                                        DropdownMenuItem(text = { Text(name) }, onClick = { config = config.copy(character = c); charExpanded = false })
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = { coverPicker.launch("image/*") },
                                shape = RoundedCornerShape(0.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                Text(
                                    LocalizedStrings.get(currentLang, "booklet_custom_image"),
                                    maxLines = 1,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        if (config.customCoverImage != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(LocalizedStrings.get(currentLang, "booklet_image_loaded"), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                TextButton(onClick = { config = config.copy(customCoverImage = null) }) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(LocalizedStrings.get(currentLang, "booklet_remove"))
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
                        Text(LocalizedStrings.get(currentLang, "booklet_ruling"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.ruling == BookletByRuling.LINE_8MM, onClick = { config = config.copy(ruling = BookletByRuling.LINE_8MM) }, label = { Text(LocalizedStrings.get(currentLang, "booklet_ruling_8")) })
                            FilterChip(selected = config.ruling == BookletByRuling.WIDE_10MM, onClick = { config = config.copy(ruling = BookletByRuling.WIDE_10MM) }, label = { Text(LocalizedStrings.get(currentLang, "booklet_ruling_10")) })
                            FilterChip(selected = config.ruling == BookletByRuling.GRID_5MM, onClick = { config = config.copy(ruling = BookletByRuling.GRID_5MM) }, label = { Text(LocalizedStrings.get(currentLang, "booklet_ruling_5")) })
                            FilterChip(selected = config.ruling == BookletByRuling.NONE, onClick = { config = config.copy(ruling = BookletByRuling.NONE) }, label = { Text(LocalizedStrings.get(currentLang, "booklet_ruling_none")) })
                        }

                        Text(LocalizedStrings.get(currentLang, "booklet_title_font"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.titleFont == BookletByFont.SYSTEM, onClick = { config = config.copy(titleFont = BookletByFont.SYSTEM) }, label = { Text(LocalizedStrings.get(currentLang, "booklet_font_system")) })
                            FilterChip(selected = config.titleFont == BookletByFont.CAVEAT, onClick = { config = config.copy(titleFont = BookletByFont.CAVEAT) }, label = { Text(LocalizedStrings.get(currentLang, "booklet_font_hand")) })
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showDrawing, onCheckedChange = { config = config.copy(showDrawing = it) })
                            Column {
                                Text(LocalizedStrings.get(currentLang, "booklet_drawing"), fontWeight = FontWeight.Bold)
                                Text(LocalizedStrings.get(currentLang, "booklet_drawing_sub"), fontSize = 12.sp)
                            }
                        }

                        if (config.showDrawing) {
                            OutlinedTextField(
                                value = config.drawingOffPages,
                                onValueChange = { config = config.copy(drawingOffPages = it) },
                                label = { Text(LocalizedStrings.get(currentLang, "booklet_drawing_off")) },
                                placeholder = { Text("3, 5") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showFoldLines, onCheckedChange = { config = config.copy(showFoldLines = it) })
                            Column {
                                Text(LocalizedStrings.get(currentLang, "booklet_fold"), fontWeight = FontWeight.Bold)
                                Text(LocalizedStrings.get(currentLang, "booklet_fold_sub"), fontSize = 12.sp)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.isBlackAndWhite, onCheckedChange = { config = config.copy(isBlackAndWhite = it) })
                            Column {
                                Text(LocalizedStrings.get(currentLang, "booklet_bw"), fontWeight = FontWeight.Bold)
                                Text(LocalizedStrings.get(currentLang, "booklet_bw_sub"), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            item {
                var customExpanded by remember { mutableStateOf(false) }
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { customExpanded = !customExpanded }
                        ) {
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                modifier = Modifier.rotate(if (customExpanded) 90f else 0f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(LocalizedStrings.get(currentLang, "booklet_custom"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }
                        if (customExpanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            if (config.type == BookletByType.STORY) {
                                Text(LocalizedStrings.get(currentLang, "booklet_custom_titles"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(LocalizedStrings.get(currentLang, "booklet_custom_titles_sub"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                Spacer(modifier = Modifier.height(8.dp))
                    
                                config.customTitles.forEachIndexed { index, title ->
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        OutlinedTextField(
                                            value = title,
                                            onValueChange = { newTitle ->
                                                val newList = config.customTitles.toMutableList()
                                                newList[index] = newTitle
                                                config = config.copy(customTitles = newList)
                                            },
                                            label = { Text("${LocalizedStrings.get(currentLang, "booklet_title_field")} ${index + 1}") },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        IconButton(onClick = {
                                            val newList = config.customTitles.toMutableList()
                                            newList.removeAt(index)
                                            config = config.copy(customTitles = newList)
                                       }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                    
                                if (config.customTitles.size < 6) {
                                    TextButton(onClick = {
                                        val newList = config.customTitles.toMutableList()
                                        newList.add("")
                                        config = config.copy(customTitles = newList)
                                    }) {
                                        Icon(Icons.Default.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(LocalizedStrings.get(currentLang, "booklet_add_title"))
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                
                            if (config.type == BookletByType.RIDDLES) {
                                Text(LocalizedStrings.get(currentLang, "booklet_custom_riddles"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(LocalizedStrings.get(currentLang, "booklet_custom_riddles_sub"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                Spacer(modifier = Modifier.height(8.dp))
                    
                                config.customRiddles.forEachIndexed { index, riddle ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("${LocalizedStrings.get(currentLang, "booklet_riddle")} ${index + 1}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                IconButton(onClick = {
                                                    val newList = config.customRiddles.toMutableList()
                                                    newList.removeAt(index)
                                                    config = config.copy(customRiddles = newList)
                                                }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                            OutlinedTextField(
                                                value = riddle.first,
                                                onValueChange = { newQuestion ->
                                                    val newList = config.customRiddles.toMutableList()
                                                    newList[index] = newQuestion to newList[index].second
                                                    config = config.copy(customRiddles = newList)
                                                },
                                                label = { Text(LocalizedStrings.get(currentLang, "booklet_question")) },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            OutlinedTextField(
                                                value = riddle.second,
                                                onValueChange = { newAnswer ->
                                                    val newList = config.customRiddles.toMutableList()
                                                    newList[index] = newList[index].first to newAnswer
                                                    config = config.copy(customRiddles = newList)
                                                },
                                                label = { Text(LocalizedStrings.get(currentLang, "booklet_answer")) },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                    
                                if (config.customRiddles.size < 6) {
                                    TextButton(onClick = {
                                        val newList = config.customRiddles.toMutableList()
                                       newList.add("" to "")
                                        config = config.copy(customRiddles = newList)
                                    }) {
                                        Icon(Icons.Default.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(LocalizedStrings.get(currentLang, "booklet_add_riddle"))
                                    }
                                }
                            }
                
                            if (config.type != BookletByType.STORY && config.type != BookletByType.RIDDLES) {
                                Text(LocalizedStrings.get(currentLang, "booklet_custom_hint"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { showFoldInstructions = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.HelpOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_how_to_fold"))
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(LocalizedStrings.get(currentLang, "booklet_preview"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(BookletByPdfDrawer.PAGE_WIDTH / BookletByPdfDrawer.PAGE_HEIGHT)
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

        if (showFoldInstructions) {
            ModalBottomSheet(onDismissRequest = { showFoldInstructions = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text(LocalizedStrings.get(currentLang, "booklet_fold_title"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(LocalizedStrings.get(currentLang, "booklet_fold_1"), style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.booklet_step1),
                        contentDescription = "Шаг 1",
                        modifier = Modifier.fillMaxWidth().height(150.dp).clickable { zoomImageRes = R.drawable.booklet_step1 },
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(LocalizedStrings.get(currentLang, "booklet_fold_2"), style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.booklet_step2),
                        contentDescription = "Шаг 2",
                        modifier = Modifier.fillMaxWidth().height(150.dp).clickable { zoomImageRes = R.drawable.booklet_step2 },
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(LocalizedStrings.get(currentLang, "booklet_fold_3"), style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.booklet_step3),
                        contentDescription = "Шаг 3",
                        modifier = Modifier.fillMaxWidth().height(150.dp).clickable { zoomImageRes = R.drawable.booklet_step3 },
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(LocalizedStrings.get(currentLang, "booklet_fold_4"), style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.booklet_step4),
                        contentDescription = "Шаг 4",
                        modifier = Modifier.fillMaxWidth().height(150.dp).clickable { zoomImageRes = R.drawable.booklet_step4 },
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        LocalizedStrings.get(currentLang, "booklet_fold_tip"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        if (zoomImageRes != null) {
            Dialog(onDismissRequest = { zoomImageRes = null }) {
                Card(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f)) {
                    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                        var scale by remember { mutableFloatStateOf(1f) }
                        var offset by remember { mutableStateOf(Offset.Zero) }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        scale = (scale * zoom).coerceIn(1f, 5f)
                                        if (scale > 1f) {
                                            offset += pan
                                        } else {
                                            offset = Offset.Zero
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = zoomImageRes!!),
                                contentDescription = "Увеличенная инструкция",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer(
                                        scaleX = scale,
                                        scaleY = scale,
                                        translationX = offset.x,
                                        translationY = offset.y
                                    ),
                                contentScale = ContentScale.Fit
                            )
                        }

                        IconButton(
                            onClick = { zoomImageRes = null },
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        ) {
                            Text("✕", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (showInfoSheet) {
            ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text(LocalizedStrings.get(currentLang, "booklet_info_title"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_1"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_2_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_2"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_2_1"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_2_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_2_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_2_4"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_2_5"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_3_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_3"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_3_2"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_3_3"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_4_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_4"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_4"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_5"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_6"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_7"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_8"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_9"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_5_10"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_6_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_6"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_6_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_6_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_6_4"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_6_5"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_7_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_7"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_8_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_8"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_9_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_9"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_9_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_9_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_9_4"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_9_5"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_10_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(LocalizedStrings.get(currentLang, "booklet_info_10"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_10_2"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_10_3"), style = MaterialTheme.typography.bodySmall)
                    Text(LocalizedStrings.get(currentLang, "booklet_info_10_4"), style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
