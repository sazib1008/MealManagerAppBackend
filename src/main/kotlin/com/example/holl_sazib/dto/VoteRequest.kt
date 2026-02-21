package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotNull
import java.util.UUID

data class VoteRequest(
    @field:NotNull(message = "Option ID is required")
    val optionId: String
)