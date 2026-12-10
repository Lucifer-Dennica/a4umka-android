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
import com.example.sovenok.data.SoundSchemeColors
import com.example.sovenok.data.SoundSchemeConfig
import com.example.sovenok.data.SoundSchemeLength
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.SoundSchemePdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundSchemeGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(SoundSchemeConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = SoundSchemePdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Звуковая схема слова") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { refreshTrigger++ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportSoundScheme(context, config)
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
                        Text("Число звуков в словах", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.length == SoundSchemeLength.THREE, onClick = { config = config.copy(length = SoundSchemeLength.THREE) })
                                Text("Короткие — 3 звука (КОТ, ДОМ, КИТ)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.length == SoundSchemeLength.FOUR, onClick = { config = config.copy(length = SoundSchemeLength.FOUR) })
                                Text("Средние — 4 звука (ЛУНА, ЛИСА, КРОТ)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.length == SoundSchemeLength.FIVE, onClick = { config = config.copy(length = SoundSchemeLength.FIVE) })
                                Text("Длинные — 5 звуков (ЗАБОР, БАНАН, ТРАВА)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.length == SoundSchemeLength.MIX, onClick = { config = config.copy(length = SoundSchemeLength.MIX) })
                                Text("Вперемешку — слова разной длины")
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
                        Text("Сложность раскраски", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.colors == SoundSchemeColors.TWO, onClick = { config = config.copy(colors = SoundSchemeColors.TWO) })
                                Text("2 цвета — гласный (красный) / согласный (синий)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.colors == SoundSchemeColors.THREE, onClick = { config = config.copy(colors = SoundSchemeColors.THREE) })
                                Text("3 цвета — + мягкий согласный (зелёный)")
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
                        Text("Слов на листе", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(6, 8, 10, 12).forEach { count ->
                                FilterChip(
                                    selected = config.wordsCount == count,
                                    onClick = { config = config.copy(wordsCount = count) },
                                    label = { Text("$count") }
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
                        Text("Сколько листов", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 3, 4).forEach { count ->
                                FilterChip(
                                    selected = config.pagesCount == count,
                                    onClick = { config = config.copy(pagesCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Слов всего: ${config.pagesCount * config.wordsCount} · все ответы вмещаются на 1 лист",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showAnswers, onCheckedChange = { config = config.copy(showAnswers = it) })
                            Text("Добавить лист с ответами (раскрашенные схемы)")
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр (4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(SoundSchemePdfDrawer.PAGE_WIDTH / SoundSchemePdfDrawer.PAGE_HEIGHT)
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
                    Text("Звуко-буквенный анализ слова", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Звуковая схема слова — одно из первых серьёзных заданий, с которым ребёнок встречается в первом классе, и готовиться к нему лучше заранее. Приложение создаёт готовые листы формата A4: под картинкой стоит ряд пустых клеток по числу звуков, и ребёнок раскрашивает схему по цветам. Нажимаете «Сохранить в PDF» — и получаете новый лист, который сразу можно распечатать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Кнопка ↻ вверху экрана даёт новый лист с другим набором слов. Один ребёнок может заниматься много раз без повторов, а воспитатель — распечатать разные варианты на всю группу за минуту.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Цветовая подсказка (как в школе)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("🟥 Красный — гласный звук", style = MaterialTheme.typography.bodyMedium)
                    Text("🟦 Синий — твёрдый согласный", style = MaterialTheme.typography.bodyMedium)
                    Text("🟩 Зелёный — мягкий согласный", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что это такое и в чём польза", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Приложение делает печатные листы со звуковыми схемами слов. На каждом листе слова: картинка-подсказка, само слово печатными буквами и ряд пустых квадратиков — по одному на каждый звук. Ребёнок произносит слово, выделяет звуки по очереди и закрашивает клетки нужным цветом. Это классическая модель слова, по которой в школе учат различать гласные и согласные, твёрдые и мягкие звуки.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Вот что развивают эти листы:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("• Фонематический слух — ребёнок учится слышать отдельные звуки в слове и не путать их с буквами.", style = MaterialTheme.typography.bodySmall)
                    Text("• Звуковой анализ — умение разложить слово на звуки по порядку, посчитать их и определить тип каждого.", style = MaterialTheme.typography.bodySmall)
                    Text("• Различение гласных и согласных, а позже — твёрдых и мягких согласных.", style = MaterialTheme.typography.bodySmall)
                    Text("• Подготовку к чтению и письму — без звукового анализа трудно соотносить звук с буквой.", style = MaterialTheme.typography.bodySmall)
                    Text("• Мелкую моторику и аккуратность — ровно закрасить клетку тоже надо уметь.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 5 лет — короткие слова из трёх звуков (КОТ, ДОМ) и режим «2 цвета». Проговаривайте звуки вместе вслух.", style = MaterialTheme.typography.bodySmall)
                    Text("• 6 лет — добавляйте слова из четырёх-пяти звуков, продолжайте на двух цветах.", style = MaterialTheme.typography.bodySmall)
                    Text("• 7 лет — включайте режим «3 цвета» с мягкими согласными: к этому возрасту ребёнок различает твёрдость и мягкость на слух.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как пользоваться приложением", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Выберите число звуков в словах и уровень раскраски.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Выберите слов на листе (6–12) и количество листов (1–4).", style = MaterialTheme.typography.bodySmall)
                    Text("3. При желании включите лист с ответами — все ответы вмещаются на один лист.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Нажмите «Сохранить в PDF» — откроется документ для печати на A4.", style = MaterialTheme.typography.bodySmall)
                    Text("5. Кнопка ↻ обновляет набор слов без изменения настроек.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Для самого задания достаточно чёрно-белой печати, а лист-ответ лучше печатать в цвете. Слова подобраны без сложных букв (ь, ъ, я, е, ё, ю, й), поэтому число звуков всегда совпадает с числом букв и схема понятна дошкольнику.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Уровни и настройки", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• «2 цвета» — гласный красный, согласный синий. Простой старт.", style = MaterialTheme.typography.bodySmall)
                    Text("• «3 цвета» — добавляется зелёный для мягких согласных. Полная классическая схема первого класса.", style = MaterialTheme.typography.bodySmall)
                    Text("• Число звуков — слова из 3, 4 или 5 звуков либо вперемешку.", style = MaterialTheme.typography.bodySmall)
                    Text("• Лист-ответ — второй лист с уже раскрашенными схемами для проверки.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Какой навык развивает", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главный навык — фонематический слух и звуковой анализ. Чтобы раскрасить схему, ребёнок должен мысленно произнести слово, выделить каждый звук по порядку и решить, гласный он или согласный, твёрдый или мягкий. Именно из-за слабого звукового анализа дети потом пропускают и путают буквы. Схема — это наглядная модель: абстрактное «слово состоит из звуков» превращается в понятный ряд цветных клеток, который можно потрогать и пересчитать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Отдельно задание учит различать звук и букву. Дошкольники часто путают эти понятия, а звуковая схема мягко показывает: мы слушаем слово, а не смотрим, как оно пишется.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Звуко-буквенный анализ входит в программу обучения грамоте с самого начала первого класса, а на собеседовании перед школой ребёнка нередко просят определить первый звук в слове или посчитать звуки. Регулярная работа с такими листами заранее снимает этот вопрос. Кроме предметного навыка, задания формируют учебные привычки: понять инструкцию, выполнить её по порядку, проверить себя по образцу.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Сначала произнесите слово медленно вместе с ребёнком, выделяя каждый звук.", style = MaterialTheme.typography.bodySmall)
                    Text("• Тяните звук, а не букву: говорите короткое «м», а не «эм» — схема строится из звуков!", style = MaterialTheme.typography.bodySmall)
                    Text("• Начните с 2 цветов на коротких словах, зелёный добавляйте позже.", style = MaterialTheme.typography.bodySmall)
                    Text("• Распечатайте лист-ответ и предложите ребёнку проверить себя — это тренирует самоконтроль.", style = MaterialTheme.typography.bodySmall)
                    Text("• Занимайтесь по 10–15 минут, но регулярно.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где использовать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• дома для подготовки к школе;", style = MaterialTheme.typography.bodySmall)
                    Text("• в детском саду на занятиях по обучению грамоте;", style = MaterialTheme.typography.bodySmall)
                    Text("• у логопеда для развития фонематического слуха;", style = MaterialTheme.typography.bodySmall)
                    Text("• в дороге — распечатанный лист и карандаши работают без интернета.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
