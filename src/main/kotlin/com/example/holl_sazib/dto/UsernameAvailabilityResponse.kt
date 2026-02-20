package com.example.holl_sazib.dto

data class UsernameAvailabilityResponse(
    val username: String,
    val available: Boolean,
    val message: String
)