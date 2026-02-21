package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.MealManagerTerm
import com.example.holl_sazib.database.model.PaymentRequest
import com.example.holl_sazib.database.model.PaymentStatus
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.UUID

@Repository
interface PaymentRequestRepository : JpaRepository<PaymentRequest, UUID> {
    fun findByFromStudent(fromStudent: User): List<PaymentRequest>
    fun findByToManager(toManager: User): List<PaymentRequest>
    fun findByHallAndStatus(hall: Hall, status: PaymentStatus): List<PaymentRequest>
    fun findByManagerTerm(managerTerm: MealManagerTerm): List<PaymentRequest>
    fun findByFromStudentAndRequestDateBetween(fromStudent: User, startDate: LocalDateTime, endDate: LocalDateTime): List<PaymentRequest>
    
    @Query("SELECT p FROM PaymentRequest p JOIN FETCH p.fromStudent JOIN FETCH p.toManager JOIN FETCH p.hall LEFT JOIN FETCH p.managerTerm WHERE p.managerTerm.id = :managerTermId")
    fun findByManagerTermId(@Param("managerTermId") managerTermId: UUID): List<PaymentRequest>
}