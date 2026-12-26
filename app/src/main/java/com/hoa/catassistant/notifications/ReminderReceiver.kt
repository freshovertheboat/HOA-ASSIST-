package com.hoa.catassistant.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.hoa.catassistant.HoaCatApp
import com.hoa.catassistant.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_REMINDER_ID, 0L)
        val catName = intent.getStringExtra(EXTRA_CAT_NAME) ?: "Cat"
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Care reminder"
        val category = intent.getStringExtra(EXTRA_CATEGORY) ?: "General"
        val repeatDaily = intent.getBooleanExtra(EXTRA_REPEAT_DAILY, false)

        if (repeatDaily && id != 0L) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val dao = (context.applicationContext as HoaCatApp).database.reminderDao()
                    val existing = dao.getById(id)
                    if (existing != null && !existing.isCompleted && existing.repeatDaily) {
                        val nextTrigger = ReminderScheduler.nextDailyTriggerMillis(existing.triggerAtMillis)
                        val updated = existing.copy(triggerAtMillis = nextTrigger)
                        dao.update(updated)
                        ReminderScheduler.schedule(context, updated)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val label = if (repeatDaily) "$catName · $category (Daily)" else "$catName · $category"
        val notification = NotificationCompat.Builder(context, HoaCatApp.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(label)
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context).notify(id.toInt(), notification)
    }

    companion object {
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_CAT_NAME = "extra_cat_name"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_REPEAT_DAILY = "extra_repeat_daily"
    }
}
