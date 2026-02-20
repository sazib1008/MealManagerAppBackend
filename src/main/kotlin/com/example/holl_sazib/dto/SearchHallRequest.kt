package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotBlank

data class SearchHallRequest(
    @field:NotBlank(message = "Username is required")
    val username: String
)