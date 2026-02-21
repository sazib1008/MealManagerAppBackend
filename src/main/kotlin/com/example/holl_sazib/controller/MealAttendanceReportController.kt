package com.example.holl_sazib.controller

import com.example.holl_sazib.database.repository.OptimizedMealAttendanceRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.dto.MealAttendanceResponse
import com.example.holl_sazib.dto.AttendanceCountResponse
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.HallMembershipService
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.data.domain.PageRequest
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.*

/**
 * Controller for meal managers to view attendance reports and statistics
 */
@RestController
@RequestMapping("/api/attendance-reports")
class MealAttendanceReportController(
    private val optimizedMealAttendanceRepository: OptimizedMealAttendanceRepository,
    private val userRepository: UserRepository,
    private val hallMembershipService: HallMembershipService
) {

    /**
     * Get all meal attendances for a specific date in the meal manager's hall
     */
    @GetMapping("/today")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getTodaysAttendance(
        @AuthenticationPrincipal user: org.springframework.security.core.userdetails.UserDetails
    ): ResponseEntity<List<MealAttendanceResponse>> {
        val today = LocalDate.now()
        return getAttendanceByDate(today, user)
    }

    /**
     * Get all meal attendances for a specific date in the meal manager's hall
     */
    @GetMapping("/by-date")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getAttendanceByDate(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate,
        @AuthenticationPrincipal user: org.springframework.security.core.userdetails.UserDetails
    ): ResponseEntity<List<MealAttendanceResponse>> {
        // Get the user's hall ID from their membership
        val currentUser = userRepository.findByEmail(user.username)
            ?: throw IllegalArgumentException("User not found: ${user.username}")

        // Verify that the user is a meal manager or provost for this hall
        val hallIdStr = currentUser.hallId
            ?: throw IllegalArgumentException("User is not assigned to a hall")
        
        // Convert string hallId to UUID for repository call
        val hallId = try {
            UUID.fromString(hallIdStr)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Invalid hall ID format: $hallIdStr")
        }

        // Fetch attendance records for the specified date and hall
        val pageRequest = PageRequest.of(0, 1000) // Get first 1000 records (should be enough for most halls)
        val attendancePage = optimizedMealAttendanceRepository.findByHallAndDate(hallId, date, pageRequest)

        val attendanceResponses = attendancePage.content.map { it.toResponse() }

        return ResponseEntity.ok(attendanceResponses)
    }

    /**
     * Get attendance count for a specific date in the meal manager's hall
     */
    @GetMapping("/count-by-date")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getAttendanceCountByDate(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate,
        @AuthenticationPrincipal user: org.springframework.security.core.userdetails.UserDetails
    ): ResponseEntity<AttendanceCountResponse> {
        // Get the user's hall ID from their membership
        val currentUser = userRepository.findByEmail(user.username)
            ?: throw IllegalArgumentException("User not found: ${user.username}")

        val hallIdStr = currentUser.hallId
            ?: throw IllegalArgumentException("User is not assigned to a hall")
        
        val hallId = try {
            UUID.fromString(hallIdStr)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Invalid hall ID format: $hallIdStr")
        }

        // Count attendance records for the specified date and hall
        val pageRequest = PageRequest.of(0, 1) // We only need to count, not retrieve data
        val attendancePage = optimizedMealAttendanceRepository.findByHallAndDate(hallId, date, pageRequest)

        val response = AttendanceCountResponse(
            date = date,
            hallId = hallId.toString(),
            attendanceCount = attendancePage.totalElements,
            pageCount = attendancePage.totalPages,
            hasRecords = attendancePage.totalElements > 0
        )

        return ResponseEntity.ok(response)
    }

    /**
     * Get specific student's attendance for a date range
     */
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getStudentAttendance(
        @PathVariable studentId: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) start: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) end: LocalDate,
        @AuthenticationPrincipal user: org.springframework.security.core.userdetails.UserDetails
    ): ResponseEntity<List<MealAttendanceResponse>> {
        // Verify that the authenticated user has access to this student's data
        val currentUser = userRepository.findByEmail(user.username)
            ?: throw IllegalArgumentException("User not found: ${user.username}")

        val currentHallIdStr = currentUser.hallId
            ?: throw IllegalArgumentException("User is not assigned to a hall")
        
        val currentHallId = try {
            UUID.fromString(currentHallIdStr)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Invalid hall ID format: $currentHallIdStr")
        }

        // Verify that the student belongs to the same hall as the authenticated user
        val student = userRepository.findById(UUID.fromString(studentId)).orElse(null)
            ?: throw IllegalArgumentException("Student not found: $studentId")
        
        val studentHallId = try {
            UUID.fromString(student.hallId ?: "")
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Invalid student hall ID format: ${student.hallId}")
        }

        if (studentHallId != currentHallId) {
            throw IllegalArgumentException("Unauthorized: Student does not belong to your hall")
        }

        val pageRequest = PageRequest.of(0, 1000)
        val attendanceList = optimizedMealAttendanceRepository.findByStudentAndDateRange(
            UUID.fromString(studentId), start, end, pageRequest
        ).content

        val attendanceResponses = attendanceList.map { it.toResponse() }

        return ResponseEntity.ok(attendanceResponses)
    }
}