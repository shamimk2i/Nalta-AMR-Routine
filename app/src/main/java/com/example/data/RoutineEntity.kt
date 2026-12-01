package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AcademicGroup
import com.example.model.AcademicYear
import com.example.model.CollegeWeekday
import com.example.model.RoutineEntry
import com.example.model.Season
import com.example.model.VerificationStatus

@Entity(tableName = "routine_entries")
data class RoutineEntryEntity(
    @PrimaryKey val id: String,
    val academicYear: String,
    val academicGroup: String,
    val season: String,
    val weekday: String,
    val periodNumber: Int,
    val startTime: String,
    val endTime: String,
    val subjectName: String,
    val subjectNameEnglish: String,
    val roomNumber: String?,
    val teacherName: String?,
    val notes: String?,
    val verificationStatus: String,
    val isCancelled: Boolean = false,
) {
    fun toDomain(): RoutineEntry = RoutineEntry(
        id = id,
        academicYear = AcademicYear.valueOf(academicYear),
        academicGroup = AcademicGroup.valueOf(academicGroup),
        season = Season.valueOf(season),
        weekday = CollegeWeekday.valueOf(weekday),
        periodNumber = periodNumber,
        startTime = startTime,
        endTime = endTime,
        subjectName = subjectName,
        subjectNameEnglish = subjectNameEnglish,
        roomNumber = roomNumber,
        teacherName = teacherName,
        notes = notes,
        verificationStatus = VerificationStatus.valueOf(verificationStatus),
        isCancelled = isCancelled,
    )

    companion object {
        fun fromDomain(entry: RoutineEntry): RoutineEntryEntity = RoutineEntryEntity(
            id = entry.id,
            academicYear = entry.academicYear.name,
            academicGroup = entry.academicGroup.name,
            season = entry.season.name,
            weekday = entry.weekday.name,
            periodNumber = entry.periodNumber,
            startTime = entry.startTime,
            endTime = entry.endTime,
            subjectName = entry.subjectName,
            subjectNameEnglish = entry.subjectNameEnglish,
            roomNumber = entry.roomNumber,
            teacherName = entry.teacherName,
            notes = entry.notes,
            verificationStatus = entry.verificationStatus.name,
            isCancelled = entry.isCancelled,
        )
    }
}
