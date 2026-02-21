package com.example.holl_sazib.mapper

import com.example.holl_sazib.database.model.MealAttendance
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.MealAttendanceResponse
import com.example.holl_sazib.dto.ScanAttendanceRequest
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.*

@Component
class MealAttendanceMapper {
    
    fun toEntity(token: String, student: User, markedBy: User?): MealAttendance {
        return MealAttendance(
            student = student,
            attendanceDate = LocalDate.now(),
            markedBy = markedBy
        )
    }
    
    fun toResponse(entity: MealAttendance): MealAttendanceResponse {
        return MealAttendanceResponse(
            id = entity.id!!.toString(),
            studentId = entity.student.id!!.toString(),
            attendanceDate = entity.attendanceDate,
            markedAt = entity.markedAt,
            markedById = entity.markedBy?.id?.toString()
        )
    }
    
    fun toEntityWithId(token: String, studentId: UUID, markedBy: User?): MealAttendance {
        // This method should not be used as it creates proxy objects
        throw UnsupportedOperationException("Use toEntity with actual student entity instead")
    }
}