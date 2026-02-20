package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.MealManagerRequestCreateDto
import com.example.holl_sazib.dto.MealManagerRequestDto
import com.example.holl_sazib.dto.toDto
import com.example.holl_sazib.service.MealManagerRequestService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api")
class MealManagerRequestController(
    private val mealManagerRequestService: MealManagerRequestService
) {

    @PostMapping("/halls/{hallId}/meal-manager-requests")
    @PreAuthorize("hasRole('STUDENT')")
    fun createRequest(
        @PathVariable hallId: UUID,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealManagerRequestDto> {
        val request = mealManagerRequestService.createRequest(hallId, user.id!!)
        return ResponseEntity
            .status(org.springframework.http.HttpStatus.CREATED)
            .body(request.toDto())
    }

    @GetMapping("/halls/{hallId}/meal-manager-requests/pending")
    @PreAuthorize("hasRole('PROVOST')")
    fun getPendingRequests(
        @PathVariable hallId: UUID,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<List<MealManagerRequestDto>> {
        val list = mealManagerRequestService.getPendingRequestsForHall(hallId)
        return ResponseEntity.ok(list.map { it.toDto() })
    }

    @PostMapping("/meal-manager-requests/{requestId}/approve")
    @PreAuthorize("hasRole('PROVOST')")
    fun approveRequest(
        @PathVariable requestId: UUID,
        @RequestBody body: MealManagerRequestCreateDto?,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealManagerRequestDto> {
        val termWorkingDays = body?.termWorkingDays
        val request = mealManagerRequestService.approveRequest(requestId, user.id!!, termWorkingDays)
        return ResponseEntity.ok(request.toDto())
    }

    @PostMapping("/meal-manager-requests/{requestId}/reject")
    @PreAuthorize("hasRole('PROVOST')")
    fun rejectRequest(
        @PathVariable requestId: UUID,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealManagerRequestDto> {
        val request = mealManagerRequestService.rejectRequest(requestId, user.id!!)
        return ResponseEntity.ok(request.toDto())
    }
}

