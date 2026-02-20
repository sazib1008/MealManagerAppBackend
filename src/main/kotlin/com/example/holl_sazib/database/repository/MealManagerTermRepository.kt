package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.MealManagerTerm
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.UUID

@Repository
interface MealManagerTermRepository : JpaRepository<MealManagerTerm, UUID> {
    fun findByStudent(student: User): List<MealManagerTerm>
    fun findByStudentAndIsActiveTrue(student: User): MealManagerTerm?
    
    @Query("""
        SELECT t FROM MealManagerTerm t 
        WHERE t.student.hallId = :hallIdStr 
        AND t.isActive = true 
        AND :currentTime BETWEEN t.startDate AND t.endDate
        ORDER BY t.startDate DESC
    """)
    fun findActiveManagerTermsForHall(@Param("hallIdStr") hallIdStr: String, @Param("currentTime") currentTime: LocalDateTime): List<MealManagerTerm>
    
    @Query("""
        SELECT t FROM MealManagerTerm t 
        WHERE t.student.hallId = :hallIdStr 
        AND :currentTime BETWEEN t.startDate AND t.endDate
        ORDER BY t.startDate DESC
    """)
    fun findManagerTermsForHallAtTime(@Param("hallIdStr") hallIdStr: String, @Param("currentTime") currentTime: LocalDateTime): List<MealManagerTerm>
}
