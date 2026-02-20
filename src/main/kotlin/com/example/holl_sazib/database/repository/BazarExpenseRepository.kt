package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.BazarExpense
import com.example.holl_sazib.database.model.Hall
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.UUID

@Repository
interface BazarExpenseRepository : JpaRepository<BazarExpense, UUID> {
    fun findByHallAndDate(hall: Hall, date: LocalDate): List<BazarExpense>
    fun findByHallAndDateBetween(hall: Hall, start: LocalDate, end: LocalDate): List<BazarExpense>
}
