package com.example.holl_sazib.service

import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.dto.GroceryEstimateItemResponse
import com.example.holl_sazib.dto.GroceryEstimateResponse
import com.example.holl_sazib.database.repository.MealPreferenceRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Service
class GroceryEstimationService(
    private val hallRepository: HallRepository,
    private val userRepository: UserRepository,
    private val mealPreferenceRepository: MealPreferenceRepository
) {

    companion object {
        private val ESTIMATION_PER_MEAL = mapOf(
            "Rice" to BigDecimal("0.2"),
            "Dal" to BigDecimal("0.05"),
            "Oil" to BigDecimal("0.03"),
            "Chicken" to BigDecimal("0.1"),
            "Vegetables" to BigDecimal("0.15")
        )
    }

    /**
     * Count total meal units (ON=1, DOUBLE=2) for the given hall and date.
     */
    @Transactional(readOnly = true)
    fun getTotalMealUnitsForDate(hallId: UUID, date: LocalDate): Long {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val studentIds = userRepository.findByHallId(hall.id!!.toString()).mapNotNull { it.id }
        if (studentIds.isEmpty()) return 0L
        return mealPreferenceRepository.sumMealUnitsByStudentIdsAndDateBetween(studentIds, date, date)
    }

    /**
     * Returns estimated grocery list for the date: item -> (quantity needed, unit).
     */
    @Transactional(readOnly = true)
    fun getEstimate(hallId: UUID, date: LocalDate): GroceryEstimateResponse {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val totalMeals = getTotalMealUnitsForDate(hallId, date)
        val items = ESTIMATION_PER_MEAL.map { (itemName, perMeal) ->
            GroceryEstimateItemResponse(
                itemName = itemName,
                quantity = perMeal.multiply(BigDecimal(totalMeals)),
                unit = if (itemName == "Oil") "litre" else "kg"
            )
        }
        return GroceryEstimateResponse(
            hallId = hallId.toString(),
            date = date,
            totalMealUnits = totalMeals,
            items = items
        )
    }
}
