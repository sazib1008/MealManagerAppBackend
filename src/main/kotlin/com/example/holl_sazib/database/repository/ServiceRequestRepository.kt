package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.ServiceRequest
import com.example.holl_sazib.database.model.ServiceRequestStatus
import com.example.holl_sazib.database.model.ServiceRequestType
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface ServiceRequestRepository : JpaRepository<ServiceRequest, UUID> {
    fun findByRequestedBy(student: User): List<ServiceRequest>
    fun findByHall(hall: Hall): List<ServiceRequest>
    fun findByHallAndType(hall: Hall, type: ServiceRequestType): List<ServiceRequest>
    fun findByHallAndStatus(hall: Hall, status: ServiceRequestStatus): List<ServiceRequest>
}
