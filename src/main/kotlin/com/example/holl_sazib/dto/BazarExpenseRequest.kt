package com.example.holl_sazib.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.time.LocalDate

data class BazarExpenseRequest(
    @field:NotNull
    val date: LocalDate?,

    @field:NotBlank(message = "Item name is required")
    val itemName: String?,

    @field:NotNull
    @field:DecimalMin("0.0", inclusive = false, message = "Cost must be positive")
    val cost: BigDecimal?,

    val details: String? = null,

    val quantity: BigDecimal? = null,

    val unit: String? = null
)
