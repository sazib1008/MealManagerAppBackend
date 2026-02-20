package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Complaint
import com.example.holl_sazib.database.model.ComplaintCategory
import com.example.holl_sazib.database.model.ComplaintStatus
import java.time.LocalDateTime
import java.util.UUID

data class ComplaintResponse(
    val id: UUID,
    val hallId: UUID,
    val reportedById: UUID,
    val category: ComplaintCategory,
    val subject: String,
    val description: String,
    val status: ComplaintStatus,
    val response: String?,
    val respondedById: UUID?,
    val createdAt: LocalDateTime,
    val resolvedAt: LocalDateTime?
)

fun Complaint.toResponse() = ComplaintResponse(
    id = this.id!!,
    hallId = this.hall.id!!,
    reportedById = this.reportedBy.id!!,
    category = this.category,
    subject = this.subject,
    description = this.description,
    status = this.status,
    response = this.response,
    respondedById = this.respondedBy?.id,
    createdAt = this.createdAt,
    resolvedAt = this.resolvedAt
)

