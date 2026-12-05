package com.campusmate.app.data

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.campusmate.app.MainActivity
import com.campusmate.app.R

class CampusWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { render(ctx, mgr, it)
        }
    }

    companion object {
        fun updateAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, CampusWidget::class.java))
            ids.forEach { render(ctx, mgr, it) }
        }

        private fun render(ctx: Context, mgr: AppWidgetManager, id: Int) {
            val s = Store.state.value
            val views = RemoteViews(ctx.packageName, R.layout.widget_class)
            val current = currentSlot(s)
            val open = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, open)

            if (current == null) {
                views.setTextViewText(R.id.widget_status, "TODAY")
                views.setTextColor(R.id.widget_status, 0xFF595573.toInt())
                views.setTextViewText(R.id.widget_title, "No more classes today")
                views.setTextViewText(R.id.widget_sub, "Enjoy your day!")
                views.setViewVisibility(R.id.widget_btn_p, View.GONE)
                views.setViewVisibility(R.id.widget_btn_a, View.GONE)
            } else {
                val (slot, status) = current
                val course = s.courses.find { it.id == slot.courseId }
                val ongoing = status == SlotStatus.ONGOING
                views.setTextViewText(R.id.widget_status, if (ongoing) "ONGOING" else "UP NEXT")
                views.setTextColor(R.id.widget_status, if (ongoing) 0xFF12805D.toInt() else 0xFFB26A1B.toInt())
                views.setTextViewText(R.id.widget_title, course?.name ?: "Class")
                views.setTextViewText(R.id.widget_sub, "${fmtRange(slot.start, slot.end)} · ${slot.room}")
                views.setViewVisibility(R.id.widget_btn_p, View.VISIBLE)
                views.setViewVisibility(R.id.widget_btn_a, View.VISIBLE)
                views.setOnClickPendingIntent(R.id.widget_btn_p, markIntent(ctx, slot, Att.P, 1))
                views.setOnClickPendingIntent(R.id.widget_btn_a, markIntent(ctx, slot, Att.A, 2))
            }
            mgr.updateAppWidget(id, views)
        }

        private fun markIntent(ctx: Context, slot: Slot, status: Att, req: Int): PendingIntent =
            PendingIntent.getBroadcast(
                ctx, req,
                Intent(ctx, WidgetActionReceiver::class.java).apply {
                    putExtra("slotId", slot.id)
                    putExtra("date", iso(today()))
                    putExtra("status", status.name)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
    }
}

class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val slotId = intent.getStringExtra("slotId") ?: return
        val date = intent.getStringExtra("date") ?: iso(today())
        val status = Att.valueOf(intent.getStringExtra("status") ?: "P")
        val slot = Store.slot(slotId) ?: return
        Store.mark(slotId, date, status)
        attendanceWarning(Store.state.value, slot.courseId)?.let { Store.notify("Attendance warning", it) }
        CampusWidget.updateAll(ctx)
    }
}