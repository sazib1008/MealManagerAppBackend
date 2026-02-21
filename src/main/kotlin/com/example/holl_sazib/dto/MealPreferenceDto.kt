package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.MealPreference
import com.example.holl_sazib.database.model.MealStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class MealPreferenceDto(
    val id: String,
    val studentId: String,
    val date: LocalDate,
    val mealStatus: MealStatus,
    val guestCount: Int,
    val updatedAt: LocalDateTime
)

fun MealPreference.toDto() = MealPreferenceDto(
    id = this.id!!.toString(),
    studentId = this.student.id!!.toString(),
    date = this.date,
    mealStatus = this.mealStatus,
    guestCount = this.guestCount,
    updatedAt = this.updatedAt
)

