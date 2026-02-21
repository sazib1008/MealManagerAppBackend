package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.DiningLock
import com.example.holl_sazib.database.model.DiningStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class DiningLockResponse(
    val id: String,
    val hallId: String,
    val lockDate: LocalDate,
    val status: DiningStatus,
    val lockedById: String?,
    val reason: String?,
    val lockedAt: LocalDateTime,
    val unlockedAt: LocalDateTime?
)

fun DiningLock.toResponse() = DiningLockResponse(
    id = this.id!!.toString(),
    hallId = this.hall.id!!.toString(),
    lockDate = this.lockDate,
    status = this.status,
    lockedById = this.lockedBy?.id?.toString(),
    reason = this.reason,
    lockedAt = this.lockedAt,
    unlockedAt = this.unlockedAt
)
