package com.example.holl_sazib.service



import com.example.holl_sazib.database.model.RefreshToken
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.RefreshTokenRepository
import com.example.holl_sazib.database.repository.UserRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.*

@Service
class RefreshTokenService(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val userRepository: UserRepository,
    @Value("\${app.jwt.refresh-expiration-ms}") private val refreshExpirationMs: Long
) {

    fun createRefreshToken(userId: UUID): RefreshToken {
        val user = userRepository.findById(userId)
            .orElseThrow { RuntimeException("User not found") }

        val refreshToken = RefreshToken(
            token = UUID.randomUUID().toString(),
            user = user,
            expiryDate = Instant.now().plusMillis(refreshExpirationMs),
            revoked = false
        )
        return refreshTokenRepository.save(refreshToken)
    }

    fun verifyExpiration(token: RefreshToken): RefreshToken {
        if (token.expiryDate.isBefore(Instant.now())) {
            refreshTokenRepository.delete(token)
            throw RuntimeException("Refresh token expired. Please login again.")
        }
        return token
    }

    @Transactional
    fun revokeAllUserTokens(user: User) {
        refreshTokenRepository.deleteByUser(user)
    }

    fun findByToken(token: String): RefreshToken? {
        return refreshTokenRepository.findByToken(token)
    }

    @Transactional
    fun revokeToken(token: String) {
        refreshTokenRepository.findByToken(token)?.let {
            it.revoked = true
            refreshTokenRepository.save(it)
        }
    }
}