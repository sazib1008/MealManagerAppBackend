package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.GetMealManagerRequestsRequest
import com.example.holl_sazib.dto.MealManagerRequestCreateDto
import com.example.holl_sazib.dto.MealManagerRequestDto
import com.example.holl_sazib.dto.toDto
import com.example.holl_sazib.service.MealManagerRequestService
import com.example.holl_sazib.database.model.MealManagerRequestStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID
import jakarta.validation.Valid

@RestController
@RequestMapping("/api")
class MealManagerRequestController(
    private val mealManagerRequestService: MealManagerRequestService
) {

    @PostMapping("/halls/{hallId}/meal-manager-requests")
    @PreAuthorize("hasRole('STUDENT')")
    fun createRequest(
        @PathVariable hallId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealManagerRequestDto> {
        val request = mealManagerRequestService.createRequest(UUID.fromString(hallId), user.id!!)
        return ResponseEntity
            .status(org.springframework.http.HttpStatus.CREATED)
            .body(request.toDto())
    }


    @GetMapping("/halls/{hallId}/meal-manager-requests")
    @PreAuthorize("hasRole('PROVOST')")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    fun getAllRequests(
        @PathVariable hallId: String,
        @RequestParam(required = false) status: String?,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<List<MealManagerRequestDto>> {
        val statusEnum = status?.let { 
            try {
                MealManagerRequestStatus.valueOf(it.uppercase())
            } catch (e: IllegalArgumentException) {
                throw IllegalArgumentException("Invalid status: $status. Valid values: PENDING, APPROVED, REJECTED")
            }
        }
        val list = mealManagerRequestService.getAllRequestsForHall(UUID.fromString(hallId), statusEnum)
        return ResponseEntity.ok(list.map { it.toDto() })
    }

    @GetMapping("/halls/{hallId}/meal-manager-requests/pending")
    @PreAuthorize("hasRole('PROVOST')")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    fun getPendingRequests(
        @PathVariable hallId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<List<MealManagerRequestDto>> {
        val list = mealManagerRequestService.getPendingRequestsForHall(UUID.fromString(hallId))
        return ResponseEntity.ok(list.map { it.toDto() })
    }

    @GetMapping("/meal-manager-requests/{requestId}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('STUDENT')")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    fun getRequestById(
        @PathVariable requestId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealManagerRequestDto> {
        val request = mealManagerRequestService.getRequestById(UUID.fromString(requestId))
        
        // Students can only view their own requests
        if (user.hasRole(com.example.holl_sazib.database.model.Role.STUDENT)) {
            if (request.student.id != user.id) {
                throw IllegalAccessException("Students can only view their own requests")
            }
        }
        
        return ResponseEntity.ok(request.toDto())
    }

    @GetMapping("/my/meal-manager-requests")
    @PreAuthorize("hasRole('STUDENT')")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    fun getMyRequests(
        @AuthenticationPrincipal user: User
    ): ResponseEntity<List<MealManagerRequestDto>> {
        val list = mealManagerRequestService.getStudentRequests(user.id!!)
        return ResponseEntity.ok(list.map { it.toDto() })
    }

    @PostMapping("/meal-manager-requests/{requestId}/approve")
    @PreAuthorize("hasRole('PROVOST')")
    fun approveRequest(
        @PathVariable requestId: String,
        @Valid @RequestBody body: MealManagerRequestCreateDto?,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealManagerRequestDto> {
        val termWorkingDays = body?.termWorkingDays
        val request = mealManagerRequestService.approveRequest(UUID.fromString(requestId), user.id!!, termWorkingDays)
        return ResponseEntity.ok(request.toDto())
    }

    @PostMapping("/meal-manager-requests/{requestId}/reject")
    @PreAuthorize("hasRole('PROVOST')")
    fun rejectRequest(
        @PathVariable requestId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealManagerRequestDto> {
        val request = mealManagerRequestService.rejectRequest(UUID.fromString(requestId), user.id!!)
        return ResponseEntity.ok(request.toDto())
    }
}

