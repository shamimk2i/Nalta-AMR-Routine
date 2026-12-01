package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AcademicGroup
import com.example.model.AcademicYear
import com.example.model.SeasonPreference
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "nalta_user_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_GROUP = stringPreferencesKey("selected_group")
        val SELECTED_YEAR = stringPreferencesKey("selected_year")
        val SEASON_PREFERENCE = stringPreferencesKey("season_preference")
        val WINTER_START_MONTH = intPreferencesKey("winter_start_month")
        val WINTER_START_DAY = intPreferencesKey("winter_start_day")
        val SUMMER_START_MONTH = intPreferencesKey("summer_start_month")
        val SUMMER_START_DAY = intPreferencesKey("summer_start_day")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val UPCOMING_REMINDER = booleanPreferencesKey("upcoming_reminder_enabled")
        val STARTING_REMINDER = booleanPreferencesKey("starting_reminder_enabled")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder_enabled")
        val NEXT_DAY_REMINDER = booleanPreferencesKey("next_day_reminder_enabled")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes_before")
        val PERMISSION_ASKED = booleanPreferencesKey("notification_permission_asked")
        val PERMISSION_DENIED = booleanPreferencesKey("notification_permission_denied")
    }

    val preferencesFlow: Flow<UserPreferences> = context.userPrefsDataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            selectedGroup = prefs[Keys.SELECTED_GROUP]?.let {
                runCatching { AcademicGroup.valueOf(it) }.getOrNull()
            } ?: AcademicGroup.SCIENCE,
            selectedYear = prefs[Keys.SELECTED_YEAR]?.let {
                runCatching { AcademicYear.valueOf(it) }.getOrNull()
            } ?: AcademicYear.FIRST_YEAR,
            seasonPreference = prefs[Keys.SEASON_PREFERENCE]?.let {
                runCatching { SeasonPreference.valueOf(it) }.getOrNull()
            } ?: SeasonPreference.WINTER,
            winterStartMonth = prefs[Keys.WINTER_START_MONTH] ?: 11,
            winterStartDay = prefs[Keys.WINTER_START_DAY] ?: 1,
            summerStartMonth = prefs[Keys.SUMMER_START_MONTH] ?: 3,
            summerStartDay = prefs[Keys.SUMMER_START_DAY] ?: 1,
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false,
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.SYSTEM,
            upcomingClassReminderEnabled = prefs[Keys.UPCOMING_REMINDER] ?: true,
            classStartingReminderEnabled = prefs[Keys.STARTING_REMINDER] ?: true,
            dailyRoutineReminderEnabled = prefs[Keys.DAILY_REMINDER] ?: true,
            nextDayScheduleReminderEnabled = prefs[Keys.NEXT_DAY_REMINDER] ?: false,
            reminderMinutesBefore = prefs[Keys.REMINDER_MINUTES] ?: 10,
            notificationPermissionAsked = prefs[Keys.PERMISSION_ASKED] ?: false,
            notificationPermissionDenied = prefs[Keys.PERMISSION_DENIED] ?: false,
        )
    }

    suspend fun getCurrent(): UserPreferences = preferencesFlow.first()

    suspend fun completeOnboarding(group: AcademicGroup, seasonPreference: SeasonPreference) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.SELECTED_GROUP] = group.name
            prefs[Keys.SELECTED_YEAR] = AcademicYear.FIRST_YEAR.name
            prefs[Keys.SEASON_PREFERENCE] = seasonPreference.name
        }
    }

    suspend fun setSelectedGroup(group: AcademicGroup) {
        context.userPrefsDataStore.edit { it[Keys.SELECTED_GROUP] = group.name }
    }

    suspend fun setSelectedYear(year: AcademicYear) {
        context.userPrefsDataStore.edit { it[Keys.SELECTED_YEAR] = year.name }
    }

    suspend fun setSeasonPreference(seasonPreference: SeasonPreference) {
        context.userPrefsDataStore.edit { it[Keys.SEASON_PREFERENCE] = seasonPreference.name }
    }

    suspend fun setSeasonalDates(
        winterStartMonth: Int,
        winterStartDay: Int,
        summerStartMonth: Int,
        summerStartDay: Int,
    ) {
        context.userPrefsDataStore.edit {
            it[Keys.WINTER_START_MONTH] = winterStartMonth.coerceIn(1, 12)
            it[Keys.WINTER_START_DAY] = winterStartDay.coerceIn(1, 28)
            it[Keys.SUMMER_START_MONTH] = summerStartMonth.coerceIn(1, 12)
            it[Keys.SUMMER_START_DAY] = summerStartDay.coerceIn(1, 28)
        }
    }

    suspend fun setUse24HourClock(use24Hour: Boolean) {
        context.userPrefsDataStore.edit { it[Keys.USE_24_HOUR_CLOCK] = use24Hour }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.userPrefsDataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    suspend fun setNotificationPreferences(
        upcomingEnabled: Boolean? = null,
        startingEnabled: Boolean? = null,
        dailyEnabled: Boolean? = null,
        nextDayEnabled: Boolean? = null,
        minutesBefore: Int? = null,
    ) {
        context.userPrefsDataStore.edit { prefs ->
            upcomingEnabled?.let { prefs[Keys.UPCOMING_REMINDER] = it }
            startingEnabled?.let { prefs[Keys.STARTING_REMINDER] = it }
            dailyEnabled?.let { prefs[Keys.DAILY_REMINDER] = it }
            nextDayEnabled?.let { prefs[Keys.NEXT_DAY_REMINDER] = it }
            minutesBefore?.let { prefs[Keys.REMINDER_MINUTES] = it }
        }
    }

    suspend fun markNotificationPermissionResult(asked: Boolean, denied: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.PERMISSION_ASKED] = asked
            prefs[Keys.PERMISSION_DENIED] = denied
        }
    }

    suspend fun resetAllPreferences() {
        context.userPrefsDataStore.edit { it.clear() }
    }
}
