package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.MealManagerRequest
import com.example.holl_sazib.database.model.MealManagerRequestStatus
import java.time.LocalDateTime
import java.util.UUID

data class MealManagerRequestCreateDto(
    val termWorkingDays: Int? = null
)

data class MealManagerRequestDto(
    val id: UUID,
    val hallId: UUID,
    val studentId: UUID,
    val status: MealManagerRequestStatus,
    val requestedAt: LocalDateTime,
    val resolvedAt: LocalDateTime?
)

fun MealManagerRequest.toDto() = MealManagerRequestDto(
    id = this.id!!,
    hallId = this.hall.id!!,
    studentId = this.student.id!!,
    status = this.status,
    requestedAt = this.requestedAt,
    resolvedAt = this.resolvedAt
)

