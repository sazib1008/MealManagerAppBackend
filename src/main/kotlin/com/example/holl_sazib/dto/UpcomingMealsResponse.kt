package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.MealStatus
import java.time.LocalDate
import java.util.UUID

data class MealCountsDto(
    val totalMealUnits: Long,
    val guests: Long,
    val totalMeals: Long
)

data class MealDetailDto(
    val studentId: UUID,
    val studentName: String,
    val email: String,
    val mealStatus: MealStatus,
    val guestCount: Int
)

data class UpcomingMealsResponse(
    val date: LocalDate,
    val mealCounts: MealCountsDto,
    val mealDetails: List<MealDetailDto>
)