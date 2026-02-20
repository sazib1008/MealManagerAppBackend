package com.example.holl_sazib.dto

import java.math.BigDecimal
import java.time.LocalDate

data class AttendanceStatistics(
    val totalAttendance: Long,
    val studentAttendance: Long,
    val guestAttendance: Long
)

data class DateAttendanceCount(
    val date: LocalDate,
    val attendanceCount: Long
)

data class InventoryStatistics(
    val totalItems: Long,
    val totalQuantity: Long,
    val lowStockItems: Long
)