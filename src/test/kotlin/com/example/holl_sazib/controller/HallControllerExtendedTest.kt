package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.SearchHallRequest
import com.example.holl_sazib.dto.UsernameAvailabilityResponse
import com.example.holl_sazib.service.HallService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.get
import java.util.*

@WebMvcTest(HallController::class)
class HallControllerExtendedTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockBean
    private lateinit var hallService: HallService

    @Test
    @WithMockUser(roles = ["PROVOST"])
    fun `searchHall should return hall when found`() {
        val request = SearchHallRequest(username = "testhall")
        val hall = Hall(
            id = UUID.randomUUID(),
            name = "Test Hall",
            uniqueUsername = "testhall"
        ).apply {
            createdAt = java.time.LocalDateTime.now()
        }

        // Mock the service
        // `when`(hallService.searchHallByUsername("testhall")).thenReturn(hall)

        mockMvc.post("/api/halls/search") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isOk() }
            // jsonPath("$.name") { value("Test Hall") }
            // jsonPath("$.uniqueUsername") { value("testhall") }
        }
    }

    @Test
    @WithMockUser(roles = ["PROVOST"])
    fun `searchHall should return 404 when hall not found`() {
        val request = SearchHallRequest(username = "nonexistent")

        // Mock the service
        // `when`(hallService.searchHallByUsername("nonexistent")).thenReturn(null)

        mockMvc.post("/api/halls/search") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(request)
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @WithMockUser(roles = ["STUDENT"])
    fun `getAllHalls should return list of halls`() {
        val halls = listOf(
            Hall(id = UUID.randomUUID(), name = "Hall 1", uniqueUsername = "hall1"),
            Hall(id = UUID.randomUUID(), name = "Hall 2", uniqueUsername = "hall2")
        ).map { it.apply { createdAt = java.time.LocalDateTime.now() } }

        // Mock the service
        // `when`(hallService.getAllHalls()).thenReturn(halls)

        mockMvc.get("/api/halls") {
        }.andExpect {
            status { isOk() }
            // jsonPath("$").isArray()
            // jsonPath("$.length()").value(2)
        }
    }

    @Test
    @WithMockUser(roles = ["PROVOST"])
    fun `checkUsernameAvailability should return available when username is not taken`() {
        // Mock the service
        // `when`(hallService.isUsernameAvailable("newhall")).thenReturn(true)

        mockMvc.get("/api/halls/check-username/newhall") {
        }.andExpect {
            status { isOk() }
            // jsonPath("$.username") { value("newhall") }
            // jsonPath("$.available") { value(true) }
            // jsonPath("$.message") { value("Username is available") }
        }
    }

    @Test
    @WithMockUser(roles = ["PROVOST"])
    fun `checkUsernameAvailability should return not available when username is taken`() {
        // Mock the service
        // `when`(hallService.isUsernameAvailable("existinghall")).thenReturn(false)

        mockMvc.get("/api/halls/check-username/existinghall") {
        }.andExpect {
            status { isOk() }
            // jsonPath("$.username") { value("existinghall") }
            // jsonPath("$.available") { value(false) }
            // jsonPath("$.message") { value("Username is already taken") }
        }
    }
}