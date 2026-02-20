package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface HallRepository : JpaRepository<Hall, UUID> {
    fun findByUniqueUsername(uniqueUsername: String): Hall?
    fun findByIsActiveTrue(): List<Hall>
}
