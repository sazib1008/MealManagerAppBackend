package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.util.UUID

data class GroceryEstimateRequest(
    @field:NotNull(message = "Hall ID is required")
    val hallId: String,
    
    val date: LocalDate? = null
)