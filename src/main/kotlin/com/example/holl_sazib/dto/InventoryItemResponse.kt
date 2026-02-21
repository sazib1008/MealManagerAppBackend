package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.InventoryItem
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class InventoryItemResponse(
    val id: String,
    val hallId: String,
    val itemName: String,
    val quantity: BigDecimal,
    val unit: String,
    val minimumThreshold: BigDecimal,
    val lastUpdated: LocalDateTime,
    val isLowStock: Boolean
)

fun InventoryItem.toResponse() = InventoryItemResponse(
    id = this.id!!.toString(),
    hallId = this.hall.id!!.toString(),
    itemName = this.itemName,
    quantity = this.quantity,
    unit = this.unit,
    minimumThreshold = this.minimumThreshold,
    lastUpdated = this.lastUpdated,
    isLowStock = this.isLowStock
)
