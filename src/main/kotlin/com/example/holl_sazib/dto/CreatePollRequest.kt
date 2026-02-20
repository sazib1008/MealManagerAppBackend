package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime
import java.util.UUID

data class CreatePollRequest(
    @field:NotBlank(message = "Title is required")
    val title: String,
    
    @field:NotNull(message = "Deadline is required")
    val deadline: LocalDateTime,
    
    @field:NotEmpty(message = "At least one option is required")
    val optionTexts: List<String>,
    
    val description: String? = null
)