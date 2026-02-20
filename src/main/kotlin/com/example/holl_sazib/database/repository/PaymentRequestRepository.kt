package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.MealManagerTerm
import com.example.holl_sazib.database.model.PaymentRequest
import com.example.holl_sazib.database.model.PaymentStatus
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface PaymentRequestRepository : JpaRepository<PaymentRequest, UUID> {
    fun findByFromStudent(fromStudent: User): List<PaymentRequest>
    fun findByToManager(toManager: User): List<PaymentRequest>
    fun findByHallAndStatus(hall: Hall, status: PaymentStatus): List<PaymentRequest>
    fun findByManagerTerm(managerTerm: MealManagerTerm): List<PaymentRequest>
}
