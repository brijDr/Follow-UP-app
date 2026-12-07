package com.brdstudio.followup.model

import java.util.UUID

enum class Kind { DEMO, PAID }

enum class PcType { MAIN, ADDON }

enum class PayMode { UPI, CASH, BANK, OTHER }

enum class Shown { DEMO, PAID, EXPIRED }

enum class InqStatus { OPEN, DEMO_ACCEPTED, NOT_INTERESTED }

const val DAY_MS = 86_400_000L

data class Pc(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "",
    /** The PostPilot machine ID of this PC, shown on the demo entry. */
    val machineId: String = "",
    val type: PcType = PcType.MAIN,
    val version: String = "",
    val expiry: Long = 0L,
    /** File name of the PostPilot About page picture, kept in the app's own storage. */
    val aboutImage: String = ""
)

data class Payment(
    val id: String = UUID.randomUUID().toString(),
    val date: Long = System.currentTimeMillis(),
    val amount: Int = 0,
    val mode: PayMode = PayMode.UPI,
    val note: String = ""
)

data class Customer(
    val id: String = UUID.randomUUID().toString(),
    val shopName: String = "",
    val city: String = "",
    val phone: String = "",
    val kind: Kind = Kind.DEMO,
    val planMonths: Int = 6,
    val demoStart: Long = 0L,
    val notes: String = "",
    val pcs: List<Pc> = emptyList(),
    val payments: List<Payment> = emptyList()
)

/** Someone who asked about PostPilot but is not a customer yet. */
data class Inquiry(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    /** Who sent this person, or how they heard about PostPilot. */
    val reference: String = "",
    val phone: String = "",
    /** Place name only, such as a town or area. */
    val place: String = "",
    val note: String = "",
    val status: InqStatus = InqStatus.OPEN,
    /** Demo customer created from this inquiry when it was marked Demo accepted. */
    val customerId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val followUp: Long = 0L
)

data class Settings(
    val mainRate: Int = 1500,
    val addonRate: Int = 500,
    val demoDays: Int = 7,
    val lockAccount: Boolean = true,
    val lockWholeApp: Boolean = false,
    val autoLockMinutes: Int = 1,
    val hideOnScreenshots: Boolean = true,
    val backupUri: String = "",
    val backupName: String = "",
    val lastBackup: Long = 0L,
    val backupOnOpen: Boolean = true,
    val backupAfterChange: Boolean = true,
    val theme: String = "light",
    val inquiryReminder: Boolean = false,
    val inquiryHour: Int = 10,
    val inquiryMinute: Int = 0
)

data class AppData(
    val customers: List<Customer> = emptyList(),
    val settings: Settings = Settings(),
    val inquiries: List<Inquiry> = emptyList()
)

fun Customer.totalPaid(): Int = payments.sumOf { it.amount }

fun Customer.mainPcs(): Int = pcs.count { it.type == PcType.MAIN }

fun Customer.addonPcs(): Int = pcs.count { it.type == PcType.ADDON }

/** Last day the licence is valid. 0 when nothing is set yet. */
fun Customer.expiryAt(s: Settings): Long = when (kind) {
    Kind.DEMO -> if (demoStart > 0L) demoStart + s.demoDays * DAY_MS else 0L
    Kind.PAID -> pcs.mapNotNull { pc -> pc.expiry.takeIf { it > 0L } }.maxOrNull() ?: 0L
}

fun Customer.daysLeft(s: Settings, now: Long = System.currentTimeMillis()): Long? {
    val e = expiryAt(s)
    if (e <= 0L) return null
    return Math.floor((e - now) / DAY_MS.toDouble()).toLong()
}

fun Customer.isExpired(s: Settings, now: Long = System.currentTimeMillis()): Boolean {
    val d = daysLeft(s, now) ?: return false
    return d < 0L
}

fun Customer.shown(s: Settings, now: Long = System.currentTimeMillis()): Shown = when {
    isExpired(s, now) -> Shown.EXPIRED
    kind == Kind.DEMO -> Shown.DEMO
    else -> Shown.PAID
}

/** What one full cycle of this customer's PCs is worth. */
fun Customer.renewalAmount(s: Settings): Int {
    val cycles = planMonths / 6.0
    return ((mainPcs() * s.mainRate + addonPcs() * s.addonRate) * cycles).toInt()
}

fun Customer.display(): String =
    if (city.isBlank()) shopName.ifBlank { "Unnamed" } else "$shopName · $city"
