package com.example.holl_sazib.database.model

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.UUID

enum class ServiceRequestType {
    ELECTRICIAN, PLUMBER
}

enum class ServiceRequestStatus {
    PENDING, IN_PROGRESS, COMPLETED, CANCELLED
}

@Entity
@Table(name = "service_requests")
class ServiceRequest(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    var requestedBy: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    var hall: Hall,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var type: ServiceRequestType,

    @Column(nullable = false)
    var description: String = "",

    @Column(name = "room_number")
    var roomNumber: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ServiceRequestStatus = ServiceRequestStatus.PENDING,

    @Column(name = "requested_at", nullable = false)
    var requestedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "responded_at")
    var respondedAt: LocalDateTime? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    var assignedTo: User? = null,

    @Column(name = "resolution_note")
    var resolutionNote: String? = null
)
