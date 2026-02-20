package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class GetExpensesRequest(
    @field:NotNull(message = "Start date is required")
    val start: LocalDate,
    
    @field:NotNull(message = "End date is required")
    val end: LocalDate
)

data class GetLiveMealRateRequest(
    @field:NotNull(message = "Start date is required")
    val start: LocalDate,
    
    @field:NotNull(message = "End date is required")
    val end: LocalDate
)