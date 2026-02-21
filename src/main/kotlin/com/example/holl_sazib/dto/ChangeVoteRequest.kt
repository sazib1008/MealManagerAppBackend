package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotNull
import java.util.UUID

data class ChangeVoteRequest(
    @field:NotNull(message = "New option ID is required")
    val newOptionId: String
)