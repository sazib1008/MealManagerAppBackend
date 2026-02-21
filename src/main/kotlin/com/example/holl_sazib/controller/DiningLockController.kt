package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.DiningLockResponse
import com.example.holl_sazib.dto.LockDiningDto
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.DiningLockService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/halls/{hallId}")
class DiningLockController(
    private val diningLockService: DiningLockService
) {

    @PostMapping("/dining-locks")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun lock(
        @PathVariable hallId: String,
        @Valid @RequestBody request: LockDiningDto,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<DiningLockResponse> {
        val lock = diningLockService.lock(UUID.fromString(hallId), request.lockDate!!, user.id!!, request.reason)
        return ResponseEntity.ok(lock.toResponse())
    }

    @PostMapping("/dining-locks/unlock")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun unlock(
        @PathVariable hallId: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate
    ): ResponseEntity<DiningLockResponse> {
        val lock = diningLockService.unlock(UUID.fromString(hallId), date)
        return ResponseEntity.ok(lock.toResponse())
    }

    @GetMapping("/dining-locks")
    fun getLock(
        @PathVariable hallId: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate
    ): ResponseEntity<DiningLockResponse> {
        val lock = diningLockService.getLock(UUID.fromString(hallId), date)
        return lock?.let { ResponseEntity.ok(it.toResponse()) } ?: ResponseEntity.notFound().build()
    }
}
