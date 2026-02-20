package com.example.holl_sazib.database.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Entity
@Table(name = "bazar_expenses")
class BazarExpense(
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    var hall: Hall,

    @Column(nullable = false)
    var date: LocalDate,

    @Column(nullable = false)
    var itemName: String,

    @Column(nullable = false)
    var cost: BigDecimal,

    @Column(columnDefinition = "TEXT")
    var details: String? = null,

    @Column(name = "quantity")
    var quantity: BigDecimal? = null,

    @Column(name = "unit", length = 50)
    var unit: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "added_by")
    var addedBy: User // Meal Manager
)