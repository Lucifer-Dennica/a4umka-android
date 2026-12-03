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
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.SimpleRebusConfig
import com.example.sovenok.data.SimpleRebusLength
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.SimpleRebusPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleRebusGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(SimpleRebusConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var previewKey by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, previewKey) {
        delay(300)
        previewPages = SimpleRebusPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ребусы") },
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
                        val result = PdfExporter.exportSimpleRebus(context, config)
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
                        Text("Длина слов", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.length == SimpleRebusLength.THREE, onClick = { config = config.copy(length = SimpleRebusLength.THREE) })
                                Text("3 буквы — КОТ, ДОМ, ЛУК")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.length == SimpleRebusLength.THREE_FOUR, onClick = { config = config.copy(length = SimpleRebusLength.THREE_FOUR) })
                                Text("3–4 буквы — + ЛИСА, РОЗА, ЛУНА")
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
                        Text("Лист с ответами", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.addAnswers, onCheckedChange = { config = config.copy(addAnswers = it) })
                            Text("Добавить лист с ответами", fontSize = 14.sp)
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
                        Text("Генерация", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { previewKey++ },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text("Другие ребусы")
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(SimpleRebusPdfDrawer.PAGE_WIDTH / SimpleRebusPdfDrawer.PAGE_HEIGHT)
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Ребусы по первым буквам",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Ребусы по первым буквам — это увлекательная игра-головоломка, в которой ребёнок смотрит на ряд картинок, берёт первую букву из названия каждой и складывает из этих букв спрятанное слово. Например, картинки «кот», «облако» и «тигр» дают слово КОТ. Приложение само собирает такие ребусы для дошкольников: нажимаете «Другие ребусы» — и получаете готовый лист A4, который остаётся только распечатать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Каждый раз кнопка формирует новый набор заданий, поэтому материал не повторяется и не надоедает. Листы с ответами добавляются отдельной страницей — взрослому не нужно самому расшифровывать ребус, чтобы проверить ребёнка.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Что это такое и в чём польза",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Ребус по первым буквам — это особый тип словесной головоломки, где зашифрованное слово нужно собрать не из букв напрямую, а через названия изображённых предметов. Ребёнок проходит цепочку умственных действий: узнаёт картинку, мысленно произносит её название, выделяет первый звук, соотносит звук с буквой и записывает её. Когда все буквы собраны, складывается слово-ответ.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главная польза — тренировка звуко-буквенного анализа: умения слышать, из каких звуков состоит слово, и обозначать их буквами. Это фундаментальный навык для обучения чтению и грамотному письму. Дополнительно ребус развивает:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• зрительное внимание и узнавание образов;", style = MaterialTheme.typography.bodySmall)
                    Text("• словарный запас — ребёнок вспоминает названия предметов;", style = MaterialTheme.typography.bodySmall)
                    Text("• фонематический слух — выделение первого звука в слове;", style = MaterialTheme.typography.bodySmall)
                    Text("• логику и умение действовать по алгоритму;", style = MaterialTheme.typography.bodySmall)
                    Text("• усидчивость и концентрацию.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В отличие от простого заучивания букв, ребус превращает обучение в игру с ощутимым результатом: разгадал — получил слово. Это даёт ребёнку чувство успеха и поддерживает интерес к занятиям.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Для какого возраста подходит",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Тренажёр рассчитан на детей 5–7 лет — период активной подготовки к школе. В 5 лет ребёнок уже знаком с большинством букв и может с небольшой помощью взрослого выделять первый звук в коротком слове. В 6 лет дети обычно справляются с ребусами самостоятельно, а к 7 годам разгадывание превращается в быструю и любимую игру.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Если ребёнок ещё не знает всех букв, начните вместе: взрослый называет картинку, ребёнок ищет первый звук, а вы вместе вспоминаете нужную букву.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как пользоваться приложением",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Выберите длину слов: 3 буквы или 3–4 буквы.", style = MaterialTheme.typography.bodySmall)
                    Text("2. При желании включите лист с ответами.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Нажмите «Другие ребусы» — приложение соберёт свежий набор картинок.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Нажмите «Сохранить в PDF» и распечатайте лист A4.", style = MaterialTheme.typography.bodySmall)
                    Text("5. Ребёнок называет картинки, вписывает первые буквы в клетки и читает получившееся слово.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Уровни сложности",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "• Слова из 3 букв — самый простой вариант. Идеален для первого знакомства с ребусами и для детей 5 лет: ребёнку нужно расшифровать всего три картинки, что не перегружает внимание.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Слова из 3–4 букв — чуть сложнее. Подойдёт детям 6–7 лет: цепочка длиннее, удерживать в памяти приходится больше элементов, а итоговое слово интереснее.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Начинайте с трёхбуквенных слов и переходите к четырёхбуквенным, когда ребёнок уверенно справляется. Поскольку каждый новый лист генерируется заново, можно распечатать сразу несколько вариантов и постепенно повышать нагрузку.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как ребусы развивают навык чтения",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Чтение начинается не с букв, а со звуков. Чтобы прочитать слово, ребёнок должен понимать, что речь состоит из отдельных звуков, и уметь обозначать их буквами. Ребусы по первым буквам тренируют именно эту способность в обратном порядке: от звука — к букве, от букв — к слову. Регулярно разгадывая ребусы, ребёнок учится автоматически выделять первый звук, прочно запоминает, какая буква обозначает каждый звук, и складывает буквы в слово — а это и есть основа слогового и побуквенного чтения. Получается мягкий и игровой мостик к самостоятельному чтению: ребёнок не зубрит, а играет.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Подготовка к школе",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В программе подготовки к школе звуко-буквенный анализ занимает центральное место: с него начинается обучение грамоте в первом классе. Дети, которые до школы научились легко выделять первый звук и соотносить его с буквой, гораздо быстрее осваивают чтение и реже делают ошибки при письме. Распечатанные листы удобно использовать в домашнем портфолио дошкольника: они не требуют экрана, тренируют усидчивость за столом и приучают к формату письменных заданий.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Советы родителям",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Не торопите ребёнка: дайте время рассмотреть картинку и вспомнить название.", style = MaterialTheme.typography.bodySmall)
                    Text("• Проговаривайте вслух: «ко-о-от — первый звук К».", style = MaterialTheme.typography.bodySmall)
                    Text("• Хвалите за процесс, а не только за верный ответ.", style = MaterialTheme.typography.bodySmall)
                    Text("• Если картинка непонятна, подскажите название — это нормально.", style = MaterialTheme.typography.bodySmall)
                    Text("• Делайте занятия короткими: 10–15 минут увлечённой работы полезнее получаса через силу.", style = MaterialTheme.typography.bodySmall)
                    Text("• Оптимальная частота — 3–4 раза в неделю по одному-двум листам.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Где использовать",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• дома для регулярных занятий с родителями;", style = MaterialTheme.typography.bodySmall)
                    Text("• в детском саду и на курсах подготовки к школе;", style = MaterialTheme.typography.bodySmall)
                    Text("• в дороге, в очереди или в кафе — чтобы занять ребёнка с пользой;", style = MaterialTheme.typography.bodySmall)
                    Text("• на детских праздниках и в развивающих квестах;", style = MaterialTheme.typography.bodySmall)
                    Text("• в группах продлённого дня и на логопедических занятиях.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Лист на бумаге не зависит от заряда и связи, не утомляет глаза экраном и легко берётся с собой — это удобная и здоровая альтернатива играм на телефоне.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
