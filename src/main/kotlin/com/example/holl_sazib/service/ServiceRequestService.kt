package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.ServiceRequest
import com.example.holl_sazib.database.model.ServiceRequestStatus
import com.example.holl_sazib.database.model.ServiceRequestType
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.ServiceRequestRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import com.example.holl_sazib.mapper.ServiceRequestMapper
import com.example.holl_sazib.dto.CreateServiceRequestDto
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ServiceRequestService(
    private val serviceRequestRepository: ServiceRequestRepository,
    private val userRepository: UserRepository,
    private val hallRepository: HallRepository,
    private val serviceRequestMapper: ServiceRequestMapper
) {

    @Transactional
    fun create(studentId: UUID, hallId: UUID, type: ServiceRequestType, description: String, roomNumber: String? = null): ServiceRequest {
        val student = userRepository.findById(studentId).orElseThrow { ResourceNotFoundException("User", studentId) }
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val request = serviceRequestMapper.toEntity(
            CreateServiceRequestDto(type = type, description = description, roomNumber = roomNumber),
            student,
            hall
        ).apply {
            status = ServiceRequestStatus.PENDING
        }
        return serviceRequestRepository.save(request)
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): ServiceRequest =
        serviceRequestRepository.findById(id).orElseThrow { ResourceNotFoundException("ServiceRequest", id) }

    @Transactional(readOnly = true)
    fun findByStudent(studentId: UUID): List<ServiceRequest> {
        val student = userRepository.findById(studentId).orElseThrow { ResourceNotFoundException("User", studentId) }
        return serviceRequestRepository.findByRequestedBy(student)
    }

    @Transactional(readOnly = true)
    fun findByHall(hallId: UUID): List<ServiceRequest> {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return serviceRequestRepository.findByHall(hall)
    }

    @Transactional
    fun updateStatus(id: UUID, status: ServiceRequestStatus, resolutionNote: String? = null): ServiceRequest {
        val request = findById(id)
        request.status = status
        request.respondedAt = java.time.LocalDateTime.now()
        request.resolutionNote = resolutionNote
        return serviceRequestRepository.save(request)
    }

    @Transactional
    fun cancel(id: UUID, studentId: UUID): ServiceRequest {
        val request = findById(id)
        require(request.requestedBy.id == studentId) { "Only the requester can cancel" }
        require(request.status == ServiceRequestStatus.PENDING) { "Only pending requests can be cancelled" }
        request.status = ServiceRequestStatus.CANCELLED
        request.respondedAt = java.time.LocalDateTime.now()
        return serviceRequestRepository.save(request)
    }
}
