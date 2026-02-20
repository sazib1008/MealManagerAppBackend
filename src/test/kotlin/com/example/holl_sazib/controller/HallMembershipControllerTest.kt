package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.*
import com.example.holl_sazib.service.HallMembershipService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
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
class HallMembershipControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockBean
    lateinit var hallMembershipService: HallMembershipService

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Test
    fun `applyForMembership should return 201 when user is STUDENT`() {
        val hallId = UUID.randomUUID()
        val user = User(
            id = UUID.randomUUID(), 
            email = "student@example.com", 
            roles = mutableSetOf(Role.STUDENT)
        ).apply {
            createdAt = java.time.LocalDateTime.now()
            updatedAt = java.time.LocalDateTime.now()
        }
        
        val hall = Hall(id = hallId, name = "Test Hall").apply {
            createdAt = java.time.LocalDateTime.now()
        }
        val membership = HallMembership(
            id = UUID.randomUUID(),
            hall = hall, 
            student = user, 
            status = MembershipStatus.PENDING
        )

        // Mock Security Context
        val auth = UsernamePasswordAuthenticationToken(user, null, user.authorities)
        SecurityContextHolder.getContext().authentication = auth

        `when`(hallMembershipService.applyForMembership(hallId, user.id!!)).thenReturn(membership)

        mockMvc.perform(post("/api/halls/$hallId/memberships/apply")
            .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated)
            
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `applyForMembership should return 403 when user is PROVOST`() {
        val hallId = UUID.randomUUID()
        val user = User(
            id = UUID.randomUUID(), 
            email = "provost@example.com", 
            roles = mutableSetOf(Role.PROVOST)
        ).apply {
            createdAt = java.time.LocalDateTime.now()
            updatedAt = java.time.LocalDateTime.now()
        }

        // Mock Security Context
        val auth = UsernamePasswordAuthenticationToken(user, null, user.authorities)
        SecurityContextHolder.getContext().authentication = auth

        mockMvc.perform(post("/api/halls/$hallId/memberships/apply")
            .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isForbidden)
            
        SecurityContextHolder.clearContext()
    }
}
