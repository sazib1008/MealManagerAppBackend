package com.example.holl_sazib.database.model


import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

enum class DiningStatus {
    OPEN, LOCKED
}

@Entity
@Table(name = "dining_locks")
data class DiningLock(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    var hall: Hall,

    @Column(name = "lock_date", nullable = false)
    var lockDate: LocalDate,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: DiningStatus,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locked_by")
    var lockedBy: User? = null,

    @Column
    var reason: String? = null,

    @Column(name = "locked_at", nullable = false)
    var lockedAt: LocalDateTime,

    @Column(name = "unlocked_at")
    var unlockedAt: LocalDateTime? = null
)