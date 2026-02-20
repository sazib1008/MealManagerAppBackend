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
        @PathVariable hallId: UUID,
        @Valid @RequestBody request: CreatePaymentRequestDto,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PaymentRequestResponse> {
        val pr = paymentRequestService.create(
            fromStudentId = user.id!!,
            toManagerId = request.toManagerId!!,
            hallId = hallId,
            amount = request.amount!!,
            note = request.note
        )
        return ResponseEntity.status(201).body(pr.toResponse())
    }

    @GetMapping("/payment-requests/{id}")
    @PreAuthorize("isAuthenticated()")
    fun getById(@PathVariable id: UUID): ResponseEntity<PaymentRequestResponse> {
        val pr = paymentRequestService.findById(id)
        return ResponseEntity.ok(pr.toResponse())
    }

    @PostMapping("/payment-requests/{id}/accept")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun accept(
        @PathVariable id: UUID,
        @RequestBody(required = false) body: RespondPaymentRequestDto?,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PaymentRequestResponse> {
        val pr = paymentRequestService.accept(id, user.id!!, body?.note)
        return ResponseEntity.ok(pr.toResponse())
    }

    @PostMapping("/payment-requests/{id}/reject")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun reject(
        @PathVariable id: UUID,
        @RequestBody(required = false) body: RespondPaymentRequestDto?,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PaymentRequestResponse> {
        val pr = paymentRequestService.reject(id, user.id!!, body?.note)
        return ResponseEntity.ok(pr.toResponse())
    }

    @GetMapping("/me/balance")
    @PreAuthorize("isAuthenticated()")
    fun getMyBalance(@AuthenticationPrincipal user: User): ResponseEntity<BalanceResponse> {
        val balance = paymentRequestService.getBalance(user.id!!)
        return ResponseEntity.ok(BalanceResponse(balance))
    }

    /**
     * Get all payment requests handled by a specific manager term.
     * Useful for managers to see their transaction history during their term.
     */
    @GetMapping("/manager-terms/{managerTermId}/payment-requests")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getPaymentRequestsByManagerTerm(@PathVariable managerTermId: UUID): ResponseEntity<List<PaymentRequestResponse>> {
        val requests = paymentRequestService.findByManagerTerm(managerTermId).map { it.toResponse() }
        return ResponseEntity.ok(requests)
    }
}
