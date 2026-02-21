package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.model.Role
import com.example.holl_sazib.database.model.AuthProvider
import java.time.LocalDateTime
import java.util.UUID

data class UserResponse(
    val id: String,
    val email: String,
    val roles: Set<Role>,
    val provider: AuthProvider,
    val providerId: String?,
    val isActive: Boolean,
    val isEmailVerified: Boolean,
    val lastLoginAt: LocalDateTime?,
    val failedLoginAttempts: Int,
    val accountLockedUntil: LocalDateTime?,
    val hallId: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    // Computed properties
    val isAccountLocked: Boolean,
    val isStaff: Boolean,
    val hasCreatedHall: Boolean
)

fun User.toResponse() = UserResponse(
    id = this.id!!.toString(),
    email = this.email,
    roles = this.roles,
    provider = this.provider,
    providerId = this.providerId,
    isActive = this.isActive,
    isEmailVerified = this.isEmailVerified,
    lastLoginAt = this.lastLoginAt,
    failedLoginAttempts = this.failedLoginAttempts,
    accountLockedUntil = this.accountLockedUntil,
    hallId = this.hallId,
    createdAt = this.createdAt,
    updatedAt = this.updatedAt,
    isAccountLocked = this.isAccountLocked,
    isStaff = this.isStaff(),
    hasCreatedHall = this.hasCreatedHall()
)