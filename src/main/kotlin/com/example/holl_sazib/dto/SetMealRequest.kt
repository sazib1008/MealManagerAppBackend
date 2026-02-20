package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.MealStatus
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class SetMealRequest(
    @field:NotNull
    val date: LocalDate?,

    val mealStatus: MealStatus = MealStatus.OFF
)
