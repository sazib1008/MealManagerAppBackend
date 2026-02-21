package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.MealManagerAssignment
import java.time.LocalDateTime
import java.util.UUID

data class MealManagerAssignmentResponse(
    val id: String,
    val studentId: String,
    val hallId: String,
    val assignedAt: LocalDateTime,
    val assignedById: String
)

fun MealManagerAssignment.toResponse() = MealManagerAssignmentResponse(
    id = this.id!!.toString(),
    studentId = this.student.id!!.toString(),
    hallId = this.hall.id!!.toString(),
    assignedAt = this.assignedAt,
    assignedById = this.assignedBy.id!!.toString()
)
