package com.example.holl_sazib.dto

import java.math.BigDecimal
import java.time.LocalDate

data class LiveMealRateResponse(
    val totalBazarExpense: BigDecimal,
    val managerFeeTotal: BigDecimal,
    val totalConsumedMeals: Long,
    val currentMealRate: BigDecimal?,
    val startDate: LocalDate,
    val endDate: LocalDate
)
