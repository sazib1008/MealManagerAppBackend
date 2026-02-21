    package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.FineTransaction
import com.example.holl_sazib.database.model.FineType
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class FineTransactionResponse(
    val id: String,
    val studentId: String,
    val fineType: FineType,
    val amount: BigDecimal,
    val reason: String?,
    val isRefund: Boolean,
    val createdAt: LocalDateTime,
    val appliedById: String?
)

fun FineTransaction.toResponse() = FineTransactionResponse(
    id = this.id!!.toString(),
    studentId = this.student.id!!.toString(),
    fineType = this.fineType,
    amount = this.amount,
    reason = this.reason,
    isRefund = this.isRefund,
    createdAt = this.createdAt,
    appliedById = this.appliedBy?.id?.toString()
)
