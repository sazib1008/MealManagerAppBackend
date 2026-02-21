package com.example.holl_sazib.mapper

import com.example.holl_sazib.database.model.PaymentRequest
import com.example.holl_sazib.database.model.PaymentStatus
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.dto.CreatePaymentRequestDto
import com.example.holl_sazib.dto.PaymentRequestResponse
import com.example.holl_sazib.dto.RespondPaymentRequestDto
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.util.*

@Component
class PaymentRequestMapper {
    
    fun toEntity(dto: CreatePaymentRequestDto, fromStudent: User, toManager: User, hall: Hall): PaymentRequest {
        return PaymentRequest(
            fromStudent = fromStudent,
            toManager = toManager,
            hall = hall,
            amount = dto.amount!!,
            note = dto.note
        )
    }
    
    fun toResponse(entity: PaymentRequest): PaymentRequestResponse {
        return PaymentRequestResponse(
            id = entity.id!!.toString(),
            fromStudentId = entity.fromStudent.id!!.toString(),
            toManagerId = entity.toManager.id!!.toString(),
            hallId = entity.hall.id!!.toString(),
            amount = entity.amount,
            status = entity.status,
            requestDate = entity.requestDate,
            responseDate = entity.responseDate,
            note = entity.note
        )
    }
    
    fun toEntityForUpdate(dto: RespondPaymentRequestDto, entity: PaymentRequest): PaymentRequest {
        return entity.apply {
            status = if (dto.note != null && dto.note.contains("rejected", ignoreCase = true)) PaymentStatus.REJECTED else PaymentStatus.ACCEPTED
            responseDate = java.time.LocalDateTime.now()
            note = dto.note ?: entity.note
        }
    }
    
    fun toEntityWithIds(dto: CreatePaymentRequestDto, fromStudentId: UUID, toManagerId: UUID, hallId: UUID): PaymentRequest {
        // We'll fetch the actual entities separately
        throw UnsupportedOperationException("Use toEntity with actual entities instead")
    }
}