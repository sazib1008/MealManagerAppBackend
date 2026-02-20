package com.example.holl_sazib.exception

/**
 * Thrown when authentication fails or user is not authorized.
 */
class UnauthorizedException(
    message: String = "Unauthorized access"
) : RuntimeException(message)