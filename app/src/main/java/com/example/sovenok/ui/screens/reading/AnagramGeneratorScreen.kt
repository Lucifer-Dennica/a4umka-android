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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.AnagramConfig
import com.example.sovenok.data.AnagramType
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.AnagramPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnagramGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (AnagramConfig) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(AnagramConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewKey by remember { mutableIntStateOf(0) }
    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, previewKey) {
        delay(300)
        previewPages = AnagramPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Анаграммы") },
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
                        val result = PdfExporter.exportAnagram(context, config)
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
            // БЛОК: Тип анаграммы
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Что переставляем", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.type == AnagramType.SYLLABLES, onClick = { config = config.copy(type = AnagramType.SYLLABLES) })
                                Text("Слоги — КА-РУ → РУ-КА (легче)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.type == AnagramType.LETTERS, onClick = { config = config.copy(type = AnagramType.LETTERS) })
                                Text("Буквы — Т-О-К → КОТ (сложнее)")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showAnswers, onCheckedChange = { config = config.copy(showAnswers = it) })
                            Text("Добавить вторым листом ответы")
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
                            listOf(1, 2, 3, 4, 5, 6).forEach { count ->
                                FilterChip(
                                    selected = config.pagesCount == count,
                                    onClick = { config = config.copy(pagesCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                    }
                }
            }

            // БЛОК: Слов на лист
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Слов на лист", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(8, 10, 12).forEach { count ->
                                FilterChip(
                                    selected = config.wordsPerPage == count,
                                    onClick = { config = config.copy(wordsPerPage = count) },
                                    label = { Text("$count") }
                                )
                            }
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
                    Text("Решать на экране")
                }
            }

            // ПРЕДПРОСМОТР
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(AnagramPdfDrawer.PAGE_WIDTH / AnagramPdfDrawer.PAGE_HEIGHT)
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
                        "Анаграммы",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Анаграмма — это головоломка, в которой буквы или слоги перепутаны, и ребёнку нужно расставить их по порядку, чтобы получилось знакомое слово. Приложение создаёт готовые листы формата A4 с такими заданиями: рядом с каждой перепутанной цепочкой есть картинка-подсказка в виде эмодзи, которая показывает, какое именно слово загадано. Это превращает сложную на первый взгляд задачу в увлекательную игру, где у ребёнка всегда есть опора.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Нажимаете «Сохранить в PDF» — и получаете готовый лист, который остаётся только распечатать. Кнопка ↻ вверху экрана пересобирает листы без выхода из раздела: каждый новый набор слов отличается от предыдущего. Можно также решать прямо на экране — кнопка «Решать на экране» превращает задание в интерактивную игру.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Что такое анаграммы и чем они полезны",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Анаграммы относятся к словесным головоломкам, которые развивают сразу несколько важных способностей. Когда ребёнок видит набор «перемешанных» букв, например «к-у-р-а» вместо «рука», ему приходится мысленно перебирать варианты, удерживать буквы в памяти и сопоставлять их с подсказкой-картинкой. Такая работа задействует и мышление, и речь одновременно.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главная польза анаграмм для дошкольников — это тренировка звуко-буквенного анализа. Чтобы составить слово, ребёнок должен понимать, из каких звуков и букв оно состоит и в каком порядке они стоят. Именно этот навык лежит в основе грамотного чтения и письма. Кроме того, задания развивают логику, внимание к деталям и умение доводить начатое до конца.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Картинка-подсказка делает упражнение посильным даже для тех детей, кто только начинает читать. Малыш видит, например, изображение кота и понимает, какое слово нужно собрать из предложенных букв. Это снимает страх перед ошибкой и поддерживает интерес: ребёнок чувствует, что справляется сам.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Для какого возраста подходят анаграммы",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Приложение рассчитано в первую очередь на детей 5–7 лет — это возраст активной подготовки к школе. В 5 лет, когда ребёнок уже знает большинство букв, лучше начинать с самых коротких слов из трёх-четырёх букв и обязательно опираться на картинку. В 6–7 лет дети обычно складывают слова из слогов и более длинные цепочки букв увереннее.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Ориентируйтесь не на возраст в паспорте, а на реальные умения ребёнка. Если он уже знает буквы и пробует читать по слогам — анаграммы ему по силам. Если буквы ещё путаются, начните с самых простых заданий и помогайте проговаривать каждый звук вслух. Дети младше 5 лет тоже могут участвовать вместе со взрослым, который читает буквы и направляет.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как пользоваться приложением",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Пользоваться приложением очень просто. Выберите тип анаграммы (слоги или буквы), количество слов на лист и сколько листов нужно. Нажмите «Сохранить в PDF» — и на экране появится готовый набор анаграмм с картинками-подсказками. Если набор слов вам не подходит или хочется свежих заданий, просто нажмите кнопку ↻: каждый новый лист отличается от предыдущего.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Лист формируется в формате A4, поэтому его удобно печатать на любом домашнем или офисном принтере. Чтобы получить аккуратный результат, придерживайтесь нескольких рекомендаций:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Печатайте в чёрно-белом режиме — так экономится тонер, а задания остаются понятными.", style = MaterialTheme.typography.bodySmall)
                    Text("• Проверьте в настройках печати масштаб «100 %» или «по размеру страницы», чтобы ничего не обрезалось.", style = MaterialTheme.typography.bodySmall)
                    Text("• Если хотите использовать лист многократно, вложите его в файл-уголок и давайте ребёнку маркер для стекла или фломастер на водной основе.", style = MaterialTheme.typography.bodySmall)
                    Text("• Создавайте несколько листов подряд, если занимаетесь с группой детей или хотите запас заданий на неделю.", style = MaterialTheme.typography.bodySmall)
                    Text("• Ребёнок может вписывать правильное слово рядом с анаграммой или просто называть его вслух — выбирайте формат в зависимости от того, умеет ли он уже писать.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как анаграммы развивают навык чтения",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Чтение начинается не с целого слова, а с умения слышать и различать отдельные звуки. Анаграммы тренируют именно это: чтобы собрать слово, ребёнок мысленно «склеивает» буквы в звуки, а звуки — в слоги и слова. Постепенно этот процесс ускоряется, и переход от анализа отдельных букв к беглому чтению проходит мягче.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Работа с перепутанными слогами особенно полезна. Когда ребёнок переставляет слоги, например «са-ли» в «лиса», он закрепляет слоговое чтение — базовый этап, через который проходят все начинающие читатели. Картинка-подсказка при этом работает как обратная связь: собрал слово правильно — оно совпало с рисунком, значит, всё верно.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Регулярная практика с анаграммами также расширяет словарный запас. Ребёнок снова и снова встречает знакомые слова, прочно связывает их написание с образом и звучанием, и эти слова легче узнаются потом в книгах.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Подготовка к школе с помощью анаграмм",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В первом классе ребёнка ждёт обучение грамоте, и дети, которые уже умеют делать звуко-буквенный анализ, чувствуют себя гораздо увереннее. Анаграммы — это мягкий способ подготовиться: ребёнок в игровой форме осваивает то, что в школе будет называться «фонематическим анализом» и «составлением слов из букв».",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Помимо чтения, такие задания формируют учебные привычки: сосредоточенность, умение работать с заданием на бумаге, доводить дело до конца и проверять себя. Картинка-подсказка приучает ребёнка пользоваться опорой, а не сдаваться при первой трудности. Всё это пригодится на любом школьном предмете, а не только на уроках русского языка.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Советы родителям: как заниматься и как часто",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Чтобы занятия приносили пользу и радость, важна регулярность, а не длительность. Лучше заниматься понемногу, но часто, чем устраивать редкие изматывающие марафоны.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Оптимальная частота — 3–4 раза в неделю по 10–15 минут. Для дошкольника этого достаточно.", style = MaterialTheme.typography.bodySmall)
                    Text("• Начинайте с одного-двух слов и хвалите за каждое собранное слово, даже если ребёнку помогли.", style = MaterialTheme.typography.bodySmall)
                    Text("• Проговаривайте буквы и слоги вслух вместе — это помогает услышать слово целиком.", style = MaterialTheme.typography.bodySmall)
                    Text("• Не торопите ребёнка и не подсказывайте сразу: дайте время подумать самому.", style = MaterialTheme.typography.bodySmall)
                    Text("• Если задание даётся тяжело, вернитесь к более коротким словам и опирайтесь на картинку.", style = MaterialTheme.typography.bodySmall)
                    Text("• Заканчивайте занятие на успехе, чтобы у ребёнка оставалось хорошее настроение.", style = MaterialTheme.typography.bodySmall)
                    Text("• Помните: ваша спокойная поддержка важнее результата. Ошибки — это нормальная часть обучения, а не повод для критики.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Где использовать листы с анаграммами",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Готовые листы пригодятся в самых разных ситуациях. Дома это удобный способ провести время с пользой вместо мультиков. В детском саду и в группах подготовки к школе анаграммы хорошо подходят для индивидуальной и групповой работы. Логопеды и дефектологи используют такие задания для развития звуко-буквенного анализа.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Распечатанные листы легко взять с собой в дорогу, в поликлинику или кафе — они займут ребёнка и не требуют гаджетов. А ещё это отличный вариант для занятий на каникулах, чтобы навык чтения не «застаивался» без школьной нагрузки.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
