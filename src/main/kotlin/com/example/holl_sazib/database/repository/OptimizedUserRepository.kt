package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.AuthProvider
import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface OptimizedUserRepository : JpaRepository<User, UUID> {
    fun findByEmail(email: String): User?
    fun findByProviderAndProviderId(provider: AuthProvider, providerId: String): User?
    fun findByHallId(hallId: String): List<User>
    
    /**
     * Find users by hall with pagination
     */
    @Query("SELECT u FROM User u WHERE u.hallId = :hallId")
    fun findByHallId(@Param("hallId") hallId: UUID, pageable: Pageable): Page<User>
    
    /**
     * Find users by role with pagination
     */
    @Query("SELECT u FROM User u WHERE :role MEMBER OF u.roles")
    fun findByRole(@Param("role") role: String, pageable: Pageable): Page<User>
    
    /**
     * Find users by hall and role
     */
    @Query("SELECT u FROM User u WHERE u.hallId = :hallId AND :role MEMBER OF u.roles")
    fun findByHallIdAndRole(@Param("hallId") hallId: UUID, @Param("role") role: String, pageable: Pageable): Page<User>
    
    /**
     * Check if user exists by email (more efficient than findByEmail)
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.email = :email")
    fun existsByEmail(@Param("email") email: String): Boolean
    
    /**
     * Get user count by hall
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.hallId = :hallId")
    fun countByHallId(@Param("hallId") hallId: UUID): Long
}