package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.HallMembershipDto
import com.example.holl_sazib.dto.toDto
import com.example.holl_sazib.service.HallMembershipService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api")
class HallMembershipController(
    private val hallMembershipService: HallMembershipService
) {

    @PostMapping("/halls/{hallId}/memberships/apply")
    @PreAuthorize("hasRole('STUDENT')")
    fun applyForMembership(
        @PathVariable hallId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<HallMembershipDto> {
        val membership = hallMembershipService.applyForMembership(UUID.fromString(hallId), user.id!!)
        return ResponseEntity
            .status(org.springframework.http.HttpStatus.CREATED)
            .body(membership.toDto())
    }

    @GetMapping("/halls/{hallId}/memberships/pending")
    @PreAuthorize("hasRole('PROVOST')")
    fun getPendingMemberships(
        @PathVariable hallId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<List<HallMembershipDto>> {
        val list = hallMembershipService.findPendingByHall(UUID.fromString(hallId))
        return ResponseEntity.ok(list.map { it.toDto() })
    }

    @PostMapping("/memberships/{membershipId}/approve")
    @PreAuthorize("hasRole('PROVOST')")
    fun approve(
        @PathVariable membershipId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<HallMembershipDto> {
        val membership = hallMembershipService.approve(UUID.fromString(membershipId), user.id!!)
        return ResponseEntity.ok(membership.toDto())
    }

    @PostMapping("/memberships/{membershipId}/reject")
    @PreAuthorize("hasRole('PROVOST')")
    fun reject(
        @PathVariable membershipId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<HallMembershipDto> {
        val membership = hallMembershipService.reject(UUID.fromString(membershipId), user.id!!)
        return ResponseEntity.ok(membership.toDto())
    }
}
