package com.example.holl_sazib.exception

import java.time.LocalDate

/**
 * Thrown when a student attempts to toggle a meal for a date after the deadline.
 * Rule: For tomorrow's meal, changes are not allowed after 10:00 PM today.
 */
class MealDeadlineException(
    val targetDate: LocalDate,
    message: String = "Meal preference cannot be changed for date $targetDate after 10:00 PM on the previous day."
) : RuntimeException(message)
