package com.example.holl_sazib.dto

import java.math.BigDecimal
import java.time.LocalDate

data class StudentMealExpenseResponse(
    val studentId: String,
    val mealRate: BigDecimal,
    val mealsConsumed: Long,
    val totalMealExpense: BigDecimal,
    val period: PeriodDto
)

data class PeriodDto(
    val start: LocalDate,
    val end: LocalDate
)