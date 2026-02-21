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
interface OptimizedMealPreferenceRepository : JpaRepository<MealPreference, UUID> {
    fun findByStudentAndDate(student: User, date: LocalDate): MealPreference?
    fun findByStudentAndDateBetween(student: User, start: LocalDate, end: LocalDate): List<MealPreference>
    fun existsByStudentAndDate(student: User, date: LocalDate): Boolean
    
    /**
     * Find meal preferences for multiple students in a date range with pagination
     */
    @Query("SELECT mp FROM MealPreference mp WHERE mp.student.id IN :studentIds AND mp.date BETWEEN :start AND :end")
    fun findByStudentIdsAndDateBetween(
        @Param("studentIds") studentIds: List<UUID>,
        @Param("start") start: LocalDate,
        @Param("end") end: LocalDate,
        pageable: Pageable
    ): Page<MealPreference>
    
    /**
     * Find meal preferences by hall and date range for analytics
     */
    @Query("""
        SELECT mp FROM MealPreference mp 
        JOIN mp.student s 
        WHERE s.hallId = :hallId AND mp.date BETWEEN :start AND :end
        ORDER BY mp.date DESC, s.email ASC
    """)
    fun findByHallAndDateBetween(
        @Param("hallId") hallId: UUID,
        @Param("start") start: LocalDate,
        @Param("end") end: LocalDate,
        pageable: Pageable
    ): Page<MealPreference>
    
    /**
     * Get meal statistics for a hall in a date range
     */
    @Query("""
        SELECT 
            COUNT(mp.id) as totalPreferences,
            SUM(CASE WHEN mp.mealStatus = 'ON' THEN 1 ELSE 0 END) as onMeals,
            SUM(CASE WHEN mp.mealStatus = 'DOUBLE' THEN 2 ELSE 0 END) as doubleMeals,
            SUM(COALESCE(mp.guestCount, 0)) as totalGuests
        FROM MealPreference mp 
        JOIN mp.student s 
        WHERE s.hallId = :hallId AND mp.date BETWEEN :start AND :end
    """)
    fun getMealStatistics(
        @Param("hallId") hallId: UUID,
        @Param("start") start: LocalDate,
        @Param("end") end: LocalDate
    ): Array<Any>?


    
    /** Sum of meal units in range: ON=1, DOUBLE=2, OFF=0 */
    @Query(
        value = """
            SELECT COALESCE(SUM(
                CASE mp.meal_status
                    WHEN 'ON' THEN 1
                    WHEN 'DOUBLE' THEN 2
                    ELSE 0
                END
            ), 0) FROM meal_preferences mp
            WHERE mp.student_id IN :studentIds
            AND mp.date BETWEEN :start AND :end
            """,
        nativeQuery = true
    )
    fun sumMealUnitsByStudentIdsAndDateBetween(
        @Param("studentIds") studentIds: List<UUID>,
        @Param("start") start: LocalDate,
        @Param("end") end: LocalDate
    ): Long

    @Query(
        value = """
            SELECT COALESCE(SUM(mp.guest_count), 0) FROM meal_preferences mp
            WHERE mp.student_id IN :studentIds AND mp.date BETWEEN :start AND :end
            """,
        nativeQuery = true
    )
    fun sumGuestMealsByStudentIdsAndDateBetween(
        @Param("studentIds") studentIds: List<UUID>,
        @Param("start") start: LocalDate,
        @Param("end") end: LocalDate
    ): Long
    
    /** Sum of meal units for a single student in range: ON=1, DOUBLE=2, OFF=0 */
    @Query(
        value = """
            SELECT COALESCE(SUM(
                CASE mp.meal_status
                    WHEN 'ON' THEN 1
                    WHEN 'DOUBLE' THEN 2
                    ELSE 0
                END
            ), 0) FROM meal_preferences mp
            WHERE mp.student_id = :studentId
            AND mp.date BETWEEN :start AND :end
            """,
        nativeQuery = true
    )
    fun sumMealUnitsByStudentIdAndDateBetween(
        @Param("studentId") studentId: UUID,
        @Param("start") start: LocalDate,
        @Param("end") end: LocalDate
    ): Long
    
    /** Sum of guest meals for a single student in range */
    @Query(
        value = """
            SELECT COALESCE(SUM(mp.guest_count), 0) FROM meal_preferences mp
            WHERE mp.student_id = :studentId AND mp.date BETWEEN :start AND :end
            """,
        nativeQuery = true
    )
    fun sumGuestMealsByStudentIdAndDateBetween(
        @Param("studentId") studentId: UUID,
        @Param("start") start: LocalDate,
        @Param("end") end: LocalDate
    ): Long
}

data class MealStatistics(
    val totalPreferences: Long,
    val onMeals: Long,
    val doubleMeals: Long,
    val totalGuests: Long
)