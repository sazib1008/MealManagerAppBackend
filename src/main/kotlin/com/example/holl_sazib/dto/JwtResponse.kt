package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Role
import java.util.*

data class JwtResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val id: String?,
    val email: String,
    val roles: Set<Role>
)