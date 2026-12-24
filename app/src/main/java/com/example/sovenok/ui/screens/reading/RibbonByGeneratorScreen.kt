package com.example.sovenok.ui.screens.reading

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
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
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.RibbonByPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RibbonByGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(RibbonByConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    
    LaunchedEffect(config) {
        delay(300)
        previewPages = RibbonByPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Стужка літар") },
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
                        val result = PdfExporter.exportRibbonBy(context, config)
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
                        Text("Что печатаем", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.mode == RibbonByMode.DESK, onClick = { config = config.copy(mode = RibbonByMode.DESK) })
                                Column {
                                    Text("Лента на парту")
                                    Text("вся лента на одном листе с подсказками", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.mode == RibbonByMode.BOARD, onClick = { config = config.copy(mode = RibbonByMode.BOARD) })
                                Column {
                                    Text("Лента на доску")
                                    Text("крупные буквы на 4 листах, повесить в ряд", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.mode == RibbonByMode.COLORING, onClick = { config = config.copy(mode = RibbonByMode.COLORING) })
                                Column {
                                    Text("Раскрась ленту букв")
                                    Text("задание + ответы", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.mode == RibbonByMode.MISSING, onClick = { config = config.copy(mode = RibbonByMode.MISSING) })
                                Column {
                                    Text("Впиши пропущенные буквы")
                                    Text("задание + ответы", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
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
                        Text("Буквы", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.case == RibbonByCase.BOTH, onClick = { config = config.copy(case = RibbonByCase.BOTH) }, label = { Text("Аа") })
                            FilterChip(selected = config.case == RibbonByCase.UPPERCASE, onClick = { config = config.copy(case = RibbonByCase.UPPERCASE) }, label = { Text("А") })
                            FilterChip(selected = config.case == RibbonByCase.LOWERCASE, onClick = { config = config.copy(case = RibbonByCase.LOWERCASE) }, label = { Text("а") })
                        }
                    }
                }
            }

            if (config.mode == RibbonByMode.MISSING || config.mode == RibbonByMode.COLORING) {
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
                                Text("Добавить отдельный лист с ответами")
                            }

                            if (config.mode == RibbonByMode.MISSING) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Сколько букв спрятать:", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = config.missingCount == MissingByCount.EIGHT, onClick = { config = config.copy(missingCount = MissingByCount.EIGHT) }, label = { Text("8") })
                                    FilterChip(selected = config.missingCount == MissingByCount.SIXTEEN, onClick = { config = config.copy(missingCount = MissingByCount.SIXTEEN) }, label = { Text("16") })
                                    FilterChip(selected = config.missingCount == MissingByCount.ALL, onClick = { config = config.copy(missingCount = MissingByCount.ALL) }, label = { Text("Все") })
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = config.showHint, onCheckedChange = { config = config.copy(showHint = it) })
                                    Text("Подсказка: «Эти буквы потерялись»")
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        config = config.copy(seed = System.currentTimeMillis())
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Обновить")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Сгенерировать новый вариант")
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
                        Text("Фон листа", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = config.bgColor == RibbonBgByColor.WHITE, 
                                onClick = { config = config.copy(bgColor = RibbonBgByColor.WHITE) }, 
                                label = { Text("Белый (экономия краски)") }
                            )
                            FilterChip(
                                selected = config.bgColor == RibbonBgByColor.PEACH, 
                                onClick = { config = config.copy(bgColor = RibbonBgByColor.PEACH) }, 
                                label = { Text("Цветной") }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Все листы альбомные. При печати выберите масштаб 100%.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Button(
                    onClick = onPlayInteractive,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Решать на телефоне")
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(RibbonByPdfDrawer.PAGE_WIDTH / RibbonByPdfDrawer.PAGE_HEIGHT)
                    ) { page ->
                        if (page < previewPages.size) {
                            ZoomableImage(
                                bitmap = previewPages[page],
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ElevatedCard(
                        onClick = { showInfoSheet = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Как заниматься по ленте",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Советы для родителей и педагогов",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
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
                    Text("Стужка літар — распечатаць для пачатковай школы", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Генератар друкуе стужку літар і гукаў, як у буквары для 1 класа: усе 32 літары ў адной табліцы, разкладзеныя па гуках. Галосныя — на чырвоным, зычныя — звонкія зверху, глухія знізу, заўсёды цвёрдыя сінім, заўсёды мяккія зялёным.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Як уладкавана стужка", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Галосныя — на чырвоным полі. Верхні рад — А, О, У, Ы, Э: пасля іх зычныя гучаць цвёрда. Ніжні рад — Я, Ё, Ю, І, Е: пасля іх зычныя гучаць мякка.\n\n" +
                        "Звонкія і глухія зычныя. Над зычнымі стаіць званочак 🔔 — гэта звонкія, унізе навушнікі 🎧 — глухія. Пары стаяць адна над адной: Б і П, В і Ф, Г і К, Д і Т, Ж і Ш, З і С.\n\n" +
                        "Непарныя зычныя: звонкія Л, М, Н, Р, Й — толькі ў верхнім радзе, глухія Х, Ц, Ч, Щ — толькі ў ніжнім.\n\n" +
                        "Цвёрдыя і мяккія. Ж, Ш, Ц — заўсёды цвёрдыя, клетка сіняя. Й, Ч, Щ — заўсёды мяккія, клетка зялёная. Астатнія зычныя бываюць і цвёрдымі, і мяккімі — клетка сіне-зялёная.\n\n" +
                        "Ь і Ъ гукаў не абазначаюць — белая клетка.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Віды лістоў", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "• Стужка на парту — уся стужка на адным альбомным лісце A4 з падказкамі: што значыць кожны колер і значок. Зручна пакласці на стол або ўклеіць у сшытак.\n\n" +
                        "• Стужка на дошку — буйныя літары на чатырох лістах: галосныя, звонкія непарныя, пары звонкі — глухі, глухія непарныя з Ь і Ъ. Лісты вешаюцца ў рад і складваюцца ў доўгую стужку для класа.\n\n" +
                        "• Расфарбуй стужку літар — контур стужкі. Дзіця сама расфарбоўвае клеткі па правілах і так запамінае, якая літара да якой групы адносіцца. На другім лісце — адказ.\n\n" +
                        "• Упішы прапушчаныя літары — каляровая стужка, дзе схаваны 8, 16 ці ўсе 32 літары. Колер клеткі і суседзі падказваюць, якая літара павінна стаяць. Можна паказаць згубленыя літары пад стужкай. Адказы — на другім лісце.\n\n" +
                        "Літары можна друкаваць парай «Аа», толькі вялікімі ці толькі малымі.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Для якога ўзросту", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "5–6 гадоў — стужка на сцяне каля стала. Дзіця прывыкае, што галосныя «чырвоныя», і сама пачынае паказваць іх у словах.\n\n" +
                        "1 клас — галоўны памочнік пры гукавым аналізе: вучань шукае літару на стужцы і адразу бачыць, звонкі гук ці глухі, цвёрды ці мяккі.\n\n" +
                        "2–3 клас — заданні «Расфарбуй» і «Упішы» для паўтарэння парных зычных і правілаў аб цвёрдасці і мяккасці.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Парады бацькам і настаўнікам", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "• Павесьце стужку там, дзе дзіця робіць урокі, — да яе будуць звяртацца часцей, чым да падручніка.\n\n" +
                        "• Пачніце з галосных: знайдзіце на стужцы ўсе чырвоныя клеткі і разам іх «спявайце».\n\n" +
                        "• Звонкія і глухія правярайце далонню на горле: на звонкіх горло дрыжыць, на глухіх — не.\n\n" +
                        "• «Упішы прапушчаныя літары» пачынайце з 8 літар і падказкай, потым пераходзьце да 16 і да ўсёй стужкі.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
