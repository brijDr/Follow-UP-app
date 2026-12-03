package com.brdstudio.followup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.brdstudio.followup.util.Auth

@Composable
fun LockScreen(
    title: String,
    message: String,
    activity: FragmentActivity,
    onUnlocked: () -> Unit,
    onBack: (() -> Unit)?
) {
    var note by remember { mutableStateOf("") }
    var asked by remember { mutableStateOf(false) }

    fun ask() {
        Auth.ask(
            activity = activity,
            title = title,
            subtitle = "Fingerprint, face or phone PIN",
            onSuccess = onUnlocked,
            onCancel = { note = it }
        )
    }

    LaunchedEffect(Unit) {
        if (!asked) {
            asked = true
            ask()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(LocalAppColors.current.lockBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                Modifier
                    .size(88.dp)
                    .background(LocalAppColors.current.lockCircle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = LocalAppColors.current.lockAccent,
                    modifier = Modifier.size(46.dp)
                )
            }
            Text(title, color = LocalAppColors.current.lockText, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                message,
                color = LocalAppColors.current.lockMuted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = { ask() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LocalAppColors.current.lockAccent,
                    contentColor = LocalAppColors.current.lockBg
                )
            ) {
                Text("Unlock", fontWeight = FontWeight.Bold)
            }
            if (note.isNotBlank()) {
                Text(note, color = LocalAppColors.current.lockMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
            if (onBack != null) {
                TextButton(onClick = onBack) {
                    Text("Back to home", color = LocalAppColors.current.lockMuted, fontSize = 13.sp)
                }
            }
        }
    }
}
