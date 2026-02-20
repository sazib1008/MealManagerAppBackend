package com.example.holl_sazib.dto

import java.util.UUID

data class AppointMealManagerRequest(
    val studentId: UUID,
    val termWorkingDays: Int? = null
)
