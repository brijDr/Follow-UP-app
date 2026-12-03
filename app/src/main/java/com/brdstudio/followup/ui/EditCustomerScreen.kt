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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.brdstudio.followup.model.Customer
import com.brdstudio.followup.model.Kind
import com.brdstudio.followup.model.Pc
import com.brdstudio.followup.model.PcType
import com.brdstudio.followup.util.plusMonths
import com.brdstudio.followup.util.todayStart

@Composable
fun EditCustomerScreen(
    repo: Repo,
    customerId: String?,
    onDone: () -> Unit
) {
    val existing = customerId?.let { repo.customer(it) }

    var shopName by remember(customerId) { mutableStateOf(existing?.shopName ?: "") }
    var city by remember(customerId) { mutableStateOf(existing?.city ?: "") }
    var phone by remember(customerId) { mutableStateOf(existing?.phone ?: "") }
    var kind by remember(customerId) { mutableStateOf(existing?.kind ?: Kind.DEMO) }
    var planMonths by remember(customerId) { mutableStateOf(existing?.planMonths ?: 6) }
    var demoStart by remember(customerId) {
        mutableStateOf(existing?.demoStart ?: todayStart())
    }
    var notes by remember(customerId) { mutableStateOf(existing?.notes ?: "") }
    val pcs = remember(customerId) {
        mutableStateListOf<Pc>().also { list ->
            val start = existing?.pcs
            if (start.isNullOrEmpty()) {
                list.add(Pc(label = "PC 1", type = PcType.MAIN))
            } else {
                list.addAll(start)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (existing == null) "Add customer" else "Edit customer",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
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
                TextFieldRow("Shop or customer name", shopName) { shopName = it }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextFieldRow("City", city, modifier = Modifier.weight(1f)) { city = it }
                    TextFieldRow(
                        "Phone",
                        phone,
                        modifier = Modifier.weight(1f),
                        phoneKeyboard = true
                    ) { phone = it }
                }
            }
            item {
                Column {
                    Text("Status", fontSize = 12.sp, color = Muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("Demo", kind == Kind.DEMO) { kind = Kind.DEMO }
                        Chip("Paid", kind == Kind.PAID) { kind = Kind.PAID }
                    }
                }
            }
            item {
                Column {
                    Text("Plan", fontSize = 12.sp, color = Muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("6 months", planMonths == 6) { planMonths = 6 }
                        Chip("1 year", planMonths == 12) { planMonths = 12 }
                        Chip("5 years", planMonths == 60) { planMonths = 60 }
                    }
                }
            }
            if (kind == Kind.DEMO) {
                item {
                    DateField("Demo start date", demoStart) { demoStart = it }
                }
            }

            item { SectionTitle("PCs") }
            items(pcs.size) { index ->
                val pc = pcs[index]
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("PC ${index + 1}", fontWeight = FontWeight.Bold, color = Ink)
                            IconButton(onClick = { if (pcs.size > 0) pcs.removeAt(index) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove PC", tint = Muted)
                            }
                        }
                        TextFieldRow("PC name (optional)", pc.label) {
                            pcs[index] = pc.copy(label = it)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Chip("Main CAM", pc.type == PcType.MAIN) {
                                pcs[index] = pc.copy(type = PcType.MAIN)
                            }
                            Chip("Shop floor add-on", pc.type == PcType.ADDON) {
                                pcs[index] = pc.copy(type = PcType.ADDON)
                            }
                        }
                        TextFieldRow("Version", pc.version) {
                            pcs[index] = pc.copy(version = it)
                        }
                        DateField("Expiry", pc.expiry) {
                            pcs[index] = pc.copy(expiry = it)
                        }
                        OutlinedButton(onClick = {
                            val from = if (pc.expiry > todayStart()) pc.expiry else todayStart()
                            pcs[index] = pc.copy(expiry = plusMonths(from, planMonths))
                        }) {
                            val base = if (pc.expiry > todayStart()) "expiry" else "today"
                            Text("+ ${planText(planMonths)} from $base")
                        }
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = { pcs.add(Pc(label = "PC ${pcs.size + 1}", type = PcType.ADDON)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("  Add another PC")
                }
            }

            item { TextFieldRow("Notes", notes) { notes = it } }

            item {
                Button(
                    onClick = {
                        val base = existing ?: Customer()
                        repo.upsert(
                            base.copy(
                                shopName = shopName.trim(),
                                city = city.trim(),
                                phone = phone.trim(),
                                kind = kind,
                                planMonths = planMonths,
                                demoStart = if (kind == Kind.DEMO) demoStart else base.demoStart,
                                notes = notes.trim(),
                                pcs = pcs.toList()
                            )
                        )
                        onDone()
                    },
                    enabled = shopName.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }
            item { Column(Modifier.height(24.dp)) {} }
        }
    }
}
