package com.example.holl_sazib.controller

import com.example.holl_sazib.dto.SetMealRequest
import com.example.holl_sazib.dto.ToggleMealRequest
import com.example.holl_sazib.dto.MealPreferenceDto
import com.example.holl_sazib.dto.toDto
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.service.MealPreferenceService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.time.LocalDate

@RestController
@RequestMapping("/api/me")
class MealPreferenceController(
    private val mealPreferenceService: MealPreferenceService
) {

    @PostMapping("/meal-preferences/toggle")
    fun toggleMeal(
        @RequestBody request: ToggleMealRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealPreferenceDto> {
        val preference = mealPreferenceService.toggleMeal(user, request.date)
        return ResponseEntity.ok(preference.toDto())
    }

    @PutMapping("/meal-preferences")
    fun setMeal(
        @Valid @RequestBody request: SetMealRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealPreferenceDto> {
        val preference = mealPreferenceService.setMeal(user, request.date!!, request.mealStatus)
        return ResponseEntity.ok(preference.toDto())
    }

    @GetMapping("/meal-preferences")
    fun getPreferences(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) start: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) end: LocalDate,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<List<MealPreferenceDto>> {
        val list = mealPreferenceService.getPreferences(user.id!!, start, end)
        return ResponseEntity.ok(list.map { it.toDto() })
    }

    @GetMapping("/meal-preferences/{date}")
    fun getPreference(
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealPreferenceDto> {
        val preference = mealPreferenceService.getPreference(user.id!!, date)
        return preference?.let { ResponseEntity.ok(it.toDto()) }
            ?: ResponseEntity.notFound().build()
    }
}
