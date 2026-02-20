package com.example.holl_sazib.exception

/**
 * Thrown when request validation fails.
 */
class ValidationException(
    message: String = "Validation failed"
) : RuntimeException(message)