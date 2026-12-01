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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Словесные игры: истории с пропусками",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Есть игра, в которую можно играть с ребёнком, который ещё не читает и не пишет, — и смеяться будут все. Взрослый спрашивает слова: «назови животное», «назови цвет», «назови самое смешное слово». Ребёнок отвечает наугад, не зная, куда эти слова попадут. А потом слова вставляются в готовую историю и она читается вслух — получается чепуха, от которой хохочет вся семья. Листы печатаются на обычном принтере A4.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Почему это работает даже с малышами",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Обычные задания требуют от ребёнка усилия: сосчитай, прочитай, обведи. Здесь усилия нет — есть только называние слов, а это дошкольник умеет с трёх лет. Зато польза остаётся:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Словарный запас — ребёнок вспоминает слова по категориям: животные, еда, цвета", style = MaterialTheme.typography.bodySmall)
                    Text("• Связная речь — историю потом хочется пересказать своими словами", style = MaterialTheme.typography.bodySmall)
                    Text("• Чувство языка — слышно, когда фраза звучит нелепо, и это смешно", style = MaterialTheme.typography.bodySmall)
                    Text("• Внимание к смыслу — ребёнок ловит, что история изменилась из-за его слова", style = MaterialTheme.typography.bodySmall)
                    Text("• Общение — играть в одиночку нельзя, нужен хотя бы один собеседник", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как играть",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Нажмите «Сохранить в PDF» и распечатайте лист: сверху вопросы, снизу текст истории", style = MaterialTheme.typography.bodySmall)
                    Text("2. Закройте нижнюю половину листа ладонью или загните", style = MaterialTheme.typography.bodySmall)
                    Text("3. Спросите слова по порядку и запишите их в строчки", style = MaterialTheme.typography.bodySmall)
                    Text("4. Впишите слова в пропуски и прочитайте историю вслух — с выражением", style = MaterialTheme.typography.bodySmall)
                    Text("5. Внизу листа есть рамка: пусть ребёнок нарисует самый смешной момент", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главное правило: не показывайте текст заранее. Как только ребёнок видит, куда попадёт слово, он начинает подбирать «правильное» — и вся игра пропадает.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Двадцать историй в четырёх темах",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Сказка наизнанку — репка, колобок, теремок, три поросёнка, курочка Ряба: знакомые сюжеты, где всё пошло не так", style = MaterialTheme.typography.bodySmall)
                    Text("• Про меня — герой сам ребёнок: утро, день рождения, поход в садик, уборка, прогулка", style = MaterialTheme.typography.bodySmall)
                    Text("• Приключения — космос, пираты, динозавры, подводный мир, ночь в лесу", style = MaterialTheme.typography.bodySmall)
                    Text("• Животные и зоопарк — звери, которые ведут себя очень странно", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Тему и количество листов выбирайте в блоке «Тема и количество». Кнопка «Другие» перемешивает набор — каждый раз выходит свежая пачка историй, так что занятия не превращаются в зубрёжку одних и тех же сюжетов.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Два режима: кто вписывает слова",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "«Взрослый». Обычные строки и короткие подсказки: «предмет», «занятие», «какой?». Ребёнку остаётся только придумывать и слушать — так играют с 4 лет.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "«Ребёнок сам». Строки крупнее под детский почерк, а подсказки простыми словами: вместо «предмет» — «любая вещь», вместо «какой?» — «какой он: большой, мокрый, колючий». Подходит тем, кто уже пишет печатными буквами.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Свои истории",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В блоке «Свои истории» нажмите «Новая» и придумайте сюжет сами: заголовок, вопросы по одному на строку и текст с пропусками вида {1}, {2}. Приложение подскажет, если число вопросов и пропусков не сходится. Свои истории можно редактировать, удалять и подмешивать к готовым — включите галочку «Добавлять свои к готовым». Так в лист попадают имена ваших детей, любимые игрушки или слова из текущего урока.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Для какого возраста",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 4–5 лет. Слова называет ребёнок, пишет и читает взрослый. Берите тему «Животные» — звери, которые делают глупости, смешат безотказно.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• 6–7 лет. Ребёнок начинает ловить, почему получилось смешно: слово не подходит по смыслу. Это первый опыт языковой игры, из которого потом вырастает чувство юмора в речи.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• 8 лет и старше. Включайте режим «Ребёнок сам» — заодно тренируется письмо, но незаметно, потому что цель другая.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Когда пригодится",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• В дороге — в поезде, в машине, в очереди: нужен только лист и карандаш", style = MaterialTheme.typography.bodySmall)
                    Text("• На детском празднике — играть можно компанией, слова называют по очереди", style = MaterialTheme.typography.bodySmall)
                    Text("• Дома вечером, когда хочется занять ребёнка без экрана", style = MaterialTheme.typography.bodySmall)
                    Text("• У бабушки — история получится общая, а это лучший повод посмеяться вместе", style = MaterialTheme.typography.bodySmall)
                    Text("• В саду и в начальной школе — как речевая разминка на 10 минут", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Играть можно прямо в приложении",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Нажмите «Играть» — приложение само спросит слова по одному, а текст истории будет скрыт до конца. Как только последнее слово названо, история появится целиком: читайте вслух или распечатайте тот же сюжет кнопкой «Сохранить в PDF».",
                        style = MaterialTheme.typography.bodyMedium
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
