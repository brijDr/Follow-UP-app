package com.brdstudio.followup.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.brdstudio.followup.data.Repo
import com.brdstudio.followup.util.Auth
import com.brdstudio.followup.util.Backup
import com.brdstudio.followup.util.showDateTime

@Composable
fun BackupScreen(repo: Repo, activity: FragmentActivity) {
    val context = LocalContext.current
    val s = repo.data.settings
    val canLock = Auth.canLock(context)

    var pendingRestore by remember { mutableStateOf<Uri?>(null) }
    var mainRateText by remember { mutableStateOf(s.mainRate.toString()) }
    var addonRateText by remember { mutableStateOf(s.addonRate.toString()) }
    var demoDaysText by remember { mutableStateOf(s.demoDays.toString()) }

    fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()

    val createBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        Backup.remember(context, uri)
        if (Backup.write(context, uri, repo.exportJson())) {
            repo.markBackedUp(uri.toString(), Backup.nameOf(context, uri), System.currentTimeMillis())
            toast("Backup saved")
        } else {
            toast("Could not write the backup file")
        }
    }

    val pickRestore = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pendingRestore = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Backup and security", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Theme", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                        themeChoices.forEach { choice ->
                            ThemeRow(
                                choice = choice,
                                selected = s.theme == choice.id,
                                onClick = { repo.settings { it.copy(theme = choice.id) } }
                            )
                        }
                    }
                }
            }

            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Google Drive backup", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text(
                            "The backup is one small JSON file. Choose Drive in the picker and it " +
                                "goes to your Google account; after that one tap updates the same file.",
                            fontSize = 12.sp,
                            color = Muted
                        )
                        InfoRow("Backup file", s.backupName.ifBlank { "Not chosen yet" })
                        InfoRow("Last backup", showDateTime(s.lastBackup))
                        InfoRow("Holds", "Customers, PCs, versions, payments")
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val saved = s.backupUri
                                    if (saved.isBlank()) {
                                        createBackup.launch(Backup.suggestedFileName())
                                    } else {
                                        val uri = Uri.parse(saved)
                                        if (Backup.write(context, uri, repo.exportJson())) {
                                            repo.markBackedUp(saved, s.backupName, System.currentTimeMillis())
                                            toast("Backup updated")
                                        } else {
                                            toast("Could not reach that file, choose it again")
                                            createBackup.launch(Backup.suggestedFileName())
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Teal)
                            ) { Text("Back up now") }
                            OutlinedButton(
                                onClick = { pickRestore.launch(arrayOf("application/json", "*/*")) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Restore") }
                        }
                        OutlinedButton(
                            onClick = { createBackup.launch(Backup.suggestedFileName()) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Choose a different file or account") }
                    }
                }
            }

            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Automatic backup", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                        SwitchRow("Back up once a day when the app opens", s.backupOnOpen) { v ->
                            repo.settings { it.copy(backupOnOpen = v) }
                        }
                        SwitchRow("Back up after every change", s.backupAfterChange) { v ->
                            repo.settings { it.copy(backupAfterChange = v) }
                        }
                        if (s.backupUri.isBlank()) {
                            Text(
                                "Choose a backup file first for these to work.",
                                fontSize = 11.sp,
                                color = AmberFg
                            )
                        }
                    }
                }
            }

            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Lock", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                        if (!canLock) {
                            Text(
                                "This phone has no fingerprint, face or PIN set up, so the lock " +
                                    "cannot be used yet. Set a screen lock in phone settings.",
                                fontSize = 12.sp,
                                color = AmberFg
                            )
                        }
                        SwitchRow("Fingerprint lock on My Account", s.lockAccount) { v ->
                            repo.settings { it.copy(lockAccount = v) }
                        }
                        SwitchRow("Lock the whole app at start", s.lockWholeApp) { v ->
                            repo.settings { it.copy(lockWholeApp = v) }
                        }
                        SwitchRow("Hide My Account in screenshots", s.hideOnScreenshots) { v ->
                            repo.settings { it.copy(hideOnScreenshots = v) }
                        }
                        HorizontalDivider(Modifier.padding(vertical = 4.dp), color = LineGrey)
                        Text("Lock again after", fontSize = 13.sp, color = Muted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Chip("1 min", s.autoLockMinutes == 1) {
                                repo.settings { it.copy(autoLockMinutes = 1) }
                            }
                            Chip("5 min", s.autoLockMinutes == 5) {
                                repo.settings { it.copy(autoLockMinutes = 5) }
                            }
                            Chip("15 min", s.autoLockMinutes == 15) {
                                repo.settings { it.copy(autoLockMinutes = 15) }
                            }
                        }
                    }
                }
            }

            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Rates", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                        TextFieldRow(
                            "Main CAM PC, per 6 months (₹)",
                            mainRateText,
                            numeric = true
                        ) { v ->
                            mainRateText = v.filter { c -> c.isDigit() }
                            mainRateText.toIntOrNull()?.let { n ->
                                repo.settings { it.copy(mainRate = n) }
                            }
                        }
                        TextFieldRow(
                            "Shop floor add-on, per 6 months (₹)",
                            addonRateText,
                            numeric = true
                        ) { v ->
                            addonRateText = v.filter { c -> c.isDigit() }
                            addonRateText.toIntOrNull()?.let { n ->
                                repo.settings { it.copy(addonRate = n) }
                            }
                        }
                        TextFieldRow(
                            "Free demo days",
                            demoDaysText,
                            numeric = true
                        ) { v ->
                            demoDaysText = v.filter { c -> c.isDigit() }
                            demoDaysText.toIntOrNull()?.let { n ->
                                repo.settings { it.copy(demoDays = n) }
                            }
                        }
                    }
                }
            }

            item {
                AppCard {
                    Column {
                        Text("Follow UP", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text(
                            "PostPilot customer and payment tracker. Nothing is sent anywhere; " +
                                "data lives on this phone and in the backup file you choose.",
                            fontSize = 12.sp,
                            color = Muted
                        )
                        Text(
                            "Made by Brijesh Bhanderi · Mo. 9408049509",
                            fontSize = 12.sp,
                            color = Muted,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
            item { Column(Modifier.height(24.dp)) {} }
        }
    }

    val restoreUri = pendingRestore
    if (restoreUri != null) {
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text("Restore from this file?") },
            text = {
                Text(
                    "Everything now in the app will be replaced by what is in " +
                        "${Backup.nameOf(context, restoreUri)}."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val text = Backup.read(context, restoreUri)
                    pendingRestore = null
                    if (text == null) {
                        toast("Could not read that file")
                    } else if (repo.importJson(text)) {
                        toast("Restored")
                    } else {
                        toast("That file is not a Follow UP backup")
                    }
                }) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ThemeRow(choice: ThemeChoice, selected: Boolean, onClick: () -> Unit) {
    val p = paletteOf(choice.id)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Teal else LineGrey,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(p.bg)
                .border(1.dp, p.line, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(p.accent)
            )
        }
        Column(Modifier.weight(1f)) {
            Text(choice.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Text(choice.note, fontSize = 12.sp, color = Muted)
        }
        if (selected) {
            Text("Selected", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Teal)
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = Ink, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
