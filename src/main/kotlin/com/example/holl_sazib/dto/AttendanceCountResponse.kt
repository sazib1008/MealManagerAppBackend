package com.example.holl_sazib.dto

import java.time.LocalDate
import java.util.UUID

data class AttendanceCountResponse(
    val date: LocalDate,
    val hallId: String,
    val attendanceCount: Long,
    val pageCount: Int,
    val hasRecords: Boolean
)