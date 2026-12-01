package com.example.model

import java.time.DayOfWeek
import java.time.MonthDay

enum class AcademicGroup(
    val displayName: String,
    val shortName: String,
    val bengaliName: String,
    val description: String,
) {
    HUMANITIES(
        displayName = "Humanities (Arts)",
        shortName = "Humanities",
        bengaliName = "মানবিক",
        description = "Economics, Civics, Logic, History, Geography & Social Work",
    ),
    BUSINESS_STUDIES(
        displayName = "Business Studies (Commerce)",
        shortName = "Business Studies",
        bengaliName = "বাণিজ্য",
        description = "Accounting, Business Organization, Production & Marketing",
    ),
    SCIENCE(
        displayName = "Science",
        shortName = "Science",
        bengaliName = "বিজ্ঞান",
        description = "Physics, Chemistry, Biology, Higher Math & Lab Practicals",
    ),
}

enum class AcademicYear(
    val displayName: String,
    val shortName: String,
    val isSupported: Boolean,
) {
    FIRST_YEAR(
        displayName = "First Year (HSC 1st Year)",
        shortName = "1st Year",
        isSupported = true,
    ),
    SECOND_YEAR(
        displayName = "Second Year (HSC 2nd Year)",
        shortName = "2nd Year",
        isSupported = false,
    ),
}

enum class Season(
    val displayName: String,
    val bengaliName: String,
    val scheduleRangeLabel: String,
) {
    WINTER(
        displayName = "Winter",
        bengaliName = "শীতকাল",
        scheduleRangeLabel = "9:30 AM – 2:10 PM",
    ),
    SUMMER(
        displayName = "Summer",
        bengaliName = "গ্রীষ্মকাল",
        scheduleRangeLabel = "9:00 AM – 1:40 PM",
    ),
}

enum class SeasonPreference(val displayName: String) {
    WINTER("Winter"),
    SUMMER("Summer"),
    AUTOMATIC("Automatic"),
}

enum class CollegeWeekday(
    val dayOfWeek: DayOfWeek,
    val displayName: String,
    val shortName: String,
    val bengaliName: String,
    val isCollegeDay: Boolean,
) {
    SUNDAY(DayOfWeek.SUNDAY, "Sunday", "Sun", "রবিবার", true),
    MONDAY(DayOfWeek.MONDAY, "Monday", "Mon", "সোমবার", true),
    TUESDAY(DayOfWeek.TUESDAY, "Tuesday", "Tue", "মঙ্গলবার", true),
    WEDNESDAY(DayOfWeek.WEDNESDAY, "Wednesday", "Wed", "বুধবার", true),
    THURSDAY(DayOfWeek.THURSDAY, "Thursday", "Thu", "বৃহস্পতিবার", true),
    FRIDAY(DayOfWeek.FRIDAY, "Friday", "Fri", "শুক্রবার", false),
    SATURDAY(DayOfWeek.SATURDAY, "Saturday", "Sat", "শনিবার", false);

    companion object {
        val collegeDays: List<CollegeWeekday> = entries.filter { it.isCollegeDay }

        fun fromDayOfWeek(dayOfWeek: DayOfWeek): CollegeWeekday {
            return entries.first { it.dayOfWeek == dayOfWeek }
        }
    }
}

enum class VerificationStatus(val displayName: String) {
    VERIFIED("Verified"),
    UNVERIFIED("Unverified"),
}

enum class ThemeMode(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System"),
}

enum class PeriodVisualState {
    COMPLETED,
    CURRENT,
    UPCOMING,
}

data class RoutineEntry(
    val id: String,
    val academicYear: AcademicYear,
    val academicGroup: AcademicGroup,
    val season: Season,
    val weekday: CollegeWeekday,
    val periodNumber: Int,
    val startTime: String,
    val endTime: String,
    val subjectName: String,
    val subjectNameEnglish: String,
    val roomNumber: String?,
    val teacherName: String?,
    val notes: String?,
    val verificationStatus: VerificationStatus,
    val isCancelled: Boolean = false,
) {
    val displayRoom: String
        get() = roomNumber?.takeIf { it.isNotBlank() }?.let { "Room $it" } ?: "Room not assigned"

    val displayTeacher: String?
        get() = teacherName?.takeIf { it.isNotBlank() }
}

sealed interface ScheduleStatus {
    data class BeforeFirstClass(
        val firstClass: RoutineEntry,
        val secondsUntilStart: Long,
    ) : ScheduleStatus

    data class DuringClass(
        val currentClass: RoutineEntry,
        val nextClass: RoutineEntry?,
        val remainingSeconds: Long,
        val progressFraction: Float,
        val secondsUntilNext: Long?,
    ) : ScheduleStatus

    data class BetweenClasses(
        val previousClass: RoutineEntry,
        val nextClass: RoutineEntry,
        val remainingBreakSeconds: Long,
    ) : ScheduleStatus

    data class ClassesFinished(
        val totalCompletedCount: Int,
    ) : ScheduleStatus

    data class NoClassesToday(
        val weekday: CollegeWeekday,
        val reason: String,
    ) : ScheduleStatus
}

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val selectedGroup: AcademicGroup = AcademicGroup.SCIENCE,
    val selectedYear: AcademicYear = AcademicYear.FIRST_YEAR,
    val seasonPreference: SeasonPreference = SeasonPreference.WINTER,
    val winterStartMonth: Int = 11,
    val winterStartDay: Int = 1,
    val summerStartMonth: Int = 3,
    val summerStartDay: Int = 1,
    val use24HourClock: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val upcomingClassReminderEnabled: Boolean = true,
    val classStartingReminderEnabled: Boolean = true,
    val dailyRoutineReminderEnabled: Boolean = true,
    val nextDayScheduleReminderEnabled: Boolean = false,
    val reminderMinutesBefore: Int = 10,
    val notificationPermissionAsked: Boolean = false,
    val notificationPermissionDenied: Boolean = false,
) {
    fun resolveSeason(currentMonthDay: MonthDay): Season {
        return when (seasonPreference) {
            SeasonPreference.WINTER -> Season.WINTER
            SeasonPreference.SUMMER -> Season.SUMMER
            SeasonPreference.AUTOMATIC -> {
                val winterStart = MonthDay.of(winterStartMonth.coerceIn(1, 12), winterStartDay.coerceIn(1, 28))
                val summerStart = MonthDay.of(summerStartMonth.coerceIn(1, 12), summerStartDay.coerceIn(1, 28))
                val isWinter = if (winterStart > summerStart) {
                    currentMonthDay >= winterStart || currentMonthDay < summerStart
                } else {
                    currentMonthDay >= winterStart && currentMonthDay < summerStart
                }
                if (isWinter) Season.WINTER else Season.SUMMER
            }
        }
    }
}
