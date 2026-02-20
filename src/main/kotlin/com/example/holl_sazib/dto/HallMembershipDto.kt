package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.HallMembership
import com.example.holl_sazib.database.model.MembershipStatus
import java.time.LocalDateTime
import java.util.UUID

data class HallMembershipDto(
    val id: UUID,
    val hallId: UUID,
    val studentId: UUID,
    val status: MembershipStatus,
    val joinedAt: LocalDateTime?
)

fun HallMembership.toDto() = HallMembershipDto(
    id = this.id!!,
    hallId = this.hall.id!!,
    studentId = this.student.id!!,
    status = this.status,
    joinedAt = this.joinedAt
)

