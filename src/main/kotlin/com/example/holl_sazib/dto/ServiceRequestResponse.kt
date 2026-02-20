package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.ServiceRequest
import com.example.holl_sazib.database.model.ServiceRequestStatus
import com.example.holl_sazib.database.model.ServiceRequestType
import java.time.LocalDateTime
import java.util.UUID

data class ServiceRequestResponse(
    val id: UUID,
    val requestedById: UUID,
    val hallId: UUID,
    val type: ServiceRequestType,
    val description: String,
    val roomNumber: String?,
    val status: ServiceRequestStatus,
    val requestedAt: LocalDateTime,
    val respondedAt: LocalDateTime?,
    val assignedToId: UUID?,
    val resolutionNote: String?
)

fun ServiceRequest.toResponse() = ServiceRequestResponse(
    id = this.id!!, 
    requestedById = this.requestedBy.id!!, 
    hallId = this.hall.id!!, 
    type = this.type, 
    description = this.description, 
    roomNumber = this.roomNumber, 
    status = this.status, 
    requestedAt = this.requestedAt, 
    respondedAt = this.respondedAt, 
    assignedToId = this.assignedTo?.id, 
    resolutionNote = this.resolutionNote
)

