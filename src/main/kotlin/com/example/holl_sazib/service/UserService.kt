package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.UserRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class UserService(
    private val userRepository: UserRepository
) {

    fun findById(id: UUID): User {
        return userRepository.findById(id)
            .orElseThrow { RuntimeException("User not found with id: $id") }
    }

    fun findAll(): List<User> {
        return userRepository.findAll()
    }

    fun findByHallId(hallId: UUID): List<User> {
        return userRepository.findByHallId(hallId.toString())
    }

    fun findByRole(role: String): List<User> {
        return userRepository.findAll().filter { user -> 
            user.roles.any { it.name == role }
        }
    }

    fun existsByEmail(email: String): Boolean {
        return userRepository.findByEmail(email) != null
    }

    fun save(user: User): User {
        return userRepository.save(user)
    }
}