package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.*

@Repository
interface OptimizedBazarExpenseRepository : JpaRepository<BazarExpense, UUID> {
    /**
     * Find expenses by hall and date range with pagination
     */
    @Query("SELECT be FROM BazarExpense be WHERE be.hall.id = :hallId AND be.date BETWEEN :startDate AND :endDate ORDER BY be.date DESC")
    fun findByHallAndDateRange(
        @Param("hallId") hallId: UUID,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
        pageable: Pageable
    ): Page<BazarExpense>
    
    /**
     * Get total expenses by hall and date range
     */
    @Query("SELECT SUM(be.cost) FROM BazarExpense be WHERE be.hall.id = :hallId AND be.date BETWEEN :startDate AND :endDate")
    fun sumCostByHallAndDateRange(
        @Param("hallId") hallId: UUID,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): Double?
    
    /**
     * Get top expense items by hall and date range
     */
    @Query("""
        SELECT be.itemName, SUM(be.cost) as totalCost, COUNT(be.id) as count
        FROM BazarExpense be 
        WHERE be.hall.id = :hallId AND be.date BETWEEN :startDate AND :endDate
        GROUP BY be.itemName 
        ORDER BY totalCost DESC
    """)
    fun findTopExpenseItems(
        @Param("hallId") hallId: UUID,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
        pageable: Pageable
    ): Page<TopExpenseItem>
    
    /**
     * Get daily expense summary
     */
    @Query("""
        SELECT be.date, SUM(be.cost) as dailyTotal
        FROM BazarExpense be 
        WHERE be.hall.id = :hallId AND be.date BETWEEN :startDate AND :endDate
        GROUP BY be.date 
        ORDER BY be.date
    """)
    fun getDailyExpenseSummary(
        @Param("hallId") hallId: UUID,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): List<DailyExpenseSummary>
    
    /**
     * Find expenses added by specific user
     */
    @Query("SELECT be FROM BazarExpense be WHERE be.addedBy.id = :userId ORDER BY be.date DESC")
    fun findByAddedBy(@Param("userId") userId: UUID, pageable: Pageable): Page<BazarExpense>
}

data class TopExpenseItem(
    val itemName: String,
    val totalCost: Double,
    val count: Long
)

data class DailyExpenseSummary(
    val date: LocalDate,
    val dailyTotal: Double
)