package com.example.holl_sazib.controller

import com.example.holl_sazib.database.repository.MealAttendanceRepository
import com.example.holl_sazib.database.repository.OptimizedMealPreferenceRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.dto.GetLiveMealRateRequest
import com.example.holl_sazib.dto.LiveMealRateResponse
import com.example.holl_sazib.dto.StudentMealExpenseResponse
import com.example.holl_sazib.dto.PeriodDto
import com.example.holl_sazib.service.BazarExpenseService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.util.*

/**
 * Public controller to allow everyone to see the meal rate calculation
 */
@RestController
@RequestMapping("/api/public")
class PublicMealRateController(
    private val bazarExpenseService: BazarExpenseService,
    private val mealPreferenceRepository: OptimizedMealPreferenceRepository,
    private val mealAttendanceRepository: MealAttendanceRepository,
    private val userRepository: UserRepository
) {

    /**
     * Get the current meal rate for a hall - accessible to everyone
     * Formula: total expense / total meals consumed = meal rate
     */
    @GetMapping("/halls/{hallId}/meal-rate")
    fun getMealRate(
        @PathVariable hallId: String,
        @Valid @ModelAttribute request: GetLiveMealRateRequest
    ): ResponseEntity<LiveMealRateResponse> {
        val result = bazarExpenseService.getLiveMealRate(UUID.fromString(hallId), request.start, request.end)
        return ResponseEntity.ok(result)
    }
    
    /**
     * Calculate a student's total meal expense based on meal rate and meals consumed
     * Formula: meal rate * number of meals consumed = student's total meal expense
     */
    @GetMapping("/students/{studentId}/meal-expense")
    fun getStudentMealExpense(
        @PathVariable studentId: String,
        @RequestParam start: LocalDate,
        @RequestParam end: LocalDate
    ): ResponseEntity<StudentMealExpenseResponse> {
        val uuid = UUID.fromString(studentId)
        
        // Get the meal rate for the hall during the period
        val student = userRepository.findById(uuid).orElseThrow { 
            throw IllegalArgumentException("Student not found: $studentId") 
        }
        
        val hallId = student.hallId?.let { UUID.fromString(it) } ?: throw IllegalArgumentException("Student not assigned to a hall")
        
        val mealRateResult = bazarExpenseService.getLiveMealRate(hallId, start, end)
        val mealRate = mealRateResult.currentMealRate ?: BigDecimal.ZERO
        
        // Count the student's meals during the period
        // Count both meal preferences (ON/DOUBLE) and guest meals
        val studentMealUnits = mealPreferenceRepository.sumMealUnitsByStudentIdAndDateBetween(uuid, start, end)
        val guestMeals = mealPreferenceRepository.sumGuestMealsByStudentIdAndDateBetween(uuid, start, end)
        val studentMealCount = studentMealUnits + guestMeals
        
        // Calculate total expense
        val totalExpense = mealRate.multiply(BigDecimal(studentMealCount))
        
        val response = StudentMealExpenseResponse(
            studentId = studentId,
            mealRate = mealRate,
            mealsConsumed = studentMealCount,
            totalMealExpense = totalExpense,
            period = PeriodDto(
                start = start,
                end = end
            )
        )
        
        return ResponseEntity.ok(response)
    }
}