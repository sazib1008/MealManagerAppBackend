package com.example.holl_sazib.scheduler

import com.example.holl_sazib.service.DiningLockService
import com.example.holl_sazib.database.repository.HallRepository
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class DiningAutoLockScheduler(
    private val diningLockService: DiningLockService,
    private val hallRepository: HallRepository
) {

    @Scheduled(cron = "0 0 22 * * *") // Every day at 10:00 PM
    fun autoLockTomorrowDining() {
        val tomorrow = LocalDate.now().plusDays(1)
        hallRepository.findAll().forEach { hall ->
            hall.authority?.id?.let { authorityId ->
                diningLockService.lock(hall.id!!, tomorrow, authorityId, "Auto-locked at 10 PM")
            }
        }
    }
}
