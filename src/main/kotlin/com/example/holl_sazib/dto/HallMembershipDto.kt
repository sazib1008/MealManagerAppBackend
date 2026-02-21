package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.HallMembership
import com.example.holl_sazib.database.model.MembershipStatus
import java.time.LocalDateTime
import java.util.UUID

data class HallMembershipDto(
    val id: String,
    val hallId: String,
    val studentId: String,
    val status: MembershipStatus,
    val joinedAt: LocalDateTime?
)

fun HallMembership.toDto() = HallMembershipDto(
    id = this.id!!.toString(),
    hallId = this.hall.id!!.toString(),
    studentId = this.student.id!!.toString(),
    status = this.status,
    joinedAt = this.joinedAt
)

