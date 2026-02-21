package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Hall
import java.time.LocalDateTime
import java.util.UUID

data class HallResponse(
    val id: String,
    val name: String,
    val uniqueUsername: String,
    val campusName: String?,
    val description: String?,
    val address: String?,
    val contactEmail: String?,
    val contactPhone: String?,
    val maxCapacity: Int,
    val currentStudents: Int,
    val isActive: Boolean,
    val authorityId: String?,
    val createdAt: LocalDateTime
)

fun Hall.toResponse() = HallResponse(
    id = this.id!!.toString(), 
    name = this.name, 
    uniqueUsername = this.uniqueUsername, 
    campusName = this.campusName, 
    description = this.description, 
    address = this.address, 
    contactEmail = this.contactEmail, 
    contactPhone = this.contactPhone, 
    maxCapacity = this.maxCapacity, 
    currentStudents = this.currentStudents, 
    isActive = this.isActive, 
    authorityId = this.authority?.id?.toString(), 
    createdAt = this.createdAt
)

