// file: com/example/holl_sazib/security/OAuth2LoginSuccessHandler.kt
package com.example.holl_sazib.security

import com.example.holl_sazib.database.repository.*
import com.example.holl_sazib.service.RefreshTokenService
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler
import org.springframework.stereotype.Component

@Component
class OAuth2LoginSuccessHandler(
    private val jwtUtils: JwtUtils,
    private val refreshTokenService: RefreshTokenService,
    private val userRepository: UserRepository,
    private val studentProfileRepository: StudentProfileRepository,
    private val staffProfileRepository: StaffProfileRepository,
    @Value("\${app.oauth2.redirect-uri}") private val redirectUri: String
) : SimpleUrlAuthenticationSuccessHandler() {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val oAuth2User = authentication.principal as OAuth2User
        val email = oAuth2User.getAttribute("email") ?: error("Email not found")
        val user = userRepository.findByEmail(email) ?: error("User not found")

        // Generate tokens
        val accessToken = jwtUtils.generateTokenFromUsername(email)
        val refreshToken = refreshTokenService.createRefreshToken(user.id!!)

        // Check if profile is complete (has at least one profile)
        val hasStudentProfile = studentProfileRepository.findByUserId(user.id!!) != null
        val hasStaffProfile = staffProfileRepository.findByUserId(user.id!!) != null
        val profileComplete = hasStudentProfile || hasStaffProfile

        val targetUrl = if (profileComplete) {
            "$redirectUri?accessToken=$accessToken&refreshToken=${refreshToken.token}"
        } else {
            "$redirectUri/complete-profile?accessToken=$accessToken&refreshToken=${refreshToken.token}"
        }

        response.sendRedirect(targetUrl)
    }
}