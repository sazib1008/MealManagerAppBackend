package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.*
import com.example.holl_sazib.service.BazarExpenseService
import com.example.holl_sazib.mapper.BazarExpenseMapper
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.util.UUID

@RestController
@RequestMapping("/api/halls/{hallId}")
class BazarExpenseController(
    private val bazarExpenseService: BazarExpenseService,
    private val bazarExpenseMapper: BazarExpenseMapper
) {

    @PostMapping("/bazar-expenses")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun addExpense(
        @PathVariable hallId: String,
        @Valid @RequestBody request: BazarExpenseRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<BazarExpenseResponse> {
        val expense = bazarExpenseService.addExpense(
            hallId = UUID.fromString(hallId),
            date = request.date!!,
            itemName = request.itemName!!,
            cost = request.cost!!,
            addedBy = user,
            details = request.details,
            quantity = request.quantity,
            unit = request.unit
        )
        return ResponseEntity.ok(bazarExpenseMapper.toResponse(expense))
    }

    @GetMapping("/bazar-expenses")
    @PreAuthorize("isAuthenticated()")
    fun getExpenses(
        @PathVariable hallId: String,
        @Valid @ModelAttribute request: GetExpensesRequest
    ): ResponseEntity<List<BazarExpenseResponse>> {
        val expenses = bazarExpenseService.getExpensesByHallAndDateRange(UUID.fromString(hallId), request.start, request.end).map { bazarExpenseMapper.toResponse(it) }
        return ResponseEntity.ok(expenses)
    }

    @GetMapping("/live-meal-rate")
    @PreAuthorize("isAuthenticated()")
    fun getLiveMealRate(
        @PathVariable hallId: String,
        @Valid @ModelAttribute request: GetLiveMealRateRequest
    ): ResponseEntity<LiveMealRateResponse> {
        val result = bazarExpenseService.getLiveMealRate(UUID.fromString(hallId), request.start, request.end)
        return ResponseEntity.ok(result)
    }
}
