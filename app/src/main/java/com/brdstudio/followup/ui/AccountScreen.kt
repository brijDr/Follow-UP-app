package com.brdstudio.followup.ui

import android.view.WindowManager
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.brdstudio.followup.data.Repo
import com.brdstudio.followup.model.PcType
import com.brdstudio.followup.model.Shown
import com.brdstudio.followup.model.daysLeft
import com.brdstudio.followup.model.display
import com.brdstudio.followup.model.expiryAt
import com.brdstudio.followup.model.renewalAmount
import com.brdstudio.followup.model.shown
import com.brdstudio.followup.util.rupee
import com.brdstudio.followup.util.showDate
import com.brdstudio.followup.util.showMonth
import com.brdstudio.followup.util.showShortDate
import com.brdstudio.followup.util.startOfMonth
import com.brdstudio.followup.util.startOfYear

@Composable
fun AccountScreen(
    repo: Repo,
    activity: FragmentActivity,
    onLockNow: () -> Unit,
    onOpenCustomer: (String) -> Unit
) {
    val data = repo.data
    val s = data.settings
    val now = System.currentTimeMillis()

    // Keep the figures out of screenshots and the recent-apps preview.
    val hide = s.hideOnScreenshots
    DisposableEffect(hide) {
        if (hide) activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            if (hide) activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    val allPayments = data.customers
        .flatMap { c -> c.payments.map { c to it } }
        .sortedByDescending { it.second.date }

    val monthStart = startOfMonth(now)
    val yearStart = startOfYear(now)
    val thisMonth = allPayments.filter { it.second.date >= monthStart }.sumOf { it.second.amount }
    val thisYear = allPayments.filter { it.second.date >= yearStart }.sumOf { it.second.amount }
    val allTime = allPayments.sumOf { it.second.amount }

    val activeCustomers = data.customers.filter { it.shown(s) == Shown.PAID }
    val cycleMain = activeCustomers.sumOf { c ->
        c.pcs.count { it.type == PcType.MAIN } * s.mainRate * (c.planMonths / 6)
    }
    val cycleAddon = activeCustomers.sumOf { c ->
        c.pcs.count { it.type == PcType.ADDON } * s.addonRate * (c.planMonths / 6)
    }

    val expiredList = data.customers.filter { it.shown(s) == Shown.EXPIRED }
    val pending = expiredList.sumOf { it.renewalAmount(s) }

    val dueSoonList = (
        expiredList + activeCustomers.filter { c ->
            val d = c.daysLeft(s, now)
            d != null && d <= 30L
        }
        ).distinctBy { it.id }.sortedBy { it.daysLeft(s, now) ?: Long.MAX_VALUE }
    val dueSoon = dueSoonList.sumOf { it.renewalAmount(s) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("My Account", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Private · this phone only", fontSize = 12.sp, color = Muted)
                    }
                },
                actions = {
                    OutlinedButton(onClick = onLockNow, modifier = Modifier.padding(end = 12.dp)) {
                        Text("Lock now", fontSize = 13.sp)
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
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Teal, RoundedCornerShape(14.dp))
                        .padding(16.dp)
                ) {
                    Text("Received in ${showMonth(now)}", fontSize = 12.sp, color = OnAccentSoft)
                    Text(
                        rupee(thisMonth),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnAccent
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("This year ${rupee(thisYear)}", fontSize = 12.sp, color = OnAccentSoft)
                        Text("Due soon ${rupee(dueSoon)}", fontSize = 12.sp, color = OnAccentSoft)
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallTile("CAM PCs", rupee(cycleMain), Modifier.weight(1f))
                    SmallTile("Add-ons", rupee(cycleAddon), Modifier.weight(1f))
                    SmallTile("Pending", rupee(pending), Modifier.weight(1f), RedFg)
                }
            }
            item {
                Text(
                    "CAM PCs and Add-ons are what one full cycle of the running licences is worth, " +
                        "at ${rupee(s.mainRate)} and ${rupee(s.addonRate)} per 6 months.",
                    fontSize = 11.sp,
                    color = Muted
                )
            }

            item { SectionTitle("Renewals due") }
            if (dueSoonList.isEmpty()) {
                item { AppCard { Text("Nothing due in the next 30 days.", fontSize = 13.sp, color = Muted) } }
            }
            items(dueSoonList.size) { i ->
                val c = dueSoonList[i]
                val state = c.shown(s)
                AppCard(Modifier.clickable { onOpenCustomer(c.id) }) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(c.display(), fontSize = 13.sp, color = Ink)
                            Text(
                                if (state == Shown.EXPIRED) {
                                    "expired ${showShortDate(c.expiryAt(s))}"
                                } else {
                                    showDate(c.expiryAt(s))
                                },
                                fontSize = 11.sp,
                                color = if (state == Shown.EXPIRED) RedFg else Muted
                            )
                        }
                        Text(
                            rupee(c.renewalAmount(s)),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state == Shown.EXPIRED) RedFg else Ink
                        )
                    }
                }
            }

            item {
                SectionTitle("All payments") {
                    Text("Total ${rupee(allTime)}", fontSize = 13.sp, color = Muted)
                }
            }
            if (allPayments.isEmpty()) {
                item { AppCard { Text("No payment recorded yet.", fontSize = 13.sp, color = Muted) } }
            }
            items(allPayments.size) { i ->
                val c = allPayments[i].first
                val p = allPayments[i].second
                AppCard(Modifier.clickable { onOpenCustomer(c.id) }) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(c.display(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                            Text(
                                "${showDate(p.date)} · ${modeText(p.mode.name)}" +
                                    if (p.note.isBlank()) "" else " · ${p.note}",
                                fontSize = 11.sp,
                                color = Muted
                            )
                        }
                        Text(rupee(p.amount), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                    }
                }
            }
            item { Column(Modifier.height(24.dp)) {} }
        }
    }
}

@Composable
private fun SmallTile(title: String, value: String, modifier: Modifier, valueColor: Color = Ink) {
    AppCard(modifier) {
        Column {
            Text(title, fontSize = 11.sp, color = Muted)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = valueColor)
        }
    }
}
