package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Gender
import com.example.holl_sazib.database.model.StudentProfile
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StudentProfileResponse(
    val id: String,
    val userId: String,
    val firstName: String,
    val lastName: String,
    val bio: String?,
    val birthDate: LocalDate?,
    val gender: Gender,
    val phoneNumber: String?,
    val rollNumber: String?,
    val department: String?,
    val session: String?,
    val roomNumber: String?,
    val balance: BigDecimal
)

data class StudentProfileRequest(
    val firstName: String,
    val lastName: String,
    val bio: String? = null,
    val birthDate: LocalDate? = null,
    val gender: Gender,
    val phoneNumber: String? = null,
    val rollNumber: String? = null,
    val department: String? = null,
    val session: String? = null,
    val roomNumber: String? = null
)

fun StudentProfile.toResponse() = StudentProfileResponse(
    id = this.id!!.toString(),
    userId = this.user.id!!.toString(),
    firstName = this.firstName,
    lastName = this.lastName,
    bio = this.bio,
    birthDate = this.birthDate,
    gender = this.gender,
    phoneNumber = this.phoneNumber,
    rollNumber = this.rollNumber,
    department = this.department,
    session = this.session,
    roomNumber = this.roomNumber,
    balance = this.balance
)