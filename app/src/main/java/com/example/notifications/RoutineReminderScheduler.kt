package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.domain.ScheduleCalculator
import com.example.model.CollegeWeekday
import com.example.model.RoutineEntry
import com.example.model.UserPreferences
import java.time.LocalTime
import java.time.MonthDay
import java.time.ZonedDateTime

object RoutineReminderScheduler {

    const val EXTRA_TYPE = "reminder_type"
    const val EXTRA_TITLE = "reminder_title"
    const val EXTRA_MESSAGE = "reminder_message"
    const val EXTRA_DEDUP_KEY = "reminder_dedup_key"
    const val EXTRA_NOTIFICATION_ID = "reminder_notification_id"
    const val EXTRA_CHANNEL_ID = "reminder_channel_id"

    const val TYPE_UPCOMING = "upcoming"
    const val TYPE_STARTING = "starting"
    const val TYPE_DAILY = "daily"
    const val TYPE_NEXT_DAY = "next_day"

    private const val PREFS_SCHEDULED_IDS = "nalta_scheduled_alarm_ids"

    fun rescheduleAll(
        context: Context,
        prefs: UserPreferences,
        allEntries: List<RoutineEntry>,
    ) {
        cancelAll(context)
        if (!prefs.onboardingCompleted) return
        if (!RoutineNotificationHelper.hasNotificationPermission(context)) return

        val anyEnabled = prefs.upcomingClassReminderEnabled ||
            prefs.classStartingReminderEnabled ||
            prefs.dailyRoutineReminderEnabled ||
            prefs.nextDayScheduleReminderEnabled
        if (!anyEnabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = ScheduleCalculator.nowInDhaka()
        val scheduledCodes = mutableSetOf<String>()

        // Schedule for today and the next 2 days in Asia/Dhaka so closed-app alarms stay reliable
        for (dayOffset in 0L..2L) {
            val targetDate = now.toLocalDate().plusDays(dayOffset)
            val weekday = CollegeWeekday.fromDayOfWeek(targetDate.dayOfWeek)
            val season = prefs.resolveSeason(MonthDay.from(targetDate))

            val dayEntries = allEntries
                .filter {
                    it.academicYear == prefs.selectedYear &&
                        it.academicGroup == prefs.selectedGroup &&
                        it.season == season &&
                        it.weekday == weekday &&
                        !it.isCancelled
                }
                .sortedBy { ScheduleCalculator.parseLocalTime(it.startTime) ?: LocalTime.MAX }

            if (dayEntries.isNotEmpty()) {
                // 1. Class upcoming & class starting reminders
                for (entry in dayEntries) {
                    val startTime = ScheduleCalculator.parseLocalTime(entry.startTime) ?: continue
                    val startZdt = ZonedDateTime.of(targetDate, startTime, ScheduleCalculator.DHAKA_ZONE)
                    val roomText = entry.roomNumber?.takeIf { it.isNotBlank() }?.let { "Room $it" }
                        ?: "Room not assigned"

                    if (prefs.upcomingClassReminderEnabled) {
                        val triggerZdt = startZdt.minusMinutes(prefs.reminderMinutesBefore.toLong())
                        if (triggerZdt.isAfter(now)) {
                            val reqCode = ("$targetDate|${entry.id}|$TYPE_UPCOMING").hashCode()
                            val msg = "Your next class, ${entry.subjectName}, starts in ${prefs.reminderMinutesBefore} minutes. $roomText."
                            scheduleAlarm(
                                context = context,
                                alarmManager = alarmManager,
                                requestCode = reqCode,
                                triggerAtMillis = triggerZdt.toInstant().toEpochMilli(),
                                channelId = RoutineNotificationHelper.CHANNEL_CLASS_ALERTS,
                                dedupKey = "$targetDate|${entry.id}|$TYPE_UPCOMING|${prefs.reminderMinutesBefore}",
                                title = "Upcoming Class • ${prefs.selectedGroup.shortName}",
                                message = msg,
                                type = TYPE_UPCOMING,
                            )
                            scheduledCodes.add(reqCode.toString())
                        }
                    }

                    if (prefs.classStartingReminderEnabled) {
                        if (startZdt.isAfter(now)) {
                            val reqCode = ("$targetDate|${entry.id}|$TYPE_STARTING").hashCode()
                            val msg = "Your ${entry.subjectName} class is starting now. Head to $roomText."
                            scheduleAlarm(
                                context = context,
                                alarmManager = alarmManager,
                                requestCode = reqCode,
                                triggerAtMillis = startZdt.toInstant().toEpochMilli(),
                                channelId = RoutineNotificationHelper.CHANNEL_CLASS_ALERTS,
                                dedupKey = "$targetDate|${entry.id}|$TYPE_STARTING",
                                title = "Class Starting Now • Period ${entry.periodNumber}",
                                message = msg,
                                type = TYPE_STARTING,
                            )
                            scheduledCodes.add(reqCode.toString())
                        }
                    }
                }

                // 2. Daily morning routine reminder (08:00 AM Asia/Dhaka)
                if (prefs.dailyRoutineReminderEnabled) {
                    val morningZdt = ZonedDateTime.of(
                        targetDate,
                        LocalTime.of(8, 0),
                        ScheduleCalculator.DHAKA_ZONE,
                    )
                    if (morningZdt.isAfter(now)) {
                        val first = dayEntries.first()
                        val firstTime = ScheduleCalculator.formatTime(first.startTime, prefs.use24HourClock)
                        val reqCode = ("$targetDate|$TYPE_DAILY").hashCode()
                        val msg = "${weekday.displayName} ${season.displayName} routine (${prefs.selectedGroup.shortName}): ${dayEntries.size} classes starting at $firstTime with ${first.subjectName}."
                        scheduleAlarm(
                            context = context,
                            alarmManager = alarmManager,
                            requestCode = reqCode,
                            triggerAtMillis = morningZdt.toInstant().toEpochMilli(),
                            channelId = RoutineNotificationHelper.CHANNEL_DAILY_DIGEST,
                            dedupKey = "$targetDate|$TYPE_DAILY|${prefs.selectedGroup.name}",
                            title = "Today's Nalta Routine",
                            message = msg,
                            type = TYPE_DAILY,
                        )
                        scheduledCodes.add(reqCode.toString())
                    }
                }
            }

            // 3. Next-day schedule reminder (08:30 PM Asia/Dhaka if tomorrow has classes)
            if (prefs.nextDayScheduleReminderEnabled) {
                val tomorrowDate = targetDate.plusDays(1)
                val tomorrowWeekday = CollegeWeekday.fromDayOfWeek(tomorrowDate.dayOfWeek)
                val tomorrowSeason = prefs.resolveSeason(MonthDay.from(tomorrowDate))
                val tomorrowEntries = allEntries.filter {
                    it.academicYear == prefs.selectedYear &&
                        it.academicGroup == prefs.selectedGroup &&
                        it.season == tomorrowSeason &&
                        it.weekday == tomorrowWeekday &&
                        !it.isCancelled
                }
                if (tomorrowEntries.isNotEmpty()) {
                    val eveningZdt = ZonedDateTime.of(
                        targetDate,
                        LocalTime.of(20, 30),
                        ScheduleCalculator.DHAKA_ZONE,
                    )
                    if (eveningZdt.isAfter(now)) {
                        val reqCode = ("$targetDate|$TYPE_NEXT_DAY").hashCode()
                        scheduleAlarm(
                            context = context,
                            alarmManager = alarmManager,
                            requestCode = reqCode,
                            triggerAtMillis = eveningZdt.toInstant().toEpochMilli(),
                            channelId = RoutineNotificationHelper.CHANNEL_DAILY_DIGEST,
                            dedupKey = "$targetDate|$TYPE_NEXT_DAY|${prefs.selectedGroup.name}",
                            title = "Tomorrow's College Routine",
                            message = "Your college routine for tomorrow (${tomorrowWeekday.displayName}) is ready — ${tomorrowEntries.size} classes scheduled.",
                            type = TYPE_NEXT_DAY,
                        )
                        scheduledCodes.add(reqCode.toString())
                    }
                }
            }
        }

        context.getSharedPreferences(PREFS_SCHEDULED_IDS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet("ids", scheduledCodes)
            .apply()
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = context.getSharedPreferences(PREFS_SCHEDULED_IDS, Context.MODE_PRIVATE)
        val existing = prefs.getStringSet("ids", emptySet()) ?: emptySet()
        for (rawId in existing) {
            val code = rawId.toIntOrNull() ?: continue
            val intent = Intent(context, RoutineReminderReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pending != null) {
                alarmManager.cancel(pending)
                pending.cancel()
            }
        }
        prefs.edit().remove("ids").apply()
    }

    private fun scheduleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        channelId: String,
        dedupKey: String,
        title: String,
        message: String,
        type: String,
    ) {
        val intent = Intent(context, RoutineReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_CHANNEL_ID, channelId)
            putExtra(EXTRA_DEDUP_KEY, dedupKey)
            putExtra(EXTRA_NOTIFICATION_ID, requestCode)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent,
        )
    }
}
