package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.DiningLock
import com.example.holl_sazib.database.model.DiningStatus
import com.example.holl_sazib.database.model.Hall
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.UUID

@Repository
interface DiningLockRepository : JpaRepository<DiningLock, UUID> {
    fun findByHallAndLockDate(hall: Hall, lockDate: LocalDate): DiningLock?
    fun findByHallAndLockDateAndStatus(hall: Hall, lockDate: LocalDate, status: DiningStatus): DiningLock?
}
