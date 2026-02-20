package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.PaymentRequest
import com.example.holl_sazib.database.model.PaymentStatus
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.MealManagerTermRepository
import com.example.holl_sazib.database.repository.PaymentRequestRepository
import com.example.holl_sazib.database.repository.StudentProfileRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import com.example.holl_sazib.mapper.PaymentRequestMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Service
class PaymentRequestService(
    private val paymentRequestRepository: PaymentRequestRepository,
    private val userRepository: UserRepository,
    private val hallRepository: HallRepository,
    private val studentProfileRepository: StudentProfileRepository,
    private val mealManagerTermRepository: MealManagerTermRepository,
    private val paymentRequestMapper: PaymentRequestMapper
) {

    @Transactional
    fun create(fromStudentId: UUID, toManagerId: UUID, hallId: UUID, amount: BigDecimal, note: String? = null): PaymentRequest {
        val fromStudent = userRepository.findById(fromStudentId).orElseThrow { ResourceNotFoundException("User", fromStudentId) }
        val toManager = userRepository.findById(toManagerId).orElseThrow { ResourceNotFoundException("User", toManagerId) }
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val request = PaymentRequest(
            fromStudent = fromStudent,
            toManager = toManager,
            hall = hall,
            amount = amount,
            note = note
        )
        return paymentRequestRepository.save(request)
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): PaymentRequest =
        paymentRequestRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("PaymentRequest", id) }

    @Transactional(readOnly = true)
    fun findByHallAndStatus(hallId: UUID, status: PaymentStatus): List<PaymentRequest> {
        val hall = hallRepository.findById(hallId)
            .orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return paymentRequestRepository.findByHallAndStatus(hall, status)
    }

    @Transactional
    fun accept(requestId: UUID, respondedByUserId: UUID, note: String? = null): PaymentRequest {
        val request = findById(requestId)
        require(request.status == PaymentStatus.PENDING) { "Payment request is not pending" }
        
        // Associate with active manager term if manager is responding
        val manager = userRepository.findById(respondedByUserId).orElse(null)
        val managerTerm = manager?.let {
            val now = LocalDateTime.now()
            mealManagerTermRepository.findActiveManagerTermsForHall(
                request.hall.id!!.toString(),
                now
            ).firstOrNull { term -> term.student.id == manager.id }
        }
        
        request.status = PaymentStatus.ACCEPTED
        request.responseDate = LocalDateTime.now()
        request.note = note
        request.managerTerm = managerTerm
        paymentRequestRepository.save(request)
        
        val studentId = request.fromStudent.id ?: return request
        studentProfileRepository.findById(studentId).ifPresent { profile ->
            profile.balance = profile.balance.add(request.amount)
            studentProfileRepository.save(profile)
        }
        return request
    }

    @Transactional(readOnly = true)
    fun getBalance(studentId: UUID): BigDecimal =
        studentProfileRepository.findById(studentId)
            .map { it.balance }
            .orElse(BigDecimal.ZERO)

    @Transactional
    fun reject(requestId: UUID, respondedByUserId: UUID, note: String? = null): PaymentRequest {
        val request = findById(requestId)
        require(request.status == PaymentStatus.PENDING) { "Payment request is not pending" }
        request.status = PaymentStatus.REJECTED
        request.responseDate = LocalDateTime.now()
        request.note = note
        return paymentRequestRepository.save(request)
    }

    /**
     * Get all payment requests handled by a specific manager term.
     */
    @Transactional(readOnly = true)
    fun findByManagerTerm(managerTermId: UUID): List<PaymentRequest> {
        val managerTerm = mealManagerTermRepository.findById(managerTermId)
            .orElseThrow { ResourceNotFoundException("MealManagerTerm", managerTermId) }
        return paymentRequestRepository.findByManagerTerm(managerTerm)
    }
}
