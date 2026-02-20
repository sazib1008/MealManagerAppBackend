// file: com/example/holl_sazib/database/model/StaffProfile.kt
package com.example.holl_sazib.database.model

import jakarta.persistence.*
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "staff_profiles")
class StaffProfile(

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

    @Enumerated(EnumType.STRING)
    var gender: Gender = Gender.MALE,

    @Column(name = "phone_number")
    var phoneNumber: String? = null,

    @Column(name = "employee_id", unique = true)
    var employeeId: String? = null,

    var designation: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "duty_shift")
    var dutyShift: DutyShift = DutyShift.DAY,

    @Column(name = "joining_date")
    var joiningDate: LocalDate? = null,

    var remarks: String? = null
)