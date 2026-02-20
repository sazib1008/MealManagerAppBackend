package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive

data class CreateHallRequest(
    @field:NotBlank(message = "Hall name is required")
    val name: String,

    @field:NotBlank(message = "Unique username is required")
    val uniqueUsername: String,

    val campusName: String? = null,
    val description: String? = null,
    val address: String? = null,
    val contactEmail: String? = null,
    val contactPhone: String? = null,

    @field:Positive(message = "Max capacity must be positive")
    val maxCapacity: Int = 100
)
