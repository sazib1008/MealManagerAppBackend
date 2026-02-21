package com.example.holl_sazib.controller

import com.example.holl_sazib.dto.*
import com.example.holl_sazib.service.AnalyticsService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid

@RestController
@RequestMapping("/api/analytics")
class AnalyticsController(
    private val analyticsService: AnalyticsService
) {

    @GetMapping("/monthly-expense")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getMonthlyExpense(@Valid @ModelAttribute request: MonthlyExpenseRequest): ResponseEntity<List<DailyExpenseResponse>> {
        val list = analyticsService.getMonthlyExpenseByDay(java.util.UUID.fromString(request.hallId), request.month, request.year)
        return ResponseEntity.ok(list)
    }

    @GetMapping("/meal-trends")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getMealTrends(@Valid @ModelAttribute request: MealTrendsRequest): ResponseEntity<List<DailyMealCountResponse>> {
        val list = analyticsService.getMealTrends(java.util.UUID.fromString(request.hallId), request.month, request.year)
        return ResponseEntity.ok(list)
    }

    @GetMapping("/collection-summary")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getCollectionSummary(@Valid @ModelAttribute request: CollectionSummaryRequest): ResponseEntity<CollectionSummaryResponse> {
        val summary = analyticsService.getCollectionSummary(java.util.UUID.fromString(request.hallId), request.month, request.year)
        return ResponseEntity.ok(summary)
    }

    @GetMapping("/top-expense-items")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getTopExpenseItems(@Valid @ModelAttribute request: TopExpenseItemsRequest): ResponseEntity<List<TopExpenseItemResponse>> {
        val list = analyticsService.getTopExpenseItems(java.util.UUID.fromString(request.hallId), request.month, request.year, request.limit)
        return ResponseEntity.ok(list)
    }
}
