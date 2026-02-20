package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.dto.CreateHallRequest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.util.*

@ExtendWith(MockitoExtension::class)
class HallServiceTest {

    @Mock
    private lateinit var hallRepository: HallRepository

    @InjectMocks
    private lateinit var hallService: HallService

    @Test
    fun `createHall should save and return hall when unique username is unique`() {
        val request = CreateHallRequest(
            name = "Test Hall",
            uniqueUsername = "testhall",
            maxCapacity = 200
        )
        val authority = User(id = UUID.randomUUID(), email = "provost@example.com")
        
        `when`(hallRepository.findByUniqueUsername(request.uniqueUsername)).thenReturn(null)
        `when`(hallRepository.save(any(Hall::class.java))).thenAnswer { it.arguments[0] }

        val createdHall = hallService.createHall(request, authority)

        assertEquals(request.name, createdHall.name)
        assertEquals(request.uniqueUsername, createdHall.uniqueUsername)
        assertEquals(authority, createdHall.authority)
        verify(hallRepository).save(any(Hall::class.java))
    }

    @Test
    fun `createHall should throw exception when unique username already exists`() {
        val request = CreateHallRequest(
            name = "Test Hall",
            uniqueUsername = "existinghall",
            maxCapacity = 200
        )
        val authority = User(id = UUID.randomUUID(), email = "provost@example.com")

        `when`(hallRepository.findByUniqueUsername(request.uniqueUsername)).thenReturn(Hall())

        assertThrows(IllegalArgumentException::class.java) {
            hallService.createHall(request, authority)
        }
        verify(hallRepository, never()).save(any(Hall::class.java))
    }
}
