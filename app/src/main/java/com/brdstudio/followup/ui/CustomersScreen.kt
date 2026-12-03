package com.brdstudio.followup.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.brdstudio.followup.model.Shown
import com.brdstudio.followup.model.daysLeft
import com.brdstudio.followup.model.display
import com.brdstudio.followup.model.expiryAt
import com.brdstudio.followup.model.shown
import com.brdstudio.followup.model.totalPaid
import com.brdstudio.followup.util.daysText
import com.brdstudio.followup.util.rupee
import com.brdstudio.followup.util.showDate

@Composable
fun CustomersScreen(
    repo: Repo,
    onOpenCustomer: (String) -> Unit,
    onAdd: () -> Unit
) {
    val data = repo.data
    val s = data.settings

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<Shown?>(null) }

    val all = data.customers
    val counts = mapOf(
        Shown.DEMO to all.count { it.shown(s) == Shown.DEMO },
        Shown.PAID to all.count { it.shown(s) == Shown.PAID },
        Shown.EXPIRED to all.count { it.shown(s) == Shown.EXPIRED }
    )

    val list = all
        .filter { c ->
            query.isBlank() ||
                c.shopName.contains(query, true) ||
                c.city.contains(query, true) ||
                c.phone.contains(query, true)
        }
        .filter { c -> filter == null || c.shown(s) == filter }
        .sortedWith(
            compareBy(
                { c -> c.daysLeft(s) ?: Long.MAX_VALUE },
                { c -> c.shopName.lowercase() }
            )
        )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = Teal,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add customer")
            }
        }
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
        ) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                Text("Customers", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search shop, city or phone") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Chip("All ${all.size}", filter == null) { filter = null }
                    Chip("Demo ${counts[Shown.DEMO]}", filter == Shown.DEMO) { filter = Shown.DEMO }
                    Chip("Paid ${counts[Shown.PAID]}", filter == Shown.PAID) { filter = Shown.PAID }
                    Chip("Expired ${counts[Shown.EXPIRED]}", filter == Shown.EXPIRED) {
                        filter = Shown.EXPIRED
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (list.isEmpty()) {
                    item {
                        AppCard {
                            Text(
                                if (all.isEmpty()) {
                                    "No customers yet. Use the + button to add the first one."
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
                    val c = list[i]
                    val state = c.shown(s)
                    AppCard(Modifier.clickable { onOpenCustomer(c.id) }) {
                        Column {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    c.display(),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Ink,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(state)
                            }
                            val expiry = c.expiryAt(s)
                            val days = c.daysLeft(s)
                            Text(
                                when {
                                    expiry <= 0L && state == Shown.DEMO -> "Demo start date not set"
                                    expiry <= 0L -> "Expiry not set"
                                    days != null -> "${showDate(expiry)} · ${daysText(days)}"
                                    else -> showDate(expiry)
                                },
                                fontSize = 12.sp,
                                color = Muted,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                            Text(
                                "${pcText(c)} · ${versionsText(c)} · Paid ${rupee(c.totalPaid())}",
                                fontSize = 12.sp,
                                color = Muted,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
                item { Column(Modifier.height(72.dp)) {} }
            }
        }
    }
}

internal fun versionsText(c: com.brdstudio.followup.model.Customer): String {
    val versions = c.pcs.map { it.version.trim() }.filter { it.isNotEmpty() }.distinct()
    return if (versions.isEmpty()) "no version" else versions.joinToString(", ")
}
