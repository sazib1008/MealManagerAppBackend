package com.example.holl_sazib.validation

import com.example.holl_sazib.exception.ValidationException
import jakarta.validation.ConstraintViolation
import jakarta.validation.Validator

/**
 * Utility class for validation operations.
 */
class ValidationUtils(
    private val validator: Validator
) {
    
    /**
     * Validates an object and throws ValidationException if validation fails.
     */
    fun <T : Any> validateAndThrow(obj: T) {
        val violations = validator.validate(obj)
        if (violations.isNotEmpty()) {
            val errors = violations.joinToString(", ") { formatViolation(it) }
            throw ValidationException("Validation failed: $errors")
        }
    }
    
    /**
     * Validates an object and returns validation errors.
     */
    fun <T : Any> validate(obj: T): List<String> {
        return validator.validate(obj).map { formatViolation(it) }
    }
    
    private fun <T> formatViolation(violation: ConstraintViolation<T>): String {
        val propertyPath = violation.propertyPath.toString()
        val message = violation.message
        return if (propertyPath.isNotEmpty()) {
            "$propertyPath: $message"
        } else {
            message
        }
    }
}