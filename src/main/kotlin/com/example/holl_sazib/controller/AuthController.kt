package com.example.holl_sazib.controller

import com.example.holl_sazib.dto.*
import com.example.holl_sazib.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import com.example.holl_sazib.database.model.User

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<JwtResponse> {
        return ResponseEntity.ok(authService.login(request))
    }

    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<JwtResponse> {
        return ResponseEntity.ok(authService.register(request))
    }

    @PostMapping("/refresh")
    fun refreshToken(@RequestBody request: TokenRefreshRequest): ResponseEntity<TokenRefreshResponse> {
        return ResponseEntity.ok(authService.refreshToken(request))
    }

    @PostMapping("/logout")
    fun logout(@RequestBody request: TokenRefreshRequest): ResponseEntity<Void> {
        authService.logout(request.refreshToken)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/oauth2/complete-profile")
    fun completeOAuth2Profile(
        @AuthenticationPrincipal user: User,
        @RequestBody request: CompleteOAuth2ProfileRequest
    ): ResponseEntity<JwtResponse> {
        return ResponseEntity.ok(authService.completeOAuth2Profile(user, request))
    }
}