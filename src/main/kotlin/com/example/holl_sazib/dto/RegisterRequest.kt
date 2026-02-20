package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Gender
import com.example.holl_sazib.database.model.Role

data class RegisterRequest(
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val phone: String?,
    val gender: Gender,
    val roles: Set<Role>
)