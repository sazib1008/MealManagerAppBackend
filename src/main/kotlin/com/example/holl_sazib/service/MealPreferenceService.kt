package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.DiningStatus
import com.example.holl_sazib.database.model.MealPreference
import com.example.holl_sazib.database.model.MealStatus
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.DiningLockRepository
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.MealPreferenceRepository
import com.example.holl_sazib.database.repository.StudentProfileRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.exception.DiningLockedException
import com.example.holl_sazib.exception.MealDeadlineException
import com.example.holl_sazib.service.FineTransactionService
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

/**
 * Service for the smart meal system (1 unit = lunch + dinner).
 * MealStatus: ON=1 unit, DOUBLE=2 units, OFF=0. Enforces 10 PM deadline and DiningLock.
 */
@Service
class MealPreferenceService(
    private val mealPreferenceRepository: MealPreferenceRepository,
    private val userRepository: UserRepository,
    private val diningLockRepository: DiningLockRepository,
    private val hallRepository: HallRepository,
    private val studentProfileRepository: StudentProfileRepository,
    private val fineTransactionService: FineTransactionService,
    private val messagingTemplate: SimpMessagingTemplate,
    private val groceryEstimationService: GroceryEstimationService
) {

    companion object {
        private val MEAL_DEADLINE: LocalTime = LocalTime.of(22, 0) // 10:00 PM
        private val GUEST_MEAL_RATE = BigDecimal("50.00")
    }

    /**
     * Toggles meal preference: OFF -> ON -> OFF (cycle). Single meal per student.
     */
    @Transactional
    fun toggleMeal(studentId: UUID, date: LocalDate): MealPreference {
        val student = userRepository.findById(studentId)
            .orElseThrow { NoSuchElementException("User not found: $studentId") }
        checkMealDeadline(student, date)
        checkDiningLock(student, date)
        return doToggle(student, date)
    }

    @Transactional
    fun toggleMeal(student: User, date: LocalDate): MealPreference {
        checkMealDeadline(student, date)
        checkDiningLock(student, date)
        return doToggle(student, date)
    }

    /**
     * Sets meal status explicitly (ON or OFF only). DOUBLE is not allowed.
     */
    @Transactional
    fun setMeal(studentId: UUID, date: LocalDate, mealStatus: MealStatus): MealPreference {
        val student = userRepository.findById(studentId)
            .orElseThrow { NoSuchElementException("User not found: $studentId") }
        require(mealStatus != MealStatus.DOUBLE) { "DOUBLE meal status is not allowed. Use ON or OFF only." }
        checkMealDeadline(student, date)
        checkDiningLock(student, date)
        return doSetMeal(student, date, mealStatus)
    }

    @Transactional
    fun setMeal(student: User, date: LocalDate, mealStatus: MealStatus): MealPreference {
        require(mealStatus != MealStatus.DOUBLE) { "DOUBLE meal status is not allowed. Use ON or OFF only." }
        checkMealDeadline(student, date)
        checkDiningLock(student, date)
        return doSetMeal(student, date, mealStatus)
    }

    /** Backward-compatible: set by boolean (true = ON, false = OFF). */
    @Transactional
    fun setMeal(studentId: UUID, date: LocalDate, isOn: Boolean): MealPreference =
        setMeal(studentId, date, if (isOn) MealStatus.ON else MealStatus.OFF)

    @Transactional
    fun setMeal(student: User, date: LocalDate, isOn: Boolean): MealPreference =
        setMeal(student, date, if (isOn) MealStatus.ON else MealStatus.OFF)

    @Transactional(readOnly = true)
    fun getPreference(studentId: UUID, date: LocalDate): MealPreference? {
        val student = userRepository.findById(studentId).orElse(null) ?: return null
        return mealPreferenceRepository.findByStudentAndDate(student, date)
    }

    @Transactional(readOnly = true)
    fun getPreferences(studentId: UUID, start: LocalDate, end: LocalDate): List<MealPreference> {
        val student = userRepository.findById(studentId)
            .orElseThrow { NoSuchElementException("User not found: $studentId") }
        return mealPreferenceRepository.findByStudentAndDateBetween(student, start, end)
    }

    /**
     * Sets guest meal count for a date. Enforces deadline and dining lock.
     * Guest meal cost is deducted from (or refunded to) student balance.
     * Requires student's own meal to be ON before allowing guest meals.
     */
    @Transactional
    fun setGuestMeal(studentId: UUID, date: LocalDate, guestCount: Int): MealPreference {
        require(guestCount >= 0) { "Guest count cannot be negative" }
        val student = userRepository.findById(studentId)
            .orElseThrow { NoSuchElementException("User not found: $studentId") }
        checkMealDeadline(student, date)
        checkDiningLock(student, date)
        val existing = mealPreferenceRepository.findByStudentAndDate(student, date)
            ?: MealPreference(student = student, date = date, mealStatus = MealStatus.OFF, updatedAt = LocalDateTime.now())
        
        // Only allow guest meals if student's own meal is ON
        if (guestCount > 0) {
            require(existing.mealStatus == MealStatus.ON) {
                "Cannot add guest meals when your own meal is OFF. Please turn your meal ON first."
            }
        }
        
        val previousCount = existing.guestCount
        val delta = guestCount - previousCount
        if (delta != 0) {
            val profile = studentProfileRepository.findById(studentId).orElse(null)
            if (profile != null) {
                val amount = GUEST_MEAL_RATE.multiply(BigDecimal(delta))
                if (delta > 0) {
                    require(profile.balance >= amount) { "Insufficient balance for guest meals. Required: $amount" }
                    profile.balance = profile.balance.subtract(amount)
                } else {
                    profile.balance = profile.balance.subtract(amount) // amount is negative, so adds
                }
                studentProfileRepository.save(profile)
            }
        }
        existing.guestCount = guestCount
        existing.updatedAt = LocalDateTime.now()
        return mealPreferenceRepository.save(existing)
    }

    @Transactional
    fun setGuestMeal(student: User, date: LocalDate, guestCount: Int): MealPreference =
        setGuestMeal(student.id!!, date, guestCount)

    private fun checkMealDeadline(student: User, targetDate: LocalDate) {
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        if (targetDate == tomorrow) {
            val now = LocalTime.now()
            if (now >= MEAL_DEADLINE) {
                student.id?.let { fineTransactionService.applyLateChangeFine(it, null, "Late change for $targetDate") }
                throw MealDeadlineException(
                    targetDate = targetDate,
                    message = "Meal preference for $targetDate cannot be changed after 10:00 PM on $today."
                )
            }
        }
    }

    private fun checkDiningLock(student: User, date: LocalDate) {
        val hallIdStr = student.hallId ?: return
        val hallId = try {
            UUID.fromString(hallIdStr)
        } catch (_: Exception) {
            return
        }
        val hall = hallRepository.findById(hallId).orElse(null) ?: return
        val lock = diningLockRepository.findByHallAndLockDateAndStatus(hall, date, DiningStatus.LOCKED)
        if (lock != null) {
            throw DiningLockedException(date, "Meal preference cannot be changed for $date: dining is locked for this date.")
        }
    }

    private fun nextStatus(current: MealStatus): MealStatus = when (current) {
        MealStatus.OFF -> MealStatus.ON
        MealStatus.ON -> MealStatus.OFF
        MealStatus.DOUBLE -> MealStatus.OFF // Convert existing DOUBLE to OFF
    }

    private fun doSetMeal(student: User, date: LocalDate, mealStatus: MealStatus): MealPreference {
        val existing = mealPreferenceRepository.findByStudentAndDate(student, date)
        val saved = if (existing != null) {
            existing.mealStatus = mealStatus
            existing.updatedAt = LocalDateTime.now()
            mealPreferenceRepository.save(existing)
        } else {
            val newPreference = MealPreference(
                student = student,
                date = date,
                mealStatus = mealStatus,
                updatedAt = LocalDateTime.now()
            )
            mealPreferenceRepository.save(newPreference)
        }
        broadcastMealCount(student, date)
        return saved
    }

    private fun doToggle(student: User, date: LocalDate): MealPreference {
        val existing = mealPreferenceRepository.findByStudentAndDate(student, date)
        val next = if (existing != null) nextStatus(existing.mealStatus) else MealStatus.ON
        return doSetMeal(student, date, next)
    }

    private fun broadcastMealCount(student: User, date: LocalDate) {
        val hallIdStr = student.hallId ?: return
        try {
            val hallId = UUID.fromString(hallIdStr)
            val total = groceryEstimationService.getTotalMealUnitsForDate(hallId, date)
            messagingTemplate.convertAndSend(
                "/topic/meal-count/$hallId",
                mapOf("date" to date.toString(), "totalMealUnits" to total)
            )
        } catch (_: Exception) { }
    }
}
