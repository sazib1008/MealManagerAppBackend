package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.MealAttendance
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.UUID

@Repository
interface MealAttendanceRepository : JpaRepository<MealAttendance, UUID> {
    fun findByStudentAndAttendanceDate(student: User, date: LocalDate): MealAttendance?
    fun existsByStudentAndAttendanceDate(student: User, date: LocalDate): Boolean
    fun findByStudentAndAttendanceDateBetween(student: User, start: LocalDate, end: LocalDate): List<MealAttendance>
}
