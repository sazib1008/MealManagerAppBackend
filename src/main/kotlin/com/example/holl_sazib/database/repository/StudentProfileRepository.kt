package com.example.holl_sazib.database.repository


import com.example.holl_sazib.database.model.StudentProfile
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface StudentProfileRepository : JpaRepository<StudentProfile, UUID> {
    fun findByUserId(userId: UUID): StudentProfile?
}

