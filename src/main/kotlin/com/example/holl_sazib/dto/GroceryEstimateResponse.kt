package com.example.holl_sazib.dto

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class GroceryEstimateResponse(
    val hallId: String,
    val date: LocalDate,
    val totalMealUnits: Long,
    val items: List<GroceryEstimateItemResponse>
)

data class GroceryEstimateItemResponse(
    val itemName: String,
    val quantity: BigDecimal,
    val unit: String
)
