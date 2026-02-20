// file: com/example/holl_sazib/database/model/Hall.kt
package com.example.holl_sazib.database.model

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "halls")
class Hall(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @Column(nullable = false)
    var name: String = "",

    @Column(name = "unique_username", nullable = false, unique = true)
    var uniqueUsername: String = "",

    @Column(name = "campus_name")
    var campusName: String? = null,

    @Column
    var description: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "authority_id", nullable = false)
    var authority: User? = null,  // The provost or hall authority

    @Column
    var address: String? = null,

    @Column(name = "contact_email")
    var contactEmail: String? = null,

    @Column(name = "contact_phone")
    var contactPhone: String? = null,

    @Column(name = "max_capacity", nullable = false)
    var maxCapacity: Int = 100,

    @Column(name = "current_students", nullable = false)
    var currentStudents: Int = 0,

    @Column(name = "is_active", nullable = false)
    var isActive: Boolean = true

) {
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    lateinit var createdAt: LocalDateTime
}