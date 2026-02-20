package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.Complaint
import com.example.holl_sazib.database.model.ComplaintCategory
import com.example.holl_sazib.database.model.ComplaintStatus
import com.example.holl_sazib.database.repository.ComplaintRepository
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.dto.ComplaintResponse
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
class ComplaintService(
    private val complaintRepository: ComplaintRepository,
    private val hallRepository: HallRepository,
    private val userRepository: UserRepository
) {

    private fun getByIdOrThrow(id: UUID): Complaint =
        complaintRepository.findById(id).orElseThrow { ResourceNotFoundException("Complaint", id) }

    @Transactional
    fun create(
        reportedByUserId: UUID,
        hallId: UUID,
        category: ComplaintCategory,
        subject: String,
        description: String
    ): ComplaintResponse {
        val reportedBy = userRepository.findById(reportedByUserId)
            .orElseThrow { ResourceNotFoundException("User", reportedByUserId) }
        val hall = hallRepository.findById(hallId)
            .orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val complaint = Complaint(
            reportedBy = reportedBy,
            hall = hall,
            category = category,
            subject = subject,
            description = description
        )
        return complaintRepository.save(complaint).toResponse()
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): ComplaintResponse =
        getByIdOrThrow(id).toResponse()

    @Transactional(readOnly = true)
    fun findByReportedBy(userId: UUID): List<ComplaintResponse> {
        val user = userRepository.findById(userId)
            .orElseThrow { ResourceNotFoundException("User", userId) }
        return complaintRepository.findByReportedBy(user).map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun findByHall(hallId: UUID): List<ComplaintResponse> {
        val hall = hallRepository.findById(hallId)
            .orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return complaintRepository.findByHall(hall).map { it.toResponse() }
    }

    @Transactional
    fun updateStatus(
        id: UUID,
        status: ComplaintStatus,
        respondedByUserId: UUID,
        response: String? = null
    ): ComplaintResponse {
        val complaint = getByIdOrThrow(id)
        val respondedBy = userRepository.findById(respondedByUserId)
            .orElseThrow { ResourceNotFoundException("User", respondedByUserId) }
        complaint.status = status
        complaint.respondedBy = respondedBy
        complaint.response = response
        if (status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED) {
            complaint.resolvedAt = LocalDateTime.now()
        }
        return complaintRepository.save(complaint).toResponse()
    }
}

