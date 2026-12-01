package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object RoutineNotificationHelper {
    const val CHANNEL_CLASS_ALERTS = "nalta_class_alerts"
    const val CHANNEL_DAILY_DIGEST = "nalta_daily_digest"
    private const val PREFS_DEDUP = "nalta_notification_dedup"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val classChannel = NotificationChannel(
                CHANNEL_CLASS_ALERTS,
                "Class Reminders",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Alerts before a class starts and when a class begins."
                enableVibration(true)
            }
            val digestChannel = NotificationChannel(
                CHANNEL_DAILY_DIGEST,
                "Daily Routine Summaries",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Morning schedule summary and next-day routine alerts."
            }
            manager.createNotificationChannel(classChannel)
            manager.createNotificationChannel(digestChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        dedupKey: String?,
        title: String,
        message: String,
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        if (dedupKey != null) {
            val prefs = context.getSharedPreferences(PREFS_DEDUP, Context.MODE_PRIVATE)
            if (prefs.getBoolean(dedupKey, false)) return
            prefs.edit().putBoolean(dedupKey, true).apply()
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(
                if (channelId == CHANNEL_CLASS_ALERTS) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
