package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Gender
import com.example.holl_sazib.database.model.Role

data class CompleteOAuth2ProfileRequest(
    val firstName: String,
    val lastName: String,
    val phone: String?,
    val gender: Gender,
    val roles: Set<Role>
)