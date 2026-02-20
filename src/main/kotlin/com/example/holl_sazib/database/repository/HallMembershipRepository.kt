package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.HallMembership
import com.example.holl_sazib.database.model.MembershipStatus
import com.example.holl_sazib.database.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface HallMembershipRepository : JpaRepository<HallMembership, UUID> {
    fun findByHallAndStudent(hall: Hall, student: User): HallMembership?
    fun findByStudent(student: User): List<HallMembership>
    fun findByHallAndStatus(hall: Hall, status: MembershipStatus): List<HallMembership>
    fun findByStudentAndStatus(student: User, status: MembershipStatus): HallMembership?
    fun existsByHallAndStudent(hall: Hall, student: User): Boolean
}
