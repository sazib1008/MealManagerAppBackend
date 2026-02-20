package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.DiningLock
import com.example.holl_sazib.database.model.DiningStatus
import com.example.holl_sazib.database.repository.DiningLockRepository
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Service
class DiningLockService(
    private val diningLockRepository: DiningLockRepository,
    private val hallRepository: HallRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun lock(hallId: UUID, lockDate: LocalDate, lockedByUserId: UUID, reason: String? = null): DiningLock {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val lockedBy = userRepository.findById(lockedByUserId).orElseThrow { ResourceNotFoundException("User", lockedByUserId) }
        val existing = hall.id?.let { diningLockRepository.findByHallAndLockDate(hall, lockDate) }
        if (existing != null) {
            if (existing.status == DiningStatus.LOCKED) return existing
            existing.status = DiningStatus.LOCKED
            existing.lockedBy = lockedBy
            existing.reason = reason
            existing.lockedAt = LocalDateTime.now()
            existing.unlockedAt = null
            return diningLockRepository.save(existing)
        }
        val lock = DiningLock(
            hall = hall,
            lockDate = lockDate,
            status = DiningStatus.LOCKED,
            lockedBy = lockedBy,
            reason = reason,
            lockedAt = LocalDateTime.now()
        )
        return diningLockRepository.save(lock)
    }

    @Transactional
    fun unlock(hallId: UUID, lockDate: LocalDate): DiningLock {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val existing = diningLockRepository.findByHallAndLockDate(hall, lockDate)
            ?: throw ResourceNotFoundException("DiningLock", "hall=$hallId date=$lockDate")
        existing.status = DiningStatus.OPEN
        existing.unlockedAt = LocalDateTime.now()
        return diningLockRepository.save(existing)
    }

    @Transactional(readOnly = true)
    fun getLock(hallId: UUID, lockDate: LocalDate): DiningLock? {
        val hall = hallRepository.findById(hallId).orElse(null) ?: return null
        return diningLockRepository.findByHallAndLockDate(hall, lockDate)
    }
}
