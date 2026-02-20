package com.example.holl_sazib.database.model

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

enum class FineType { LATE_MEAL_OFF, LATE_MEAL_ON, MANAGER_ERROR_REFUND, OTHER }

@Entity
@Table(name = "fine_transactions")
class FineTransaction(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    var student: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_term_id")
    var managerTerm: MealManagerTerm? = null, // Which manager term issued this fine/refund

    @Enumerated(EnumType.STRING)
    @Column(name = "fine_type", nullable = false)
    var fineType: FineType,

    @Column(nullable = false)
    var amount: BigDecimal,

    @Column(columnDefinition = "TEXT")
    var reason: String? = null,

    @Column(name = "is_refund", nullable = false)
    var isRefund: Boolean = false,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applied_by")
    var appliedBy: User? = null
)
