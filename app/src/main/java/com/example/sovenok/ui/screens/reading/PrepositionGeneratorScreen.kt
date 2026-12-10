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
import com.example.sovenok.data.PrepositionConfig
import com.example.sovenok.data.PrepositionLevel
import com.example.sovenok.data.PrepositionTaskType
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.PrepositionPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrepositionGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (PrepositionConfig) -> Unit // <-- Добавлен коллбэк
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(PrepositionConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = PrepositionPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Предлоги в картинках") },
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
                        val result = PdfExporter.exportPreposition(context, config)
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
            // БЛОК: Вид задания
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Вид задания", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.taskType == PrepositionTaskType.FIND_WORD, onClick = {
                                    config = config.copy(
                                        taskType = PrepositionTaskType.FIND_WORD,
                                        tasksCount = if (config.tasksCount !in listOf(4, 6, 9)) 6 else config.tasksCount,
                                        pagesCount = config.pagesCount.coerceIn(1, 6)
                                    )
                                })
                                Text("Где находится? — обведи верные слова")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.taskType == PrepositionTaskType.FIND_PICTURE, onClick = {
                                    config = config.copy(
                                        taskType = PrepositionTaskType.FIND_PICTURE,
                                        tasksCount = if (config.tasksCount !in listOf(3, 4)) 4 else config.tasksCount,
                                        pagesCount = config.pagesCount.coerceIn(1, 6)
                                    )
                                })
                                Text("Найди картинку — выбери подходящую")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.taskType == PrepositionTaskType.DRAW_SELF, onClick = {
                                    val tc = if (config.tasksCount !in listOf(4, 6)) 4 else config.tasksCount
                                    val maxP = if (tc == 6) 3 else 4
                                    config = config.copy(
                                        taskType = PrepositionTaskType.DRAW_SELF,
                                        tasksCount = tc,
                                        pagesCount = config.pagesCount.coerceIn(1, maxP)
                                    )
                                })
                                Text("Нарисуй сам — дорисуй предмет")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.taskType == PrepositionTaskType.CONNECT, onClick = {
                                    val tc = if (config.tasksCount !in listOf(4, 5, 6)) 4 else config.tasksCount
                                    config = config.copy(taskType = PrepositionTaskType.CONNECT, tasksCount = tc, pagesCount = config.pagesCount.coerceIn(1, 6))
                                })
                                Text("Соедини — картинки и строчки соединить линиями")
                            }
                        }
                    }
                }
            }

            // БЛОК: Какие предлоги
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Какие предлоги", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.level == PrepositionLevel.SIMPLE, onClick = { config = config.copy(level = PrepositionLevel.SIMPLE) })
                                Text("Простые — на, под, в")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.level == PrepositionLevel.BASIC, onClick = { config = config.copy(level = PrepositionLevel.BASIC) })
                                Text("Основные — плюс над, за, перед")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.level == PrepositionLevel.ALL, onClick = { config = config.copy(level = PrepositionLevel.ALL) })
                                Text("Все — плюс между, слева от, справа от")
                            }
                        }
                    }
                }
            }

            // БЛОК: Заданий на листе
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Заданий на листе", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val counts = when (config.taskType) {
                                PrepositionTaskType.FIND_PICTURE -> listOf(3, 4)
                                PrepositionTaskType.DRAW_SELF -> listOf(4, 6)
                                PrepositionTaskType.CONNECT -> listOf(4, 5, 6)
                                else -> listOf(4, 6, 9)
                            }
                            counts.forEach { count ->
                                FilterChip(
                                    selected = config.tasksCount == count,
                                    onClick = { config = config.copy(tasksCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                    }
                }
            }

            // БЛОК: Сколько листов
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Сколько листов", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val pageCounts = when (config.taskType) {
                                PrepositionTaskType.DRAW_SELF -> if (config.tasksCount == 6) listOf(1, 2, 3) else listOf(1, 2, 3, 4)
                                else -> listOf(1, 2, 3, 4, 5, 6)
                            }
                            pageCounts.forEach { count ->
                                FilterChip(
                                    selected = config.pagesCount == count,
                                    onClick = { config = config.copy(pagesCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Заданий всего: ${config.pagesCount * config.tasksCount}" + if (config.taskType == PrepositionTaskType.DRAW_SELF) " · на листе ответов вмещается 6, листов с ответами: ${((config.pagesCount * config.tasksCount + 5) / 6)}" else " · на листе ответов вмещается до 56, листов с ответами: ${((config.pagesCount * config.tasksCount + 55) / 56)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // БЛОК: Ответы
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Ответы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showAnswers, onCheckedChange = { config = config.copy(showAnswers = it) })
                            Text("Добавить вторым листом ответы")
                        }
                    }
                }
            }

            // КНОПКА ИНТЕРАКТИВНОГО РЕЖИМА
            item {
                Button(
                    onClick = { onPlayInteractive(config) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Решать на телефоне")
                }
            }

            // ПРЕДПРОСМОТР (4K)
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(PrepositionPdfDrawer.PAGE_WIDTH / PrepositionPdfDrawer.PAGE_HEIGHT)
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
                    Text("Предлоги в картинках", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "«Где мяч?» — «Там». Знакомый ответ? Ребёнок отлично видит, где лежит предмет, но сказать словами не может: не хватает маленьких слов — предлогов. Приложение делает готовые листы формата A4, где предлоги показаны так, что разница видна глазами: на одной картинке мяч на столе, на другой — под столом, на третьей — за коробкой. Ребёнок учится не показывать пальцем, а строить фразу целиком: «мяч под столом», «кот в корзине». Нажимаете «Сохранить в PDF» — и сразу отправляете на печать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Кнопка ↻ вверху экрана создаёт новый лист: другие предметы, другие предлоги, другие сценки. Один ребёнок может заниматься неделями без повторов, а воспитателю хватит пары минут, чтобы напечатать разные листы на всю группу. Галочка «Добавить ответы» кладёт вторым листом страницу для взрослого.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что это такое и в чём польза", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "На каждом листе — простая понятная сценка: стол, стул, коробка, корзина, дерево или полка, а рядом предмет — мяч, яблоко, кот, птичка, мышка, машинка, кубик или цветок. Задача ребёнка — определить, где именно находится предмет, и назвать это словами. Всего в заданиях девять предлогов: на, под, в, над, за, перед, между, слева от, справа от.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Предлоги — это «скелет» фразы: без них речь рассыпается на отдельные слова. Дети, которые уверенно пользуются предлогами, раньше начинают говорить развёрнутыми предложениями и легче пересказывают.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Вот что развивают эти листы:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("• Связную речь — ребёнок строит фразу целиком, а не отвечает одним словом «там».", style = MaterialTheme.typography.bodySmall)
                    Text("• Пространственное мышление — понимание, что предмет может быть выше, ниже, внутри, за или между.", style = MaterialTheme.typography.bodySmall)
                    Text("• Грамматику — предлог требует своего падежа: «на столе», но «под столом».", style = MaterialTheme.typography.bodySmall)
                    Text("• Внимание к деталям — в режиме выбора картинки различаются только положением предмета.", style = MaterialTheme.typography.bodySmall)
                    Text("• Понимание инструкции — умение выполнить то, что сказали словами, а не показали пальцем.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 4 года — уровень «Простые»: на, под, в. Начните с режима «Нарисуй сам» или разбирайте картинки вслух вместе.", style = MaterialTheme.typography.bodySmall)
                    Text("• 5 лет — уровень «Основные»: добавляются над, за, перед. Подойдут режимы «Где находится?» и «Найди картинку».", style = MaterialTheme.typography.bodySmall)
                    Text("• 6–7 лет — уровень «Все»: между, слева от, справа от. Здесь же полезен режим «Соедини»: ребёнок уже читает короткие строчки сам.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Режимы заданий", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Где находится? — под картинкой три варианта словами, нужный ребёнок обводит.", style = MaterialTheme.typography.bodySmall)
                    Text("• Найди картинку — наоборот: сверху написана фраза, а ниже три похожие картинки. Обвести нужно ту, что подходит.", style = MaterialTheme.typography.bodySmall)
                    Text("• Нарисуй сам — на листе только стол или коробка и задание «Нарисуй кота на стуле». Ребёнок дорисовывает предмет сам.", style = MaterialTheme.typography.bodySmall)
                    Text("• Соедини — слева картинки, справа перепутанные строчки. Нужно соединить линиями то, что подходит друг другу.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Какой навык развивает", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главный навык — речевой. Ребёнок переходит от указательного жеста к фразе. Логопеды называют это работой над предложно-падежными конструкциями, и в занятиях перед школой она занимает не последнее место. Второй навык — ориентировка в пространстве: чтобы понять «между коробками», нужно удержать в голове сразу три объекта.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "На собеседовании перед первым классом ребёнка почти наверняка попросят выполнить устную инструкцию: «положи карандаш справа от книги», «нарисуй кружок над домиком». Задания с предлогами — прямая тренировка этого умения.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Проговаривайте вслух: даже если ребёнок обвёл верно, попросите сказать фразу целиком.", style = MaterialTheme.typography.bodySmall)
                    Text("• Начинайте с трёх предлогов: на, под, в — этого достаточно на первые недели.", style = MaterialTheme.typography.bodySmall)
                    Text("• Переносите в жизнь: «положи ложку слева от тарелки», «спрячь мишку под подушку».", style = MaterialTheme.typography.bodySmall)
                    Text("• Не исправляйте резко: если ребёнок сказал «на столом», просто повторите правильно — «да, на столе».", style = MaterialTheme.typography.bodySmall)
                    Text("• Занимайтесь по 5–10 минут два-три раза в неделю. Один лист за подход.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где использовать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• дома — короткое занятие перед ужином или спокойное дело в тихий час;", style = MaterialTheme.typography.bodySmall)
                    Text("• в детском саду — на занятиях по развитию речи;", style = MaterialTheme.typography.bodySmall)
                    Text("• у логопеда — материал для отработки предложно-падежных конструкций;", style = MaterialTheme.typography.bodySmall)
                    Text("• в дорогу — распечатанный лист и карандаш работают без интернета.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
