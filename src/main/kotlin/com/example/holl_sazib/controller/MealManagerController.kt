package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.OptimizedMealPreferenceRepository
import com.example.holl_sazib.database.repository.OptimizedBazarExpenseRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.database.repository.MealAttendanceRepository
import com.example.holl_sazib.database.repository.PaymentRequestRepository
import com.example.holl_sazib.database.repository.FineTransactionRepository
import com.example.holl_sazib.service.BazarExpenseService
import com.example.holl_sazib.service.HallMembershipService
import com.example.holl_sazib.service.PaymentRequestService
import com.example.holl_sazib.service.FineTransactionService
import com.example.holl_sazib.service.MealManagerAppointmentService
import com.example.holl_sazib.dto.AppointMealManagerRequest
import com.example.holl_sazib.dto.MealManagerAssignmentResponse
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.dto.UpcomingMealsResponse
import com.example.holl_sazib.dto.MealCountsDto
import com.example.holl_sazib.dto.MealDetailDto
import com.example.holl_sazib.dto.RegularExpenseRequest
import com.example.holl_sazib.dto.RegularExpenseResponse
import com.example.holl_sazib.dto.ExpenseDetailDto
import com.example.holl_sazib.dto.StudentMealSummaryResponse
import com.example.holl_sazib.dto.StudentSummaryDto
import com.example.holl_sazib.dto.SummaryPeriodDto
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import java.util.*

/**
 * Controller for meal manager specific functionality
 * Allows meal managers to check upcoming meals and update regular expenses
 */
