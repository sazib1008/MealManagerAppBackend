package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotBlank

data class ScanAttendanceRequest(
    @field:NotBlank(message = "Token is required")
    val token: String
)
