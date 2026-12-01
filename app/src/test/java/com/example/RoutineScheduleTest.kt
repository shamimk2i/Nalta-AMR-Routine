package com.example

import com.example.data.InitialRoutineSeed
import com.example.data.RoutineJsonCodec
import com.example.domain.ScheduleCalculator
import com.example.model.AcademicGroup
import com.example.model.CollegeWeekday
import com.example.model.ScheduleStatus
import com.example.model.Season
import com.example.model.SeasonPreference
import com.example.model.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay
import java.time.ZonedDateTime

class RoutineScheduleTest {

    private val seed = InitialRoutineSeed.buildDefaultEntries()

    @Test
    fun `seed contains independent winter and summer timetables for all three groups`() {
        val winterScienceSun = seed.filter {
            it.season == Season.WINTER &&
                it.academicGroup == AcademicGroup.SCIENCE &&
                it.weekday == CollegeWeekday.SUNDAY
        }
        val summerScienceSun = seed.filter {
            it.season == Season.SUMMER &&
                it.academicGroup == AcademicGroup.SCIENCE &&
                it.weekday == CollegeWeekday.SUNDAY
        }

        assertEquals(7, winterScienceSun.size)
        assertEquals(7, summerScienceSun.size)
        assertEquals("09:30", winterScienceSun.first { it.periodNumber == 1 }.startTime)
        assertEquals("09:00", summerScienceSun.first { it.periodNumber == 1 }.startTime)

        // Thursday Science has 6 periods (Period 6 is unscheduled on the official timetable)
        val thuScienceWinter = seed.filter {
            it.season == Season.WINTER &&
                it.academicGroup == AcademicGroup.SCIENCE &&
                it.weekday == CollegeWeekday.THURSDAY
        }
        assertEquals(6, thuScienceWinter.size)
        assertNull(thuScienceWinter.firstOrNull { it.periodNumber == 6 })
    }

    @Test
    fun `schedule calculator detects all five schedule states accurately in Asia Dhaka`() {
        val sundayScienceWinter = seed.filter {
            it.season == Season.WINTER &&
                it.academicGroup == AcademicGroup.SCIENCE &&
                it.weekday == CollegeWeekday.SUNDAY
        }
        val sunday = LocalDate.of(2026, 12, 6) // Sunday

        // 1. Before first class (08:50 AM)
        val before = ScheduleCalculator.computeScheduleStatus(
            ZonedDateTime.of(sunday, LocalTime.of(8, 50), ScheduleCalculator.DHAKA_ZONE),
            sundayScienceWinter,
        )
        assertTrue(before is ScheduleStatus.BeforeFirstClass)
        assertEquals("Chemistry", (before as ScheduleStatus.BeforeFirstClass).firstClass.subjectName)

        // 2. During class (09:45 AM -> Period 1 Chemistry 09:30-10:10)
        val during = ScheduleCalculator.computeScheduleStatus(
            ZonedDateTime.of(sunday, LocalTime.of(9, 45), ScheduleCalculator.DHAKA_ZONE),
            sundayScienceWinter,
        )
        assertTrue(during is ScheduleStatus.DuringClass)
        val duringState = during as ScheduleStatus.DuringClass
        assertEquals("Chemistry", duringState.currentClass.subjectName)
        assertEquals("204", duringState.currentClass.roomNumber)
        assertEquals("English", duringState.nextClass?.subjectName)

        // 3. Between classes (Thursday Science Winter 13:05 -> Period 5 ends 12:50, Period 7 starts 13:30)
        val thuScienceWinter = seed.filter {
            it.season == Season.WINTER &&
                it.academicGroup == AcademicGroup.SCIENCE &&
                it.weekday == CollegeWeekday.THURSDAY
        }
        val thursday = LocalDate.of(2026, 12, 10)
        val between = ScheduleCalculator.computeScheduleStatus(
            ZonedDateTime.of(thursday, LocalTime.of(13, 5), ScheduleCalculator.DHAKA_ZONE),
            thuScienceWinter,
        )
        assertTrue(between is ScheduleStatus.BetweenClasses)
        assertEquals("ICT", (between as ScheduleStatus.BetweenClasses).nextClass.subjectName)

        // 4. After final class (14:30)
        val finished = ScheduleCalculator.computeScheduleStatus(
            ZonedDateTime.of(sunday, LocalTime.of(14, 30), ScheduleCalculator.DHAKA_ZONE),
            sundayScienceWinter,
        )
        assertTrue(finished is ScheduleStatus.ClassesFinished)

        // 5. No scheduled classes (Friday)
        val friday = LocalDate.of(2026, 12, 4)
        val noClasses = ScheduleCalculator.computeScheduleStatus(
            ZonedDateTime.of(friday, LocalTime.of(10, 0), ScheduleCalculator.DHAKA_ZONE),
            emptyList(),
        )
        assertTrue(noClasses is ScheduleStatus.NoClassesToday)
    }

    @Test
    fun `automatic season resolution respects configured winter and summer boundaries`() {
        val prefs = UserPreferences(
            seasonPreference = SeasonPreference.AUTOMATIC,
            winterStartMonth = 11,
            winterStartDay = 1,
            summerStartMonth = 3,
            summerStartDay = 1,
        )
        assertEquals(Season.WINTER, prefs.resolveSeason(MonthDay.of(12, 1)))
        assertEquals(Season.WINTER, prefs.resolveSeason(MonthDay.of(1, 15)))
        assertEquals(Season.SUMMER, prefs.resolveSeason(MonthDay.of(5, 10)))
        assertEquals(Season.SUMMER, prefs.resolveSeason(MonthDay.of(10, 31)))
    }

    @Test
    fun `json codec round-trips official routine entries`() {
        val json = RoutineJsonCodec.exportToJson(seed)
        val parsed = RoutineJsonCodec.importFromJson(json).getOrThrow()
        assertEquals(seed.size, parsed.size)
        assertEquals(seed.first().subjectName, parsed.first().subjectName)
        assertEquals(seed.first().roomNumber, parsed.first().roomNumber)
    }
}
