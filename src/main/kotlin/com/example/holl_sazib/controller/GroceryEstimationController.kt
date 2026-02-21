package com.example.holl_sazib.controller

import com.example.holl_sazib.dto.GroceryEstimateRequest
import com.example.holl_sazib.dto.GroceryEstimateResponse
import com.example.holl_sazib.service.GroceryEstimationService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.time.LocalDate

@RestController
@RequestMapping("/api/grocery")
class GroceryEstimationController(
    private val groceryEstimationService: GroceryEstimationService
) {

    @GetMapping("/estimate")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getEstimate(@Valid @ModelAttribute request: GroceryEstimateRequest): ResponseEntity<GroceryEstimateResponse> {
        val targetDate = request.date ?: LocalDate.now().plusDays(1)
        val result = groceryEstimationService.getEstimate(java.util.UUID.fromString(request.hallId), targetDate)
        return ResponseEntity.ok(result)
    }
}
