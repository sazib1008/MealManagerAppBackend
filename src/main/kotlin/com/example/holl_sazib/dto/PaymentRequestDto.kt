package com.example.holl_sazib.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import java.util.UUID

data class CreatePaymentRequestDto(
    @field:NotNull
    val toManagerId: UUID?,

    @field:NotNull
    @field:DecimalMin("0.0", inclusive = false)
    val amount: BigDecimal?,

    val note: String? = null
)

data class RespondPaymentRequestDto(
    val note: String? = null
)
