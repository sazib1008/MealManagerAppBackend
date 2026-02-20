package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.MealManagerAssignment
import com.example.holl_sazib.database.model.MealManagerTerm
import com.example.holl_sazib.database.model.MembershipStatus
import com.example.holl_sazib.database.model.Role
import com.example.holl_sazib.database.repository.HallMembershipRepository
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.MealManagerAssignmentRepository
import com.example.holl_sazib.database.repository.MealManagerTermRepository
import com.example.holl_sazib.database.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

/**
 * Dual-role management: appoint a STUDENT as MEAL_MANAGER for a hall.
 * Adds Role.MEAL_MANAGER, sets HallMembership.isManager = true, creates MealManagerAssignment and MealManagerTerm.
 */
@Service
class MealManagerAppointmentService(
    private val userRepository: UserRepository,
    private val hallRepository: HallRepository,
    private val hallMembershipRepository: HallMembershipRepository,
    private val mealManagerAssignmentRepository: MealManagerAssignmentRepository,
    private val mealManagerTermRepository: MealManagerTermRepository
) {

    /**
     * Appoints a student as meal manager for the given hall.
     * @param studentId the student to appoint
     * @param hallId the hall
     * @param assignedByUserId provost (or authority) performing the appointment
     * @param termWorkingDays optional; if provided, sets managerFrom/managerUntil on HallMembership
     */
    @Transactional
    fun appointMealManager(
        studentId: UUID,
        hallId: UUID,
        assignedByUserId: UUID,
        termWorkingDays: Int? = null
    ): MealManagerAssignment {
        val student = userRepository.findById(studentId)
            .orElseThrow { NoSuchElementException("Student not found: $studentId") }
        val hall = hallRepository.findById(hallId)
            .orElseThrow { NoSuchElementException("Hall not found: $hallId") }
        val assignedBy = userRepository.findById(assignedByUserId)
            .orElseThrow { NoSuchElementException("AssignedBy user not found: $assignedByUserId") }

        require(assignedBy.hasRole(Role.PROVOST)) { "Only PROVOST can appoint meal manager" }
        require(student.hasRole(Role.STUDENT)) { "User must have STUDENT role to be appointed as meal manager" }

        val membership = hallMembershipRepository.findByHallAndStudent(hall, student)
            ?: throw IllegalStateException("Student is not a member of this hall")
        require(membership.status == MembershipStatus.APPROVED) {
            "Student membership must be APPROVED (current: ${membership.status})"
        }

        student.roles.add(Role.MEAL_MANAGER)
        userRepository.save(student)

        // Deactivate any existing active manager terms for this student
        mealManagerTermRepository.findByStudentAndIsActiveTrue(student)?.let { existingTerm ->
            existingTerm.isActive = false
            mealManagerTermRepository.save(existingTerm)
        }

        val now = LocalDateTime.now()
        val startDate = now
        
        // Calculate end date based on termWorkingDays or default to 30 days
        val endDate = if (termWorkingDays != null && termWorkingDays > 0) {
            membership.makeManager(termWorkingDays)
            membership.managerUntil!!
        } else {
            membership.isManager = true
            membership.managerFrom = now
            // Default to 30 days if no term specified
            val defaultEndDate = now.plusDays(30)
            membership.managerUntil = defaultEndDate
            defaultEndDate
        }
        
        hallMembershipRepository.save(membership)

        // Create MealManagerTerm record
        val managerTerm = MealManagerTerm(
            student = student,
            startDate = startDate,
            endDate = endDate,
            appointedBy = assignedBy,
            isActive = true
        )
        mealManagerTermRepository.save(managerTerm)

        val assignment = MealManagerAssignment(
            student = student,
            hall = hall,
            assignedBy = assignedBy
        )
        return mealManagerAssignmentRepository.save(assignment)
    }
}
