package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.InventoryItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface InventoryRepository : JpaRepository<InventoryItem, UUID> {
    fun findByHall(hall: Hall): List<InventoryItem>
    fun findByHallAndItemName(hall: Hall, itemName: String): InventoryItem?
}
