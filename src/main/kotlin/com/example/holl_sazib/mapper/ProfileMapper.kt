package com.example.holl_sazib.mapper

import com.example.holl_sazib.database.model.StaffProfile
import com.example.holl_sazib.database.model.StudentProfile
import com.example.holl_sazib.dto.StaffProfileResponse
import com.example.holl_sazib.dto.StudentProfileResponse
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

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