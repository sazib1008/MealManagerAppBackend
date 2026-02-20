package com.example.holl_sazib.database.model

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

/**
 * Records that a student attended meal on a date (e.g. QR scan).
 * MealPreference must have meal (ON or DOUBLE) for this date for the student.
 */
@Entity
@Table(name = "meal_attendances", uniqueConstraints = [
    UniqueConstraint(columnNames = ["student_id", "attendance_date"])
])
class MealAttendance(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    var student: User,

    @Column(name = "attendance_date", nullable = false)
    var attendanceDate: LocalDate,

    @Column(name = "marked_at", nullable = false)
    var markedAt: LocalDateTime = LocalDateTime.now(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marked_by")
    var markedBy: User? = null
)
