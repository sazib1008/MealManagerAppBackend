package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.*
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.HallMembershipRepository
import com.example.holl_sazib.service.RefreshTokenService
import com.example.holl_sazib.database.repository.StudentProfileRepository
import com.example.holl_sazib.database.repository.StaffProfileRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.util.*

@ExtendWith(MockitoExtension::class)
class HallMembershipServiceTest {

    @Mock
    lateinit var hallMembershipRepository: HallMembershipRepository

    @Mock
    lateinit var hallRepository: HallRepository

    @Mock
    lateinit var userRepository: UserRepository

    @Mock
    lateinit var refreshTokenService: RefreshTokenService

    @Mock
    lateinit var studentProfileRepository: StudentProfileRepository

    @Mock
    lateinit var staffProfileRepository: StaffProfileRepository

    @InjectMocks
    lateinit var hallMembershipService: HallMembershipService

    @Test
    fun `applyForMembership should create pending membership`() {
        val studentId = UUID.randomUUID()
        val hallId = UUID.randomUUID()
        val student = User(id = studentId, email = "student@example.com", roles = mutableSetOf(Role.STUDENT))
        val hall = Hall(id = hallId, name = "Test Hall")

        `when`(userRepository.findById(studentId)).thenReturn(Optional.of(student))
        `when`(hallRepository.findById(hallId)).thenReturn(Optional.of(hall))
        `when`(hallMembershipRepository.findByStudent(student)).thenReturn(emptyList())
        `when`(hallMembershipRepository.save(any(HallMembership::class.java))).thenAnswer { it.arguments[0] }

        val result = hallMembershipService.applyForMembership(hallId, studentId)

        assertNotNull(result)
        assertEquals(MembershipStatus.PENDING, result.status)
        assertEquals(student, result.student)
        assertEquals(hall, result.hall)
    }

    @Test
    fun `applyForMembership should throw exception if student already has pending membership`() {
        val studentId = UUID.randomUUID()
        val hallId = UUID.randomUUID()
        val student = User(id = studentId, email = "student@example.com", roles = mutableSetOf(Role.STUDENT))
        val hall = Hall(id = hallId, name = "Test Hall")
        val existingMembership = HallMembership(hall = hall, student = student, status = MembershipStatus.PENDING)

        `when`(userRepository.findById(studentId)).thenReturn(Optional.of(student))
        `when`(hallRepository.findById(hallId)).thenReturn(Optional.of(hall))
        `when`(hallMembershipRepository.findByStudent(student)).thenReturn(listOf(existingMembership))

        assertThrows(IllegalStateException::class.java) {
            hallMembershipService.applyForMembership(hallId, studentId)
        }
    }
}
