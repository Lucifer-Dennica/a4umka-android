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
import com.example.sovenok.data.CrosswordConfig
import com.example.sovenok.data.CrosswordData
import com.example.sovenok.data.CrosswordDifficulty
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.CrosswordPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrosswordGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(CrosswordConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var previewKey by remember { mutableIntStateOf(0) }
    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }

    LaunchedEffect(config, previewKey) {
        delay(300)
        previewPages = CrosswordPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Кроссворд по картинкам") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { previewKey++ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportCrossword(context, config)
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
                        Text("Сложность", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.difficulty == CrosswordDifficulty.EASY, onClick = { config = config.copy(difficulty = CrosswordDifficulty.EASY) })
                                Text("Легко — 4–7 слов (3–4 буквы)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.difficulty == CrosswordDifficulty.MEDIUM, onClick = { config = config.copy(difficulty = CrosswordDifficulty.MEDIUM) })
                                Text("Средне — 5–8 слов (до 5 букв)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.difficulty == CrosswordDifficulty.HARD, onClick = { config = config.copy(difficulty = CrosswordDifficulty.HARD) })
                                Text("Сложно — 6–9 слов (любая длина)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.difficulty == CrosswordDifficulty.VERY_HARD, onClick = {
                                    config = config.copy(difficulty = CrosswordDifficulty.VERY_HARD, perPage = 1)
                                })
                                Text("Очень сложно — до 12 слов, длинная сетка")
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
                            Checkbox(checked = config.showWordsInClues, onCheckedChange = { config = config.copy(showWordsInClues = it) })
                            Text("Показать слова рядом с картинками")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showAnswers, onCheckedChange = { config = config.copy(showAnswers = it) })
                            Text("Добавить лист с ответами")
                        }
                    }
                }
            }

            if (config.difficulty != CrosswordDifficulty.VERY_HARD) {
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Кроссвордов на лист", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 2).forEach { count ->
                                    FilterChip(
                                        selected = config.perPage == count,
                                        onClick = { config = config.copy(perPage = count) },
                                        label = { Text("$count") }
                                    )
                                }
                            }
                            if (config.perPage == 2 && !CrosswordData.willFitTwo(config.difficulty)) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "⚠ Сложная сетка занимает много места — на лист может влезть только один кроссворд.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    Text(
                        "Очень сложный кроссворд всегда один на лист — сетка занимает всю страницу.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(CrosswordPdfDrawer.PAGE_WIDTH / CrosswordPdfDrawer.PAGE_HEIGHT)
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
                    Text("Кроссворд по картинкам", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Кроссворд — это сетка пустых клеток, в которой слова пересекаются общими буквами, а вместо привычных текстовых вопросов здесь стоят понятные дошкольнику картинки. Нарисован котик — ребёнок вписывает по клеточкам слово КОТ. Приложение создаёт готовые листы формата A4: нажимаете «Сохранить в PDF» — и получаете новый кроссворд, который сразу можно распечатать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Кнопка ↻ вверху экрана создаёт новый кроссворд с другим набором слов и другой раскладкой сетки — одно и то же занятие никогда не повторяется. Вторым листом по умолчанию идёт ответ — заполненная сетка для проверки.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что это такое и в чём польза", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Приложение делает печатные листы с настоящей крестословицей: слова расположены по горизонтали и вертикали и пересекаются в общих клетках. Определения — это не текст, который ещё нужно прочитать, а картинки-эмодзи: яблоко, рыбка, лиса, гриб. Ребёнок узнаёт образ, вспоминает слово и вписывает его буква за буквой в пронумерованные клетки.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главная ценность такого формата в том, что он соединяет сразу несколько навыков. Ребёнок не просто читает или пишет — он разгадывает картинку, удерживает слово в голове, раскладывает его на буквы и аккуратно вписывает каждую в свою клетку. А пересечения подсказывают: если буква не сходится с уже вписанным словом, значит, где-то ошибка.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Вот что развивают эти листы:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("• Звуко-буквенный анализ — ребёнок делит слово на звуки и сопоставляет каждый с буквой, это фундамент грамотного письма.", style = MaterialTheme.typography.bodySmall)
                    Text("• Навык письма печатными буквами — клетки задают размер и помогают писать ровно, готовя руку к прописям.", style = MaterialTheme.typography.bodySmall)
                    Text("• Словарный запас — каждая картинка-определение пополняет активный словарь и закрепляет, как пишется слово.", style = MaterialTheme.typography.bodySmall)
                    Text("• Логику и самопроверку — пересечения слов работают как встроенная проверка: буквы должны совпадать.", style = MaterialTheme.typography.bodySmall)
                    Text("• Внимание и усидчивость — чтобы заполнить всю сетку, нужно довести начатое до конца.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Задания рассчитаны на детей 5–7 лет — старшая и подготовительная группы детского сада и первый класс. Это возраст, когда ребёнок уже знает буквы, начинает складывать их в слоги и слова и готов от чтения перейти к письму отдельных коротких слов.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 5 лет — берите лёгкий уровень и включайте режим «показать слова»: ребёнок видит и картинку, и подсказку-слово, и просто переписывает буквы по клеточкам.", style = MaterialTheme.typography.bodySmall)
                    Text("• 6 лет — убирайте подсказки-слова: пусть сам разгадывает картинку и вспоминает, как пишется. Добавляйте средний уровень с пятью словами.", style = MaterialTheme.typography.bodySmall)
                    Text("• 7 лет — давайте сложный уровень с плотной сеткой: больше пересечений, больше самопроверки, ближе к настоящему «взрослому» кроссворду.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как пользоваться приложением", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Выберите сложность, при желании поставьте галочку «показать слова».", style = MaterialTheme.typography.bodySmall)
                    Text("2. Выберите 1 или 2 кроссворда на лист (для сложной и очень сложной сетки два могут не влезть — приложение предупредит).", style = MaterialTheme.typography.bodySmall)
                    Text("3. Нажмите «Сохранить в PDF» — откроется документ для печати на формате A4.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Кнопка ↻ даёт новый кроссворд с другим набором слов и другой раскладкой.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Режимы и сложность", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Лёгкий — 4–7 коротких слов на 3–4 буквы, просторная сетка.", style = MaterialTheme.typography.bodySmall)
                    Text("• Средний — 5–8 слов до пяти букв, больше пересечений.", style = MaterialTheme.typography.bodySmall)
                    Text("• Сложный — 6–9 слов любой длины в плотной сетке.", style = MaterialTheme.typography.bodySmall)
                    Text("• Очень сложный — до 12 слов, длинная сетка во весь лист, без ограничений.", style = MaterialTheme.typography.bodySmall)
                    Text("• Режим «показать слова» — рядом с каждой картинкой печатается и само слово, для самых маленьких.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Какой навык развивает", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главное, что тренирует кроссворд по картинкам, — письмо и звуко-буквенный анализ. Чтобы вписать слово, ребёнок должен мысленно произнести его, выделить каждый звук по порядку и подобрать букву. Именно это умение лежит в основе грамотного письма и читается в школе как «фонематический слух». Вместе с письмом работает логика: пересечения слов — это механизм проверки.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Письмо коротких слов и звуко-буквенный анализ — это прямая программа подготовительной группы и первого класса. Ребёнок, который к школе уже спокойно делит слово на буквы и вписывает их в клетки, садится за парту с большим преимуществом. Кроме предметных навыков, кроссворды формируют учебные привычки и усидчивость.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Начинайте с картинок: прежде чем вписывать, проговорите вслух, что нарисовано.", style = MaterialTheme.typography.bodySmall)
                    Text("• Хвалите за самопроверку: если буквы на пересечении сошлись — отметьте это.", style = MaterialTheme.typography.bodySmall)
                    Text("• Не торопите и не диктуйте — подсказывайте только наводящими вопросами.", style = MaterialTheme.typography.bodySmall)
                    Text("• Используйте режим со словами как опору для самых маленьких.", style = MaterialTheme.typography.bodySmall)
                    Text("• Меняйте сложность: заполненная лёгкая сетка мотивирует лучше брошенной сложной.", style = MaterialTheme.typography.bodySmall)
                    Text("• Оптимальная частота — 2–3 коротких занятия в неделю по 10–15 минут.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где использовать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• дома для регулярных занятий с родителями;", style = MaterialTheme.typography.bodySmall)
                    Text("• в детском саду — распечатать разные варианты на всю группу;", style = MaterialTheme.typography.bodySmall)
                    Text("• на развивающих занятиях как готовый раздаточный материал;", style = MaterialTheme.typography.bodySmall)
                    Text("• в дороге и на даче — не требуют интернета и экрана.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "А если ребёнок уже читает — переходите на кроссворд из своих слов: там вопросы текстовые, и слова задаёте вы.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
