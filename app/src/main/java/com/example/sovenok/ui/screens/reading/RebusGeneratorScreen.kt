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
import com.example.sovenok.data.RebusConfig
import com.example.sovenok.data.RebusData
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.RebusPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RebusGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (List<String>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(RebusConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    
    LaunchedEffect(config.iconPack) {
        RebusData.currentPack = config.iconPack
        if (config.iconPack == 5) {
            RebusData.randomSeed = System.currentTimeMillis()
        }
    }
    
    LaunchedEffect(config) {
        delay(300)
        previewPages = RebusPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })
    val words = RebusData.getParsedWords(config.wordsInput)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ребус из своего слова") },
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
                        val result = PdfExporter.exportRebus(context, config)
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
            // БЛОК: Заголовок листа
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Заголовок листа", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = config.title,
                            onValueChange = { config = config.copy(title = it) },
                            label = { Text("Заголовок листа") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // БЛОК: Слова
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Слова или короткие фразы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = config.wordsInput,
                            onValueChange = { config = config.copy(wordsInput = it) },
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            placeholder = { Text("ШКОЛА\nДРУЖБА") }
                        )
                        Text("Слов: ${words.size}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // БЛОК: Компоновка страницы
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Компоновка страницы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        var layoutExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = layoutExpanded, onExpandedChange = { layoutExpanded = it }) {
                            OutlinedTextField(
                                value = when (config.cardsPerRow) {
                                    6 -> "6 в ряд — компактно"
                                    5 -> "5 в ряд — просторнее"
                                    4 -> "4 в ряд — крупные"
                                    else -> "6 в ряд"
                                },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Картинок в ряду") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = layoutExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = layoutExpanded, onDismissRequest = { layoutExpanded = false }) {
                                listOf(
                                    6 to "6 в ряд — компактно",
                                    5 to "5 в ряд — просторнее",
                                    4 to "4 в ряд — крупные"
                                ).forEach { (num, text) ->
                                    DropdownMenuItem(
                                        text = { Text(text) },
                                        onClick = { config = config.copy(cardsPerRow = num); layoutExpanded = false }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Слов на лист", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.wordsPerPage == 0, onClick = { config = config.copy(wordsPerPage = 0) }, label = { Text("Авто") })
                            FilterChip(selected = config.wordsPerPage == 1, onClick = { config = config.copy(wordsPerPage = 1) }, label = { Text("По одному") })
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (config.wordsPerPage == 1)
                                "Каждое слово на отдельном листе — с полным оформлением (чип, подзаголовок, сноска)."
                            else
                                "Слова автоматически раскладываются по листам: сколько влезает — на одном, остальное на следующем.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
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
                                value = when (config.iconPack) {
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
                        if (config.iconPack == 5) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { 
                                    RebusData.randomSeed = System.currentTimeMillis()
                                    previewPages = RebusPdfDrawer.generatePreview(config, context) 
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

            // БЛОК: Параметры печати
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Параметры печати", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showHints, onCheckedChange = { config = config.copy(showHints = it) })
                            Text("Подписать названия картинок", fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.addAnswers, onCheckedChange = { config = config.copy(addAnswers = it) })
                            Text("Добавить листы ответов", fontSize = 14.sp)
                        }
                    }
                }
            }

            // КНОПКА: Решать на экране
            item {
                if (words.isNotEmpty()) {
                    Button(
                        onClick = { onPlayInteractive(words) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Решать на экране")
                    }
                }
            }

            // БЛОК: Предпросмотр
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Предпросмотр (4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            if (previewPages.size > 1) {
                                Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                        }
                        Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))
                        if (previewPages.isNotEmpty()) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxWidth().aspectRatio(RebusPdfDrawer.PAGE_WIDTH / RebusPdfDrawer.PAGE_HEIGHT)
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
                    Text(
                        "Ребус из своего слова",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Введите имя, тему урока или короткую фразу — и получите ребус из своего слова на листе A4. Каждая картинка обозначает первую букву своего названия, а последовательность букв складывается в ответ. Готовый лист можно сохранить в PDF и распечатать на обычном принтере.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как устроены ребусы по первым буквам",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Это отдельный вид ребуса с понятным правилом: назвать предмет и записать первую букву. Например, кот, облако и торт дают К, О, Т — слово «КОТ». На листе картинки пронумерованы, под каждой есть клетка для буквы, а ниже — место для ответа. Порядок чтения всегда задаётся номерами. Запятые, перестановки внутри названия и арифметические действия здесь не используются.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Предметные картинки помогают обсуждать названия, замечать начало слова и соединять буквы в короткую запись. При этом важна точность: изображение можно назвать несколькими словами, поэтому взрослый сверяется с подсказками. На листе ответов всегда напечатаны название предмета, нужная буква и полное слово.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Какие слова можно зашифровать",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Добавьте от одного до нескольких слов или коротких словосочетаний, каждое на новой строке. В строке допускается до 18 русских букв без учёта пробелов. Для длинной темы выберите короткое ключевое слово: вместо названия всего урока — «ВЕСНА», «ШКОЛА», «ДРУЖБА». Знаки препинания, цифры и латинские буквы не принимаются. Пробелы в ответе сохраняются.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Буква Ё остаётся Ё: «ёжик» даёт именно её, не Е. Для Й, Ы, Ь и Ъ используются готовые буквенные карточки — мы не подменяем эти буквы неточным названием картинки. Ребёнок просто переписывает данный знак в клетку. Такой способ позволяет составить «МЫШЬ», «ЙОД» или «СЪЁМКА», не придумывая несуществующих предметов и не искажая написание.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как пользоваться приложением",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Впишите слова по одному на строке и при желании измените заголовок задания.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Выберите расположение: шесть, пять или четыре картинки в ряду.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Укажите, сколько ребусов печатать на листе — 1, 2 или 4. Для первого знакомства лучше 1 на лист.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Решите, нужны ли подписи названий картинок. Для первого раза оставьте галочку включённой.", style = MaterialTheme.typography.bodySmall)
                    Text("5. Отметьте листы ответов и, если нужно, чёрно-белую печать.", style = MaterialTheme.typography.bodySmall)
                    Text("6. Нажмите «Сохранить в PDF» — ответы добавятся отдельными страницами после всех заданий.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Короткие слова получают просторные клетки. Для строки из 13–18 букв включается компактное оформление, чтобы весь ребус поместился на лист. Подписи не меняют правило: берётся первая буква полного названия. Варианты расположения меняют сетку, а не написание ответа. Если ученик назвал шар «шариком», буква останется той же; если кота назвал «кошкой», это тоже К.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Для какого возраста и занятия",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 5–6 лет, только знакомится с буквами: берите три-четыре картинки и читайте названия вместе.", style = MaterialTheme.typography.bodySmall)
                    Text("• 6–7 лет: можно предложить самостоятельно вписать буквы и прочитать слово.", style = MaterialTheme.typography.bodySmall)
                    Text("• Начальная школа: ребус подходит для открытия темы урока, короткой разминки, имени героя или слова для обсуждения.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Возраст здесь ориентир: важнее, умеет ли ребёнок узнавать нужные буквы.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Советы взрослым",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Не превращайте загадку в проверку скорости. Дайте назвать предметы вслух.", style = MaterialTheme.typography.bodySmall)
                    Text("• При необходимости откройте одну подпись — это не подсказка, а обучение.", style = MaterialTheme.typography.bodySmall)
                    Text("• После решения спросите, как ребёнок догадался.", style = MaterialTheme.typography.bodySmall)
                    Text("• Для следующей попытки достаточно одного нового слова.", style = MaterialTheme.typography.bodySmall)
                    Text("• Взрослый предварительно решает ребус сам: так он увидит, нужна ли поясняющая подпись конкретной картинки.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
