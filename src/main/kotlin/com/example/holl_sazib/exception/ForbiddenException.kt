package com.example.holl_sazib.exception

/**
 * Thrown when user is authenticated but lacks required permissions.
 */
class ForbiddenException(
    message: String = "Access forbidden"
) : RuntimeException(message)