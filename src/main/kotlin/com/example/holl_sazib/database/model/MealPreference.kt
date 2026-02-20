// file: com/example/holl_sazib/database/model/MealPreference.kt
package com.example.holl_sazib.database.model

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

enum class MealStatus { ON, OFF, DOUBLE }

@Entity
@Table(name = "meal_preferences")
class MealPreference(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    var student: User,

    @Column(nullable = false)
    var date: LocalDate,

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_status", nullable = false)
    var mealStatus: MealStatus = MealStatus.OFF,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "guest_count", nullable = false)
    var guestCount: Int = 0
) {
    /** Number of meal units: ON=1, OFF=0. DOUBLE treated as 1 for backward compatibility. */
    fun mealUnits(): Int = when (mealStatus) {
        MealStatus.ON -> 1
        MealStatus.DOUBLE -> 1 // Treat DOUBLE as single meal (backward compatibility)
        MealStatus.OFF -> 0
    }

    /** True if student has meal ON (single meal per student) */
    fun hasMeal(): Boolean = mealStatus == MealStatus.ON
}
