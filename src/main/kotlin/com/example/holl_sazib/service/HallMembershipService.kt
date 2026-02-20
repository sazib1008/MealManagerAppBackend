package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.HallMembership
import com.example.holl_sazib.database.model.MembershipStatus
import com.example.holl_sazib.database.model.Role
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.HallMembershipRepository
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.StaffProfileRepository
import com.example.holl_sazib.database.repository.StudentProfileRepository
import com.example.holl_sazib.database.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * Handles hall allocation: PROVOST approves/rejects HallMembership requests.
 * On approval: User.isActive = true, User.hallId = hall.id.
 */
@Service
class HallMembershipService(
    private val hallMembershipRepository: HallMembershipRepository,
    private val hallRepository: HallRepository,
    private val userRepository: UserRepository,
    private val refreshTokenService: RefreshTokenService,
    private val studentProfileRepository: StudentProfileRepository,
    private val staffProfileRepository: StaffProfileRepository
) {

    /**
     * Finds a User by ID.
     */
    fun findUserById(userId: UUID): User =
         userRepository.findById(userId)
            .orElseThrow { NoSuchElementException("User not found: $userId") }


    /**
     * Allows a STUDENT to apply for membership in a Hall.
     * Creates a HallMembership with PENDING status.
     */
    @Transactional
    fun applyForMembership(hallId: UUID, studentId: UUID): HallMembership {
        val student = findUserById(studentId)
        require(student.hasRole(Role.STUDENT)) { "Only STUDENT can apply for membership" }

        val hall = hallRepository.findById(hallId)
            .orElseThrow { NoSuchElementException("Hall not found: $hallId") }

        // Check if already a member or has pending request in ANY hall
        val existingMemberships = hallMembershipRepository.findByStudent(student)
        val activeOrPending = existingMemberships.any {
            it.status == MembershipStatus.APPROVED || it.status == MembershipStatus.PENDING
        }
        if (activeOrPending) {
            throw IllegalStateException("Student already has an active or pending hall membership")
        }

        val membership = HallMembership(
            hall = hall,
            student = student,
            status = MembershipStatus.PENDING
        )
        return hallMembershipRepository.save(membership)
    }

    /**
     * Approves a pending membership. Caller must be PROVOST.
     * Updates membership status, User.isActive = true, User.hallId = hall.id.
     */
    @Transactional
    fun approve(membershipId: UUID, provostId: UUID): HallMembership {
        val provost = userRepository.findById(provostId)
            .orElseThrow { NoSuchElementException("Provost not found: $provostId") }
        require(provost.hasRole(Role.PROVOST)) { "Only PROVOST can approve membership" }

        val membership = hallMembershipRepository.findById(membershipId)
            .orElseThrow { NoSuchElementException("Hall membership not found: $membershipId") }
        require(membership.status == MembershipStatus.PENDING) {
            "Membership is not pending (current: ${membership.status})"
        }

        membership.approve()
        val student = membership.student
        student.isActive = true
        student.hallId = membership.hall.id!!.toString()

        userRepository.save(student)
        return hallMembershipRepository.save(membership)
    }

    /**
     * Rejects a pending membership. Caller must be PROVOST.
     */
    @Transactional
    fun reject(membershipId: UUID, provostId: UUID): HallMembership {
        val provost = userRepository.findById(provostId)
            .orElseThrow { NoSuchElementException("Provost not found: $provostId") }
        require(provost.hasRole(Role.PROVOST)) { "Only PROVOST can reject membership" }

        val membership = hallMembershipRepository.findById(membershipId)
            .orElseThrow { NoSuchElementException("Hall membership not found: $membershipId") }
        require(membership.status == MembershipStatus.PENDING) {
            "Membership is not pending (current: ${membership.status})"
        }

        membership.status = MembershipStatus.REJECTED
        return hallMembershipRepository.save(membership)
    }

    @Transactional(readOnly = true)
    fun findById(membershipId: UUID): HallMembership =
        hallMembershipRepository.findById(membershipId)
            .orElseThrow { NoSuchElementException("Hall membership not found: $membershipId") }

    @Transactional(readOnly = true)
    fun findPendingByHall(hallId: UUID): List<HallMembership> {
        val hall = hallRepository.findById(hallId)
            .orElseThrow { NoSuchElementException("Hall not found: $hallId") }
        return hallMembershipRepository.findByHallAndStatus(hall, MembershipStatus.PENDING)
    }
}
