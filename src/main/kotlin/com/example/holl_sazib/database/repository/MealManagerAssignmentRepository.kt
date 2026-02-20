package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.MealManagerAssignment
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface MealManagerAssignmentRepository : JpaRepository<MealManagerAssignment, UUID> {
    fun findByStudent(student: User): List<MealManagerAssignment>
    fun findByHall(hall: Hall): List<MealManagerAssignment>
    fun findByStudentAndHall(student: User, hall: Hall): MealManagerAssignment?
}
