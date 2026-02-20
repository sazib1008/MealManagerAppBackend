package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface OptimizedHallRepository : JpaRepository<Hall, UUID> {
    fun findByUniqueUsername(uniqueUsername: String): Hall?
    fun findByIsActiveTrue(): List<Hall>
    
    /**
     * Find halls with pagination
     */
    @Query("SELECT h FROM Hall h WHERE h.isActive = true")
    fun findActiveHalls(pageable: Pageable): Page<Hall>
    
    /**
     * Search halls by name or unique username
     */
    @Query("SELECT h FROM Hall h WHERE h.isActive = true AND (LOWER(h.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR LOWER(h.uniqueUsername) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    fun searchActiveHalls(@Param("searchTerm") searchTerm: String, pageable: Pageable): Page<Hall>
    
    /**
     * Get hall statistics
     */
    @Query("SELECT COUNT(h) FROM Hall h WHERE h.isActive = true")
    fun countActiveHalls(): Long
    
    /**
     * Check if unique username exists (excluding current hall for updates)
     */
    @Query("SELECT COUNT(h) > 0 FROM Hall h WHERE h.uniqueUsername = :username AND (:excludeId IS NULL OR h.id != :excludeId)")
    fun existsByUniqueUsername(@Param("username") username: String, @Param("excludeId") excludeId: UUID?): Boolean
}