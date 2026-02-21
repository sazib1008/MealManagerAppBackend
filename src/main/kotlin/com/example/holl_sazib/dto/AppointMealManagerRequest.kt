package com.example.holl_sazib.dto

import java.util.UUID

data class AppointMealManagerRequest(
    val studentId: String,
    val termWorkingDays: Int? = null
)
