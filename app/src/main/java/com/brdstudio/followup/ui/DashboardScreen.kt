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
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brdstudio.followup.data.Repo
import com.brdstudio.followup.model.Customer
import com.brdstudio.followup.model.PcType
import com.brdstudio.followup.model.Shown
import com.brdstudio.followup.model.daysLeft
import com.brdstudio.followup.model.display
import com.brdstudio.followup.model.shown
import com.brdstudio.followup.model.totalPaid
import com.brdstudio.followup.util.daysText
import com.brdstudio.followup.util.rupee
import com.brdstudio.followup.util.showDate

@Composable
fun DashboardScreen(
    repo: Repo,
    onOpenCustomer: (String) -> Unit,
    onSeeAll: () -> Unit,
    onAdd: () -> Unit
) {
    val data = repo.data
    val s = data.settings
    val customers = data.customers

    val demo = customers.filter { it.shown(s) == Shown.DEMO }
    val paid = customers.filter { it.shown(s) == Shown.PAID }
    val expired = customers.filter { it.shown(s) == Shown.EXPIRED }
    val received = customers.sumOf { it.totalPaid() }

    val demoSoon = demo.sortedBy { it.daysLeft(s) ?: Long.MAX_VALUE }.take(3)
    val expiredTop = expired.take(3)
    val recentPayments = customers
        .flatMap { c -> c.payments.map { c to it } }
        .sortedByDescending { it.second.date }
        .take(5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Follow UP", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("PostPilot customers", fontSize = 12.sp, color = Muted)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                containerColor = Teal,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("  Add customer")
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
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        title = "Total customers",
                        value = customers.size.toString(),
                        note = "All shops",
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "On demo",
                        value = demo.size.toString(),
                        note = "${s.demoDays}-day trial",
                        valueColor = AmberFg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        title = "Paid, active",
                        value = paid.size.toString(),
                        note = "Licence running",
                        valueColor = GreenFg,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "Received",
                        value = rupee(received),
                        note = "All time",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (customers.isEmpty()) {
                item {
                    AppCard {
                        Column {
                            Text("No customers yet", fontWeight = FontWeight.Bold, color = Ink)
                            Text(
                                "Add your first PostPilot customer with the button below. " +
                                    "Everything stays on this phone.",
                                fontSize = 13.sp,
                                color = Muted
                            )
                        }
                    }
                }
            }

            if (demoSoon.isNotEmpty()) {
                item {
                    SectionTitle("Demo ending soon") {
                        TextButton(onClick = onSeeAll) {
                            Text("See all", fontSize = 13.sp, color = Teal)
                        }
                    }
                }
                items(demoSoon.size) { i ->
                    val c = demoSoon[i]
                    CustomerLine(
                        customer = c,
                        subtitle = c.daysLeft(s)?.let { "Demo · ${daysText(it)}" }
                            ?: "Demo · start date not set",
                        subtitleColor = AmberFg,
                        trailing = {
                            Text("Follow up", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Teal)
                        },
                        onClick = { onOpenCustomer(c.id) }
                    )
                }
            }

            if (expiredTop.isNotEmpty()) {
                item { SectionTitle("Expired") }
                items(expiredTop.size) { i ->
                    val c = expiredTop[i]
                    CustomerLine(
                        customer = c,
                        subtitle = c.daysLeft(s)?.let { daysText(it).replaceFirstChar { ch -> ch.uppercase() } }
                            ?: "Expired",
                        subtitleColor = RedFg,
                        trailing = { StatusPill(Shown.EXPIRED) },
                        onClick = { onOpenCustomer(c.id) }
                    )
                }
            }

            if (recentPayments.isNotEmpty()) {
                item { SectionTitle("Recent payments") }
                items(recentPayments.size) { i ->
                    val c = recentPayments[i].first
                    val p = recentPayments[i].second
                    CustomerLine(
                        customer = c,
                        subtitle = "${pcText(c)} · ${modeText(p.mode.name)}",
                        subtitleColor = Muted,
                        trailing = {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(rupee(p.amount), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                                Text(showDate(p.date), fontSize = 11.sp, color = Muted)
                            }
                        },
                        onClick = { onOpenCustomer(c.id) }
                    )
                }
            }

            item { Column(Modifier.height(72.dp)) {} }
        }
    }
}

@Composable
private fun CustomerLine(
    customer: Customer,
    subtitle: String,
    subtitleColor: Color,
    trailing: @Composable () -> Unit,
    onClick: () -> Unit
) {
    AppCard(Modifier.clickable { onClick() }) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    customer.display(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Ink
                )
                Text(subtitle, fontSize = 12.sp, color = subtitleColor)
            }
            trailing()
        }
    }
}

internal fun pcText(c: Customer): String {
    val main = c.pcs.count { it.type == PcType.MAIN }
    val add = c.pcs.count { it.type == PcType.ADDON }
    return buildString {
        append("$main CAM PC")
        if (add > 0) append(" + $add add-on")
    }
}

internal fun modeText(name: String): String =
    name.lowercase().replaceFirstChar { it.uppercase() }
