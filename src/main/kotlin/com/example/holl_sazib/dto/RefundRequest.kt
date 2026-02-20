package com.example.holl_sazib.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class IssueRefundRequest(
    @field:NotNull
    @field:DecimalMin(value = "0", inclusive = false, message = "Amount must be positive")
    val amount: BigDecimal,

    val reason: String? = null
)
