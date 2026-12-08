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
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.CrosswordMode
import com.example.sovenok.data.CustomCrosswordConfig
import com.example.sovenok.data.CustomCrosswordData
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.CustomCrosswordPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomCrosswordGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (CustomCrosswordConfig) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(CustomCrosswordConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var themeExpanded by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }

    val pairs = remember(config.wordsInput) { CustomCrosswordData.parseInput(config.wordsInput) }
    val grid = remember(config.seed, pairs) { CustomCrosswordData.generateGrid(pairs, config.seed) }
    val failedWords = grid.failedWords

    LaunchedEffect(config) {
        delay(300)
        previewPages = CustomCrosswordPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Кроссворд из своих слов") },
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
                        val result = PdfExporter.exportCustomCrossword(context, config)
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
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Тип кроссворда", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val newTitle = if (config.title == "Мой сканворд") "Мой кроссворд" else config.title
                                    config = config.copy(mode = CrosswordMode.STANDARD, title = newTitle)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (config.mode == CrosswordMode.STANDARD) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (config.mode == CrosswordMode.STANDARD) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) { Text("Кроссворд") }

                            Button(
                                onClick = {
                                    val newTitle = if (config.title == "Мой кроссворд") "Мой сканворд" else config.title
                                    config = config.copy(mode = CrosswordMode.SCANWORD, title = newTitle)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (config.mode == CrosswordMode.SCANWORD) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (config.mode == CrosswordMode.SCANWORD) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) { Text("Сканворд") }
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
                        Text("Заголовок листа", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = config.title,
                            onValueChange = { config = config.copy(title = it) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Слова и вопросы (СЛОВО — Вопрос)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = config.wordsInput,
                            onValueChange = { config = config.copy(wordsInput = it) },
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            placeholder = { Text("ЛИСА — Рыжая плутовка\nКОСМОС — Где летают ракеты") }
                        )

                        if (failedWords.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "⚠️ Не удалось вставить слова (нет общих букв): ${failedWords.joinToString(", ")}",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        ExposedDropdownMenuBox(expanded = themeExpanded, onExpandedChange = { themeExpanded = it }) {
                            OutlinedTextField(
                                value = "Взять готовую тему (10+ слов)...",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = themeExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            // Ограничиваем высоту меню, чтобы оно было скроллируемым
                            ExposedDropdownMenu(
                                expanded = themeExpanded,
                                onDismissRequest = { themeExpanded = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                CustomCrosswordData.themes.forEach { (name, text) ->
                                    DropdownMenuItem(
                                        text = { Text(name) },
                                        onClick = {
                                            config = config.copy(wordsInput = text)
                                            themeExpanded = false
                                        }
                                    )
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
                        Text("Опции", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showAnswers, onCheckedChange = { config = config.copy(showAnswers = it) })
                            Text("Добавить лист с ответами")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { config = config.copy(seed = System.currentTimeMillis()) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Shuffle, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Перемешать сетку")
                            }
                            Button(
                                onClick = { onPlayInteractive(config) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                enabled = pairs.isNotEmpty()
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Решать на телефоне")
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Предпросмотр (4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                            if (previewPages.size > 1) {
                                Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                        }
                        Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(CustomCrosswordPdfDrawer.PAGE_WIDTH / CustomCrosswordPdfDrawer.PAGE_HEIGHT)
                    ) { page ->
                        if (page < previewPages.size) {
                            ZoomableImage(
                                bitmap = previewPages[page],
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                } else {
                    Text("Введите слова и вопросы, чтобы увидеть предпросмотр", color = MaterialTheme.colorScheme.error)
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
                    Text("Кроссворд из своих слов", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Здесь можно составить кроссворд из своих слов и сразу сохранить его на A4. Вы вписываете слова и вопросы к ним, а приложение само подбирает пересечения, укладывает сетку, расставляет номера и печатает второй лист с ответом. Есть и второй режим — сканворд, где вопрос стоит прямо в клетке перед началом слова, а стрелка показывает, куда писать ответ.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Обычный кроссворд из книжки составлен под кого-то другого. Здесь наоборот: слова ваши, поэтому лист получается точно под ваше занятие — словарные слова на неделю, тема урока, имена гостей на дне рождения. Всё считается прямо в приложении: слова и вопросы никуда не отправляются.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Чем это отличается от кроссворда по картинкам", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В кроссворде по картинкам вместо вопросов нарисованы эмодзи: 🐱 — впиши КОТ. Читать там ничего не нужно, поэтому он подходит дошкольнику, который только знакомится с буквами. Кроссворд из своих слов — следующая ступенька: ребёнок сначала читает вопрос, потом вспоминает слово, потом вписывает его по буквам. Это уже полноценное чтение с пониманием, и слова задаёте вы, а не программа.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Зачем составлять кроссворд самому", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Когда слова свои, задание перестаёт быть просто головоломкой и начинает работать на конкретную цель. Ребёнок несколько раз прочитывает и по буквам записывает именно те слова, которые нужно закрепить:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text("• словарные слова — те, что задали на неделю, вместо переписывания в столбик;", style = MaterialTheme.typography.bodySmall)
                    Text("• тема занятия — животные, космос, профессии, времена года, посуда;", style = MaterialTheme.typography.bodySmall)
                    Text("• повторение перед проверочной — термины, которые нужно освежить;", style = MaterialTheme.typography.bodySmall)
                    Text("• имена — гостей на празднике, героев прочитанной книги, членов семьи;", style = MaterialTheme.typography.bodySmall)
                    Text("• своя игра на празднике — кроссворд с вопросами про именинника;", style = MaterialTheme.typography.bodySmall)
                    Text("• занятие в дорогу — распечатали заранее, достали в поезде.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста подходит", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 5 лет. Пока рано брать текстовые вопросы. Оставьте слова без вопросов — получится задание по картинкам. А лучше начните с кроссворда по картинкам, он сделан именно под этот возраст.", style = MaterialTheme.typography.bodySmall)
                    Text("• 6 лет. Берите 5–7 коротких слов и очень простые вопросы в три-четыре слова: «Даёт молоко», «Ухает ночью». Читать длинное определение шестилетке тяжело.", style = MaterialTheme.typography.bodySmall)
                    Text("• 7 лет и старше. 8–12 слов, вопросы посложнее, можно включить сканворд. Школьнику подойдёт вариант со словарными словами.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как пользоваться", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Впишите слова и вопросы — по одной паре на строку, через тире: ЛИСА — Рыжая плутовка из сказок. Вместо тире годятся дефис и двоеточие. Под полем сразу видно, что с парами не так: слово короче трёх букв, латиница вместо кириллицы.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Если не хочется придумывать всё с нуля, возьмите готовую тему из выпадающего списка — их десять: Животные, Школа, Еда, Транспорт, Космос, Сказки, Природа, Спорт, Профессии, Новый год. Тема загружается прямо в поле ввода, поэтому её можно править под себя.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что можно настроить", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• режим — кроссворд с вопросами списком или сканворд с вопросами в клетках;", style = MaterialTheme.typography.bodySmall)
                    Text("• заголовок листа — своё название вместо слова «Кроссворд»;", style = MaterialTheme.typography.bodySmall)
                    Text("• «Перемешать сетку» — те же слова, другое расположение;", style = MaterialTheme.typography.bodySmall)
                    Text("• лист с ответами — печатается второй страницей;", style = MaterialTheme.typography.bodySmall)
                    Text("• «Решать на телефоне» — интерактивный режим, где буквы вписываются прямо в сетку.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Формат задания", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "На листе A4 помещается сетка на 10–12 слов и списки «По горизонтали» и «По вертикали». Второй страницей идёт лист-ответ с заполненной сеткой — он для взрослого, печатать его не обязательно. Печать чёрно-белая, цветной принтер не нужен.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Слова принимаются длиной от 3 до 12 букв, только кириллицей. Буква Ё приводится к Е: иначе ломаются пересечения, ведь в клетках соседних слов должна стоять одна и та же буква. Мягкий и твёрдый знаки и Й разрешены — это ваши слова, и запрещать МЕДВЕДЬ было бы странно.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Если слова не уложились", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Кроссворд держится на пересечениях: слова цепляются друг за друга общими буквами. Поэтому набор вроде ЛИСА, ВОЛК, ЁЖ уложится плохо — общих букв почти нет. Приложение честно пишет, сколько слов уложило и какие не подошли, и предлагает нажать «Перемешать сетку». Чинится это просто: добавьте одно-два слова с частыми буквами — О, А, Р, С, Т, К. Одно длинное слово в наборе работает как хребет, к которому цепляются остальные.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Какой навык развивает", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• чтение с пониманием — прочитать вопрос мало, надо ещё догадаться, о чём он;", style = MaterialTheme.typography.bodySmall)
                    Text("• грамотность — слово нужно записать по буквам, и ошибка сразу видна: буквы не сойдутся на пересечении;", style = MaterialTheme.typography.bodySmall)
                    Text("• словарный запас — вопрос заставляет вспомнить слово по описанию, а не по картинке;", style = MaterialTheme.typography.bodySmall)
                    Text("• внимание и самопроверка — пересечения работают как встроенная проверка;", style = MaterialTheme.typography.bodySmall)
                    Text("• усидчивость — кроссворд решается в несколько подходов, и это нормально.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В первом классе много письма по клеточкам, и кроссворд готовит к нему мягче, чем прописи: буква попадает в клетку не потому, что так велели, а потому что иначе слово не сойдётся. А ещё это удобный способ повторить словарные слова так, чтобы ребёнок не считал это повторением.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• первый кроссворд соберите из знакомых слов — пусть будет успех, а не разбор ошибок;", style = MaterialTheme.typography.bodySmall)
                    Text("• вопросы пишите теми словами, которыми говорите дома, а не как в словаре;", style = MaterialTheme.typography.bodySmall)
                    Text("• не подсказывайте сразу: пересечение само подскажет букву, дайте ему сработать;", style = MaterialTheme.typography.bodySmall)
                    Text("• если ребёнок застрял на одном слове — пропустите его и вернитесь позже;", style = MaterialTheme.typography.bodySmall)
                    Text("• заниматься лучше по 10–15 минут, но регулярно, чем час раз в месяц.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где использовать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• дома — повторить словарные слова без переписывания;", style = MaterialTheme.typography.bodySmall)
                    Text("• в дороге — распечатать заранее и достать в поезде или в очереди;", style = MaterialTheme.typography.bodySmall)
                    Text("• на празднике — кроссворд с вопросами про именинника и гостей;", style = MaterialTheme.typography.bodySmall)
                    Text("• в детском саду и школе — раздаточный лист на группу;", style = MaterialTheme.typography.bodySmall)
                    Text("• у логопеда и репетитора — набор слов на нужный звук или тему.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
