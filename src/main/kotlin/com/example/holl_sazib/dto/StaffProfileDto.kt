package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Gender
import com.example.holl_sazib.database.model.StaffProfile
import java.time.LocalDate
import java.util.*

data class StaffProfileResponse(
    val id: String,
    val userId: String,
    val firstName: String,
    val lastName: String,
    val gender: Gender,
    val phoneNumber: String?,
    val employeeId: String?,
    val designation: String?,
    val dutyShift: String,
    val joiningDate: LocalDate?,
    val remarks: String?
)

data class StaffProfileRequest(
    val firstName: String,
    val lastName: String,
    val gender: Gender,
    val phoneNumber: String? = null,
    val employeeId: String? = null,
    val designation: String? = null,
    val dutyShift: String? = null,
    val joiningDate: LocalDate? = null,
    val remarks: String? = null
)

fun StaffProfile.toResponse() = StaffProfileResponse(
    id = this.id!!.toString(),
    userId = this.user.id!!.toString(),
    firstName = this.firstName,
    lastName = this.lastName,
    gender = this.gender,
    phoneNumber = this.phoneNumber,
    employeeId = this.employeeId,
    designation = this.designation,
    dutyShift = this.dutyShift.name,
    joiningDate = this.joiningDate,
    remarks = this.remarks
)