package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.InventoryItem
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.InventoryRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
class InventoryService(
    private val inventoryRepository: InventoryRepository,
    private val hallRepository: HallRepository
) {

    @Transactional
    fun addStock(hallId: UUID, itemName: String, quantity: BigDecimal, unit: String = "piece", minimumThreshold: BigDecimal = BigDecimal.ZERO): InventoryItem {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val existing = inventoryRepository.findByHallAndItemName(hall, itemName)
        return if (existing != null) {
            existing.quantity = existing.quantity.add(quantity)
            inventoryRepository.save(existing)
        } else {
            val item = InventoryItem(
                hall = hall,
                itemName = itemName,
                quantity = quantity,
                unit = unit,
                minimumThreshold = minimumThreshold
            )
            inventoryRepository.save(item)
        }
    }

    @Transactional
    fun consumeStock(hallId: UUID, itemName: String, quantity: BigDecimal): InventoryItem {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val item = inventoryRepository.findByHallAndItemName(hall, itemName)
            ?: throw ResourceNotFoundException("InventoryItem", "hall=$hallId item=$itemName")
        require(item.quantity >= quantity) { "Insufficient stock. Available: ${item.quantity}" }
        item.quantity = item.quantity.subtract(quantity)
        return inventoryRepository.save(item)
    }

    @Transactional(readOnly = true)
    fun getByHall(hallId: UUID): List<InventoryItem> {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return inventoryRepository.findByHall(hall)
    }

    @Transactional(readOnly = true)
    fun getLowStockAlerts(hallId: UUID): List<InventoryItem> {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return inventoryRepository.findByHall(hall).filter { it.isLowStock }
    }
}
