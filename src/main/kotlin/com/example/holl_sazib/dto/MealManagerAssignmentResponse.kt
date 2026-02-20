package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.MealManagerAssignment
import java.time.LocalDateTime
import java.util.UUID

data class MealManagerAssignmentResponse(
    val id: UUID,
    val studentId: UUID,
    val hallId: UUID,
    val assignedAt: LocalDateTime,
    val assignedById: UUID
)

fun MealManagerAssignment.toResponse() = MealManagerAssignmentResponse(
    id = this.id!!,
    studentId = this.student.id!!,
    hallId = this.hall.id!!,
    assignedAt = this.assignedAt,
    assignedById = this.assignedBy.id!!
)
