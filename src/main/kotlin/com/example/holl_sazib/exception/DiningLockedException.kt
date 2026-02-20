package com.example.holl_sazib.exception

import java.time.LocalDate

/**
 * Thrown when meal preference cannot be changed because the date is dining-locked.
 */
class DiningLockedException(
    val lockDate: LocalDate,
    message: String = "Meal preference cannot be changed for $lockDate: dining is locked for this date."
) : RuntimeException(message)
