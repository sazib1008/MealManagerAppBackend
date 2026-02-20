package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.*
import com.example.holl_sazib.dto.AttendanceStatistics
import com.example.holl_sazib.dto.DateAttendanceCount
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.*

@Repository
interface OptimizedMealAttendanceRepository : JpaRepository<MealAttendance, UUID> {
    /**
     * Find attendance by student and date range with pagination
     */
    @Query("SELECT ma FROM MealAttendance ma WHERE ma.student.id = :studentId AND ma.attendanceDate BETWEEN :startDate AND :endDate ORDER BY ma.attendanceDate DESC")
    fun findByStudentAndDateRange(
        @Param("studentId") studentId: UUID,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
        pageable: Pageable
    ): Page<MealAttendance>
    
    /**
     * Find attendance by hall and date with pagination
     */
    @Query("""
        SELECT ma FROM MealAttendance ma 
        JOIN ma.student s 
        WHERE s.hallId = :hallId AND ma.attendanceDate = :date
        ORDER BY s.email ASC
    """)
    fun findByHallAndDate(
        @Param("hallId") hallId: UUID,
        @Param("date") date: LocalDate,
        pageable: Pageable
    ): Page<MealAttendance>
    
    /**
     * Get attendance statistics for a hall on a specific date
     */
    @Query("""
        SELECT new com.example.holl_sazib.dto.AttendanceStatistics(
            COUNT(ma.id),
            COUNT(ma.id),
            0
        )
        FROM MealAttendance ma 
        JOIN ma.student s 
        WHERE s.hallId = :hallId AND ma.attendanceDate = :date
    """)
    fun getAttendanceStatistics(
        @Param("hallId") hallId: UUID,
        @Param("date") date: LocalDate
    ): AttendanceStatistics?
    
    /**
     * Check if student already attended on a specific date
     */
    @Query("SELECT COUNT(ma) > 0 FROM MealAttendance ma WHERE ma.student.id = :studentId AND ma.attendanceDate = :date")
    fun existsByStudentAndDate(
        @Param("studentId") studentId: UUID,
        @Param("date") date: LocalDate
    ): Boolean
    
    /**
     * Get attendance trends for analytics
     */
    @Query("""
        SELECT ma.attendanceDate, COUNT(ma.id) as attendanceCount
        FROM MealAttendance ma 
        JOIN ma.student s 
        WHERE s.hallId = :hallId AND ma.attendanceDate BETWEEN :startDate AND :endDate
        GROUP BY ma.attendanceDate 
        ORDER BY ma.attendanceDate
    """)
    fun getAttendanceTrends(
        @Param("hallId") hallId: UUID,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): List<DateAttendanceCount>
}