package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.FineTransactionResponse
import com.example.holl_sazib.dto.IssueRefundRequest
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.FineTransactionService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.util.UUID

@RestController
@RequestMapping("/api")
class FineTransactionController(
    private val fineTransactionService: FineTransactionService
) {

    @PostMapping("/students/{studentId}/refund")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun issueRefund(
        @PathVariable studentId: String,
        @Valid @RequestBody request: IssueRefundRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<FineTransactionResponse> {
        val fine = fineTransactionService.issueRefund(UUID.fromString(studentId), request.amount, user.id!!, request.reason)
        return ResponseEntity.ok(fine.toResponse())
    }

    @GetMapping("/me/fines")
    @PreAuthorize("isAuthenticated()")
    fun getMyFines(@AuthenticationPrincipal user: User): ResponseEntity<List<FineTransactionResponse>> {
        val list = fineTransactionService.findByStudent(user.id!!).map { it.toResponse() }
        return ResponseEntity.ok(list)
    }

    /**
     * Get all fine transactions issued during a specific manager term.
     * Useful for managers to see their transaction history during their term.
     */
    @GetMapping("/manager-terms/{managerTermId}/fine-transactions")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getFineTransactionsByManagerTerm(@PathVariable managerTermId: String): ResponseEntity<List<FineTransactionResponse>> {
        val transactions = fineTransactionService.findByManagerTerm(UUID.fromString(managerTermId)).map { it.toResponse() }
        return ResponseEntity.ok(transactions)
    }
}
