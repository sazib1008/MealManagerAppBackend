package com.example.holl_sazib.dto

data class MealManagerRequestResponse(
    val success: Boolean,
    val message: String,
    val requestId: String? = null,
    val request: MealManagerRequestDto? = null
)