@RestController
@RequestMapping("/api/meal-managers")
class MealManagerController(
    private val mealPreferenceRepository: OptimizedMealPreferenceRepository,
    private val bazarExpenseRepository: OptimizedBazarExpenseRepository,
    private val bazarExpenseService: BazarExpenseService,
    private val hallMembershipService: HallMembershipService,
    private val userRepository: UserRepository,
    private val mealAttendanceRepository: MealAttendanceRepository,
    private val paymentRequestRepository: PaymentRequestRepository,
    private val fineTransactionRepository: FineTransactionRepository,
    private val paymentRequestService: PaymentRequestService,
    private val fineTransactionService: FineTransactionService,
    private val mealManagerAppointmentService: MealManagerAppointmentService
) {

    /**
     * Get upcoming meals for the following day
     */
    @GetMapping("/upcoming-meals")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getUpcomingMeals(
        @AuthenticationPrincipal user: User,
        @RequestParam(defaultValue = "tomorrow") date: String
    ): ResponseEntity<UpcomingMealsResponse> {
        val targetDate = when (date.lowercase()) {
            "today" -> LocalDate.now()
            "tomorrow" -> LocalDate.now().plusDays(1)
            else -> LocalDate.parse(date)  // Allow custom date in YYYY-MM-DD format
        }

        val hallId = user.hallId?.let { UUID.fromString(it) } 
            ?: throw IllegalArgumentException("User not assigned to a hall")

        // Get meal preferences for the target date
        val mealPreferences = mealPreferenceRepository.findByHallAndDateBetween(
            hallId = hallId,
            start = targetDate,
            end = targetDate,
            pageable = org.springframework.data.domain.Pageable.unpaged()
        ).content

        // Calculate meal counts - 1 meal unit = lunch + dinner
        var totalMealUnits = 0L
        var totalGuests = 0L
        
        mealPreferences.forEach { preference ->
            when (preference.mealStatus) {
                com.example.holl_sazib.database.model.MealStatus.ON -> totalMealUnits++
                com.example.holl_sazib.database.model.MealStatus.DOUBLE -> totalMealUnits += 2
                else -> {}
            }
            totalGuests += preference.guestCount.toLong()
        }

        val mealCounts = MealCountsDto(
            totalMealUnits = totalMealUnits,
            guests = totalGuests,
            totalMeals = totalMealUnits + totalGuests
        )

        val mealDetails = mealPreferences.map { preference ->
            MealDetailDto(
                studentId = preference.student.id!!,
                studentName = preference.student.email.substringBefore("@"),
                email = preference.student.email,
                mealStatus = preference.mealStatus,
                guestCount = preference.guestCount
            )
        }

        val response = UpcomingMealsResponse(
            date = targetDate,
            mealCounts = mealCounts,
            mealDetails = mealDetails
        )

        return ResponseEntity.ok(response)
    }

    /**
     * Update regular expenses for lunch and dinner
     */
    @PostMapping("/expenses/update")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun updateRegularExpenses(
        @AuthenticationPrincipal user: User,
        @RequestBody request: RegularExpenseRequest
    ): ResponseEntity<RegularExpenseResponse> {
        val hallId = user.hallId?.let { UUID.fromString(it) } 
            ?: throw IllegalArgumentException("User not assigned to a hall")

        // Validate request data
        if (request.lunchCostPerPerson == null && request.dinnerCostPerPerson == null) {
            throw IllegalArgumentException("At least one of lunchCostPerPerson or dinnerCostPerPerson must be provided")
        }

        val targetDate = request.date ?: LocalDate.now()

        // Calculate total expenses based on meal counts
        var totalLunchExpense = BigDecimal.ZERO
        var totalDinnerExpense = BigDecimal.ZERO

        val expenses = mutableMapOf<String, ExpenseDetailDto>()

        if (request.lunchCostPerPerson != null) {
            // Get total meal units for the day
            val mealPreferences = mealPreferenceRepository.findByHallAndDateBetween(
                hallId = hallId,
                start = targetDate,
                end = targetDate,
                pageable = org.springframework.data.domain.Pageable.unpaged()
            ).content

            var totalMealUnits = 0L
            mealPreferences.forEach { preference ->
                when (preference.mealStatus) {
                    com.example.holl_sazib.database.model.MealStatus.ON -> totalMealUnits++
                    com.example.holl_sazib.database.model.MealStatus.DOUBLE -> totalMealUnits += 2
                    else -> {}
                }
            }

            totalLunchExpense = request.lunchCostPerPerson.multiply(BigDecimal(totalMealUnits))
            
            // Add lunch expense
            if (totalLunchExpense > BigDecimal.ZERO) {
                bazarExpenseService.addExpense(
                    hallId = hallId,
                    date = targetDate,
                    itemName = "Lunch Expense",
                    cost = totalLunchExpense,
                    addedBy = user,
                    details = "Regular lunch expense for ${totalMealUnits} meal units"
                )
            }

            expenses["lunch"] = ExpenseDetailDto(
                costPerPerson = request.lunchCostPerPerson,
                mealUnits = totalMealUnits,
                totalCost = totalLunchExpense
            )
        }

        if (request.dinnerCostPerPerson != null) {
            // Get total meal units for the day (same as lunch)
            val mealPreferences = mealPreferenceRepository.findByHallAndDateBetween(
                hallId = hallId,
                start = targetDate,
                end = targetDate,
                pageable = org.springframework.data.domain.Pageable.unpaged()
            ).content

            var totalMealUnits = 0L
            mealPreferences.forEach { preference ->
                when (preference.mealStatus) {
                    com.example.holl_sazib.database.model.MealStatus.ON -> totalMealUnits++
                    com.example.holl_sazib.database.model.MealStatus.DOUBLE -> totalMealUnits += 2
                    else -> {}
                }
            }

            totalDinnerExpense = request.dinnerCostPerPerson.multiply(BigDecimal(totalMealUnits))
            
            // Add dinner expense
            if (totalDinnerExpense > BigDecimal.ZERO) {
                bazarExpenseService.addExpense(
                    hallId = hallId,
                    date = targetDate,
                    itemName = "Dinner Expense",
                    cost = totalDinnerExpense,
                    addedBy = user,
                    details = "Regular dinner expense for ${totalMealUnits} meal units"
                )
            }

            expenses["dinner"] = ExpenseDetailDto(
                costPerPerson = request.dinnerCostPerPerson,
                mealUnits = totalMealUnits,
                totalCost = totalDinnerExpense
            )
        }

        val response = RegularExpenseResponse(
            success = true,
            date = targetDate,
            expenses = expenses,
            message = "Regular expenses updated successfully"
        )

        return ResponseEntity.ok(response)
    }

    /**
     * Get meal consumption and payment summary for all students in the manager's hall
     */
    @GetMapping("/students/meal-summary")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getStudentMealSummary(
        @AuthenticationPrincipal user: User,
        @RequestParam(required = false) startDate: LocalDate?,
        @RequestParam(required = false) endDate: LocalDate?
    ): ResponseEntity<StudentMealSummaryResponse> {
        val hallId = user.hallId?.let { UUID.fromString(it) }
            ?: throw IllegalArgumentException("User not assigned to a hall")

        val start = startDate ?: LocalDate.now().with(TemporalAdjusters.firstDayOfMonth())
        val end = endDate ?: LocalDate.now().with(TemporalAdjusters.lastDayOfMonth())

        // Get all students in the hall
        val students = userRepository.findByHallId(hallId.toString())

        val studentSummaries = students.map { student ->
            // Calculate meal consumption for the period - 1 meal unit = lunch + dinner
            var mealUnits = 0L
            var guestMeals = 0L
            
            val mealPreferences = mealPreferenceRepository.findByStudentAndDateBetween(
                student = student,
                start = start,
                end = end
            )
            
            mealPreferences.forEach { preference ->
                when (preference.mealStatus) {
                    com.example.holl_sazib.database.model.MealStatus.ON -> mealUnits++
                    com.example.holl_sazib.database.model.MealStatus.DOUBLE -> mealUnits += 2
                    else -> {}
                }
                guestMeals += preference.guestCount.toLong()
            }
            
            // Calculate total meals consumed (meal units + guest meals)
            val totalMeals = mealUnits + guestMeals
            
            // Get student's balance
            val balance = paymentRequestService.getBalance(student.id!!)
            
            // Get payment requests made by the student in this period
            val paymentRequests = paymentRequestRepository.findByFromStudentAndRequestDateBetween(
                student,
                start.atStartOfDay(),
                end.atTime(23, 59, 59)
            ).filter { it.status == com.example.holl_sazib.database.model.PaymentStatus.ACCEPTED }
            
            val totalPayments = paymentRequests.sumOf { it.amount.toDouble() }
            
            // Get fines applied to the student in this period
            val fines = fineTransactionRepository.findByStudentAndCreatedAtBetween(
                student,
                start.atStartOfDay(),
                end.atTime(23, 59, 59)
            )
            
            val totalFines = fines.sumOf { if (it.isRefund) -it.amount.toDouble() else it.amount.toDouble() }
            
            StudentSummaryDto(
                studentId = student.id.toString(),
                studentName = student.email.substringBefore("@"),
                email = student.email,
                mealUnits = mealUnits,
                guestMeals = guestMeals,
                totalMeals = totalMeals,
                balance = balance.toDouble(),
                totalPayments = totalPayments,
                totalFines = totalFines,
                paymentRequests = paymentRequests.size,
                finesCount = fines.size
            )
        }

        val summaryPeriod = SummaryPeriodDto(
            start = start,
            end = end
        )

        val totals = mapOf(
            "totalMealUnits" to studentSummaries.sumOf { it.mealUnits }.toDouble(),
            "totalGuestMeals" to studentSummaries.sumOf { it.guestMeals }.toDouble(),
            "totalMeals" to studentSummaries.sumOf { it.totalMeals }.toDouble(),
            "totalPayments" to studentSummaries.sumOf { it.totalPayments },
            "totalFines" to studentSummaries.sumOf { it.totalFines }
        )

        val response = StudentMealSummaryResponse(
            summaryPeriod = summaryPeriod,
            totalStudents = students.size,
            studentSummaries = studentSummaries,
            totals = totals
        )

        return ResponseEntity.ok(response)
    }

    /**
     * Directly appoint a student as meal manager for a hall
     * Only provost can perform this action
     */
    @PostMapping("/halls/{hallId}/meal-managers")
    @PreAuthorize("hasRole('PROVOST')")
    fun appointMealManager(
        @PathVariable hallId: String,
        @RequestBody request: AppointMealManagerRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealManagerAssignmentResponse> {
        
        val assignment = mealManagerAppointmentService.appointMealManager(
            studentId = UUID.fromString(request.studentId),
            hallId = UUID.fromString(hallId),
            assignedByUserId = user.id!!,
            termWorkingDays = request.termWorkingDays
        )

        return ResponseEntity.ok(assignment.toResponse())
    }
}

data class RegularExpenseRequest(
    val date: LocalDate? = null,
    val lunchCostPerPerson: BigDecimal? = null,
    val dinnerCostPerPerson: BigDecimal? = null
)