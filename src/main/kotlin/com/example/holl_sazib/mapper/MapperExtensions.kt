package com.example.holl_sazib.mapper

import com.example.holl_sazib.database.model.*
import com.example.holl_sazib.dto.*
import java.time.LocalDate
import java.util.*

// Extension functions for converting DTOs to Entities (reverse mappings)

fun CreateServiceRequestDto.toEntity(hall: Hall, requestedBy: User): ServiceRequest {
    return ServiceRequest(
        type = this.type!!,
        description = this.description!!,
        roomNumber = this.roomNumber,
        requestedBy = requestedBy,
        hall = hall
    )
}

fun CreatePaymentRequestDto.toEntity(fromStudent: User, toManager: User, hall: Hall): PaymentRequest {
    return PaymentRequest(
        fromStudent = fromStudent,
        toManager = toManager,
        hall = hall,
        amount = this.amount!!,
        note = this.note
    )
}

fun BazarExpenseRequest.toEntity(hall: Hall, addedBy: User): BazarExpense {
    return BazarExpense(
        date = this.date!!,
        itemName = this.itemName!!,
        cost = this.cost!!,
        details = this.details,
        quantity = this.quantity,
        unit = this.unit,
        hall = hall,
        addedBy = addedBy
    )
}

//fun ScanAttendanceRequest.toEntity(student: User, markedBy: User?): MealAttendance {
//    return MealAttendance(
//        student = student,
//        attendanceDate = LocalDate.now(),
//        markedBy = markedBy
//    )
//}

fun CreateHallRequest.toEntity(): Hall {
    return Hall(
        name = this.name,
        uniqueUsername = this.uniqueUsername,
        campusName = this.campusName,
        description = this.description,
        address = this.address,
        contactEmail = this.contactEmail,
        contactPhone = this.contactPhone,
        maxCapacity = this.maxCapacity
    )
}

