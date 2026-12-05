package com.brdstudio.followup.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.brdstudio.followup.MainActivity
import com.brdstudio.followup.R
import com.brdstudio.followup.data.Repo
import com.brdstudio.followup.model.InqStatus
import com.brdstudio.followup.model.Settings
import java.util.Calendar

/** One alarm a day, at the time chosen on the Inquiry tab. */
object Reminder {

    const val EXTRA_OPEN = "open"
    const val OPEN_INQUIRY = "inquiry"

    private const val CHANNEL = "inquiry_reminder"
    private const val ALARM_CODE = 4101
    private const val NOTE_ID = 4102
    private const val TAP_CODE = 4103

    private fun alarmIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        ALARM_CODE,
        Intent(context, ReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    /** Next time the clock shows hour:minute, today if it is still ahead, else tomorrow. */
    fun nextTrigger(hour: Int, minute: Int, now: Long = System.currentTimeMillis()): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (c.timeInMillis <= now + 1_000L) c.add(Calendar.DAY_OF_YEAR, 1)
        return c.timeInMillis
    }

    /** Sets, moves or removes the alarm so it matches the settings. */
    fun schedule(context: Context, s: Settings) {
        val app = context.applicationContext
        val alarms = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = alarmIntent(app)
        alarms.cancel(pending)
        if (!s.inquiryReminder) return

        val at = nextTrigger(s.inquiryHour, s.inquiryMinute)
        try {
            if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()) {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            } else {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
            }
        } catch (e: SecurityException) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        }
    }

    fun notificationsAllowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** Called by the alarm: plan tomorrow's alarm first, then show today's reminder. */
    fun fire(context: Context) {
        val app = context.applicationContext
        val data = Repo.get(app).data
        val s = data.settings
        if (!s.inquiryReminder) return

        schedule(app, s)

        val open = data.inquiries.filter { it.status == InqStatus.OPEN }
        if (open.isEmpty() || !notificationsAllowed(app)) return

        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Inquiry reminder", NotificationManager.IMPORTANCE_DEFAULT)
        )

        val endOfToday = startOfDay(System.currentTimeMillis()) + 24L * 60 * 60 * 1000
        val dueToday = open.count { it.followUp in 1 until endOfToday }

        val ordered = open.sortedWith(
            compareBy({ if (it.followUp > 0L) it.followUp else Long.MAX_VALUE }, { it.createdAt })
        )
        val inbox = NotificationCompat.InboxStyle()
        ordered.take(5).forEach { q ->
            val line = listOf(q.name, q.place).filter { it.isNotBlank() }.joinToString(" · ")
            inbox.addLine(line.ifBlank { "Unnamed inquiry" })
        }
        if (ordered.size > 5) inbox.setSummaryText("+${ordered.size - 5} more")

        val title = if (open.size == 1) "1 inquiry to follow up" else "${open.size} inquiries to follow up"
        val text = if (dueToday > 0) "$dueToday due today" else "Tap to open the Inquiry tab"

        val tap = PendingIntent.getActivity(
            app,
            TAP_CODE,
            Intent(app, MainActivity::class.java)
                .putExtra(EXTRA_OPEN, OPEN_INQUIRY)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val note = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(inbox)
            .setContentIntent(tap)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            NotificationManagerCompat.from(app).notify(NOTE_ID, note)
        } catch (_: SecurityException) {
        }
    }
}

/** Fires at the chosen time every day. Not reachable from other apps. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminder.fire(context)
    }
}

/** Puts the alarm back after a restart, an app update or a clock or time zone change. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED ->
                Reminder.schedule(context, Repo.get(context).data.settings)
        }
    }
}
