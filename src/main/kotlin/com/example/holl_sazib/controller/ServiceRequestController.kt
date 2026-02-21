package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.ServiceRequestStatus
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.*
import com.example.holl_sazib.mapper.ServiceRequestMapper
import com.example.holl_sazib.service.ServiceRequestService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.util.*

@RestController
@RequestMapping("/api")
class ServiceRequestController(
    private val serviceRequestService: ServiceRequestService,
    private val serviceRequestMapper: ServiceRequestMapper
) {

    @PostMapping("/halls/{hallId}/service-requests")
    @PreAuthorize("hasRole('STUDENT')")
    fun create(
        @PathVariable hallId: String,
        @Valid @RequestBody request: CreateServiceRequestDto,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<ServiceRequestResponse> {
        val sr = serviceRequestService.create(
            studentId = user.id!!,
            hallId = UUID.fromString(hallId),
            type = request.type!!,
            description = request.description!!,
            roomNumber = request.roomNumber
        )
        return ResponseEntity.status(201).body(serviceRequestMapper.toResponse(sr))
    }

    @GetMapping("/service-requests/my")
    @PreAuthorize("hasRole('STUDENT')")
    fun getMyRequests(@AuthenticationPrincipal user: User): ResponseEntity<List<ServiceRequestResponse>> {
        val list = serviceRequestService.findByStudent(user.id!!).map { serviceRequestMapper.toResponse(it) }
        return ResponseEntity.ok(list)
    }

    @GetMapping("/halls/{hallId}/service-requests")
    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER') or hasRole('ELECTRICIAN') or hasRole('PLUMBER')")
    fun getByHall(@PathVariable hallId: String): ResponseEntity<List<ServiceRequestResponse>> {
        val list = serviceRequestService.findByHall(UUID.fromString(hallId)).map { serviceRequestMapper.toResponse(it) }
        return ResponseEntity.ok(list)
    }

    @GetMapping("/service-requests/{id}")
    @PreAuthorize("isAuthenticated()")
    fun getById(@PathVariable id: String): ResponseEntity<ServiceRequestResponse> {
        val sr = serviceRequestService.findById(UUID.fromString(id))
        return ResponseEntity.ok(serviceRequestMapper.toResponse(sr))
    }

    @PatchMapping("/service-requests/{id}/status")
    @PreAuthorize("hasRole('PROVOST') or hasRole('ELECTRICIAN') or hasRole('PLUMBER')")
    fun updateStatus(
        @PathVariable id: String,
        @RequestParam status: ServiceRequestStatus,
        @Valid @RequestBody(required = false) body: UpdateServiceRequestStatusRequest?
    ): ResponseEntity<ServiceRequestResponse> {
        val sr = serviceRequestService.updateStatus(UUID.fromString(id), status, body?.resolutionNote)
        return ResponseEntity.ok(serviceRequestMapper.toResponse(sr))
    }

    @PostMapping("/service-requests/{id}/cancel")
    @PreAuthorize("hasRole('STUDENT')")
    fun cancel(@PathVariable id: String, @AuthenticationPrincipal user: User): ResponseEntity<ServiceRequestResponse> {
        val sr = serviceRequestService.cancel(UUID.fromString(id), user.id!!)
        return ResponseEntity.ok(serviceRequestMapper.toResponse(sr))
    }
}
