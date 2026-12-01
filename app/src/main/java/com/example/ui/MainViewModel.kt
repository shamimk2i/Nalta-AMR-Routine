package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NaltaRoutineApp
import com.example.data.RoutineJsonCodec
import com.example.domain.ScheduleCalculator
import com.example.model.AcademicGroup
import com.example.model.AcademicYear
import com.example.model.CollegeWeekday
import com.example.model.PeriodVisualState
import com.example.model.RoutineEntry
import com.example.model.ScheduleStatus
import com.example.model.Season
import com.example.model.SeasonPreference
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import com.example.notifications.RoutineNotificationHelper
import com.example.notifications.RoutineReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.MonthDay
import java.time.ZonedDateTime

data class MainUiState(
    val isLoading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val nowDhaka: ZonedDateTime = ScheduleCalculator.nowInDhaka(),
    val activeSeason: Season = Season.WINTER,
    val todayWeekday: CollegeWeekday = CollegeWeekday.fromDayOfWeek(ScheduleCalculator.nowInDhaka().dayOfWeek),
    val allEntries: List<RoutineEntry> = emptyList(),
    val todayEntries: List<RoutineEntry> = emptyList(),
    val scheduleStatus: ScheduleStatus = ScheduleStatus.NoClassesToday(
        weekday = CollegeWeekday.SUNDAY,
        reason = "Loading routine...",
    ),
    val statusBannerMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NaltaRoutineApp
    private val routineRepository = app.routineRepository
    private val prefsRepository = app.preferencesRepository

    private val tickerFlow = flow {
        while (true) {
            emit(ScheduleCalculator.nowInDhaka())
            delay(1000L)
        }
    }

    private val bannerMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<MainUiState> = combine(
        prefsRepository.preferencesFlow,
        routineRepository.allEntries,
        tickerFlow,
        bannerMessage,
    ) { prefs, allEntries, nowDhaka, banner ->
        val resolvedSeason = prefs.resolveSeason(MonthDay.from(nowDhaka))
        val todayWeekday = CollegeWeekday.fromDayOfWeek(nowDhaka.dayOfWeek)
        val todayEntries = allEntries
            .filter {
                it.academicYear == prefs.selectedYear &&
                    it.academicGroup == prefs.selectedGroup &&
                    it.season == resolvedSeason &&
                    it.weekday == todayWeekday
            }
            .sortedWith(
                compareBy<RoutineEntry> { it.periodNumber }
                    .thenBy { ScheduleCalculator.parseLocalTime(it.startTime) ?: LocalTime.MAX },
            )

        val status = ScheduleCalculator.computeScheduleStatus(nowDhaka, todayEntries)

        MainUiState(
            isLoading = false,
            preferences = prefs,
            nowDhaka = nowDhaka,
            activeSeason = resolvedSeason,
            todayWeekday = todayWeekday,
            allEntries = allEntries,
            todayEntries = todayEntries,
            scheduleStatus = status,
            statusBannerMessage = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(),
    )

    init {
        viewModelScope.launch {
            routineRepository.ensureSeeded()
            rescheduleAlarms()
        }
    }

    fun clearBannerMessage() {
        bannerMessage.value = null
    }

    fun completeOnboarding(group: AcademicGroup, seasonPreference: SeasonPreference) {
        viewModelScope.launch {
            prefsRepository.completeOnboarding(group, seasonPreference)
            rescheduleAlarms()
        }
    }

    fun setGroup(group: AcademicGroup) {
        viewModelScope.launch {
            prefsRepository.setSelectedGroup(group)
            rescheduleAlarms()
        }
    }

    fun setAcademicYear(year: AcademicYear) {
        viewModelScope.launch {
            prefsRepository.setSelectedYear(year)
            rescheduleAlarms()
        }
    }

    fun setSeasonPreference(seasonPreference: SeasonPreference) {
        viewModelScope.launch {
            prefsRepository.setSeasonPreference(seasonPreference)
            rescheduleAlarms()
        }
    }

    fun setSeasonalDates(
        winterStartMonth: Int,
        winterStartDay: Int,
        summerStartMonth: Int,
        summerStartDay: Int,
    ) {
        viewModelScope.launch {
            prefsRepository.setSeasonalDates(
                winterStartMonth = winterStartMonth,
                winterStartDay = winterStartDay,
                summerStartMonth = summerStartMonth,
                summerStartDay = summerStartDay,
            )
            rescheduleAlarms()
            bannerMessage.value = "Seasonal automatic dates updated."
        }
    }

    fun setUse24HourClock(use24Hour: Boolean) {
        viewModelScope.launch {
            prefsRepository.setUse24HourClock(use24Hour)
            rescheduleAlarms()
        }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            prefsRepository.setThemeMode(themeMode)
        }
    }

    fun updateNotificationPrefs(
        upcomingEnabled: Boolean? = null,
        startingEnabled: Boolean? = null,
        dailyEnabled: Boolean? = null,
        nextDayEnabled: Boolean? = null,
        minutesBefore: Int? = null,
    ) {
        viewModelScope.launch {
            prefsRepository.setNotificationPreferences(
                upcomingEnabled = upcomingEnabled,
                startingEnabled = startingEnabled,
                dailyEnabled = dailyEnabled,
                nextDayEnabled = nextDayEnabled,
                minutesBefore = minutesBefore,
            )
            rescheduleAlarms()
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        viewModelScope.launch {
            prefsRepository.markNotificationPermissionResult(
                asked = true,
                denied = !granted,
            )
            if (granted) {
                rescheduleAlarms()
                bannerMessage.value = "Class notifications enabled."
            }
        }
    }

    fun sendTestNotification() {
        val state = uiState.value
        val sampleEntry = state.todayEntries.firstOrNull { !it.isCancelled }
        val subject = sampleEntry?.subjectName ?: "Economics"
        val room = sampleEntry?.displayRoom ?: "Room 303"
        val minutes = state.preferences.reminderMinutesBefore
        RoutineNotificationHelper.showNotification(
            context = app,
            channelId = RoutineNotificationHelper.CHANNEL_CLASS_ALERTS,
            notificationId = 9090,
            dedupKey = null,
            title = "Nalta Routine Test Alert",
            message = "Your next class, $subject, starts in $minutes minutes. $room.",
        )
    }

    fun saveRoutineEntry(entry: RoutineEntry) {
        viewModelScope.launch {
            routineRepository.upsert(entry)
            rescheduleAlarms()
            bannerMessage.value = "Saved ${entry.subjectName} (${entry.season.displayName})."
        }
    }

    fun deleteRoutineEntry(id: String) {
        viewModelScope.launch {
            routineRepository.deleteById(id)
            rescheduleAlarms()
            bannerMessage.value = "Class entry deleted."
        }
    }

    fun exportRoutineJson(): String {
        return RoutineJsonCodec.exportToJson(uiState.value.allEntries)
    }

    fun importRoutineJson(rawJson: String) {
        viewModelScope.launch {
            val result = RoutineJsonCodec.importFromJson(rawJson)
            result.onSuccess { imported ->
                if (imported.isEmpty()) {
                    bannerMessage.value = "Import failed: JSON file contained 0 entries."
                } else {
                    routineRepository.replaceAll(imported)
                    rescheduleAlarms()
                    bannerMessage.value = "Imported ${imported.size} timetable entries."
                }
            }.onFailure { err ->
                bannerMessage.value = "Import failed: ${err.message ?: "Invalid JSON format"}"
            }
        }
    }

    fun resetRoutineToOfficial() {
        viewModelScope.launch {
            routineRepository.resetToOfficialSeed()
            rescheduleAlarms()
            bannerMessage.value = "Official Nalta College routine restored."
        }
    }

    fun resetAllPreferences() {
        viewModelScope.launch {
            prefsRepository.resetAllPreferences()
            RoutineReminderScheduler.cancelAll(app)
        }
    }

    fun computeVisualState(entry: RoutineEntry, weekday: CollegeWeekday): PeriodVisualState {
        return ScheduleCalculator.computePeriodVisualState(
            entry = entry,
            now = uiState.value.nowDhaka,
            viewingWeekday = weekday,
        )
    }

    private suspend fun rescheduleAlarms() {
        val prefs = prefsRepository.getCurrent()
        val entries = routineRepository.getAllOnce()
        RoutineReminderScheduler.rescheduleAll(app, prefs, entries)
    }
}
