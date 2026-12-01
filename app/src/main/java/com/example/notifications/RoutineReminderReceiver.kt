package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class RoutineReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(RoutineReminderScheduler.EXTRA_TITLE) ?: return
        val message = intent.getStringExtra(RoutineReminderScheduler.EXTRA_MESSAGE) ?: return
        val channelId = intent.getStringExtra(RoutineReminderScheduler.EXTRA_CHANNEL_ID)
            ?: RoutineNotificationHelper.CHANNEL_CLASS_ALERTS
        val dedupKey = intent.getStringExtra(RoutineReminderScheduler.EXTRA_DEDUP_KEY)
        val notificationId = intent.getIntExtra(
            RoutineReminderScheduler.EXTRA_NOTIFICATION_ID,
            System.currentTimeMillis().toInt(),
        )

        RoutineNotificationHelper.showNotification(
            context = context,
            channelId = channelId,
            notificationId = notificationId,
            dedupKey = dedupKey,
            title = title,
            message = message,
        )
    }
}
