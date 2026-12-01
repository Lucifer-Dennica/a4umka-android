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
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.FillwordKidsPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FillwordKidsGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(FillwordKidsConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = FillwordKidsPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Филворд для малышей") },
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
                        val result = PdfExporter.exportFillwordKids(context, config)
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
            // БЛОК: Сложность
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
                                RadioButton(selected = config.difficulty == FillwordKidsDifficulty.EASY, onClick = { config = config.copy(difficulty = FillwordKidsDifficulty.EASY) })
                                Text("Легко (7×7, 5 слов, только горизонталь)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.difficulty == FillwordKidsDifficulty.MEDIUM, onClick = { config = config.copy(difficulty = FillwordKidsDifficulty.MEDIUM) })
                                Text("Средне (9×9, 6 слов)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.difficulty == FillwordKidsDifficulty.HARD, onClick = { config = config.copy(difficulty = FillwordKidsDifficulty.HARD) })
                                Text("Сложно (11×11, 8 слов)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.difficulty == FillwordKidsDifficulty.SUPER_HARD, onClick = { config = config.copy(difficulty = FillwordKidsDifficulty.SUPER_HARD) })
                                Text("Суперсложно (13×13, 10 слов)")
                            }
                        }
                    }
                }
            }

            // БЛОК: Опции
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Опции", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.onlyPictures, onCheckedChange = { config = config.copy(onlyPictures = it) })
                            Text("Только картинки в подсказках (сложнее)", fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.addTraps, onCheckedChange = { config = config.copy(addTraps = it) })
                            Text("Ловушки (почти-слова, как ЛИСО)", fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.addAnswers, onCheckedChange = { config = config.copy(addAnswers = it) })
                            Text("Добавить лист с ответами", fontSize = 14.sp)
                        }
                    }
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(FillwordKidsPdfDrawer.PAGE_WIDTH / FillwordKidsPdfDrawer.PAGE_HEIGHT)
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
                        "Филворд для малышей",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Приложение создаёт новый филворд со спрятанными словами каждый раз, когда вы меняете уровень сложности или нажимаете «Сохранить в PDF». Поэтому одинаковый филворд ребёнку не достанется дважды, а готовых заданий хватит на месяцы занятий. Достаточно выбрать уровень и распечатать лист на обычном принтере в формате A4.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Филворд для детей 5, 6 и 7 лет — это не только увлекательная игра, но и эффективный тренажёр чтения, внимания и усидчивости. Ребёнок ищет слова, спрятанные в сетке из букв, и обводит их карандашом. Чтобы найти слово, малышу приходится прочитывать буквы подряд, сравнивать их с тем, что он ищет, удерживать внимание на сетке — а значит, навык чтения закрепляется естественно и без принуждения.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Что такое филворд и чем он отличается от кроссворда",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Филворд (его также называют «венгерский кроссворд» или «поле слов») — это прямоугольная сетка, плотно заполненная буквами, среди которых спрятаны слова. В отличие от обычного кроссворда, здесь не нужно отгадывать слова по описанию: все слова уже есть в сетке, их нужно просто найти и обвести. Это делает филворд идеальным заданием для дошкольника, который только учится читать: ребёнок работает с готовыми словами, а не с абстрактными определениями.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Чем полезен филворд для дошкольника",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Навык чтения — ребёнок многократно прочитывает буквы в сетке, чтение тренируется в игровой форме и доходит до автоматизма", style = MaterialTheme.typography.bodySmall)
                    Text("• Зрительное внимание и концентрация — малыш учится удерживать взгляд на поле, не отвлекаться и доводить задание до конца", style = MaterialTheme.typography.bodySmall)
                    Text("• Зрительная память — ребёнок запоминает образ слова целиком, а это основа быстрого чтения", style = MaterialTheme.typography.bodySmall)
                    Text("• Усидчивость и самостоятельность — филворд можно решать одному, без постоянной помощи взрослого", style = MaterialTheme.typography.bodySmall)
                    Text("• Расширение словарного запаса — слова понятны дошкольнику и связаны с привычными темами: животные, еда, игрушки, природа", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Уровни сложности",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Лёгкий — сетка 7×7, пять коротких слов, спрятанных только по горизонтали (слева направо). Идеально для первого филворда ребёнку 5 лет.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Средний — сетка 9×9, шесть слов по горизонтали и вертикали.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Сложный — сетка 11×11, восемь слов разной длины.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Суперсложный — сетка 13×13, десять слов, включая длинные (например, ЧЕРЕПАХА). Хороший вызов для первоклассника.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Картинки-подсказки и лист с ответами",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Для самых маленьких есть режим с картинками-подсказками: рядом с сеткой показаны изображения предметов, названия которых нужно найти. Так ребёнок понимает, какие именно слова искать, и чтение даётся легче. Это отличный вариант для детей 4–5 лет, которые ещё неуверенно читают.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "К каждому филворду можно вывести отдельный лист с ответами — на нём показано, где находятся все спрятанные слова. Родителю не нужно самому искать слова, чтобы проверить ребёнка: достаточно заглянуть в готовый ключ.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как филворд помогает научить ребёнка читать",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Филворд — один из самых мягких способов научить читать: ребёнок не «учит уроки», а играет, при этом всё равно читает буквы и слова десятки раз за одно занятие. Чем чаще малыш прочитывает слова, тем быстрее переходит от чтения по слогам к чтению целыми словами. Распечатанные филворды удобно использовать как ежедневную короткую тренировку — 10–15 минут в день дают заметный результат уже через несколько недель.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Советы родителям",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Начинайте с лёгкого уровня и постепенно усложняйте — успех мотивирует ребёнка", style = MaterialTheme.typography.bodySmall)
                    Text("• Проговаривайте найденные слова вслух, чтобы связать зрительный образ со звучанием", style = MaterialTheme.typography.bodySmall)
                    Text("• Не торопите ребёнка: филворд — это не гонка, а спокойная тренировка внимания", style = MaterialTheme.typography.bodySmall)
                    Text("• Хвалите за каждое найденное слово и обводите его ярким карандашом", style = MaterialTheme.typography.bodySmall)
                    Text("• Чередуйте филворды с другими заданиями, чтобы занятия не приедались", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Где использовать",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Дома — для ежедневных коротких занятий", style = MaterialTheme.typography.bodySmall)
                    Text("• В детском саду — воспитателям для групповых и индивидуальных занятий", style = MaterialTheme.typography.bodySmall)
                    Text("• У логопеда и репетитора — как раздаточный материал для закрепления трудных звуков", style = MaterialTheme.typography.bodySmall)
                    Text("• В дороге, поликлинике, кафе — распечатанный лист займёт ребёнка с пользой", style = MaterialTheme.typography.bodySmall)
                    Text("• На детских праздниках и в развивающих кружках", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "С какими заданиями сочетать",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Филворд хорошо работает в связке с другими развивающими заданиями. Для обучения чтению добавьте слоговые таблицы и упражнение «Собери слово из слогов». Чтобы поставить руку перед школой, чередуйте филворд с прописями и графическим диктантом. А для разнообразия попробуйте ребусы — они тоже тренируют чтение и логику.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
