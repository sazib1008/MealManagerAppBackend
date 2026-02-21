package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.FineTransaction
import com.example.holl_sazib.database.model.MealManagerTerm
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.UUID

@Repository
interface FineTransactionRepository : JpaRepository<FineTransaction, UUID> {
    fun findByStudent(student: User): List<FineTransaction>
    fun findByManagerTerm(managerTerm: MealManagerTerm): List<FineTransaction>
    fun findByStudentAndCreatedAtBetween(student: User, startDate: LocalDateTime, endDate: LocalDateTime): List<FineTransaction>
    
    @Query("SELECT f FROM FineTransaction f JOIN FETCH f.student JOIN FETCH f.appliedBy LEFT JOIN FETCH f.managerTerm WHERE f.managerTerm.id = :managerTermId")
    fun findByManagerTermId(@Param("managerTermId") managerTermId: UUID): List<FineTransaction>
}