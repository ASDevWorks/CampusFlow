package com.campusmate.app.data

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
import com.campusmate.app.MainActivity
import com.campusmate.app.R
import java.time.LocalDate
import java.time.ZoneId

object Reminders {
    const val CHANNEL = "campusmate_reminders"
    private const val PREFS = "reminders"

    fun createChannel(ctx: Context) {
        val mgr = ctx.getSystemService(NotificationManager::class.java)
        mgr.createNotificationChannel(NotificationChannel(CHANNEL, "Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Class, task and event reminders"
        })
    }

    private data class Item(val key: String, val at: Long, val title: String, val body: String)

    fun scheduleAll(ctx: Context, s: AppState) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val items = mutableListOf<Item>()
        val zone = ZoneId.systemDefault()

        fun millis(date: String, mins: Int): Long =
            parseDate(date).atTime(mins / 60, mins % 60).atZone(zone).toInstant().toEpochMilli()

        s.tasks.filter { !it.done && it.reminder >= 0 }.forEach { t ->
            val at = millis(t.dueDate, t.dueTime ?: 9 * 60) - t.reminder * 60_000L
            if (at > now) items.add(Item("task_${t.id}", at, "Task due: ${t.title}", dueLabel(t.dueDate, t.dueTime)))
        }
        s.events.filter { it.reminder >= 0 }.forEach { e ->
            val at = millis(e.date, e.time ?: 9 * 60) - e.reminder * 60_000L
            if (at > now) items.add(Item("event_${e.id}", at, "Soon: ${e.title}", "${e.location}${e.time?.let { " · ${fmtTime(it, true)}" } ?: ""}"))
        }
        if (s.settings.classReminder) {
            for (i in 0..6) {
                val d = today().plusDays(i.toLong())
                if (iso(d) in s.holidays) continue
                slotsFor(s, d).filterNot { Store.isClassCancelled(it.id, iso(d)) }.forEach { slot ->
                    val at = millis(iso(d), slot.start) - s.settings.reminderMins * 60_000L
                    if (at > now) {
                        val name = s.courses.find { it.id == slot.courseId }?.name ?: "Class"
                        items.add(Item("class_${slot.id}_${iso(d)}", at, "Class soon: $name",
                            "${fmtRange(slot.start, slot.end)} · ${slot.room}"))
                    }
                }
            }
        }

        val newCodes = items.map { it.key.hashCode() and 0x7fffffff }.toSet()
        val oldCodes = prefs.getStringSet("codes", emptySet())!!.mapNotNull { it.toIntOrNull() }
        (oldCodes - newCodes).forEach { code ->
            PendingIntent.getBroadcast(ctx, code, Intent(ctx, ReminderReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)?.cancel()
        }
        items.forEach { item ->
            val code = item.key.hashCode() and 0x7fffffff
            val pi = PendingIntent.getBroadcast(
                ctx, code,
                Intent(ctx, ReminderReceiver::class.java).apply {
                    putExtra("title", item.title); putExtra("body", item.body); putExtra("code", code)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.at, pi) }
        }
        prefs.edit().putStringSet("codes", newCodes.map { it.toString() }.toSet()).apply()
    }

    fun cancelAll(ctx: Context) {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.getStringSet("codes", emptySet())!!.forEach { code ->
            PendingIntent.getBroadcast(ctx, code.toInt(), Intent(ctx, ReminderReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)?.cancel()
        }
        prefs.edit().clear().apply()
    }

    fun attendanceAlert(ctx: Context, courseId: String, initialCheck: Boolean = false) {
        val s = Store.state.value
        val stats = statsFor(s, courseId)
        if (stats.held == 0 || stats.pct >= s.settings.target) return
        val prefs = ctx.getSharedPreferences("attendance_alerts", Context.MODE_PRIVATE)
        val signature = "${stats.held}:${stats.present}"
        if (prefs.getString(courseId, null) == signature) return
        if (initialCheck && prefs.contains(courseId)) return
        val name = s.courses.find { it.id == courseId }?.name ?: "Course"
        val body = "$name attendance is ${stats.pct}%, below your ${s.settings.target}% target. Attend upcoming classes to recover."
        val code = "attendance_${courseId}_$signature".hashCode() and 0x7fffffff
        prefs.edit().putString(courseId, signature).apply()
        fire(ctx, "Attendance below target", body, code)
    }

    fun checkAttendanceAlerts(ctx: Context, s: AppState) {
        s.courses.forEach { attendanceAlert(ctx, it.id, initialCheck = true) }
    }

    fun fire(ctx: Context, title: String, body: String, code: Int) {
        Store.notify(title, body)
        val granted = Build.VERSION.SDK_INT < 33 ||
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val open = PendingIntent.getActivity(ctx, code, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val n = NotificationCompat.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            runCatching { NotificationManagerCompat.from(ctx).notify(code, n) }
        }
        scheduleAll(ctx, Store.state.value)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Reminders.fire(ctx,
            intent.getStringExtra("title") ?: "Reminder",
            intent.getStringExtra("body") ?: "",
            intent.getIntExtra("code", 0))
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Reminders.createChannel(ctx)
            Reminders.scheduleAll(ctx, Store.state.value)
        }
    }
}