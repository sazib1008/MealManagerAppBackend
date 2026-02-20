package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.FineTransaction
import com.example.holl_sazib.database.model.MealManagerTerm
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface FineTransactionRepository : JpaRepository<FineTransaction, UUID> {
    fun findByStudent(student: User): List<FineTransaction>
    fun findByManagerTerm(managerTerm: MealManagerTerm): List<FineTransaction>
}
