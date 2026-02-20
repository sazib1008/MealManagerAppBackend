package com.example.holl_sazib.database.repository


import com.example.holl_sazib.database.model.StaffProfile
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*



@Repository
interface StaffProfileRepository : JpaRepository<StaffProfile, UUID> {
    fun findByUserId(userId: UUID): StaffProfile?
}