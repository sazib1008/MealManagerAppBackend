package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.StaffProfileResponse
import com.example.holl_sazib.dto.StudentProfileResponse
import com.example.holl_sazib.dto.StaffProfileRequest
import com.example.holl_sazib.dto.StudentProfileRequest
import com.example.holl_sazib.dto.CurrentUserProfileResponse
import com.example.holl_sazib.mapper.toResponse
import com.example.holl_sazib.service.ProfileService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/profiles")
class ProfileController(
    private val profileService: ProfileService
) {

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    fun getCurrentUserProfile(
        @AuthenticationPrincipal user: User
    ): ResponseEntity<CurrentUserProfileResponse> {
        val profileData = profileService.getCurrentUserProfile(user)
        return ResponseEntity.ok(profileData)
    }

    @GetMapping("/student/{userId}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('HALL_OFFICER') or hasRole('ADMIN')")
    fun getStudentProfile(
        @PathVariable userId: String
    ): ResponseEntity<StudentProfileResponse> {
        val profile = profileService.getStudentProfile(java.util.UUID.fromString(userId))
        return if (profile != null) {
            ResponseEntity.ok(profile.toResponse())
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/staff/{userId}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('HALL_OFFICER') or hasRole('ADMIN')")
    fun getStaffProfile(
        @PathVariable userId: String
    ): ResponseEntity<StaffProfileResponse> {
        val profile = profileService.getStaffProfile(java.util.UUID.fromString(userId))
        return if (profile != null) {
            ResponseEntity.ok(profile.toResponse())
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PutMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    fun updateStudentProfile(
        @AuthenticationPrincipal user: User,
        @RequestBody request: StudentProfileRequest
    ): ResponseEntity<StudentProfileResponse> {
        val profile = profileService.updateStudentProfile(user.id!!, request)
        return ResponseEntity.ok(profile.toResponse())
    }

    @PutMapping("/staff")
    @PreAuthorize("hasRole('PROVOST') or hasRole('HALL_OFFICER') or hasRole('ADMIN')")
    fun updateStaffProfile(
        @AuthenticationPrincipal user: User,
        @RequestBody request: StaffProfileRequest
    ): ResponseEntity<StaffProfileResponse> {
        val profile = profileService.updateStaffProfile(user.id!!, request)
        return ResponseEntity.ok(profile.toResponse())
    }
}