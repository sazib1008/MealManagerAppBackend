package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.Role
import com.example.holl_sazib.database.model.StaffProfile
import com.example.holl_sazib.database.model.StudentProfile
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.StaffProfileRepository
import com.example.holl_sazib.database.repository.StudentProfileRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.dto.CurrentUserProfileResponse
import com.example.holl_sazib.dto.StaffProfileRequest
import com.example.holl_sazib.dto.StudentProfileRequest
import com.example.holl_sazib.dto.StaffProfileResponse
import com.example.holl_sazib.dto.StudentProfileResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

// Extension functions for converting entities to DTOs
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

@Service
@Transactional
class ProfileService(
    private val studentProfileRepository: StudentProfileRepository,
    private val staffProfileRepository: StaffProfileRepository,
    private val userRepository: UserRepository
) {

    fun getStudentProfile(userId: UUID): StudentProfile? {
        return studentProfileRepository.findByUserId(userId)
    }

    fun getStaffProfile(userId: UUID): StaffProfile? {
        return staffProfileRepository.findByUserId(userId)
    }

    fun getCurrentUserProfile(user: User): CurrentUserProfileResponse {
        val studentProfile = if (user.hasRole(Role.STUDENT)) {
            studentProfileRepository.findByUserId(user.id!!)?.toResponse()
        } else null
        
        val staffProfile = if (user.isStaff()) {
            staffProfileRepository.findByUserId(user.id!!)?.toResponse()
        } else null
        
        return CurrentUserProfileResponse(
            studentProfile = studentProfile,
            staffProfile = staffProfile
        )
    }

    fun updateStudentProfile(userId: UUID, request: StudentProfileRequest): StudentProfile {
        val user = userRepository.findById(userId)
            .orElseThrow { NoSuchElementException("User not found with id: $userId") }
        
        val existingProfile = studentProfileRepository.findByUserId(userId)
        
        val profile = if (existingProfile != null) {
            // Update existing profile
            existingProfile.apply {
                firstName = request.firstName
                lastName = request.lastName
                bio = request.bio
                birthDate = request.birthDate
                gender = request.gender
                phoneNumber = request.phoneNumber
                rollNumber = request.rollNumber
                department = request.department
                session = request.session
                roomNumber = request.roomNumber
            }
        } else {
            // Create new profile
            StudentProfile(
                user = user,
                firstName = request.firstName,
                lastName = request.lastName,
                bio = request.bio,
                birthDate = request.birthDate,
                gender = request.gender,
                phoneNumber = request.phoneNumber,
                rollNumber = request.rollNumber,
                department = request.department,
                session = request.session,
                roomNumber = request.roomNumber
            )
        }
        
        return studentProfileRepository.save(profile)
    }

    fun updateStaffProfile(userId: UUID, request: StaffProfileRequest): StaffProfile {
        val user = userRepository.findById(userId)
            .orElseThrow { NoSuchElementException("User not found with id: $userId") }
        
        val existingProfile = staffProfileRepository.findByUserId(userId)
        
        val profile = if (existingProfile != null) {
            // Update existing profile
            existingProfile.apply {
                firstName = request.firstName
                lastName = request.lastName
                gender = request.gender
                phoneNumber = request.phoneNumber
                employeeId = request.employeeId
                designation = request.designation
                dutyShift = request.dutyShift?.let { 
                    com.example.holl_sazib.database.model.DutyShift.valueOf(it.uppercase()) 
                } ?: com.example.holl_sazib.database.model.DutyShift.DAY
                joiningDate = request.joiningDate
                remarks = request.remarks
            }
        } else {
            // Create new profile
            StaffProfile(
                user = user,
                firstName = request.firstName,
                lastName = request.lastName,
                gender = request.gender,
                phoneNumber = request.phoneNumber,
                employeeId = request.employeeId,
                designation = request.designation,
                dutyShift = request.dutyShift?.let { 
                    com.example.holl_sazib.database.model.DutyShift.valueOf(it.uppercase()) 
                } ?: com.example.holl_sazib.database.model.DutyShift.DAY,
                joiningDate = request.joiningDate,
                remarks = request.remarks
            )
        }
        
        return staffProfileRepository.save(profile)
    }
}