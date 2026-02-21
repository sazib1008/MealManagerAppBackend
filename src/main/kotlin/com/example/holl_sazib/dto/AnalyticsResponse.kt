package com.example.holl_sazib.dto

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class DailyExpenseResponse(
    val date: LocalDate,
    val totalExpense: BigDecimal
)

data class DailyMealCountResponse(
    val date: LocalDate,
    val mealCount: Long
)

data class CollectionSummaryResponse(
    val hallId: String,
    val month: Int,
    val year: Int,
    val totalCollected: BigDecimal,
    val totalPending: BigDecimal,
    val acceptedCount: Int,
    val pendingCount: Int
)

data class TopExpenseItemResponse(
    val itemName: String,
    val totalCost: BigDecimal
)
