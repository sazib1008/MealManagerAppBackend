package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.Role
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.CreateHallRequest
import com.example.holl_sazib.service.HallService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.mockito.ArgumentMatchers.any
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.*

@SpringBootTest
@AutoConfigureMockMvc
class HallControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var hallService: HallService

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Test
    fun `createHall should return 201 when user is PROVOST`() {
        val request = CreateHallRequest(
            name = "Test Hall",
            uniqueUsername = "testhall",
            maxCapacity = 200
        )
        val user = User(
            id = UUID.randomUUID(), 
            email = "provost@example.com", 
            roles = mutableSetOf(Role.PROVOST)
        ).apply {
            createdAt = java.time.LocalDateTime.now()
            updatedAt = java.time.LocalDateTime.now()
        }
        val hall = Hall(
            id = UUID.randomUUID(),
            name = request.name,
            uniqueUsername = request.uniqueUsername,
            authority = user,
            campusName = request.campusName,
            description = request.description,
            address = request.address,
            contactEmail = request.contactEmail,
            contactPhone = request.contactPhone,
            maxCapacity = request.maxCapacity
        ).apply {
            createdAt = java.time.LocalDateTime.now()
        }

        // Mock Security Context
        val auth = UsernamePasswordAuthenticationToken(user, null, user.authorities)
        SecurityContextHolder.getContext().authentication = auth

        `when`(hallService.createHall(request, user)).thenReturn(hall)

        mockMvc.perform(post("/api/halls")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated)
            
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `createHall should return 403 when user is STUDENT`() {
        val request = CreateHallRequest(
            name = "Test Hall",
            uniqueUsername = "testhall",
            maxCapacity = 200
        )
        val user = User(
            id = UUID.randomUUID(), 
            email = "student@example.com", 
            roles = mutableSetOf(Role.STUDENT)
        )

        // Mock Security Context
        val auth = UsernamePasswordAuthenticationToken(user, null, user.authorities)
        SecurityContextHolder.getContext().authentication = auth

        mockMvc.perform(post("/api/halls")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isForbidden)
            
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `createHall should return 302 when user is unauthenticated`() {
        val request = CreateHallRequest(
            name = "Test Hall",
            uniqueUsername = "testhall",
            maxCapacity = 200
        )

        SecurityContextHolder.clearContext()

        mockMvc.perform(post("/api/halls")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().is3xxRedirection)
    }
}
