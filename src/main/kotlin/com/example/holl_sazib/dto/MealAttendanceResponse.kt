package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.MealAttendance
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class MealAttendanceResponse(
    val id: UUID,
    val studentId: UUID,
    val attendanceDate: LocalDate,
    val markedAt: LocalDateTime,
    val markedById: UUID?
)

fun MealAttendance.toResponse() = MealAttendanceResponse(
    id = this.id!!, 
    studentId = this.student.id!!, 
    attendanceDate = this.attendanceDate, 
    markedAt = this.markedAt, 
    markedById = this.markedBy?.id
)

