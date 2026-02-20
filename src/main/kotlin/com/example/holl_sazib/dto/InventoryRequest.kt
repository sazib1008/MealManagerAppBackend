package com.example.holl_sazib.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class AddStockRequest(
    @field:NotBlank(message = "Item name is required")
    val itemName: String,

    @field:NotNull
    @field:DecimalMin(value = "0", inclusive = false, message = "Quantity must be positive")
    val quantity: BigDecimal,

    val unit: String = "piece",
    val minimumThreshold: BigDecimal? = null
)

data class ConsumeStockRequest(
    @field:NotBlank(message = "Item name is required")
    val itemName: String,

    @field:NotNull
    @field:DecimalMin(value = "0", inclusive = false, message = "Quantity must be positive")
    val quantity: BigDecimal
)
