package com.example.holl_sazib.service



import com.example.holl_sazib.database.model.AuthProvider
import com.example.holl_sazib.database.model.Role
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.UserRepository
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service

@Service
class CustomOAuth2UserService(
    private val userRepository: UserRepository
) : DefaultOAuth2UserService() {

    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        val oAuth2User = super.loadUser(userRequest)
        return processOAuth2User(oAuth2User, userRequest)
    }

    private fun processOAuth2User(oAuth2User: OAuth2User, userRequest: OAuth2UserRequest): OAuth2User {
        val provider = AuthProvider.valueOf(userRequest.clientRegistration.registrationId.uppercase())
        val providerId = oAuth2User.name
        val email = oAuth2User.getAttribute("email") ?: throw OAuth2AuthenticationException("Email not found")
        val name = oAuth2User.getAttribute("name") ?: ""

        var user = userRepository.findByProviderAndProviderId(provider, providerId)
        if (user == null) {
            user = userRepository.findByEmail(email)
            if (user != null) {
                // Link existing account with OAuth
                user.provider = provider
                user.providerId = providerId
                user.isEmailVerified = true
                userRepository.save(user)
            } else {
                // Create new user with default role STUDENT
                user = User(
                    email = email,
                    provider = provider,
                    providerId = providerId,
                    isEmailVerified = true,
                    roles = mutableSetOf(Role.STUDENT)
                )
                userRepository.save(user)
                // Optionally create a StudentProfile here using name parts
            }
        }
        return oAuth2User
    }
}