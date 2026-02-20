package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.MealManagerRequest
import com.example.holl_sazib.database.model.MealManagerRequestStatus
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface MealManagerRequestRepository : JpaRepository<MealManagerRequest, UUID> {
    fun findByStudent(student: User): List<MealManagerRequest>
    fun findByHallAndStatus(hall: Hall, status: MealManagerRequestStatus): List<MealManagerRequest>
    fun findByStudentAndHallAndStatus(student: User, hall: Hall, status: MealManagerRequestStatus): MealManagerRequest?
}

