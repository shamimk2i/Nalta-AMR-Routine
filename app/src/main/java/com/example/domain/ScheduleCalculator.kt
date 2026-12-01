package com.example.domain

import com.example.model.CollegeWeekday
import com.example.model.PeriodVisualState
import com.example.model.RoutineEntry
import com.example.model.ScheduleStatus
import java.time.Duration
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object ScheduleCalculator {
    val DHAKA_ZONE: ZoneId = ZoneId.of("Asia/Dhaka")

    private val timeParser = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
    private val clock12Formatter = DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH)
    private val clock24Formatter = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ENGLISH)
    private val short12Formatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
    private val short24Formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    fun nowInDhaka(): ZonedDateTime = ZonedDateTime.now(DHAKA_ZONE)

    fun parseLocalTime(timeStr: String): LocalTime? {
        return runCatching { LocalTime.parse(timeStr.trim(), timeParser) }.getOrNull()
    }

    fun formatDigitalClock(now: ZonedDateTime, use24Hour: Boolean): String {
        return now.format(if (use24Hour) clock24Formatter else clock12Formatter)
    }

    fun formatDateLabel(now: ZonedDateTime): String = now.format(dateFormatter)

    fun formatTime(timeStr: String, use24Hour: Boolean): String {
        val parsed = parseLocalTime(timeStr) ?: return timeStr
        return parsed.format(if (use24Hour) short24Formatter else short12Formatter)
    }

    fun formatTimeRange(startTime: String, endTime: String, use24Hour: Boolean): String {
        return "${formatTime(startTime, use24Hour)} – ${formatTime(endTime, use24Hour)}"
    }

    fun formatCountdown(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m ${seconds.toString().padStart(2, '0')}s"
            else -> "${seconds}s"
        }
    }

    fun computeScheduleStatus(
        now: ZonedDateTime,
        todayEntries: List<RoutineEntry>,
    ): ScheduleStatus {
        val weekday = CollegeWeekday.fromDayOfWeek(now.dayOfWeek)
        val activeEntries = todayEntries
            .filter { !it.isCancelled }
            .sortedBy { parseLocalTime(it.startTime) ?: LocalTime.MAX }

        if (activeEntries.isEmpty()) {
            val reason = if (!weekday.isCollegeDay) {
                "Weekly college holiday (${weekday.displayName})"
            } else {
                "No active classes scheduled for ${weekday.displayName}"
            }
            return ScheduleStatus.NoClassesToday(weekday = weekday, reason = reason)
        }

        val currentTime = now.toLocalTime()

        val first = activeEntries.first()
        val firstStart = parseLocalTime(first.startTime)
        if (firstStart != null && currentTime.isBefore(firstStart)) {
            val secondsUntil = Duration.between(currentTime, firstStart).seconds.coerceAtLeast(0L)
            return ScheduleStatus.BeforeFirstClass(
                firstClass = first,
                secondsUntilStart = secondsUntil,
            )
        }

        for (index in activeEntries.indices) {
            val entry = activeEntries[index]
            val start = parseLocalTime(entry.startTime) ?: continue
            val end = parseLocalTime(entry.endTime) ?: continue

            if (!currentTime.isBefore(start) && currentTime.isBefore(end)) {
                val totalDuration = Duration.between(start, end).seconds.coerceAtLeast(1L)
                val elapsed = Duration.between(start, currentTime).seconds.coerceIn(0L, totalDuration)
                val remaining = Duration.between(currentTime, end).seconds.coerceAtLeast(0L)
                val nextEntry = activeEntries.getOrNull(index + 1)
                val secondsUntilNext = nextEntry?.let { parseLocalTime(it.startTime) }?.let { nextStart ->
                    Duration.between(currentTime, nextStart).seconds.coerceAtLeast(0L)
                }
                return ScheduleStatus.DuringClass(
                    currentClass = entry,
                    nextClass = nextEntry,
                    remainingSeconds = remaining,
                    progressFraction = (elapsed.toFloat() / totalDuration.toFloat()).coerceIn(0f, 1f),
                    secondsUntilNext = secondsUntilNext,
                )
            }

            val nextEntry = activeEntries.getOrNull(index + 1)
            if (nextEntry != null) {
                val nextStart = parseLocalTime(nextEntry.startTime)
                if (nextStart != null && !currentTime.isBefore(end) && currentTime.isBefore(nextStart)) {
                    val breakRemaining = Duration.between(currentTime, nextStart).seconds.coerceAtLeast(0L)
                    return ScheduleStatus.BetweenClasses(
                        previousClass = entry,
                        nextClass = nextEntry,
                        remainingBreakSeconds = breakRemaining,
                    )
                }
            }
        }

        return ScheduleStatus.ClassesFinished(totalCompletedCount = activeEntries.size)
    }

    fun computePeriodVisualState(
        entry: RoutineEntry,
        now: ZonedDateTime,
        viewingWeekday: CollegeWeekday,
    ): PeriodVisualState {
        val todayWeekday = CollegeWeekday.fromDayOfWeek(now.dayOfWeek)
        if (viewingWeekday != todayWeekday) return PeriodVisualState.UPCOMING
        if (entry.isCancelled) return PeriodVisualState.COMPLETED

        val start = parseLocalTime(entry.startTime) ?: return PeriodVisualState.UPCOMING
        val end = parseLocalTime(entry.endTime) ?: return PeriodVisualState.UPCOMING
        val currentTime = now.toLocalTime()

        return when {
            !currentTime.isBefore(end) -> PeriodVisualState.COMPLETED
            !currentTime.isBefore(start) && currentTime.isBefore(end) -> PeriodVisualState.CURRENT
            else -> PeriodVisualState.UPCOMING
        }
    }
}
