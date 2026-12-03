package com.brdstudio.followup.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.brdstudio.followup.util.Images
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
private fun rememberAbout(dir: File, name: String): ImageBitmap? {
    val state = produceState<ImageBitmap?>(initialValue = null, dir, name) {
        value = withContext(Dispatchers.IO) { Images.load(dir, name) }
    }
    return state.value
}

/** Small preview, tap to open it full size. */
@Composable
fun AboutThumb(dir: File, name: String, onClick: () -> Unit) {
    val bmp = rememberAbout(dir, name)
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp, max = 160.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(LineGrey)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "About page picture",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 160.dp)
            )
        } else {
            Text("Picture not found", fontSize = 12.sp, color = Muted)
        }
    }
}

/** Full-size view; long pictures scroll. */
@Composable
fun AboutViewer(dir: File, name: String, onClose: () -> Unit) {
    val bmp = rememberAbout(dir, name)
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onClose) { Text("Close", color = Color.White) }
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "About page picture",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text("Picture not found", color = Color.White)
                }
            }
        }
    }
}

/** Edit-screen block: preview plus add, change and remove. */
@Composable
fun AboutImageRow(
    dir: File,
    name: String,
    onPick: () -> Unit,
    onRemove: () -> Unit,
    onOpen: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("PostPilot About page picture", fontSize = 12.sp, color = Muted)
        if (name.isNotEmpty()) AboutThumb(dir, name, onOpen)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onPick) {
                Text(if (name.isEmpty()) "Add picture" else "Change picture")
            }
            if (name.isNotEmpty()) {
                OutlinedButton(onClick = onRemove) { Text("Remove") }
            }
        }
    }
}
