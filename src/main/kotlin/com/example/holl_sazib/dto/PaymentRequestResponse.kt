package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.PaymentRequest
import com.example.holl_sazib.database.model.PaymentStatus
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class PaymentRequestResponse(
    val id: String,
    val fromStudentId: String,
    val toManagerId: String,
    val hallId: String,
    val amount: BigDecimal,
    val status: PaymentStatus,
    val requestDate: LocalDateTime,
    val responseDate: LocalDateTime?,
    val note: String?
)

fun PaymentRequest.toResponse() = PaymentRequestResponse(
    id = this.id!!.toString(),
    fromStudentId = this.fromStudent.id!!.toString(),
    toManagerId = this.toManager.id!!.toString(),
    hallId = this.hall.id!!.toString(),
    amount = this.amount,
    status = this.status,
    requestDate = this.requestDate,
    responseDate = this.responseDate,
    note = this.note
)

