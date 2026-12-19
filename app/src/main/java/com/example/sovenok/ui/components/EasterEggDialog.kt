package com.example.sovenok.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import java.io.File

@Composable
fun EasterEggDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выпуск 2016 🎓") },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            offset += pan
                        }
                    }
            ) {
                Image(
                    painter = rememberAsyncImagePainter(
                        model = File(context.filesDir, "81.jpg").also { file ->
                            if (!file.exists()) {
                                context.assets.open("81.jpg").use { input ->
                                    file.outputStream().use { output -> input.copyTo(output) }
                                }
                            }
                        },
                        builder = {
                            crossfade(true)
                            // загружаем в полном разрешении
                            size(coil.size.Size.ORIGINAL)
                        }
                    ),
                    contentDescription = "Выпуск 2016",
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y
                        )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                scale = 1f; offset = Offset.Zero
                onDismiss()
            }) { Text("Закрыть") }
        }
    )
}
