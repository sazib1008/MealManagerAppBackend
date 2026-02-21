package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.BazarExpense
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class BazarExpenseResponse(
    val id: String,
    val hallId: String,
    val date: LocalDate,
    val itemName: String,
    val cost: BigDecimal,
    val details: String?,
    val quantity: BigDecimal?,
    val unit: String?,
    val addedById: String
)

fun BazarExpense.toResponse() = BazarExpenseResponse(
    id = this.id!!.toString(), 
    hallId = this.hall.id!!.toString(), 
    date = this.date, 
    itemName = this.itemName, 
    cost = this.cost, 
    details = this.details, 
    quantity = this.quantity, 
    unit = this.unit, 
    addedById = this.addedBy.id!!.toString()
)
