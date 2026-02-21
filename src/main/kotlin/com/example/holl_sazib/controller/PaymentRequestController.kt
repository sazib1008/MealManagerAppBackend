package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.CreatePaymentRequestDto
import com.example.holl_sazib.dto.PaymentRequestResponse
import com.example.holl_sazib.dto.RespondPaymentRequestDto
import com.example.holl_sazib.dto.BalanceResponse
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.PaymentRequestService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.math.BigDecimal
import java.util.UUID

@RestController
@RequestMapping("/api")
class PaymentRequestController(
    private val paymentRequestService: PaymentRequestService
) {

    @PostMapping("/halls/{hallId}/payment-requests")
    @PreAuthorize("hasRole('STUDENT')")
    fun create(
        @PathVariable hallId: String,
        @Valid @RequestBody request: CreatePaymentRequestDto,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PaymentRequestResponse> {
        val pr = paymentRequestService.create(
            fromStudentId = user.id!!,
            toManagerId = request.toManagerId?.let { UUID.fromString(it) },
            hallId = UUID.fromString(hallId),
            amount = request.amount!!,
            note = request.note
        )
        return ResponseEntity.status(201).body(pr.toResponse())
    }

    @GetMapping("/payment-requests/{id}")
    @PreAuthorize("isAuthenticated()")
    fun getById(@PathVariable id: String): ResponseEntity<PaymentRequestResponse> {
        val pr = paymentRequestService.findById(UUID.fromString(id))
        return ResponseEntity.ok(pr.toResponse())
    }

    @PostMapping("/payment-requests/{id}/accept")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun accept(
        @PathVariable id: String,
        @RequestBody(required = false) body: RespondPaymentRequestDto?,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PaymentRequestResponse> {
        val pr = paymentRequestService.accept(UUID.fromString(id), user.id!!, body?.note)
        return ResponseEntity.ok(pr.toResponse())
    }

    @PostMapping("/payment-requests/{id}/reject")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun reject(
        @PathVariable id: String,
        @RequestBody(required = false) body: RespondPaymentRequestDto?,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PaymentRequestResponse> {
        val pr = paymentRequestService.reject(UUID.fromString(id), user.id!!, body?.note)
        return ResponseEntity.ok(pr.toResponse())
    }

    @GetMapping("/me/balance")
    @PreAuthorize("isAuthenticated()")
    fun getMyBalance(@AuthenticationPrincipal user: User): ResponseEntity<BalanceResponse> {
        val balance = paymentRequestService.getBalance(user.id!!)
        return ResponseEntity.ok(BalanceResponse(balance))
    }

    @GetMapping("/payment-requests/active-manager")
    @PreAuthorize("hasRole('MEAL_MANAGER')")
    fun getActiveManagerPaymentRequests(@AuthenticationPrincipal user: User): ResponseEntity<List<PaymentRequestResponse>> {
        val requests = paymentRequestService.findActiveManagerRequests(user.id!!)
            .map { it.toResponse() }
        return ResponseEntity.ok(requests)
    }

    /**
     * Get all payment requests handled by a specific manager term.
     * Useful for managers to see their transaction history during their term.
     */
    @GetMapping("/manager-terms/{managerTermId}/payment-requests")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getPaymentRequestsByManagerTerm(@PathVariable managerTermId: String): ResponseEntity<List<PaymentRequestResponse>> {
        val requests = paymentRequestService.findByManagerTerm(UUID.fromString(managerTermId)).map { it.toResponse() }
        return ResponseEntity.ok(requests)
    }
}
