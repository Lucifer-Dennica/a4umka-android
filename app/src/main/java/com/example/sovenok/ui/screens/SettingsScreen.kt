package com.example.sovenok.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sovenok.data.IconStyle
import com.example.sovenok.data.SettingsRepository
import com.example.sovenok.ui.HomeViewModel
import com.example.sovenok.ui.components.ParentalGate
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { SettingsRepository(context.applicationContext) }
    val layout by vm.layout.collectAsState()

    var gatePassed by remember { mutableStateOf(false) }
    var gateDismissed by remember { mutableStateOf(false) }
    val showLabels by repository.showLabels.collectAsState(initial = true)

    if (!gatePassed && !gateDismissed) {
        ParentalGate(
            onPassed = { gatePassed = true },
            onCancel = { gateDismissed = true; onBack() }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Показывать подписи разделов", style = MaterialTheme.typography.bodyLarge)
                    Text("Если выключено, на главном экране останутся только иконки", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = showLabels, onCheckedChange = { value -> scope.launch { repository.setShowLabels(value) } })
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Компактные иконки разделов", style = MaterialTheme.typography.bodyLarge)
                    Text("На главном экране карточки станут компактнее", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = layout.iconStyle == IconStyle.COMPACT, onCheckedChange = { vm.toggleStyle() })
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Компактные карточки заданий", style = MaterialTheme.typography.bodyLarge)
                    Text("Внутри разделов показывать только название", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = layout.compactTasks, onCheckedChange = { vm.toggleCompactTasks() })
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Строка поиска в разделах", style = MaterialTheme.typography.bodyLarge)
                    Text("Показывать поле поиска по названию задания", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = layout.searchEnabled, onCheckedChange = { vm.toggleSearchEnabled() })
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { vm.reset() }) { Text("Вернуть всё по умолчанию") }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            Text("О приложении", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Совёнок — генератор развивающих заданий для школьников.", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Версия 1.0", style = MaterialTheme.typography.bodySmall)
        }
    }
}
