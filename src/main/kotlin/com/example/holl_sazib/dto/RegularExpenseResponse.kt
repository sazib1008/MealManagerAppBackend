package com.example.holl_sazib.dto

import java.math.BigDecimal
import java.time.LocalDate

data class ExpenseDetailDto(
    val costPerPerson: BigDecimal?,
    val mealUnits: Long,
    val totalCost: BigDecimal
)

data class RegularExpenseResponse(
    val success: Boolean,
    val date: LocalDate,
    val expenses: Map<String, ExpenseDetailDto>,
    val message: String
)