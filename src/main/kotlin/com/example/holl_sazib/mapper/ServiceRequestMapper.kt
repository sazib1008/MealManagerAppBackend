package com.example.holl_sazib.mapper

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.ServiceRequest
import com.example.holl_sazib.database.model.ServiceRequestStatus
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.CreateServiceRequestDto
import com.example.holl_sazib.dto.ServiceRequestResponse
import org.springframework.stereotype.Component
import java.util.*

@Component
class ServiceRequestMapper {
    
    fun toEntity(dto: CreateServiceRequestDto, requestedBy: User, hall: Hall): ServiceRequest {
        return ServiceRequest(
            type = dto.type!!,
            description = dto.description!!,
            roomNumber = dto.roomNumber,
            requestedBy = requestedBy,
            hall = hall,
            status = ServiceRequestStatus.PENDING
        )
    }
    
    fun toResponse(entity: ServiceRequest): ServiceRequestResponse {
        return ServiceRequestResponse(
            id = entity.id!!.toString(), 
            requestedById = entity.requestedBy.id!!.toString(), 
            hallId = entity.hall.id!!.toString(), 
            type = entity.type, 
            description = entity.description, 
            roomNumber = entity.roomNumber, 
            status = entity.status, 
            requestedAt = entity.requestedAt, 
            respondedAt = entity.respondedAt, 
            assignedToId = entity.assignedTo?.id?.toString(), 
            resolutionNote = entity.resolutionNote
        )
    }
    
    fun toEntityWithIds(dto: CreateServiceRequestDto, requestedBy: User, hall: Hall): ServiceRequest {
        return ServiceRequest(
            type = dto.type!!, 
            description = dto.description!!, 
            roomNumber = dto.roomNumber, 
            requestedBy = requestedBy, 
            hall = hall
        )
    }
}