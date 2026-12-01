package com.example.data

import com.example.model.AcademicGroup
import com.example.model.AcademicYear
import com.example.model.CollegeWeekday
import com.example.model.RoutineEntry
import com.example.model.Season
import com.example.model.VerificationStatus
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class RoutineEntryJson(
    val id: String,
    val academicYear: String,
    val academicGroup: String,
    val season: String,
    val weekday: String,
    val periodNumber: Int,
    val startTime: String,
    val endTime: String,
    val subjectName: String,
    val subjectNameEnglish: String,
    val roomNumber: String? = null,
    val teacherName: String? = null,
    val notes: String? = null,
    val verificationStatus: String = VerificationStatus.VERIFIED.name,
    val isCancelled: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class RoutineExportBundle(
    val college: String = "Nalta Ahsania Mission Residential Degree College",
    val version: Int = 1,
    val entries: List<RoutineEntryJson>,
)

object RoutineJsonCodec {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val bundleAdapter = moshi.adapter(RoutineExportBundle::class.java).indent("  ")

    fun exportToJson(entries: List<RoutineEntry>): String {
        val dto = RoutineExportBundle(
            entries = entries.map {
                RoutineEntryJson(
                    id = it.id,
                    academicYear = it.academicYear.name,
                    academicGroup = it.academicGroup.name,
                    season = it.season.name,
                    weekday = it.weekday.name,
                    periodNumber = it.periodNumber,
                    startTime = it.startTime,
                    endTime = it.endTime,
                    subjectName = it.subjectName,
                    subjectNameEnglish = it.subjectNameEnglish,
                    roomNumber = it.roomNumber,
                    teacherName = it.teacherName,
                    notes = it.notes,
                    verificationStatus = it.verificationStatus.name,
                    isCancelled = it.isCancelled,
                )
            },
        )
        return bundleAdapter.toJson(dto)
    }

    fun importFromJson(rawJson: String): Result<List<RoutineEntry>> {
        return runCatching {
            val bundle = bundleAdapter.fromJson(rawJson)
                ?: throw IllegalArgumentException("Invalid or empty routine JSON file.")
            bundle.entries.map { item ->
                RoutineEntry(
                    id = item.id.ifBlank {
                        "custom_${item.season.lowercase()}_${item.academicGroup.lowercase()}_${item.weekday.lowercase()}_p${item.periodNumber}"
                    },
                    academicYear = AcademicYear.valueOf(item.academicYear),
                    academicGroup = AcademicGroup.valueOf(item.academicGroup),
                    season = Season.valueOf(item.season),
                    weekday = CollegeWeekday.valueOf(item.weekday),
                    periodNumber = item.periodNumber.coerceIn(1, 12),
                    startTime = item.startTime,
                    endTime = item.endTime,
                    subjectName = item.subjectName,
                    subjectNameEnglish = item.subjectNameEnglish.ifBlank { item.subjectName },
                    roomNumber = item.roomNumber?.takeIf { it.isNotBlank() },
                    teacherName = item.teacherName?.takeIf { it.isNotBlank() },
                    notes = item.notes?.takeIf { it.isNotBlank() },
                    verificationStatus = runCatching {
                        VerificationStatus.valueOf(item.verificationStatus)
                    }.getOrDefault(VerificationStatus.UNVERIFIED),
                    isCancelled = item.isCancelled,
                )
            }
        }
    }
}
