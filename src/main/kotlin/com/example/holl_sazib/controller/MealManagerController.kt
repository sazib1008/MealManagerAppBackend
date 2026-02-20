package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.AppointMealManagerRequest
import com.example.holl_sazib.dto.MealManagerAssignmentResponse
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.MealManagerAppointmentService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api")
class MealManagerController(
    private val mealManagerAppointmentService: MealManagerAppointmentService
) {

    @PostMapping("/halls/{hallId}/meal-managers")
    @PreAuthorize("hasRole('PROVOST')")
    fun appointMealManager(
        @PathVariable hallId: UUID,
        @RequestBody request: AppointMealManagerRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealManagerAssignmentResponse> {
        val assignment = mealManagerAppointmentService.appointMealManager(
            studentId = request.studentId,
            hallId = hallId,
            assignedByUserId = user.id!!,
            termWorkingDays = request.termWorkingDays
        )
        return ResponseEntity.ok(assignment.toResponse())
    }
}
