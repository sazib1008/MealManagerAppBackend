package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.Notice
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface NoticeRepository : JpaRepository<Notice, UUID> {
    fun findByHallOrderByIsPinnedDescCreatedAtDesc(hall: Hall): List<Notice>
    fun findByHallAndIsPinnedTrueOrderByCreatedAtDesc(hall: Hall): List<Notice>
}
