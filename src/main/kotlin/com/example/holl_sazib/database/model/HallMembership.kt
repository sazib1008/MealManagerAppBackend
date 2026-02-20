package com.example.holl_sazib.database.model

import jakarta.persistence.*
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.util.*

enum class MembershipStatus {
    PENDING, APPROVED, REJECTED, SUSPENDED
}

@Entity
@Table(name = "hall_memberships")
class HallMembership(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    var hall: Hall,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    var student: User,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: MembershipStatus = MembershipStatus.PENDING,

    @Column(name = "joined_at")
    var joinedAt: LocalDateTime? = null,

    @Column(name = "is_manager", nullable = false)
    var isManager: Boolean = false,

    @Column(name = "manager_from")
    var managerFrom: LocalDateTime? = null,

    @Column(name = "manager_until")
    var managerUntil: LocalDateTime? = null
) {
    // বর্তমানে সে ম্যানেজার কি না তা চেক করার প্রপার্টি
    val isActiveManager: Boolean
        get() = isManager && status == MembershipStatus.APPROVED &&
                (managerUntil == null || managerUntil!!.isAfter(LocalDateTime.now()))

    fun approve() {
        status = MembershipStatus.APPROVED
        joinedAt = LocalDateTime.now()
    }

    // ম্যানেজার নিয়োগ করার লজিক (উদা: ৩০ কর্মদিবসের জন্য)
    fun makeManager(termWorkingDays: Int) {
        this.isManager = true
        this.managerFrom = LocalDateTime.now()
        this.managerUntil = calculateEndDate(LocalDateTime.now(), termWorkingDays)
    }

    private fun calculateEndDate(start: LocalDateTime, days: Int): LocalDateTime {
        var result = start
        var addedDays = 0
        while (addedDays < days) {
            result = result.plusDays(1)
            // শুক্রবার ও শনিবার বাদ দিয়ে হিসাব (আপনার প্রয়োজন অনুযায়ী পরিবর্তন করতে পারেন)
            if (result.dayOfWeek != DayOfWeek.FRIDAY && result.dayOfWeek != DayOfWeek.SATURDAY) {
                addedDays++
            }
        }
        return result
    }
}