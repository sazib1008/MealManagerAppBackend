// file: com/example/holl_sazib/database/model/PaymentRequest.kt
package com.example.holl_sazib.database.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

enum class PaymentStatus {
    PENDING, ACCEPTED, REJECTED
}

@Entity
@Table(name = "payment_requests")
class PaymentRequest(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_student_id", nullable = false)
    var fromStudent: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_manager_id", nullable = false)
    var toManager: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    var hall: Hall,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_term_id")
    var managerTerm: MealManagerTerm? = null, // Which manager term handled this transaction

    @Column(nullable = false)
    var amount: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: PaymentStatus = PaymentStatus.PENDING,

    @Column(name = "request_date", nullable = false)
    var requestDate: LocalDateTime = LocalDateTime.now(),

    @Column(name = "response_date")
    var responseDate: LocalDateTime? = null,

    var note: String? = null
)