package com.example.holl_sazib.exception

/**
 * Thrown when a conflict occurs (e.g., resource already exists, state conflict).
 */
class ConflictException(
    message: String = "Resource conflict"
) : RuntimeException(message)