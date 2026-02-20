package com.example.holl_sazib.database.model

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime
import java.util.UUID

enum class ComplaintCategory { FOOD_QUALITY, CLEANLINESS, MAINTENANCE, OTHER }
enum class ComplaintStatus { OPEN, IN_PROGRESS, RESOLVED, CLOSED }

@Entity
@Table(name = "complaints")
class Complaint(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var reportedBy: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    var hall: Hall,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var category: ComplaintCategory,

    @Column(nullable = false)
    var subject: String = "",

    @Column(columnDefinition = "TEXT", nullable = false)
    var description: String = "",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ComplaintStatus = ComplaintStatus.OPEN,

    @Column(columnDefinition = "TEXT")
    var response: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responded_by")
    var respondedBy: User? = null,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "resolved_at")
    var resolvedAt: LocalDateTime? = null
)
