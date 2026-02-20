package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.dto.CreateHallRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class HallService(
    private val hallRepository: HallRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun createHall(request: CreateHallRequest, authority: User): Hall {
        // Check if provost has already created a hall
        if (authority.hasCreatedHall()) {
            throw IllegalArgumentException("Provost has already created a hall. Each provost can only create one hall.")
        }
        
        if (hallRepository.findByUniqueUsername(request.uniqueUsername) != null) {
            throw IllegalArgumentException("Hall with username ${request.uniqueUsername} already exists")
        }

        val hall = Hall(
            name = request.name,
            uniqueUsername = request.uniqueUsername,
            campusName = request.campusName,
            description = request.description,
            authority = authority,
            address = request.address,
            contactEmail = request.contactEmail,
            contactPhone = request.contactPhone,
            maxCapacity = request.maxCapacity
        )

        val savedHall = hallRepository.save(hall)
        
        // Update the provost's hallId to the hall they just created
        authority.hallId = savedHall.id.toString()
        userRepository.save(authority)
        
        return savedHall
    }

    @Transactional(readOnly = true)
    fun searchHallByUsername(username: String): Hall? {
        return hallRepository.findByUniqueUsername(username)
    }

    @Transactional(readOnly = true)
    fun getAllHalls(): List<Hall> {
        return hallRepository.findByIsActiveTrue()
    }

    @Transactional(readOnly = true)
    fun isUsernameAvailable(username: String): Boolean {
        return hallRepository.findByUniqueUsername(username) == null
    }

    @Transactional
    fun createHallWithValidation(request: CreateHallRequest, authority: User): Hall {
        // Check if provost has already created a hall
        if (authority.hasCreatedHall()) {
            throw IllegalArgumentException("Provost has already created a hall. Each provost can only create one hall.")
        }
        
        // Check availability within the same transaction to prevent race conditions
        if (!isUsernameAvailable(request.uniqueUsername)) {
            throw IllegalArgumentException("Hall with username ${request.uniqueUsername} already exists")
        }

        val hall = Hall(
            name = request.name,
            uniqueUsername = request.uniqueUsername,
            campusName = request.campusName,
            description = request.description,
            authority = authority,
            address = request.address,
            contactEmail = request.contactEmail,
            contactPhone = request.contactPhone,
            maxCapacity = request.maxCapacity
        )

        val savedHall = hallRepository.save(hall)
        
        // Update the provost's hallId to the hall they just created
        authority.hallId = savedHall.id.toString()
        userRepository.save(authority)
        
        return savedHall
    }
    
    @Transactional(readOnly = true)
    fun hasProvostCreatedHall(provost: User): Boolean {
        return provost.hallId != null
    }
    
    @Transactional(readOnly = true)
    fun getHallCreatedByProvost(provost: User): Hall? {
        return if (provost.hallId != null) {
            hallRepository.findById(UUID.fromString(provost.hallId)).orElse(null)
        } else {
            null
        }
    }
}