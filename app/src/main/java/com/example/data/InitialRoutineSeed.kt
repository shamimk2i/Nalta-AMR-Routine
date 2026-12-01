package com.example.data

import com.example.model.AcademicGroup
import com.example.model.AcademicYear
import com.example.model.CollegeWeekday
import com.example.model.RoutineEntry
import com.example.model.Season
import com.example.model.VerificationStatus

/**
 * Official First Year (HSC) Class Routine 2026
 * Source: Nalta Ahsania Mission Residential Degree College, Nalta Mobaraknagar, Kaliganj, Satkhira.
 *
 * All classroom numbers are transcribed directly from the official timetable sheet.
 * Teacher names are intentionally left null where not printed on the official sheet.
 * Winter and Summer timings are stored as independent seasonal datasets.
 */
object InitialRoutineSeed {

    private data class PeriodTiming(
        val periodNumber: Int,
        val startTime: String,
        val endTime: String,
    )

    private val summerTimings = listOf(
        PeriodTiming(1, "09:00", "09:40"),
        PeriodTiming(2, "09:40", "10:20"),
        PeriodTiming(3, "10:20", "11:00"),
        PeriodTiming(4, "11:00", "11:40"),
        PeriodTiming(5, "11:40", "12:20"),
        PeriodTiming(6, "12:20", "13:00"),
        PeriodTiming(7, "13:00", "13:40"),
    )

    private val winterTimings = listOf(
        PeriodTiming(1, "09:30", "10:10"),
        PeriodTiming(2, "10:10", "10:50"),
        PeriodTiming(3, "10:50", "11:30"),
        PeriodTiming(4, "11:30", "12:10"),
        PeriodTiming(5, "12:10", "12:50"),
        PeriodTiming(6, "12:50", "13:30"),
        PeriodTiming(7, "13:30", "14:10"),
    )

    private data class CellSpec(
        val weekday: CollegeWeekday,
        val group: AcademicGroup,
        val period: Int,
        val subjectName: String,
        val subjectNameEnglish: String,
        val roomNumber: String?,
        val notes: String? = null,
        val status: VerificationStatus = VerificationStatus.VERIFIED,
    )

    private fun sectionedRoom(
        group: AcademicGroup,
        secARoom: String,
        secBRoom: String,
    ): Pair<String, String> {
        return when (group) {
            AcademicGroup.HUMANITIES -> {
                "$secARoom (Sec A) / $secBRoom (Sec B)" to
                    "Sec A (Roll 301–350): Room $secARoom • Sec B (Roll 351+): Room $secBRoom"
            }
            AcademicGroup.BUSINESS_STUDIES, AcademicGroup.SCIENCE -> {
                "$secARoom (Sec A)" to
                    "Section A (Science & Business Studies): Room $secARoom • Section B (Humanities Roll 351+): Room $secBRoom"
            }
        }
    }

    private fun buildSectionedCell(
        weekday: CollegeWeekday,
        group: AcademicGroup,
        period: Int,
        subject: String,
        subjectEnglish: String,
        secARoom: String,
        secBRoom: String,
    ): CellSpec {
        val (room, note) = sectionedRoom(group, secARoom, secBRoom)
        return CellSpec(
            weekday = weekday,
            group = group,
            period = period,
            subjectName = subject,
            subjectNameEnglish = subjectEnglish,
            roomNumber = room,
            notes = note,
        )
    }

