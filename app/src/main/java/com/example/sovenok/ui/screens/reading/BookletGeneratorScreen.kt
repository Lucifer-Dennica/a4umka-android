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
import androidx.compose.ui.unit.IntrinsicSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextAlign
import com.example.sovenok.R
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.BookletPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookletGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var config by remember { mutableStateOf(BookletConfig()) }
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingCoverUri by remember { mutableStateOf<Uri?>(null) }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val name = "cover_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, name)
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            config = config.copy(customCoverImage = name, character = BookletCharacter.NONE)
        }
    }
    var showInfoSheet by remember { mutableStateOf(false) }
    var showFoldInstructions by remember { mutableStateOf(false) }
    var zoomImageRes by remember { mutableStateOf<Int?>(null) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = BookletPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Книжка-малышка") },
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
                        val result = PdfExporter.exportBooklet(context, config)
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
            // БЛОК: Что внутри
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Что внутри", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                BookletType.STORY to "Своя сказка",
                                BookletType.ABOUT_ME to "Про меня",
                                BookletType.FAMILY to "Моя семья",
                                BookletType.GRANDMA to "Бабушке",
                                BookletType.GRANDPA to "Дедушке",
                                BookletType.FRIENDS to "Друзья",
                                BookletType.DREAMS to "Мечты",
                                BookletType.RIDDLES to "Загадки",
                                BookletType.BLANK to "Чистая"
                            ).forEach { (type, name) ->
                                FilterChip(
                                    selected = config.type == type,
                                    onClick = {
                                        val currentDefault = BookletData.defaultTitles[config.type]
                                        val newDefault = BookletData.defaultTitles[type]
                                        val newTitle = if (config.title == currentDefault || config.title == "Моя сказка") {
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
                        if (config.type == BookletType.RIDDLES) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = {
                                config = config.copy(riddleSeed = config.riddleSeed + 1)
                            }) {
                                Text("🎲  Новые загадки")
                            }
                        }
                    }
                }
            }

            // БЛОК: Обложка
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Обложка", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = config.title,
                                onValueChange = { config = config.copy(title = it) },
                                label = { Text("Название") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = config.author,
                                onValueChange = { config = config.copy(author = it) },
                                label = { Text("Автор") },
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
                                        BookletCharacter.NONE -> "Без героя"
                                        BookletCharacter.BOY -> "Мальчик"
                                        BookletCharacter.GIRL -> "Девочка"
                                    }, onValueChange = {}, readOnly = true,
                                    label = { Text("Герой") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = charExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth().fillMaxHeight()
                                )
                                ExposedDropdownMenu(expanded = charExpanded, onDismissRequest = { charExpanded = false }) {
                                    listOf(
                                        BookletCharacter.NONE to "Без героя",
                                        BookletCharacter.BOY to "Мальчик",
                                        BookletCharacter.GIRL to "Девочка"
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
                                    "Своя картинка",
                                    maxLines = 1,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        if (config.customCoverImage != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Картинка загружена", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                TextButton(onClick = { config = config.copy(customCoverImage = null) }) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Убрать")
                                }
                            }
                        }
                    }
                }
            }

            // БЛОК: Разлиновка и опции
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Разлиновка страниц", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.ruling == BookletRuling.LINE_8MM, onClick = { config = config.copy(ruling = BookletRuling.LINE_8MM) }, label = { Text("Линия 8 мм") })
                            FilterChip(selected = config.ruling == BookletRuling.WIDE_10MM, onClick = { config = config.copy(ruling = BookletRuling.WIDE_10MM) }, label = { Text("Широкая 10 мм") })
                            FilterChip(selected = config.ruling == BookletRuling.GRID_5MM, onClick = { config = config.copy(ruling = BookletRuling.GRID_5MM) }, label = { Text("Клетка 5 мм") })
                            FilterChip(selected = config.ruling == BookletRuling.NONE, onClick = { config = config.copy(ruling = BookletRuling.NONE) }, label = { Text("Без линий") })
                        }

                        Text("Шрифт заголовков", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.titleFont == BookletFont.SYSTEM, onClick = { config = config.copy(titleFont = BookletFont.SYSTEM) }, label = { Text("Обычный") })
                            FilterChip(selected = config.titleFont == BookletFont.CAVEAT, onClick = { config = config.copy(titleFont = BookletFont.CAVEAT) }, label = { Text("Рукописный") })
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showDrawing, onCheckedChange = { config = config.copy(showDrawing = it) })
                            Column {
                                Text("Место для рисунка", fontWeight = FontWeight.Bold)
                                Text("Если выключить — строки займут весь лист", fontSize = 12.sp)
                            }
                        }

                        if (config.showDrawing) {
                            OutlinedTextField(
                                value = config.drawingOffPages,
                                onValueChange = { config = config.copy(drawingOffPages = it) },
                                label = { Text("Номера страниц без рисунка") },
                                placeholder = { Text("например: 3, 5") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showFoldLines, onCheckedChange = { config = config.copy(showFoldLines = it) })
                            Column {
                                Text("Линии сгиба и надреза", fontWeight = FontWeight.Bold)
                                Text("Подсказывают, где складывать и резать", fontSize = 12.sp)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.isBlackAndWhite, onCheckedChange = { config = config.copy(isBlackAndWhite = it) })
                            Column {
                                Text("Чёрно-белый режим", fontWeight = FontWeight.Bold)
                                Text("Экономит картридж", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // БЛОК: Свои настройки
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
                            Text("Свои настройки", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }
                        if (customExpanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Свои заголовки (для темы "Своя сказка")
                            if (config.type == BookletType.STORY) {
                                Text("Свои заголовки страниц", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Добавьте до 6 заголовков для страниц вашей сказки", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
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
                                            label = { Text("Заголовок ${index + 1}") },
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
                                        Text("Добавить заголовок")
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                
                            // Свои загадки (для темы "Загадки")
                            if (config.type == BookletType.RIDDLES) {
                                Text("Свои загадки", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Добавьте до 6 загадок с ответами", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                Spacer(modifier = Modifier.height(8.dp))
                    
                                config.customRiddles.forEachIndexed { index, riddle ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("Загадка ${index + 1}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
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
                                                label = { Text("Вопрос") },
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
                                                label = { Text("Ответ") },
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
                                        Text("Добавить загадку")
                                    }
                                }
                            }
                
                            if (config.type != BookletType.STORY && config.type != BookletType.RIDDLES) {
                                Text("Свои настройки доступны для тем «Своя сказка» и «Загадки»", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }

            // КНОПКА ИНСТРУКЦИИ
            item {
                OutlinedButton(
                    onClick = { showFoldInstructions = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.HelpOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Как сложить книжку?")
                }
            }

            // ПРЕДПРОСМОТР
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр листа A4 (альбомный, 4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(BookletPdfDrawer.PAGE_WIDTH / BookletPdfDrawer.PAGE_HEIGHT)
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
                    Text("Как сложить книжку", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("1. Отрежьте нижнюю полоску с инструкцией.", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.booklet_step1),
                        contentDescription = "Шаг 1",
                        modifier = Modifier.fillMaxWidth().height(150.dp).clickable { zoomImageRes = R.drawable.booklet_step1 },
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("2. Сложите лист пополам поперёк, потом ещё пополам и ещё раз — выйдет восемь клеток.", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.booklet_step2),
                        contentDescription = "Шаг 2",
                        modifier = Modifier.fillMaxWidth().height(150.dp).clickable { zoomImageRes = R.drawable.booklet_step2 },
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("3. Разверните до первого сгиба и надрежьте по жирной линии в середине.", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.booklet_step3),
                        contentDescription = "Шаг 3",
                        modifier = Modifier.fillMaxWidth().height(150.dp).clickable { zoomImageRes = R.drawable.booklet_step3 },
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("4. Разверните лист, сложите вдоль и сдвиньте края друг к другу — надрез раскроется. Сложите книжку и прогладьте сгибы.", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Image(
                        painter = painterResource(id = R.drawable.booklet_step4),
                        contentDescription = "Шаг 4",
                        modifier = Modifier.fillMaxWidth().height(150.dp).clickable { zoomImageRes = R.drawable.booklet_step4 },
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Совет: страницы нижнего ряда напечатаны перевёрнутыми — так и задумано! После складывания они встанут правильной стороной.",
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
                    Text("Книжка-малышка своими руками", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Приложение собирает лист A4, который складывается в книжку на восемь страниц — без клея, скотча и степлера. Нужны только принтер и ножницы: сделать сгибы по разметке, надрезать по отмеченной линии, сложить ещё раз — и в руках настоящая маленькая книжка с обложкой, страницами и словом «Конец» в конце. Всё бесплатно и без регистрации.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Зачем делать книжку с ребёнком", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Книжка-малышка — задание, которое часто приносят из детского сада, но польза у него шире, чем «сделать поделку». Ребёнок впервые оказывается по другую сторону книги: он не читатель, а автор. Историю надо придумать, разложить по страницам и довести до конца — это самая честная тренировка связной речи, которую можно устроить дома.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• связная речь: придумать историю и уложить её в шесть страниц", style = MaterialTheme.typography.bodySmall)
                    Text("• мелкая моторика — складывание по сгибу и работа ножницами", style = MaterialTheme.typography.bodySmall)
                    Text("• понимание, как устроена книга: обложка, страницы, порядок, конец", style = MaterialTheme.typography.bodySmall)
                    Text("• рисование по замыслу, а не по образцу", style = MaterialTheme.typography.bodySmall)
                    Text("• письмо: подписать страницу своими словами — законный повод писать", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("5 лет. Книжка с рисунками: ребёнок рисует, взрослый записывает под диктовку. Складывает лист тоже взрослый — сгибы получаются аккуратнее.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("6 лет. «Книжка про меня»: на каждой странице подсказка — «Меня зовут», «Моя семья», «Мой день». Отвечать на такие вопросы можно сразу, не задумываясь.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("7 лет и старше. Своя сказка от начала до конца и книжка с загадками — её приятно давать разгадывать другим: загадка на странице, отгадка на следующей.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как пользоваться приложением", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Выберите, что внутри, впишите название и имя автора, задайте разлиновку — лист внизу страницы перерисовывается сразу. Нажмите «Сохранить в PDF» и печатайте альбомно, масштаб 100%, без «вписать в страницу».", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что можно настроить", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Своя сказка — рамка под рисунок и строки для текста на каждой странице", style = MaterialTheme.typography.bodySmall)
                    Text("• Книжка про меня — шесть подсказок, по одной на страницу", style = MaterialTheme.typography.bodySmall)
                    Text("• Моя семья — страницы с подсказками про близких и любимые занятия", style = MaterialTheme.typography.bodySmall)
                    Text("• Подарок бабушке — рисунки, воспоминания и пожелания для бабушки", style = MaterialTheme.typography.bodySmall)
                    Text("• Подарок дедушке — то же самое для дедушки", style = MaterialTheme.typography.bodySmall)
                    Text("• Мои друзья и Мои мечты — дополнительные темы с подсказками", style = MaterialTheme.typography.bodySmall)
                    Text("• Загадки — готовый банк загадок, отгадка печатается на последней странице; номер начала можно сдвинуть и получить другую книжку", style = MaterialTheme.typography.bodySmall)
                    Text("• Чистая — только рамки и строки, без подписей", style = MaterialTheme.typography.bodySmall)
                    Text("• разлиновка: линия 8 мм, широкая 10 мм, клетка 5 мм или совсем без линий", style = MaterialTheme.typography.bodySmall)
                    Text("• чёрно-белый режим и линии сгиба с надрезом — их можно выключить", style = MaterialTheme.typography.bodySmall)
                    Text("• место для рисунка — можно выключить или указать номера страниц без рисунка", style = MaterialTheme.typography.bodySmall)
                    Text("• шрифт заголовков — обычный или рукописный", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как сложить", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Отрежьте нижнюю полоску с инструкцией.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Сложите лист пополам поперёк, потом ещё пополам и ещё раз — выйдет восемь клеток.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Разверните до первого сгиба и надрежьте по жирной линии в середине.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Разверните лист, сложите вдоль и сдвиньте края друг к другу — надрез раскроется.", style = MaterialTheme.typography.bodySmall)
                    Text("5. Сложите книжку и прогладьте сгибы: страницы встанут по порядку сами.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Какой навык развивает", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Главное здесь — доведение замысла до конца. Придумать начало легко, а вот дотянуть историю до восьмой страницы, где написано «Конец», уже работа. Заодно ребёнок на собственных руках понимает, почему в книге страницы идут по порядку: половина страниц на листе напечатана вверх ногами, и только после правильной сборки всё встаёт на места.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Книжка-малышка закрывает сразу три школьных умения: рассказать связную историю, написать её печатными буквами и аккуратно поработать руками. Готовая книжка — хороший аргумент и для самого ребёнка: он видит результат, который можно показать и подарить.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• первую книжку сложите сами, пока ребёнок смотрит, — дальше он справится", style = MaterialTheme.typography.bodySmall)
                    Text("• не исправляйте орфографию в его книжке: она авторская", style = MaterialTheme.typography.bodySmall)
                    Text("• печатайте на обычной бумаге — плотная плохо держит тройной сгиб", style = MaterialTheme.typography.bodySmall)
                    Text("• делайте серию: «книжка про лето», «книжка про кота» — их приятно складывать в стопку", style = MaterialTheme.typography.bodySmall)
                    Text("• если книжка делается в сад, впишите имя автора на обложке сразу", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где пригодится", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• задание из детского сада — сделать книжку-малышку", style = MaterialTheme.typography.bodySmall)
                    Text("• подарок бабушке или дедушке: книжка про них", style = MaterialTheme.typography.bodySmall)
                    Text("• в дорогу — сложить и заполнить в поезде", style = MaterialTheme.typography.bodySmall)
                    Text("• как читательский отчёт: пересказать прочитанное своей книжкой", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
