package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.MealAttendance
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class MealAttendanceResponse(
    val id: String,
    val studentId: String,
    val attendanceDate: LocalDate,
    val markedAt: LocalDateTime,
    val markedById: String?
)

fun MealAttendance.toResponse() = MealAttendanceResponse(
    id = this.id!!.toString(), 
    studentId = this.student.id!!.toString(), 
    attendanceDate = this.attendanceDate, 
    markedAt = this.markedAt, 
    markedById = this.markedBy?.id?.toString()
)

