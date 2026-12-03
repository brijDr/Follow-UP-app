package com.brdstudio.followup.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brdstudio.followup.data.Repo
import com.brdstudio.followup.model.Kind
import com.brdstudio.followup.model.PayMode
import com.brdstudio.followup.model.Payment
import com.brdstudio.followup.model.PcType
import com.brdstudio.followup.model.daysLeft
import com.brdstudio.followup.model.display
import com.brdstudio.followup.model.expiryAt
import com.brdstudio.followup.model.renewalAmount
import com.brdstudio.followup.model.shown
import com.brdstudio.followup.model.totalPaid
import com.brdstudio.followup.util.daysText
import com.brdstudio.followup.util.plusMonths
import com.brdstudio.followup.util.rupee
import com.brdstudio.followup.util.showDate
import com.brdstudio.followup.util.todayStart

@Composable
fun CustomerDetailScreen(
    repo: Repo,
    customerId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val s = repo.data.settings
    val customer = repo.customer(customerId)

    if (customer == null) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            Text("This customer is no longer here.", color = Ink)
            TextButton(onClick = onBack) { Text("Back") }
        }
        return
    }

    var payOpen by remember { mutableStateOf(false) }
    var deleteOpen by remember { mutableStateOf(false) }
    var viewing by remember { mutableStateOf("") }
    val sortedPayments = customer.payments.sortedByDescending { it.date }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        customer.display(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { deleteOpen = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RedFg)
                    }
                },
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(customer.shown(s))
                    val d = customer.daysLeft(s)
                    Text(
                        if (d == null) "  expiry not set" else "  ${daysText(d)}",
                        fontSize = 12.sp,
                        color = Muted
                    )
                }
            }

            item {
                AppCard {
                    Column {
                        InfoRow("Phone", customer.phone.ifBlank { "Not added" })
                        InfoRow("City", customer.city.ifBlank { "Not added" })
                        InfoRow("Plan", planText(customer.planMonths))
                        if (customer.kind == Kind.DEMO) {
                            InfoRow("Demo started", showDate(customer.demoStart))
                        }
                        InfoRow("Total paid", rupee(customer.totalPaid()))
                        InfoRow("One cycle is worth", rupee(customer.renewalAmount(s)))
                        InfoRow("Expires", showDate(customer.expiryAt(s)), bold = true)
                        if (customer.notes.isNotBlank()) {
                            HorizontalDivider(Modifier.padding(vertical = 6.dp), color = LineGrey)
                            Text(customer.notes, fontSize = 13.sp, color = Muted)
                        }
                    }
                }
            }

            item { SectionTitle("PCs and versions") }
            item {
                AppCard {
                    Column {
                        if (customer.pcs.isEmpty()) {
                            Text("No PC added yet. Use Edit to add them.", fontSize = 13.sp, color = Muted)
                        }
                        customer.pcs.forEachIndexed { index, pc ->
                            if (index > 0) {
                                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = LineGrey)
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    pc.label.ifBlank { "PC ${index + 1}" },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Ink
                                )
                                Text(
                                    "${if (pc.type == PcType.MAIN) "Main" else "Add-on"} · ${pc.version.ifBlank { "no version" }}",
                                    fontSize = 13.sp,
                                    color = Ink
                                )
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    if (pc.expiry > 0L) "Expires ${showDate(pc.expiry)}" else "Expiry not set",
                                    fontSize = 12.sp,
                                    color = Muted
                                )
                                Text(
                                    rupee(if (pc.type == PcType.MAIN) s.mainRate else s.addonRate),
                                    fontSize = 12.sp,
                                    color = Muted
                                )
                            }
                            if (pc.aboutImage.isNotEmpty()) {
                                Column(Modifier.padding(top = 8.dp)) {
                                    AboutThumb(repo.imageDir, pc.aboutImage) { viewing = pc.aboutImage }
                                }
                            }
                        }
                    }
                }
            }

            item { SectionTitle("Payment history") }
            if (customer.payments.isEmpty()) {
                item {
                    AppCard { Text("No payment recorded yet.", fontSize = 13.sp, color = Muted) }
                }
            }
            items(sortedPayments.size) { i ->
                val p = sortedPayments[i]
                AppCard {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(showDate(p.date), fontSize = 13.sp, color = Ink)
                            Text(
                                modeText(p.mode.name) + if (p.note.isBlank()) "" else " · ${p.note}",
                                fontSize = 12.sp,
                                color = Muted
                            )
                        }
                        Text(rupee(p.amount), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                        IconButton(onClick = { repo.deletePayment(customer.id, p.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete payment", tint = Muted)
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { payOpen = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal)
                    ) { Text("Record payment") }
                    OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                        Text("Edit details")
                    }
                }
            }
            item { Column(Modifier.height(24.dp)) {} }
        }
    }

    if (viewing.isNotEmpty()) {
        AboutViewer(repo.imageDir, viewing) { viewing = "" }
    }

    if (payOpen) {
        PaymentDialog(
            suggested = customer.renewalAmount(s),
            planMonths = customer.planMonths,
            onDismiss = { payOpen = false },
            onSave = { amount, date, mode, note, extend ->
                repo.addPayment(customer.id, Payment(date = date, amount = amount, mode = mode, note = note))
                if (extend) {
                    val fresh = repo.customer(customer.id)
                    if (fresh != null) {
                        val newPcs = fresh.pcs.map { pc ->
                            val from = if (pc.expiry > todayStart()) pc.expiry else todayStart()
                            pc.copy(expiry = plusMonths(from, fresh.planMonths))
                        }
                        repo.upsert(fresh.copy(kind = Kind.PAID, pcs = newPcs))
                    }
                }
                payOpen = false
            }
        )
    }

    if (deleteOpen) {
        AlertDialog(
            onDismissRequest = { deleteOpen = false },
            title = { Text("Remove this customer?") },
            text = { Text("${customer.display()} and all its payments will be deleted from this phone.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteOpen = false
                    repo.deleteCustomer(customer.id)
                    onBack()
                }) { Text("Delete", color = RedFg) }
            },
            dismissButton = {
                TextButton(onClick = { deleteOpen = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PaymentDialog(
    suggested: Int,
    planMonths: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Long, PayMode, String, Boolean) -> Unit
) {
    var amount by remember { mutableStateOf(if (suggested > 0) suggested.toString() else "") }
    var date by remember { mutableStateOf(todayStart()) }
    var mode by remember { mutableStateOf(PayMode.UPI) }
    var note by remember { mutableStateOf("") }
    var extend by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextFieldRow("Amount received", amount, numeric = true) { v ->
                    amount = v.filter { ch -> ch.isDigit() }
                }
                DateField("Payment date", date) { date = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("UPI", mode == PayMode.UPI) { mode = PayMode.UPI }
                    Chip("Cash", mode == PayMode.CASH) { mode = PayMode.CASH }
                    Chip("Bank", mode == PayMode.BANK) { mode = PayMode.BANK }
                }
                TextFieldRow("Note", note) { note = it }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = extend, onCheckedChange = { extend = it })
                    Text("Extend every PC by $planMonths months", fontSize = 13.sp, color = Ink)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(amount.toIntOrNull() ?: 0, date, mode, note, extend) },
                enabled = (amount.toIntOrNull() ?: 0) > 0
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

internal fun planText(months: Int): String = when (months) {
    6 -> "6 months"
    12 -> "1 year"
    60 -> "5 years"
    else -> "$months months"
}
