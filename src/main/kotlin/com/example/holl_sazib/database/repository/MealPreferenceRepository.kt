package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.MealPreference
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.UUID

@Repository
interface MealPreferenceRepository : JpaRepository<MealPreference, UUID> {
    fun findByStudentAndDate(student: User, date: LocalDate): MealPreference?
    fun findByStudentAndDateBetween(student: User, start: LocalDate, end: LocalDate): List<MealPreference>
    fun existsByStudentAndDate(student: User, date: LocalDate): Boolean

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
}
