// file: com/example/holl_sazib/database/model/StudentProfile.kt
package com.example.holl_sazib.database.model

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "student_profiles")
class StudentProfile(

    @Id
    @Column(name = "user_id")
    val id: UUID? = null,

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    val user: User,

    @Column(nullable = false)
    var firstName: String,

    @Column(nullable = false)
    var lastName: String,

    var bio: String? = null,

    @Column(name = "birth_date")
    var birthDate: LocalDate? = null,

    @Enumerated(EnumType.STRING)
    var gender: Gender = Gender.MALE,

    @Column(name = "phone_number")
    var phoneNumber: String? = null,

    @Column(name = "roll_number")
    var rollNumber: String? = null,

    var department: String? = null,

    var session: String? = null,

    @Column(name = "room_number")
    var roomNumber: String? = null,

    @Column(nullable = false)
    var balance: BigDecimal = BigDecimal.ZERO
)