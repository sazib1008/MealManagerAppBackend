package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.*
import com.example.holl_sazib.database.repository.HallMembershipRepository
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.MealManagerRequestRepository
import com.example.holl_sazib.database.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
class MealManagerRequestService(
    private val userRepository: UserRepository,
    private val hallRepository: HallRepository,
    private val hallMembershipRepository: HallMembershipRepository,
    private val mealManagerRequestRepository: MealManagerRequestRepository,
    private val mealManagerAppointmentService: MealManagerAppointmentService
) {

    @Transactional
    fun createRequest(hallId: UUID, studentId: UUID): MealManagerRequest {
        val student = userRepository.findById(studentId)
            .orElseThrow { NoSuchElementException("Student not found: $studentId") }
        val hall = hallRepository.findById(hallId)
            .orElseThrow { NoSuchElementException("Hall not found: $hallId") }

        require(student.hasRole(Role.STUDENT)) { "Only STUDENT can request meal manager role" }

        val membership = hallMembershipRepository.findByHallAndStudent(hall, student)
            ?: throw IllegalStateException("Student is not a member of this hall")
        require(membership.status == MembershipStatus.APPROVED) {
            "Student membership must be APPROVED (current: ${membership.status})"
        }

        val existingPending = mealManagerRequestRepository
            .findByStudentAndHallAndStatus(student, hall, MealManagerRequestStatus.PENDING)
        if (existingPending != null) {
            throw IllegalStateException("There is already a pending meal manager request for this student in this hall")
        }

        val request = MealManagerRequest(
            student = student,
            hall = hall
        )
        return mealManagerRequestRepository.save(request)
    }

    @Transactional(readOnly = true)
    fun getPendingRequestsForHall(hallId: UUID): List<MealManagerRequest> {
        return mealManagerRequestRepository.findByHallIdAndStatus(hallId, MealManagerRequestStatus.PENDING)
    }
    
    @Transactional(readOnly = true)
    fun getAllRequestsForHall(hallId: UUID, status: MealManagerRequestStatus?): List<MealManagerRequest> {
        return mealManagerRequestRepository.findByHallIdAndStatus(hallId, status)
    }
    
    @Transactional(readOnly = true)
    fun getRequestById(requestId: UUID): MealManagerRequest {
        val request = mealManagerRequestRepository.findByIdWithAssociations(requestId)
            ?: throw NoSuchElementException("Meal manager request not found: $requestId")
        return request
    }
    
    @Transactional(readOnly = true)
    fun getStudentRequests(studentId: UUID): List<MealManagerRequest> {
        return mealManagerRequestRepository.findByStudentId(studentId)
    }
    
    @Transactional(readOnly = true)
    fun getRequestByIdAndHall(requestId: UUID, hallId: UUID): MealManagerRequest {
        return mealManagerRequestRepository.findByIdAndHallId(requestId, hallId)
            ?: throw NoSuchElementException("Meal manager request not found: $requestId for hall: $hallId")
    }

    @Transactional
    fun approveRequest(requestId: UUID, provostId: UUID, termWorkingDays: Int? = null): MealManagerRequest {
        val provost = userRepository.findById(provostId)
            .orElseThrow { NoSuchElementException("Provost not found: $provostId") }
        require(provost.hasRole(Role.PROVOST)) { "Only PROVOST can approve meal manager request" }

        val request = mealManagerRequestRepository.findByIdWithAssociations(requestId)
            ?: throw NoSuchElementException("Meal manager request not found: $requestId")
        require(request.status == MealManagerRequestStatus.PENDING) {
            "Request is not pending (current: ${request.status})"
        }

        // Perform the actual appointment (adds role, updates HallMembership, creates MealManagerAssignment)
        mealManagerAppointmentService.appointMealManager(
            studentId = request.student.id!!,
            hallId = request.hall.id!!,
            assignedByUserId = provostId,
            termWorkingDays = termWorkingDays
        )

        request.status = MealManagerRequestStatus.APPROVED
        request.resolvedAt = LocalDateTime.now()
        return mealManagerRequestRepository.save(request)
    }

    @Transactional
    fun rejectRequest(requestId: UUID, provostId: UUID): MealManagerRequest {
        val provost = userRepository.findById(provostId)
            .orElseThrow { NoSuchElementException("Provost not found: $provostId") }
        require(provost.hasRole(Role.PROVOST)) { "Only PROVOST can reject meal manager request" }

        val request = mealManagerRequestRepository.findByIdWithAssociations(requestId)
            ?: throw NoSuchElementException("Meal manager request not found: $requestId")
        require(request.status == MealManagerRequestStatus.PENDING) {
            "Request is not pending (current: ${request.status})"
        }

        request.status = MealManagerRequestStatus.REJECTED
        request.resolvedAt = LocalDateTime.now()
        return mealManagerRequestRepository.save(request)
    }
}