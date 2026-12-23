package com.example.sovenok.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sovenok.data.AppContent
import com.example.sovenok.data.Category
import com.example.sovenok.data.IconStyle
import com.example.sovenok.data.LocaleManager
import com.example.sovenok.ui.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCategoryClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val layout by vm.layout.collectAsState()
    val compact = layout.iconStyle == IconStyle.COMPACT

    val currentLang by LocaleManager.getLanguageFlow(context).collectAsState(initial = LocaleManager.Language.RU)
    val categories = remember(layout, currentLang) {
        AppContent.getCategories(currentLang)
            .filterNot { layout.hidden.contains(it.id) }
            .sortedBy { layout.order.indexOf(it.id) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Совёнок") },
                actions = {
                    IconButton(onClick = { vm.toggleStyle() }) {
                        Icon(
                            if (compact) Icons.Default.ViewDay else Icons.Default.ViewCompact,
                            contentDescription = if (compact) "Обычные иконки" else "Уменьшенные иконки"
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Настройки")
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories, key = { it.id }) { category ->
                CategoryTile(category = category, compact = compact, onClick = { onCategoryClick(category.id) })
            }
        }
    }
}

@Composable
private fun CategoryTile(category: Category, compact: Boolean, onClick: () -> Unit) {
    val enabled = category.isReady
    val surfaceColor = MaterialTheme.colorScheme.surface
    val disabledColor = Color(0xFFBDBDBD)
    val badgeColor = Color(0xFFFF9800)
    
    if (compact) {
        ElevatedCard(
            onClick = { if (enabled) onClick() },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = if (enabled) MaterialTheme.colorScheme.primary else disabledColor
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (enabled) MaterialTheme.colorScheme.onSurface else disabledColor
                    )
                }
                if (!enabled) {
                    Text(
                        text = "Скоро",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(badgeColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    } else {
        ElevatedCard(
            onClick = { if (enabled) onClick() },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(140.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = if (enabled) MaterialTheme.colorScheme.primary else disabledColor
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        color = if (enabled) MaterialTheme.colorScheme.onSurface else disabledColor
                    )
                }
                if (!enabled) {
                    Text(
                        text = "Скоро",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(badgeColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
