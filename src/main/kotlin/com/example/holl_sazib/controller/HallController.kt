package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.CreateHallRequest
import com.example.holl_sazib.dto.HallCreationStatusResponse
import com.example.holl_sazib.dto.HallResponse
import com.example.holl_sazib.dto.SearchHallRequest
import com.example.holl_sazib.dto.UsernameAvailabilityResponse
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.HallService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/halls")
class HallController(
    private val hallService: HallService
) {

    @PostMapping
    @PreAuthorize("hasRole('PROVOST')")
    fun createHall(
        @Valid @RequestBody request: CreateHallRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<HallResponse> {
        // Check if provost has already created a hall before processing
        if (user.hasCreatedHall()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(HallResponse(
                    id = UUID.randomUUID().toString(), // dummy ID for error response
                    name = "",
                    uniqueUsername = "",
                    campusName = null,
                    description = null,
                    address = null,
                    contactEmail = null,
                    contactPhone = null,
                    maxCapacity = 0,
                    currentStudents = 0,
                    isActive = false,
                    authorityId = null,
                    createdAt = java.time.LocalDateTime.now()
                ).copy(name = "Error: You have already created a hall"))
        }
        
        try {
            val hall = hallService.createHallWithValidation(request, user)
            return ResponseEntity.status(HttpStatus.CREATED).body(hall.toResponse())
        } catch (e: IllegalArgumentException) {
            // Handle username conflicts and other validation errors
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(HallResponse(
                    id = UUID.randomUUID().toString(), // dummy ID for error response
                    name = "",
                    uniqueUsername = "",
                    campusName = null,
                    description = null,
                    address = null,
                    contactEmail = null,
                    contactPhone = null,
                    maxCapacity = 0,
                    currentStudents = 0,
                    isActive = false,
                    authorityId = null,
                    createdAt = java.time.LocalDateTime.now()
                ).copy(name = "Error: ${e.message}"))
        }
    }

    @PostMapping("/search")
    @PreAuthorize("isAuthenticated()")
    fun searchHall(
        @Valid @RequestBody request: SearchHallRequest
    ): ResponseEntity<HallResponse?> {
        val hall = hallService.searchHallByUsername(request.username)
        return if (hall != null) {
            ResponseEntity.ok(hall.toResponse())
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    fun getAllHalls(): ResponseEntity<List<HallResponse>> {
        val halls = hallService.getAllHalls().map { it.toResponse() }
        return ResponseEntity.ok(halls)
    }

    @GetMapping("/check-username/{username}")
    @PreAuthorize("hasRole('PROVOST')")
    fun checkUsernameAvailability(
        @PathVariable username: String
    ): ResponseEntity<UsernameAvailabilityResponse> {
        val isAvailable = hallService.isUsernameAvailable(username)
        val response = UsernameAvailabilityResponse(
            username = username,
            available = isAvailable,
            message = if (isAvailable) "Username is available" else "Username is already taken"
        )
        return ResponseEntity.ok(response)
    }
    
    @GetMapping("/my-hall")
//    @PreAuthorize("hasRole('PROVOST')")
    fun getMyCreatedHall(
        @AuthenticationPrincipal user: User
    ): ResponseEntity<HallResponse?> {
        val hall = hallService.getHallCreatedByProvost(user)
        return if (hall != null) {
            ResponseEntity.ok(hall.toResponse())
        } else {
            ResponseEntity.noContent().build()
        }
    }
    
    @GetMapping("/check-creation-status")
    @PreAuthorize("hasRole('PROVOST')")
    fun checkHallCreationStatus(
        @AuthenticationPrincipal user: User
    ): ResponseEntity<HallCreationStatusResponse> {
        val hasCreatedHall = hallService.hasProvostCreatedHall(user)
        val hall = if (hasCreatedHall) hallService.getHallCreatedByProvost(user) else null
        
        val response = HallCreationStatusResponse(
            hasCreatedHall = hasCreatedHall,
            hall = if (hall != null) hall.toResponse() else null,
            message = if (hasCreatedHall) "You have already created a hall" else "You haven't created a hall yet"
        )
        
        return ResponseEntity.ok(response)
    }
}