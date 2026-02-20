package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.InventoryItem
import com.example.holl_sazib.dto.InventoryStatistics
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface OptimizedInventoryRepository : JpaRepository<InventoryItem, UUID> {
    fun findByHall(hall: Hall): List<InventoryItem>
    fun findByHallAndItemName(hall: Hall, itemName: String): InventoryItem?
    
    /**
     * Find low stock items with pagination
     */
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.hall.id = :hallId AND ii.quantity <= ii.minimumThreshold ORDER BY ii.quantity ASC")
    fun findLowStockItems(@Param("hallId") hallId: UUID, pageable: Pageable): Page<InventoryItem>
    
    /**
     * Find items by category with pagination
     */
    @Query("SELECT ii FROM InventoryItem ii WHERE ii.hall.id = :hallId ORDER BY ii.itemName ASC")
    fun findByHall(
        @Param("hallId") hallId: UUID,
        pageable: Pageable
    ): Page<InventoryItem>
    
    /**
     * Get inventory statistics for a hall
     */
    @Query("""
        SELECT new com.example.holl_sazib.dto.InventoryStatistics(
            COUNT(ii.id),
            SUM(ii.quantity),
            COUNT(CASE WHEN ii.quantity <= ii.minimumThreshold THEN 1 END)
        )
        FROM InventoryItem ii 
        WHERE ii.hall.id = :hallId
    """)
    fun getInventoryStatistics(@Param("hallId") hallId: UUID): InventoryStatistics?
    
    /**
     * Check if item exists in hall (excluding current item for updates)
     */
    @Query("SELECT COUNT(ii) > 0 FROM InventoryItem ii WHERE ii.hall.id = :hallId AND LOWER(ii.itemName) = LOWER(:itemName) AND (:excludeId IS NULL OR ii.id != :excludeId)")
    fun existsByHallAndItemName(
        @Param("hallId") hallId: UUID,
        @Param("itemName") itemName: String,
        @Param("excludeId") excludeId: UUID?
    ): Boolean
    
    @Query("SELECT COUNT(ii) > 0 FROM InventoryItem ii WHERE ii.hall.id = :hallId AND ii.itemName = :itemName AND (:excludeId IS NULL OR ii.id != :excludeId)")
    fun existsByHallAndItemNameExact(
        @Param("hallId") hallId: UUID,
        @Param("itemName") itemName: String,
        @Param("excludeId") excludeId: UUID?
    ): Boolean
}

data class InventoryStatistics(
    val totalItems: Long,
    val totalQuantity: Long,
    val lowStockItems: Long
)