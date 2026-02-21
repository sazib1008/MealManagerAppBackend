package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.MealManagerRequest
import com.example.holl_sazib.database.model.MealManagerRequestStatus
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface MealManagerRequestRepository : JpaRepository<MealManagerRequest, UUID> {
    fun findByStudent(student: User): List<MealManagerRequest>
    fun findByHallAndStatus(hall: Hall, status: MealManagerRequestStatus): List<MealManagerRequest>
    fun findByStudentAndHallAndStatus(student: User, hall: Hall, status: MealManagerRequestStatus): MealManagerRequest?
    
    @Query("SELECT m FROM MealManagerRequest m JOIN FETCH m.student JOIN FETCH m.hall WHERE m.hall.id = :hallId AND (:status IS NULL OR m.status = :status)")
    fun findByHallIdAndStatus(
        @Param("hallId") hallId: UUID,
        @Param("status") status: MealManagerRequestStatus?
    ): List<MealManagerRequest>
    
    @Query("SELECT m FROM MealManagerRequest m JOIN FETCH m.student JOIN FETCH m.hall WHERE m.student.id = :studentId")
    fun findByStudentId(@Param("studentId") studentId: UUID): List<MealManagerRequest>
    
    @Query("SELECT m FROM MealManagerRequest m JOIN FETCH m.student JOIN FETCH m.hall WHERE m.id = :requestId AND m.hall.id = :hallId")
    fun findByIdAndHallId(@Param("requestId") requestId: UUID, @Param("hallId") hallId: UUID): MealManagerRequest?
    
    @Query("SELECT m FROM MealManagerRequest m JOIN FETCH m.student JOIN FETCH m.hall WHERE m.id = :requestId")
    fun findByIdWithAssociations(@Param("requestId") requestId: UUID): MealManagerRequest?
}