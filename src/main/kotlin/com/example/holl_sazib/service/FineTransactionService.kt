package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.FineTransaction
import com.example.holl_sazib.database.model.FineType
import com.example.holl_sazib.database.repository.FineTransactionRepository
import com.example.holl_sazib.database.repository.MealManagerTermRepository
import com.example.holl_sazib.database.repository.StudentProfileRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Service
class FineTransactionService(
    private val fineTransactionRepository: FineTransactionRepository,
    private val userRepository: UserRepository,
    private val studentProfileRepository: StudentProfileRepository,
    private val mealManagerTermRepository: MealManagerTermRepository
) {

    companion object {
        private val LATE_CHANGE_FINE_AMOUNT = BigDecimal("10.00")
    }

    /**
     * Apply fine when student tries to change meal after deadline. Deducts from balance.
     */
    @Transactional
    fun applyLateChangeFine(studentId: UUID, appliedByUserId: UUID?, reason: String? = null): FineTransaction {
        val student = userRepository.findById(studentId).orElseThrow { ResourceNotFoundException("User", studentId) }
        val appliedBy = appliedByUserId?.let { userRepository.findById(it).orElse(null) }
        val fine = FineTransaction(
            student = student,
            fineType = FineType.LATE_MEAL_OFF,
            amount = LATE_CHANGE_FINE_AMOUNT,
            reason = reason ?: "Late meal preference change after 10 PM deadline",
            isRefund = false,
            appliedBy = appliedBy
        )
        val saved = fineTransactionRepository.save(fine)
        studentProfileRepository.findById(studentId).ifPresent { profile ->
            profile.balance = profile.balance.subtract(LATE_CHANGE_FINE_AMOUNT)
            studentProfileRepository.save(profile)
        }
        return saved
    }

    /**
     * Manager/Provost issues refund: adds amount to student balance.
     * Automatically associates with active manager term if applied by a manager.
     */
    @Transactional
    fun issueRefund(studentId: UUID, amount: BigDecimal, appliedByUserId: UUID, reason: String? = null): FineTransaction {
        val student = userRepository.findById(studentId).orElseThrow { ResourceNotFoundException("User", studentId) }
        val appliedBy = userRepository.findById(appliedByUserId).orElseThrow { ResourceNotFoundException("User", appliedByUserId) }
        
        // Find active manager term for the manager if they are a manager
        val managerTerm = appliedBy.hallId?.let { hallIdStr ->
            val now = LocalDateTime.now()
            mealManagerTermRepository.findActiveManagerTermsForHall(hallIdStr, now)
                .firstOrNull { term -> term.student.id == appliedBy.id }
        }
        
        val fine = FineTransaction(
            student = student,
            fineType = FineType.MANAGER_ERROR_REFUND,
            amount = amount,
            reason = reason,
            isRefund = true,
            appliedBy = appliedBy,
            managerTerm = managerTerm
        )
        val saved = fineTransactionRepository.save(fine)
        studentProfileRepository.findById(studentId).ifPresent { profile ->
            profile.balance = profile.balance.add(amount)
            studentProfileRepository.save(profile)
        }
        return saved
    }

    @Transactional(readOnly = true)
    fun findByStudent(studentId: UUID): List<FineTransaction> {
        val student = userRepository.findById(studentId).orElseThrow { ResourceNotFoundException("User", studentId) }
        return fineTransactionRepository.findByStudent(student)
    }

    /**
     * Get all fine transactions issued during a specific manager term.
     */
    @Transactional(readOnly = true)
    fun findByManagerTerm(managerTermId: UUID): List<FineTransaction> {
        // First verify the manager term exists
        mealManagerTermRepository.findById(managerTermId)
            .orElseThrow { ResourceNotFoundException("MealManagerTerm", managerTermId) }
        // Then fetch fine transactions using the eager-fetching method
        return fineTransactionRepository.findByManagerTermId(managerTermId)
    }
}
