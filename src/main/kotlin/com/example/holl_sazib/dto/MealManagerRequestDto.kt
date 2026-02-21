package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.MealManagerRequestStatus
import java.time.LocalDateTime
import java.util.UUID

data class MealManagerRequestCreateDto(
    val termWorkingDays: Int? = null
)

data class MealManagerRequestDto(
    val id: String,
    val hallId: String,
    val studentId: String,
    val status: MealManagerRequestStatus,
    val requestedAt: LocalDateTime,
    val resolvedAt: LocalDateTime?,
    val studentName: String,
    val hallName: String
)

fun com.example.holl_sazib.database.model.MealManagerRequest.toDto() = MealManagerRequestDto(
    id = this.id!!.toString(),
    hallId = this.hall.id!!.toString(),
    studentId = this.student.id!!.toString(),
    status = this.status,
    requestedAt = this.requestedAt,
    resolvedAt = this.resolvedAt,
    studentName = this.student.email.substringBefore("@"),
    hallName = this.hall.name
)