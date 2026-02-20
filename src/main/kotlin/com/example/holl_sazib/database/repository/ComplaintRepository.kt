package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Complaint
import com.example.holl_sazib.database.model.ComplaintStatus
import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface ComplaintRepository : JpaRepository<Complaint, UUID> {
    fun findByReportedBy(reportedBy: User): List<Complaint>
    fun findByHall(hall: Hall): List<Complaint>
    fun findByHallAndStatus(hall: Hall, status: ComplaintStatus): List<Complaint>
}
