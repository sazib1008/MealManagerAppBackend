package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.ComplaintStatus
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.*
import com.example.holl_sazib.service.ComplaintService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.util.UUID

@RestController
@RequestMapping("/api")
class ComplaintController(
    private val complaintService: ComplaintService
) {

    @PostMapping("/halls/{hallId}/complaints")
    @PreAuthorize("isAuthenticated()")
    fun create(
        @PathVariable hallId: String,
        @Valid @RequestBody request: CreateComplaintRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<ComplaintResponse> {
        val complaint = complaintService.create(
            reportedByUserId = user.id!!,
            hallId = UUID.fromString(hallId),
            category = request.category!!,
            subject = request.subject!!,
            description = request.description!!
        )
        return ResponseEntity.status(201).body(complaint)
    }

    @GetMapping("/complaints/my")
    @PreAuthorize("isAuthenticated()")
    fun getMyComplaints(@AuthenticationPrincipal user: User): ResponseEntity<List<ComplaintResponse>> {
        val list = complaintService.findByReportedBy(user.id!!)
        return ResponseEntity.ok(list)
    }

    @GetMapping("/halls/{hallId}/complaints")
    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER')")
    fun getByHall(@PathVariable hallId: String): ResponseEntity<List<ComplaintResponse>> {
        val list = complaintService.findByHall(UUID.fromString(hallId))
        return ResponseEntity.ok(list)
    }

    @GetMapping("/complaints/{id}")
    @PreAuthorize("isAuthenticated()")
    fun getById(@PathVariable id: String): ResponseEntity<ComplaintResponse> {
        val complaint = complaintService.findById(UUID.fromString(id))
        return ResponseEntity.ok(complaint)
    }

    @PatchMapping("/complaints/{id}/status")
    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER')")
    fun updateStatus(
        @PathVariable id: String,
        @RequestParam status: ComplaintStatus,
        @Valid @RequestBody(required = false) body: UpdateComplaintStatusRequest?,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<ComplaintResponse> {
        val complaint = complaintService.updateStatus(UUID.fromString(id), status, user.id!!, body?.response)
        return ResponseEntity.ok(complaint)
    }
}

