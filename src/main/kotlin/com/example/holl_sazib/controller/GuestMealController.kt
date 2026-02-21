package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.GuestMealRequest
import com.example.holl_sazib.dto.MealAttendanceResponse
import com.example.holl_sazib.dto.ScanAttendanceRequest
import com.example.holl_sazib.dto.MealPreferenceDto
import com.example.holl_sazib.dto.toDto
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.MealAttendanceService
import com.example.holl_sazib.service.MealPreferenceService
import com.example.holl_sazib.service.QrCodeService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.time.LocalDate

@RestController
@RequestMapping("/api/meals")
class GuestMealController(
    private val mealPreferenceService: MealPreferenceService,
    private val qrCodeService: QrCodeService,
    private val mealAttendanceService: MealAttendanceService
) {

    @PostMapping("/guest")
    fun setGuestMeal(
        @Valid @RequestBody request: GuestMealRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<MealPreferenceDto> {
        val studentId = if (request.studentId != null) java.util.UUID.fromString(request.studentId) else user.id!!
        val preference = mealPreferenceService.setGuestMeal(studentId, request.date!!, request.guestCount)
        return ResponseEntity.ok(preference.toDto())
    }

    @GetMapping("/qr")
    fun getMealQr(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) date: LocalDate,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<ByteArray> {
        val png = qrCodeService.generateMealQrCode(user.id!!, date)
        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_PNG)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=meal-qr-${date}.png")
            .body(png)
    }

    @PostMapping("/attendance/scan")
    fun scanAttendance(@Valid @RequestBody request: ScanAttendanceRequest): ResponseEntity<MealAttendanceResponse> {
        val payload = qrCodeService.validateQrToken(request.token)
        val attendance = mealAttendanceService.markAttendance(payload.studentId, payload.date, null)
        return ResponseEntity.ok(attendance.toResponse())
    }
}
