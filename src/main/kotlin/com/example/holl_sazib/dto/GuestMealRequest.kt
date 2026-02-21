package com.example.holl_sazib.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.util.UUID

data class GuestMealRequest(
    val studentId: String? = null,  // Optional: if null, uses authenticated user's ID

    @field:NotNull
    val date: LocalDate?,

    @field:Min(0)
    val guestCount: Int = 0
)
