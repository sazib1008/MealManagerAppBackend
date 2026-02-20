package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.GetAttendanceRequest
import com.example.holl_sazib.dto.MealAttendanceResponse
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.MealAttendanceService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid

/**
 * QR / meal attendance: mark that the current user attended meal today (or a given date).
 * Verifies MealPreference has meal (ON or DOUBLE) for that date.
 */
@RestController
@RequestMapping("/api/me")
class MealAttendanceController(
    private val mealAttendanceService: MealAttendanceService
) {

    @PostMapping("/attendance/today")
    fun markAttendanceToday(@AuthenticationPrincipal user: User): ResponseEntity<MealAttendanceResponse> {
        val attendance = mealAttendanceService.markMyAttendanceToday(user)
        return ResponseEntity.ok(attendance.toResponse())
    }

    @GetMapping("/attendance")
    fun getMyAttendance(
        @Valid @ModelAttribute request: GetAttendanceRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<List<MealAttendanceResponse>> {
        val list = mealAttendanceService.getAttendance(user.id!!, request.start, request.end).map { it.toResponse() }
        return ResponseEntity.ok(list)
    }
}
