package com.example.holl_sazib.database.model

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.UUID

enum class MealManagerRequestStatus {
    PENDING, APPROVED, REJECTED
}

@Entity
@Table(name = "meal_manager_requests")
class MealManagerRequest(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    var student: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    var hall: Hall,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: MealManagerRequestStatus = MealManagerRequestStatus.PENDING,

    @Column(name = "requested_at", nullable = false)
    var requestedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "resolved_at")
    var resolvedAt: LocalDateTime? = null
)

