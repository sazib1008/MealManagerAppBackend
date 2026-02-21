package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.PaymentStatus
import com.example.holl_sazib.dto.CollectionSummaryResponse
import com.example.holl_sazib.dto.DailyExpenseResponse
import com.example.holl_sazib.dto.DailyMealCountResponse
import com.example.holl_sazib.dto.TopExpenseItemResponse
import com.example.holl_sazib.database.repository.BazarExpenseRepository
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.MealPreferenceRepository
import com.example.holl_sazib.database.repository.PaymentRequestRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

@Service
class AnalyticsService(
    private val hallRepository: HallRepository,
    private val bazarExpenseRepository: BazarExpenseRepository,
    private val mealPreferenceRepository: MealPreferenceRepository,
    private val paymentRequestRepository: PaymentRequestRepository,
    private val userRepository: UserRepository
) {

    @Transactional(readOnly = true)
    fun getMonthlyExpenseByDay(hallId: UUID, month: Int, year: Int): List<DailyExpenseResponse> {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val yearMonth = YearMonth.of(year, month)
        val start = yearMonth.atDay(1)
        val end = yearMonth.atEndOfMonth()
        val expenses = bazarExpenseRepository.findByHallAndDateBetween(hall, start, end)
        val byDay = expenses.groupBy { it.date }.mapValues { (_, list) -> list.map { it.cost }.reduce(BigDecimal::add) }
        return (1..yearMonth.lengthOfMonth()).map { day ->
            val date = yearMonth.atDay(day)
            DailyExpenseResponse(date, byDay[date] ?: BigDecimal.ZERO)
        }
    }

    @Transactional(readOnly = true)
    fun getMealTrends(hallId: UUID, month: Int, year: Int): List<DailyMealCountResponse> {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val studentIds = userRepository.findByHallId(hall.id!!.toString()).mapNotNull { it.id }
        val yearMonth = YearMonth.of(year, month)
        return (1..yearMonth.lengthOfMonth()).map { day ->
            val date = yearMonth.atDay(day)
            val count = if (studentIds.isEmpty()) 0L
            else mealPreferenceRepository.sumMealUnitsByStudentIdsAndDateBetween(studentIds, date, date)
            DailyMealCountResponse(date, count)
        }
    }

    @Transactional(readOnly = true)
    fun getCollectionSummary(hallId: UUID, month: Int, year: Int): CollectionSummaryResponse {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val yearMonth = YearMonth.of(year, month)
        val start = yearMonth.atDay(1).atStartOfDay()
        val end = yearMonth.atEndOfMonth().plusDays(1).atStartOfDay()
        val accepted = paymentRequestRepository.findByHallAndStatus(hall, PaymentStatus.ACCEPTED)
            .filter { it.responseDate != null && !it.responseDate!!.isBefore(start) && it.responseDate!!.isBefore(end) }
        val pending = paymentRequestRepository.findByHallAndStatus(hall, PaymentStatus.PENDING)
        val totalCollected = accepted.fold(BigDecimal.ZERO) { acc, pr -> acc.add(pr.amount) }
        val totalPending = pending.fold(BigDecimal.ZERO) { acc, pr -> acc.add(pr.amount) }
        return CollectionSummaryResponse(
            hallId = hallId.toString(),
            month = month,
            year = year,
            totalCollected = totalCollected,
            totalPending = totalPending,
            acceptedCount = accepted.size,
            pendingCount = pending.size
        )
    }

    @Transactional(readOnly = true)
    fun getTopExpenseItems(hallId: UUID, month: Int, year: Int, limit: Int = 10): List<TopExpenseItemResponse> {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val yearMonth = YearMonth.of(year, month)
        val start = yearMonth.atDay(1)
        val end = yearMonth.atEndOfMonth()
        val expenses = bazarExpenseRepository.findByHallAndDateBetween(hall, start, end)
        val byItem = expenses.groupBy { it.itemName }.mapValues { (_, list) -> list.map { it.cost }.reduce(BigDecimal::add) }
        return byItem.entries
            .sortedByDescending { it.value }
            .take(limit)
            .map { TopExpenseItemResponse(it.key, it.value) }
    }
}
