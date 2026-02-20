package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.PaymentRequest
import com.example.holl_sazib.database.model.PaymentStatus
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class PaymentRequestResponse(
    val id: UUID,
    val fromStudentId: UUID,
    val toManagerId: UUID,
    val hallId: UUID,
    val amount: BigDecimal,
    val status: PaymentStatus,
    val requestDate: LocalDateTime,
    val responseDate: LocalDateTime?,
    val note: String?
)

fun PaymentRequest.toResponse() = PaymentRequestResponse(
    id = this.id!!,
    fromStudentId = this.fromStudent.id!!,
    toManagerId = this.toManager.id!!,
    hallId = this.hall.id!!,
    amount = this.amount,
    status = this.status,
    requestDate = this.requestDate,
    responseDate = this.responseDate,
    note = this.note
)

