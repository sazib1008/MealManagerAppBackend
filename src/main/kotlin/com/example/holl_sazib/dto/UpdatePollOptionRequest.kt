package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotBlank

data class UpdatePollOptionRequest(
    @field:NotBlank(message = "Option text is required")
    val optionText: String
)