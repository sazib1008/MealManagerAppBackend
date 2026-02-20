package com.example.holl_sazib.exception

/**
 * Thrown when a requested resource (entity) is not found.
 */
class ResourceNotFoundException(
    resourceName: String,
    identifier: Any,
    message: String = "Resource '$resourceName' not found for identifier: $identifier"
) : RuntimeException(message)
