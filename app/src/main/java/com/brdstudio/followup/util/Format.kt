package com.brdstudio.followup.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val dayFmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
private val shortFmt = SimpleDateFormat("dd MMM", Locale.ENGLISH)
private val monthFmt = SimpleDateFormat("MMM yyyy", Locale.ENGLISH)
private val timeFmt = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.ENGLISH)

fun showDate(ms: Long): String = if (ms <= 0L) "Not set" else dayFmt.format(Date(ms))

fun showShortDate(ms: Long): String = if (ms <= 0L) "-" else shortFmt.format(Date(ms))

fun showMonth(ms: Long): String = monthFmt.format(Date(ms))

fun showDateTime(ms: Long): String = if (ms <= 0L) "Never" else timeFmt.format(Date(ms))

fun todayStart(): Long = startOfDay(System.currentTimeMillis())

fun startOfDay(ms: Long): Long = Calendar.getInstance().apply {
    timeInMillis = ms
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun startOfMonth(ms: Long): Long = Calendar.getInstance().apply {
    timeInMillis = startOfDay(ms)
    set(Calendar.DAY_OF_MONTH, 1)
}.timeInMillis

fun startOfYear(ms: Long): Long = Calendar.getInstance().apply {
    timeInMillis = startOfDay(ms)
    set(Calendar.DAY_OF_YEAR, 1)
}.timeInMillis

fun plusMonths(ms: Long, months: Int): Long = Calendar.getInstance().apply {
    timeInMillis = if (ms <= 0L) todayStart() else ms
    add(Calendar.MONTH, months)
}.timeInMillis

/** 1,500 -> "₹1,500" with Indian grouping. */
fun rupee(amount: Int): String {
    val neg = amount < 0
    val digits = kotlin.math.abs(amount).toString()
    val grouped = if (digits.length <= 3) {
        digits
    } else {
        val last3 = digits.substring(digits.length - 3)
        var rest = digits.substring(0, digits.length - 3)
        val parts = ArrayList<String>()
        while (rest.length > 2) {
            parts.add(0, rest.substring(rest.length - 2))
            rest = rest.substring(0, rest.length - 2)
        }
        if (rest.isNotEmpty()) parts.add(0, rest)
        parts.joinToString(",") + "," + last3
    }
    return (if (neg) "-₹" else "₹") + grouped
}

fun daysText(days: Long): String = when {
    days < 0L -> "expired ${-days} day${plural(-days)} ago"
    days == 0L -> "last day today"
    else -> "$days day${plural(days)} left"
}

private fun plural(n: Long) = if (n == 1L) "" else "s"
