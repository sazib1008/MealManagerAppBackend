    package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.FineTransaction
import com.example.holl_sazib.database.model.FineType
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class FineTransactionResponse(
    val id: UUID,
    val studentId: UUID,
    val fineType: FineType,
    val amount: BigDecimal,
    val reason: String?,
    val isRefund: Boolean,
    val createdAt: LocalDateTime,
    val appliedById: UUID?
)

fun FineTransaction.toResponse() = FineTransactionResponse(
    id = this.id!!,
    studentId = this.student.id!!,
    fineType = this.fineType,
    amount = this.amount,
    reason = this.reason,
    isRefund = this.isRefund,
    createdAt = this.createdAt,
    appliedById = this.appliedBy?.id
)
