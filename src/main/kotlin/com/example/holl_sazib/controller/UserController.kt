package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.UserResponse
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.UserService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService
) {

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    fun getCurrentUser(
        @AuthenticationPrincipal user: User
    ): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(user.toResponse())
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('HALL_OFFICER') or hasRole('ADMIN')")
    fun getUserById(
        @PathVariable id: String
    ): ResponseEntity<UserResponse> {
        val user = userService.findById(UUID.fromString(id))
        return ResponseEntity.ok(user.toResponse())
    }

    @GetMapping
    @PreAuthorize("hasRole('PROVOST') or hasRole('HALL_OFFICER') or hasRole('ADMIN')")
    fun getAllUsers(): ResponseEntity<List<UserResponse>> {
        val users = userService.findAll().map { it.toResponse() }
        return ResponseEntity.ok(users)
    }

    @GetMapping("/hall/{hallId}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('HALL_OFFICER') or hasRole('ADMIN')")
    fun getUsersByHall(
        @PathVariable hallId: String
    ): ResponseEntity<List<UserResponse>> {
        val users = userService.findByHallId(UUID.fromString(hallId)).map { it.toResponse() }
        return ResponseEntity.ok(users)
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('HALL_OFFICER') or hasRole('ADMIN')")
    fun getUsersByRole(
        @PathVariable role: String
    ): ResponseEntity<List<UserResponse>> {
        val users = userService.findByRole(role).map { it.toResponse() }
        return ResponseEntity.ok(users)
    }
}