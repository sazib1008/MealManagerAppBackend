package com.example.holl_sazib.dto

import java.time.LocalDate

data class StudentSummaryDto(
    val studentId: String,
    val studentName: String,
    val email: String,
    val mealUnits: Long,
    val guestMeals: Long,
    val totalMeals: Long,
    val balance: Double,
    val totalPayments: Double,
    val totalFines: Double,
    val paymentRequests: Int,
    val finesCount: Int
)

data class SummaryPeriodDto(
    val start: LocalDate,
    val end: LocalDate
)

data class StudentMealSummaryResponse(
    val summaryPeriod: SummaryPeriodDto,
    val totalStudents: Int,
    val studentSummaries: List<StudentSummaryDto>,
    val totals: Map<String, Any>
)