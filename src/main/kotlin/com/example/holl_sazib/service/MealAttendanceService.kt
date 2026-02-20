package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.MealAttendance
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.MealAttendanceRepository
import com.example.holl_sazib.database.repository.MealPreferenceRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.UUID

/**
 * QR / meal attendance: mark that a student attended meal on a date.
 * Verifies MealPreference has meal (ON or DOUBLE) for that date before allowing mark.
 */
@Service
class MealAttendanceService(
    private val mealAttendanceRepository: MealAttendanceRepository,
    private val mealPreferenceRepository: MealPreferenceRepository,
    private val userRepository: UserRepository
) {

    /**
     * Marks meal attendance for the given student and date.
     * Fails if MealPreference does not have meal (ON or DOUBLE) for this student and date.
     */
    @Transactional
    fun markAttendance(studentId: UUID, date: LocalDate, markedByUserId: UUID? = null): MealAttendance {
        val student = userRepository.findById(studentId).orElseThrow { ResourceNotFoundException("User", studentId) }
        val preference = mealPreferenceRepository.findByStudentAndDate(student, date)
            ?: throw IllegalStateException("No meal preference for date $date. Student must have meal ON for this date.")
        require(preference.hasMeal()) { "Meal is OFF for $date. Cannot mark attendance." }

        val existing = mealAttendanceRepository.findByStudentAndAttendanceDate(student, date)
        if (existing != null) return existing

        val markedBy = markedByUserId?.let { userRepository.findById(it).orElse(null) }
        val attendance = MealAttendance(
            student = student,
            attendanceDate = date,
            markedBy = markedBy
        )
        return mealAttendanceRepository.save(attendance)
    }

    /**
     * Marks attendance for today (current user). Used by QR scan flow.
     */
    @Transactional
    fun markMyAttendanceToday(student: User): MealAttendance {
        val today = LocalDate.now()
        return markAttendance(student.id!!, today, student.id)
    }

    @Transactional(readOnly = true)
    fun getAttendance(studentId: UUID, start: LocalDate, end: LocalDate): List<MealAttendance> {
        val student = userRepository.findById(studentId).orElseThrow { ResourceNotFoundException("User", studentId) }
        return mealAttendanceRepository.findByStudentAndAttendanceDateBetween(student, start, end)
    }

    @Transactional(readOnly = true)
    fun wasPresent(studentId: UUID, date: LocalDate): Boolean {
        val student = userRepository.findById(studentId).orElse(null) ?: return false
        return mealAttendanceRepository.existsByStudentAndAttendanceDate(student, date)
    }
}
