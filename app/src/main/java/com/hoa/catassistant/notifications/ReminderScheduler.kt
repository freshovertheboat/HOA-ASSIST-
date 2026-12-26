package com.hoa.catassistant.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.hoa.catassistant.HoaCatApp
import com.hoa.catassistant.data.ReminderEntity
import java.util.Calendar

object ReminderScheduler {
    fun nextDailyTriggerMillis(referenceTriggerMillis: Long, nowMillis: Long = System.currentTimeMillis()): Long {
        val target = Calendar.getInstance().apply { timeInMillis = referenceTriggerMillis }
        val candidate = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, target.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, target.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return candidate.timeInMillis
    }

    fun schedule(context: Context, reminder: ReminderEntity) {
        if (reminder.isCompleted) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderReceiver.EXTRA_CAT_NAME, reminder.catName)
            putExtra(ReminderReceiver.EXTRA_TITLE, reminder.title)
            putExtra(ReminderReceiver.EXTRA_CATEGORY, reminder.category)
            putExtra(ReminderReceiver.EXTRA_REPEAT_DAILY, reminder.repeatDaily)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val now = System.currentTimeMillis()
        val triggerAt = if (reminder.repeatDaily && reminder.triggerAtMillis <= now) {
            nextDailyTriggerMillis(reminder.triggerAtMillis, now)
        } else {
            reminder.triggerAtMillis.coerceAtLeast(now + 1000L)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun cancel(context: Context, reminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    suspend fun rescheduleAllActive(context: Context) {
        val app = context.applicationContext as HoaCatApp
        val dao = app.database.reminderDao()
        val active = dao.getActiveReminders()
        val now = System.currentTimeMillis()

        for (reminder in active) {
            if (reminder.repeatDaily) {
                val nextTrigger = nextDailyTriggerMillis(reminder.triggerAtMillis, now)
                val updated = reminder.copy(triggerAtMillis = nextTrigger)
                dao.update(updated)
                schedule(context, updated)
            } else if (reminder.triggerAtMillis > now) {
                schedule(context, reminder)
            }
        }
    }
}
