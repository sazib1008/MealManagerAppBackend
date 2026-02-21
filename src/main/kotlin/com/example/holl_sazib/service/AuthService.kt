package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.*
import com.example.holl_sazib.database.repository.StaffProfileRepository
import com.example.holl_sazib.database.repository.StudentProfileRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.dto.*
import com.example.holl_sazib.security.JwtUtils
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val authenticationManager: AuthenticationManager,
    private val jwtUtils: JwtUtils,
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val refreshTokenService: RefreshTokenService,
    private val studentProfileRepository: StudentProfileRepository,
    private val staffProfileRepository: StaffProfileRepository
) {

    @Transactional
    fun login(request: LoginRequest): JwtResponse {
        val authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.email, request.password)
        )
        SecurityContextHolder.getContext().authentication = authentication
        val accessToken = jwtUtils.generateJwtToken(authentication)

        val user = userRepository.findByEmail(request.email)
            ?: throw RuntimeException("User not found")
        val refreshToken = refreshTokenService.createRefreshToken(user.id!!)

        return JwtResponse(
            accessToken = accessToken,
            refreshToken = refreshToken.token,
            id = user.id?.toString(),
            email = user.email,
            roles = user.roles
        )
    }

    @Transactional
    fun register(request: RegisterRequest): JwtResponse {
        // Check if email already exists
        if (userRepository.findByEmail(request.email) != null) {
            throw RuntimeException("Email already in use")
        }
        if (request.roles.isEmpty()) {
            throw RuntimeException("At least one role must be selected")
        }

        val user = User(
            email = request.email,
            passwordHash = passwordEncoder.encode(request.password),
            provider = AuthProvider.LOCAL,
            roles = request.roles.toMutableSet()
        )
        userRepository.save(user)

        // Create profiles based on roles
        createProfilesForUser(user, request.firstName, request.lastName, request.phone, request.gender)

        val accessToken = jwtUtils.generateTokenFromUsername(user.email)
        val refreshToken = refreshTokenService.createRefreshToken(user.id!!)

        return JwtResponse(
            accessToken = accessToken,
            refreshToken = refreshToken.token,
            id = user.id?.toString(),
            email = user.email,
            roles = user.roles
        )
    }

    @Transactional
    fun refreshToken(request: TokenRefreshRequest): TokenRefreshResponse {
        val refreshToken = refreshTokenService.findByToken(request.refreshToken)
            ?: throw RuntimeException("Refresh token not found")

        if (refreshToken.revoked) {
            throw RuntimeException("Refresh token revoked")
        }

        refreshTokenService.verifyExpiration(refreshToken)

        // Rotate tokens: revoke old and create new
        refreshToken.revoked = true
        val newRefreshToken = refreshTokenService.createRefreshToken(refreshToken.user.id!!)
        val newAccessToken = jwtUtils.generateTokenFromUsername(refreshToken.user.email)

        return TokenRefreshResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken.token
        )
    }

    @Transactional
    fun logout(refreshToken: String) {
        refreshTokenService.revokeToken(refreshToken)
    }

    @Transactional
    fun completeOAuth2Profile(user: User, request: CompleteOAuth2ProfileRequest): JwtResponse {
        if (request.roles.isEmpty()) {
            throw RuntimeException("At least one role must be selected")
        }

        // Update user roles
        user.roles = request.roles.toMutableSet()
        userRepository.save(user)

        // Create missing profiles
        createProfilesForUser(user, request.firstName, request.lastName, request.phone, request.gender)

        // Issue new tokens with updated roles
        val newAccessToken = jwtUtils.generateTokenFromUsername(user.email)
        val newRefreshToken = refreshTokenService.createRefreshToken(user.id!!)

        return JwtResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken.token,
            id = user.id?.toString(),
            email = user.email,
            roles = user.roles
        )
    }

    // Helper to create StudentProfile and/or StaffProfile based on roles
    private fun createProfilesForUser(
        user: User,
        firstName: String,
        lastName: String,
        phone: String?,
        gender: Gender
    ) {
        if (user.hasRole(Role.STUDENT) && studentProfileRepository.findByUserId(user.id!!) == null) {
            val studentProfile = StudentProfile(
                user = user,
                firstName = firstName,
                lastName = lastName,
                phoneNumber = phone,
                gender = gender
            )
            studentProfileRepository.save(studentProfile)
        }

        if (user.isStaff() && staffProfileRepository.findByUserId(user.id!!) == null) {
            val staffProfile = StaffProfile(
                user = user,
                firstName = firstName,
                lastName = lastName,
                phoneNumber = phone,
                gender = gender
                // other fields can be set later via an edit endpoint
            )
            staffProfileRepository.save(staffProfile)
        }
    }
}