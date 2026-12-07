package com.brdstudio.followup.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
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
import com.brdstudio.followup.data.Repo
import com.brdstudio.followup.model.Customer
import com.brdstudio.followup.model.InqStatus
import com.brdstudio.followup.model.Inquiry
import com.brdstudio.followup.model.Kind
import com.brdstudio.followup.model.Pc
import com.brdstudio.followup.model.PcType
import com.brdstudio.followup.util.Reminder
import com.brdstudio.followup.util.showDate
import com.brdstudio.followup.util.todayStart

private fun timeText(hour: Int, minute: Int): String {
    val h12 = if (hour % 12 == 0) 12 else hour % 12
    return "%d:%02d %s".format(h12, minute, if (hour < 12) "am" else "pm")
}

@Composable
fun InquiryScreen(
    repo: Repo,
    onOpen: (String) -> Unit,
    onAdd: () -> Unit
) {
    val context = LocalContext.current
    val s = repo.data.settings
    val all = repo.data.inquiries

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<InqStatus?>(InqStatus.OPEN) }
    var timeOpen by remember { mutableStateOf(false) }

    fun turnOn() {
        repo.settings { it.copy(inquiryReminder = true) }
        Reminder.schedule(context, repo.data.settings)
    }

    val askNotifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(
                context,
                "Reminder is on, but notifications are blocked for this app",
                Toast.LENGTH_LONG
            ).show()
        }
        turnOn()
    }

    val list = all
        .filter { q ->
            query.isBlank() ||
                q.name.contains(query, true) ||
                q.place.contains(query, true) ||
                q.reference.contains(query, true) ||
                q.phone.contains(query, true)
        }
        .filter { q -> filter == null || q.status == filter }
        .sortedWith(
            compareBy(
                { q -> if (q.status == InqStatus.OPEN) 0 else 1 },
                { q -> if (q.followUp > 0L) q.followUp else Long.MAX_VALUE },
                { q -> -q.createdAt }
            )
        )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = Teal,
                contentColor = OnAccent
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add inquiry")
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Text("Inquiries", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink) }

            item {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Daily reminder", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                                Text(
                                    "A notification every day listing the open inquiries",
                                    fontSize = 12.sp,
                                    color = Muted
                                )
                            }
                            Switch(
                                checked = s.inquiryReminder,
                                onCheckedChange = { on ->
                                    if (on) {
                                        if (Build.VERSION.SDK_INT >= 33 && !Reminder.notificationsAllowed(context)) {
                                            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            turnOn()
                                        }
                                    } else {
                                        repo.settings { it.copy(inquiryReminder = false) }
                                        Reminder.schedule(context, repo.data.settings)
                                    }
                                }
                            )
                        }
                        if (s.inquiryReminder) {
                            OutlinedButton(onClick = { timeOpen = true }) {
                                Text("Remind me at ${timeText(s.inquiryHour, s.inquiryMinute)}")
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search name, place, reference or phone") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("Open ${all.count { it.status == InqStatus.OPEN }}", filter == InqStatus.OPEN) {
                        filter = InqStatus.OPEN
                    }
                    Chip("Demo accepted ${all.count { it.status == InqStatus.DEMO_ACCEPTED }}", filter == InqStatus.DEMO_ACCEPTED) {
                        filter = InqStatus.DEMO_ACCEPTED
                    }
                    Chip("Not interested ${all.count { it.status == InqStatus.NOT_INTERESTED }}", filter == InqStatus.NOT_INTERESTED) {
                        filter = InqStatus.NOT_INTERESTED
                    }
                    Chip("All ${all.size}", filter == null) { filter = null }
                }
            }

            if (list.isEmpty()) {
                item {
                    AppCard {
                        Text(
                            if (all.isEmpty()) {
                                "No inquiry yet. Use the + button when someone asks about PostPilot."
                            } else {
                                "Nothing matches this search or filter."
                            },
                            fontSize = 13.sp,
                            color = Muted
                        )
                    }
                }
            }

            items(list.size) { i ->
                val q = list[i]
                AppCard(Modifier.clickable { onOpen(q.id) }) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    q.name.ifBlank { "Unnamed" },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Ink,
                                    modifier = Modifier.weight(1f)
                                )
                                InquiryPill(q.status)
                            }
                            if (q.place.isNotBlank()) {
                                Text("Place: ${q.place}", fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 4.dp))
                            }
                            if (q.reference.isNotBlank()) {
                                Text("Reference: ${q.reference}", fontSize = 12.sp, color = Muted)
                            }
                            if (q.phone.isNotBlank()) {
                                Text("Mobile: ${q.phone}", fontSize = 12.sp, color = Muted)
                            }
                            Text(
                                if (q.followUp > 0L) {
                                    "Follow up ${showDate(q.followUp)}"
                                } else {
                                    "Added ${showDate(q.createdAt)}"
                                },
                                fontSize = 11.sp,
                                color = if (q.followUp in 1 until todayStart() + 24L * 60 * 60 * 1000 &&
                                    q.status == InqStatus.OPEN
                                ) {
                                    AmberFg
                                } else {
                                    Muted
                                },
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        if (q.phone.isNotBlank()) {
                            IconButton(onClick = {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + q.phone))
                                    )
                                } catch (_: Throwable) {
                                }
                            }) {
                                Icon(Icons.Default.Call, contentDescription = "Call", tint = Teal)
                            }
                        }
                    }
                }
            }
            item { Column(Modifier.height(72.dp)) {} }
        }
    }

    if (timeOpen) {
        val state = rememberTimePickerState(
            initialHour = s.inquiryHour,
            initialMinute = s.inquiryMinute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { timeOpen = false },
            title = { Text("Remind me at") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TimePicker(state = state)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    repo.settings { it.copy(inquiryHour = state.hour, inquiryMinute = state.minute) }
                    Reminder.schedule(context, repo.data.settings)
                    timeOpen = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { timeOpen = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun InquiryPill(status: InqStatus) {
    val (bg, fg, label) = when (status) {
        InqStatus.OPEN -> Triple(AmberBg, AmberFg, "OPEN")
        InqStatus.DEMO_ACCEPTED -> Triple(GreenBg, GreenFg, "DEMO ACCEPTED")
        InqStatus.NOT_INTERESTED -> Triple(RedBg, RedFg, "NOT INTERESTED")
    }
    Box(
        Modifier
            .background(bg, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}

@Composable
fun EditInquiryScreen(
    repo: Repo,
    inquiryId: String?,
    onDone: () -> Unit
) {
    val existing = inquiryId?.let { repo.inquiry(it) }

    var name by remember(inquiryId) { mutableStateOf(existing?.name ?: "") }
    var reference by remember(inquiryId) { mutableStateOf(existing?.reference ?: "") }
    var phone by remember(inquiryId) { mutableStateOf(existing?.phone ?: "") }
    var place by remember(inquiryId) { mutableStateOf(existing?.place ?: "") }
    var note by remember(inquiryId) { mutableStateOf(existing?.note ?: "") }
    var status by remember(inquiryId) { mutableStateOf(existing?.status ?: InqStatus.OPEN) }
    var followUp by remember(inquiryId) { mutableStateOf(existing?.followUp ?: 0L) }
    var deleteOpen by remember { mutableStateOf(false) }

    val linked = existing?.customerId?.takeIf { it.isNotEmpty() }?.let { repo.customer(it) }
    var machineId by remember(inquiryId) { mutableStateOf(linked?.pcs?.firstOrNull()?.machineId ?: "") }
    var demoStart by remember(inquiryId) {
        mutableStateOf(linked?.demoStart?.takeIf { it > 0L } ?: todayStart())
    }
    val isDemo = status == InqStatus.DEMO_ACCEPTED

    Scaffold { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (existing == null) "New inquiry" else "Edit inquiry",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )
                    TextButton(onClick = onDone) { Text("Cancel") }
                }
            }
            item { TextFieldRow("Customer name", name) { name = it } }
            item { TextFieldRow("Reference (who told them about PostPilot)", reference) { reference = it } }
            item { PhoneField("Mobile number", phone) { phone = it } }
            item { TextFieldRow("Place (town or area name)", place) { place = it } }
            item {
                Column {
                    Text("Status", fontSize = 12.sp, color = Muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("Open", status == InqStatus.OPEN) { status = InqStatus.OPEN }
                        Chip("Demo accepted", status == InqStatus.DEMO_ACCEPTED) { status = InqStatus.DEMO_ACCEPTED }
                        Chip("Not interested", status == InqStatus.NOT_INTERESTED) { status = InqStatus.NOT_INTERESTED }
                    }
                }
            }
            if (isDemo) {
                item { SectionTitle("Demo details") }
                item { TextFieldRow("Machine ID", machineId) { machineId = it } }
                item { DateField("Demo start date", demoStart) { demoStart = it } }
            }
            item { DateField("Follow-up date (optional)", followUp) { followUp = it } }
            if (followUp > 0L) {
                item {
                    TextButton(onClick = { followUp = 0L }) { Text("Clear follow-up date") }
                }
            }
            item { TextFieldRow("Note", note) { note = it } }
            item {
                Button(
                    onClick = {
                        val base = existing ?: Inquiry()
                        var customerId = base.customerId
                        if (isDemo) {
                            // Demo accepted: create the demo customer once, then keep it in step with this entry.
                            val c = linked ?: Customer(kind = Kind.DEMO, planMonths = 6)
                            val mid = machineId.trim()
                            val pcs = if (c.pcs.isEmpty()) {
                                listOf(Pc(label = "PC 1", type = PcType.MAIN, machineId = mid))
                            } else {
                                c.pcs.mapIndexed { i, pc -> if (i == 0) pc.copy(machineId = mid) else pc }
                            }
                            val saved = c.copy(
                                shopName = name.trim(),
                                city = place.trim(),
                                phone = phone.trim(),
                                kind = Kind.DEMO,
                                demoStart = demoStart,
                                pcs = pcs
                            )
                            repo.upsert(saved)
                            customerId = saved.id
                        }
                        repo.upsertInquiry(
                            base.copy(
                                name = name.trim(),
                                reference = reference.trim(),
                                phone = phone.trim(),
                                place = place.trim(),
                                note = note.trim(),
                                status = status,
                                followUp = followUp,
                                customerId = customerId
                            )
                        )
                        onDone()
                    },
                    enabled = (name.isNotBlank() || phone.isNotBlank()) &&
                        (!isDemo || machineId.isNotBlank()),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }
            if (existing != null) {
                item {
                    OutlinedButton(onClick = { deleteOpen = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Delete inquiry", color = RedFg)
                    }
                }
            }
            item { Column(Modifier.height(24.dp)) {} }
        }
    }

    if (deleteOpen && existing != null) {
        AlertDialog(
            onDismissRequest = { deleteOpen = false },
            title = { Text("Delete this inquiry?") },
            text = { Text("${existing.name.ifBlank { "This inquiry" }} will be removed from this phone.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteOpen = false
                    repo.deleteInquiry(existing.id)
                    onDone()
                }) { Text("Delete", color = RedFg) }
            },
            dismissButton = { TextButton(onClick = { deleteOpen = false }) { Text("Cancel") } }
        )
    }
}
