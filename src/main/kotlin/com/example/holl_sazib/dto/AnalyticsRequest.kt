package com.example.holl_sazib.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import java.util.UUID

data class MonthlyExpenseRequest(
    @field:NotNull(message = "Hall ID is required")
    val hallId: String,
    
    @field:Min(1, message = "Month must be between 1 and 12")
    @field:Max(12, message = "Month must be between 1 and 12")
    val month: Int,
    
    @field:Min(2000, message = "Year must be valid")
    val year: Int
)

data class MealTrendsRequest(
    @field:NotNull(message = "Hall ID is required")
    val hallId: String,
    
    @field:Min(1, message = "Month must be between 1 and 12")
    @field:Max(12, message = "Month must be between 1 and 12")
    val month: Int,
    
    @field:Min(2000, message = "Year must be valid")
    val year: Int
)

data class CollectionSummaryRequest(
    @field:NotNull(message = "Hall ID is required")
    val hallId: String,
    
    @field:Min(1, message = "Month must be between 1 and 12")
    @field:Max(12, message = "Month must be between 1 and 12")
    val month: Int,
    
    @field:Min(2000, message = "Year must be valid")
    val year: Int
)

data class TopExpenseItemsRequest(
    @field:NotNull(message = "Hall ID is required")
    val hallId: String,
    
    @field:Min(1, message = "Month must be between 1 and 12")
    @field:Max(12, message = "Month must be between 1 and 12")
    val month: Int,
    
    @field:Min(2000, message = "Year must be valid")
    val year: Int,
    
    @field:Min(1, message = "Limit must be at least 1")
    @field:Max(100, message = "Limit cannot exceed 100")
    val limit: Int = 10
)