    private val firstYearCells: List<CellSpec> = buildList {
        // ===================== SUNDAY (রবিবার) =====================
        // Humanities
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.HUMANITIES, 1, "Economics / Civics / Logic", "Economics, Civics & Good Governance, Logic", "302 / 201 / 401", "Economics: Room 302 • Civics: Room 201 • Logic: Room 401"))
        add(buildSectionedCell(CollegeWeekday.SUNDAY, AcademicGroup.HUMANITIES, 2, "English", "English", "303", "402"))
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.HUMANITIES, 3, "Geography / Social Work", "Geography & Social Work", "303 / 302", "Geography: Room 303 • Social Work: Room 302"))
        add(buildSectionedCell(CollegeWeekday.SUNDAY, AcademicGroup.HUMANITIES, 4, "Bangla", "Bangla", "301", "402"))
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.HUMANITIES, 5, "History / Islamic History", "History & Islamic History and Culture", "201 / 402", "History: Room 201 • Islamic History: Room 402"))
        add(buildSectionedCell(CollegeWeekday.SUNDAY, AcademicGroup.HUMANITIES, 6, "ICT", "Information & Communication Technology", "303", "201"))
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.HUMANITIES, 7, "Psychology / Agriculture / Islamic Studies", "Psychology, Agriculture Studies & Islamic Studies", "302 / 301 / 201", "Psychology: Room 302 • Agriculture: Room 301 • Islamic Studies: Room 201"))

        // Business Studies
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.BUSINESS_STUDIES, 1, "Production Management", "Production Management & Marketing", "202"))
        add(buildSectionedCell(CollegeWeekday.SUNDAY, AcademicGroup.BUSINESS_STUDIES, 2, "English", "English", "303", "402"))
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.BUSINESS_STUDIES, 3, "Business Organization", "Business Organization & Management", "202"))
        add(buildSectionedCell(CollegeWeekday.SUNDAY, AcademicGroup.BUSINESS_STUDIES, 4, "Bangla", "Bangla", "301", "402"))
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.BUSINESS_STUDIES, 5, "Accounting", "Accounting", "202"))
        add(buildSectionedCell(CollegeWeekday.SUNDAY, AcademicGroup.BUSINESS_STUDIES, 6, "ICT", "Information & Communication Technology", "303", "201"))
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.BUSINESS_STUDIES, 7, "Agriculture Studies", "Agriculture Studies", "301"))

        // Science
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.SCIENCE, 1, "Chemistry", "Chemistry", "204"))
        add(buildSectionedCell(CollegeWeekday.SUNDAY, AcademicGroup.SCIENCE, 2, "English", "English", "303", "402"))
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.SCIENCE, 3, "Biology", "Biology", "204"))
        add(buildSectionedCell(CollegeWeekday.SUNDAY, AcademicGroup.SCIENCE, 4, "Bangla", "Bangla", "301", "402"))
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.SCIENCE, 5, "Physics", "Physics", "204"))
        add(buildSectionedCell(CollegeWeekday.SUNDAY, AcademicGroup.SCIENCE, 6, "ICT", "Information & Communication Technology", "303", "201"))
        add(CellSpec(CollegeWeekday.SUNDAY, AcademicGroup.SCIENCE, 7, "Agriculture / Higher Math (Practical)", "Agriculture Studies & Higher Mathematics Practical", "301 / 204", "Agriculture Studies: Room 301 • Higher Math Practical: Room 204"))

        // ===================== MONDAY (সোমবার) =====================
        // Humanities
        add(buildSectionedCell(CollegeWeekday.MONDAY, AcademicGroup.HUMANITIES, 1, "Bangla", "Bangla", "303", "402"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.HUMANITIES, 2, "History / Islamic History", "History & Islamic History and Culture", "302 / 201", "History: Room 302 • Islamic History: Room 201"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.HUMANITIES, 3, "Agriculture / Psychology / Islamic Studies", "Agriculture Studies, Psychology & Islamic Studies", "301 / 303 / 401", "Agriculture: Room 301 • Psychology: Room 303 • Islamic Studies: Room 401"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.HUMANITIES, 4, "Geography / Social Work", "Geography & Social Work", "303 / 302", "Geography: Room 303 • Social Work: Room 302"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.HUMANITIES, 5, "Economics / Civics / Logic", "Economics, Civics & Good Governance, Logic", "302 / 402 / 401", "Economics: Room 302 • Civics: Room 402 • Logic: Room 401"))
        add(buildSectionedCell(CollegeWeekday.MONDAY, AcademicGroup.HUMANITIES, 6, "English", "English", "303", "402"))
        add(buildSectionedCell(CollegeWeekday.MONDAY, AcademicGroup.HUMANITIES, 7, "ICT", "Information & Communication Technology", "201", "402"))

        // Business Studies
        add(buildSectionedCell(CollegeWeekday.MONDAY, AcademicGroup.BUSINESS_STUDIES, 1, "Bangla", "Bangla", "303", "402"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.BUSINESS_STUDIES, 2, "Business Organization", "Business Organization & Management", "202"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.BUSINESS_STUDIES, 3, "Agriculture Studies", "Agriculture Studies", "301"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.BUSINESS_STUDIES, 4, "Production & Marketing", "Production Management & Marketing", "201"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.BUSINESS_STUDIES, 5, "Accounting", "Accounting", "201"))
        add(buildSectionedCell(CollegeWeekday.MONDAY, AcademicGroup.BUSINESS_STUDIES, 6, "English", "English", "303", "402"))
        add(buildSectionedCell(CollegeWeekday.MONDAY, AcademicGroup.BUSINESS_STUDIES, 7, "ICT", "Information & Communication Technology", "201", "402"))

        // Science
        add(buildSectionedCell(CollegeWeekday.MONDAY, AcademicGroup.SCIENCE, 1, "Bangla", "Bangla", "303", "402"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.SCIENCE, 2, "Chemistry", "Chemistry", "204"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.SCIENCE, 3, "Agriculture / Higher Math", "Agriculture Studies & Higher Mathematics", "301 / 204", "Agriculture Studies: Room 301 • Higher Math: Room 204"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.SCIENCE, 4, "Physics", "Physics", "204"))
        add(CellSpec(CollegeWeekday.MONDAY, AcademicGroup.SCIENCE, 5, "Biology (Theory)", "Biology (Theory)", "204", "Marked 'T' (Theory) on printed timetable"))
        add(buildSectionedCell(CollegeWeekday.MONDAY, AcademicGroup.SCIENCE, 6, "English", "English", "303", "402"))
        add(buildSectionedCell(CollegeWeekday.MONDAY, AcademicGroup.SCIENCE, 7, "ICT", "Information & Communication Technology", "201", "402"))

        // ===================== TUESDAY (মঙ্গলবার) =====================
        // Humanities
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.HUMANITIES, 1, "Geography / Social Work", "Geography & Social Work", "303 / 401", "Geography: Room 303 • Social Work: Room 401"))
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.HUMANITIES, 2, "Economics / Civics / Logic", "Economics, Civics & Good Governance, Logic", "302 / 303 / 401", "Economics: Room 302 • Civics: Room 303 • Logic: Room 401"))
        add(buildSectionedCell(CollegeWeekday.TUESDAY, AcademicGroup.HUMANITIES, 3, "ICT", "Information & Communication Technology", "201", "402"))
        add(buildSectionedCell(CollegeWeekday.TUESDAY, AcademicGroup.HUMANITIES, 4, "English", "English", "303", "402"))
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.HUMANITIES, 5, "Agriculture / Psychology / Islamic Studies", "Agriculture Studies, Psychology & Islamic Studies", "301 / 201 / 302", "Agriculture: Room 301 • Psychology: Room 201 • Islamic Studies: Room 302"))
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.HUMANITIES, 6, "History / Islamic History", "History & Islamic History and Culture", "201 / 301", "History: Room 201 • Islamic History: Room 301"))
        add(buildSectionedCell(CollegeWeekday.TUESDAY, AcademicGroup.HUMANITIES, 7, "Bangla", "Bangla", "301", "303"))

        // Business Studies
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.BUSINESS_STUDIES, 1, "Accounting", "Accounting", "302"))
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.BUSINESS_STUDIES, 2, "Production & Marketing", "Production Management & Marketing", "202"))
        add(buildSectionedCell(CollegeWeekday.TUESDAY, AcademicGroup.BUSINESS_STUDIES, 3, "ICT", "Information & Communication Technology", "201", "402"))
        add(buildSectionedCell(CollegeWeekday.TUESDAY, AcademicGroup.BUSINESS_STUDIES, 4, "English", "English", "303", "402"))
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.BUSINESS_STUDIES, 5, "Agriculture Studies", "Agriculture Studies", "301"))
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.BUSINESS_STUDIES, 6, "Business Organization", "Business Organization & Management", "202"))
        add(buildSectionedCell(CollegeWeekday.TUESDAY, AcademicGroup.BUSINESS_STUDIES, 7, "Bangla", "Bangla", "301", "303"))

        // Science
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.SCIENCE, 1, "Chemistry (Theory)", "Chemistry (Theory)", "204", "Marked 'T' (Theory) on printed timetable"))
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.SCIENCE, 2, "Physics", "Physics", "204"))
        add(buildSectionedCell(CollegeWeekday.TUESDAY, AcademicGroup.SCIENCE, 3, "ICT", "Information & Communication Technology", "201", "402"))
        add(buildSectionedCell(CollegeWeekday.TUESDAY, AcademicGroup.SCIENCE, 4, "English", "English", "303", "402"))
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.SCIENCE, 5, "Agriculture / Higher Math", "Agriculture Studies & Higher Mathematics", "301 / 204", "Agriculture Studies: Room 301 • Higher Math: Room 204"))
        add(CellSpec(CollegeWeekday.TUESDAY, AcademicGroup.SCIENCE, 6, "Biology (Practical)", "Biology Practical", "204"))
        add(buildSectionedCell(CollegeWeekday.TUESDAY, AcademicGroup.SCIENCE, 7, "Bangla", "Bangla", "301", "303"))

        // ===================== WEDNESDAY (বুধবার) =====================
        // Humanities
        add(buildSectionedCell(CollegeWeekday.WEDNESDAY, AcademicGroup.HUMANITIES, 1, "ICT", "Information & Communication Technology", "303", "402"))
        add(buildSectionedCell(CollegeWeekday.WEDNESDAY, AcademicGroup.HUMANITIES, 2, "English", "English", "303", "402"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.HUMANITIES, 3, "Agriculture / Psychology / Islamic Studies", "Agriculture Studies, Psychology & Islamic Studies", "301 / 302 / 303", "Agriculture: Room 301 • Psychology: Room 302 • Islamic Studies: Room 303"))
        add(buildSectionedCell(CollegeWeekday.WEDNESDAY, AcademicGroup.HUMANITIES, 4, "Bangla", "Bangla", "301", "201"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.HUMANITIES, 5, "Geography / Social Work", "Geography & Social Work", "402 / 302", "Geography: Room 402 • Social Work: Room 302"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.HUMANITIES, 6, "Economics / Civics / Logic", "Economics, Civics & Good Governance, Logic", "303 / 302 / 401", "Economics: Room 303 • Civics: Room 302 • Logic: Room 401"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.HUMANITIES, 7, "History / Islamic History", "History & Islamic History and Culture", "201 / 301", "History: Room 201 • Islamic History: Room 301"))

        // Business Studies
        add(buildSectionedCell(CollegeWeekday.WEDNESDAY, AcademicGroup.BUSINESS_STUDIES, 1, "ICT", "Information & Communication Technology", "303", "402"))
        add(buildSectionedCell(CollegeWeekday.WEDNESDAY, AcademicGroup.BUSINESS_STUDIES, 2, "English", "English", "303", "402"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.BUSINESS_STUDIES, 3, "Agriculture Studies", "Agriculture Studies", "301"))
        add(buildSectionedCell(CollegeWeekday.WEDNESDAY, AcademicGroup.BUSINESS_STUDIES, 4, "Bangla", "Bangla", "301", "201"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.BUSINESS_STUDIES, 5, "Production Management", "Production Management & Marketing", "202"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.BUSINESS_STUDIES, 6, "Accounting", "Accounting", "202"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.BUSINESS_STUDIES, 7, "Business Organization", "Business Organization & Management", "202"))

        // Science
        add(buildSectionedCell(CollegeWeekday.WEDNESDAY, AcademicGroup.SCIENCE, 1, "ICT", "Information & Communication Technology", "303", "402"))
        add(buildSectionedCell(CollegeWeekday.WEDNESDAY, AcademicGroup.SCIENCE, 2, "English", "English", "303", "402"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.SCIENCE, 3, "Agriculture / Higher Math", "Agriculture Studies & Higher Mathematics", "301 / 204", "Agriculture Studies: Room 301 • Higher Math: Room 204"))
        add(buildSectionedCell(CollegeWeekday.WEDNESDAY, AcademicGroup.SCIENCE, 4, "Bangla", "Bangla", "301", "201"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.SCIENCE, 5, "Biology", "Biology", "204"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.SCIENCE, 6, "Chemistry (Practical)", "Chemistry Practical", "204"))
        add(CellSpec(CollegeWeekday.WEDNESDAY, AcademicGroup.SCIENCE, 7, "Physics (Practical)", "Physics Practical", "204"))

        // ===================== THURSDAY (বৃহস্পতিবার) =====================
        // Humanities
        add(buildSectionedCell(CollegeWeekday.THURSDAY, AcademicGroup.HUMANITIES, 1, "English", "English", "402", "303"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.HUMANITIES, 2, "Agriculture / Psychology / Islamic Studies", "Agriculture Studies, Psychology & Islamic Studies", "301 / 303 / 302", "Agriculture: Room 301 • Psychology: Room 303 • Islamic Studies: Room 302"))
        add(buildSectionedCell(CollegeWeekday.THURSDAY, AcademicGroup.HUMANITIES, 3, "Bangla", "Bangla", "301", "402"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.HUMANITIES, 4, "History / Islamic History", "History & Islamic History and Culture", "401 / 402", "History: Room 401 • Islamic History: Room 402"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.HUMANITIES, 5, "Economics / Civics / Logic", "Economics, Civics & Good Governance, Logic", "201 / 303 / 401", "Economics: Room 201 • Civics: Room 303 • Logic: Room 401"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.HUMANITIES, 6, "Geography / Social Work", "Geography & Social Work", "302 / 303", "Geography: Room 302 • Social Work: Room 303"))
        add(buildSectionedCell(CollegeWeekday.THURSDAY, AcademicGroup.HUMANITIES, 7, "ICT", "Information & Communication Technology", "303", "201"))

        // Business Studies
        add(buildSectionedCell(CollegeWeekday.THURSDAY, AcademicGroup.BUSINESS_STUDIES, 1, "English", "English", "402", "303"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.BUSINESS_STUDIES, 2, "Agriculture Studies", "Agriculture Studies", "301"))
        add(buildSectionedCell(CollegeWeekday.THURSDAY, AcademicGroup.BUSINESS_STUDIES, 3, "Bangla", "Bangla", "301", "402"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.BUSINESS_STUDIES, 4, "Production Management", "Production Management & Marketing", "202"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.BUSINESS_STUDIES, 5, "Accounting", "Accounting", "202"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.BUSINESS_STUDIES, 6, "Business Organization", "Business Organization & Management", "301"))
        add(buildSectionedCell(CollegeWeekday.THURSDAY, AcademicGroup.BUSINESS_STUDIES, 7, "ICT", "Information & Communication Technology", "303", "201"))

        // Science (Note: Period 6 is blank/unscheduled on the official timetable)
        add(buildSectionedCell(CollegeWeekday.THURSDAY, AcademicGroup.SCIENCE, 1, "English", "English", "402", "303"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.SCIENCE, 2, "Agriculture / Higher Math", "Agriculture Studies & Higher Mathematics", "301 / 205", "Agriculture Studies: Room 301 • Higher Math: Room 205"))
        add(buildSectionedCell(CollegeWeekday.THURSDAY, AcademicGroup.SCIENCE, 3, "Bangla", "Bangla", "301", "402"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.SCIENCE, 4, "Chemistry (Practical)", "Chemistry Practical", "204"))
        add(CellSpec(CollegeWeekday.THURSDAY, AcademicGroup.SCIENCE, 5, "Physics", "Physics", "204"))
        add(buildSectionedCell(CollegeWeekday.THURSDAY, AcademicGroup.SCIENCE, 7, "ICT", "Information & Communication Technology", "303", "201"))
    }

    fun buildDefaultEntries(): List<RoutineEntry> {
        val result = mutableListOf<RoutineEntry>()
        for (season in Season.entries) {
            val timings = when (season) {
                Season.SUMMER -> summerTimings
                Season.WINTER -> winterTimings
            }
            for (cell in firstYearCells) {
                val timing = timings.first { it.periodNumber == cell.period }
                val id = "hsc1_${season.name.lowercase()}_${cell.group.name.lowercase()}_${cell.weekday.name.lowercase()}_p${cell.period}"
                result.add(
                    RoutineEntry(
                        id = id,
                        academicYear = AcademicYear.FIRST_YEAR,
                        academicGroup = cell.group,
                        season = season,
                        weekday = cell.weekday,
                        periodNumber = cell.period,
                        startTime = timing.startTime,
                        endTime = timing.endTime,
                        subjectName = cell.subjectName,
                        subjectNameEnglish = cell.subjectNameEnglish,
                        roomNumber = cell.roomNumber,
                        teacherName = null,
                        notes = cell.notes,
                        verificationStatus = cell.status,
                        isCancelled = false,
                    )
                )
            }
        }
        return result
    }
}
