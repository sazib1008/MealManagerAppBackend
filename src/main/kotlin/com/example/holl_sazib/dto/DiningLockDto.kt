package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class LockDiningDto(
    @field:NotNull
    val lockDate: LocalDate?,

    val reason: String? = null
)
