package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.BazarExpense
import com.example.holl_sazib.dto.BazarExpenseRequest
import com.example.holl_sazib.dto.LiveMealRateResponse
import com.example.holl_sazib.exception.ResourceNotFoundException
import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.BazarExpenseRepository
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.MealPreferenceRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.mapper.BazarExpenseMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.util.UUID

/**
 * Bazar expenses and Current Monthly Meal Rate.
 * Meal Rate = (Sum of Bazar Expenses + Manager Fees) / (Total Consumed Meals).
 * Manager fee = 5 TK per meal.
 */
@Service
class BazarExpenseService(
    private val bazarExpenseRepository: BazarExpenseRepository,
    private val hallRepository: HallRepository,
    private val userRepository: UserRepository,
    private val mealPreferenceRepository: MealPreferenceRepository,
    private val inventoryService: InventoryService,
    private val bazarExpenseMapper: BazarExpenseMapper
) {

    companion object {
        private val MANAGER_FEE_PER_MEAL = BigDecimal("5.00")
    }

    @Transactional
    fun addExpense(hallId: UUID, date: LocalDate, itemName: String, cost: BigDecimal, addedBy: User, details: String? = null, quantity: BigDecimal? = null, unit: String? = null): BazarExpense {
        val hall = hallRepository.findById(hallId)
            .orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return addExpense(hall, date, itemName, cost, addedBy, details, quantity, unit)
    }

    @Transactional
    fun addExpense(hall: Hall, date: LocalDate, itemName: String, cost: BigDecimal, addedBy: User, details: String? = null, quantity: BigDecimal? = null, unit: String? = null): BazarExpense {
        val expense = bazarExpenseMapper.toEntity(
            BazarExpenseRequest(
                date = date,
                itemName = itemName,
                cost = cost,
                details = details,
                quantity = quantity,
                unit = unit
            ),
            hall,
            addedBy
        )
        val saved = bazarExpenseRepository.save(expense)
        if (quantity != null && quantity > BigDecimal.ZERO) {
            inventoryService.addStock(hall.id!!, itemName, quantity, unit ?: "piece")
        }
        return saved
    }

    @Transactional(readOnly = true)
    fun getExpensesByHallAndDateRange(hallId: UUID, start: LocalDate, end: LocalDate): List<BazarExpense> {
        val hall = hallRepository.findById(hallId)
            .orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return bazarExpenseRepository.findByHallAndDateBetween(hall, start, end)
    }

    @Transactional(readOnly = true)
    fun getExpensesByHallAndDateRange(hall: Hall, start: LocalDate, end: LocalDate): List<BazarExpense> =
        bazarExpenseRepository.findByHallAndDateBetween(hall, start, end)

    /**
     * Live Meal Rate = (Sum of Bazar Expenses in [start, end]) / (Total Active Meals in [start, end]).
     * Total Consumed Meals = sum of meal units (ON=1, DOUBLE=2) for students in this hall in the date range.
     * Returns null if total active meals is 0 (to avoid division by zero).
     */
    @Transactional(readOnly = true)
    fun getLiveMealRate(hallId: UUID, start: LocalDate, end: LocalDate): LiveMealRateResponse {
        val hall = hallRepository.findById(hallId)
            .orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return getLiveMealRate(hall, start, end)
    }

    @Transactional(readOnly = true)
    fun getLiveMealRate(hall: Hall, start: LocalDate, end: LocalDate): LiveMealRateResponse {
        val expenses = bazarExpenseRepository.findByHallAndDateBetween(hall, start, end)
        val totalBazarExpense = expenses.map { it.cost }.reduceOrNull(BigDecimal::add) ?: BigDecimal.ZERO

        val hallIdStr = hall.id!!.toString()
        val studentsInHall = userRepository.findByHallId(hallIdStr)
        val studentIds = studentsInHall.mapNotNull { it.id }
        val studentMealUnits = if (studentIds.isEmpty()) 0L
        else mealPreferenceRepository.sumMealUnitsByStudentIdsAndDateBetween(studentIds, start, end)
        val guestMeals = if (studentIds.isEmpty()) 0L
        else mealPreferenceRepository.sumGuestMealsByStudentIdsAndDateBetween(studentIds, start, end)
        val totalConsumedMeals = studentMealUnits + guestMeals

        val managerFeeTotal = BigDecimal(totalConsumedMeals).multiply(MANAGER_FEE_PER_MEAL)
        val totalCost = totalBazarExpense.add(managerFeeTotal)
        val currentMealRate = if (totalConsumedMeals == 0L) null
        else totalCost.divide(BigDecimal(totalConsumedMeals), 2, RoundingMode.HALF_UP)

        return LiveMealRateResponse(
            totalBazarExpense = totalBazarExpense,
            managerFeeTotal = managerFeeTotal,
            totalConsumedMeals = totalConsumedMeals,
            currentMealRate = currentMealRate,
            startDate = start,
            endDate = end
        )
    }
}
