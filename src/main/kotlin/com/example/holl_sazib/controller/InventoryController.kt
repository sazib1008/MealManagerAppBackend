package com.example.holl_sazib.controller

import com.example.holl_sazib.dto.AddStockRequest
import com.example.holl_sazib.dto.ConsumeStockRequest
import com.example.holl_sazib.dto.InventoryItemResponse
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.InventoryService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.util.UUID

@RestController
@RequestMapping("/api/halls/{hallId}")
class InventoryController(
    private val inventoryService: InventoryService
) {

    @PostMapping("/inventory")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun addStock(
        @PathVariable hallId: String,
        @Valid @RequestBody request: AddStockRequest
    ): ResponseEntity<InventoryItemResponse> {
        val item = inventoryService.addStock(
            UUID.fromString(hallId),
            request.itemName,
            request.quantity,
            request.unit,
            request.minimumThreshold ?: java.math.BigDecimal.ZERO
        )
        return ResponseEntity.ok(item.toResponse())
    }

    @PostMapping("/inventory/consume")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun consumeStock(
        @PathVariable hallId: String,
        @Valid @RequestBody request: ConsumeStockRequest
    ): ResponseEntity<InventoryItemResponse> {
        val item = inventoryService.consumeStock(UUID.fromString(hallId), request.itemName, request.quantity)
        return ResponseEntity.ok(item.toResponse())
    }

    @GetMapping("/inventory")
    @PreAuthorize("isAuthenticated()")
    fun getByHall(@PathVariable hallId: String): ResponseEntity<List<InventoryItemResponse>> {
        val list = inventoryService.getByHall(UUID.fromString(hallId)).map { it.toResponse() }
        return ResponseEntity.ok(list)
    }

    @GetMapping("/inventory/low-stock")
    @PreAuthorize("hasRole('MEAL_MANAGER') or hasRole('PROVOST')")
    fun getLowStockAlerts(@PathVariable hallId: String): ResponseEntity<List<InventoryItemResponse>> {
        val list = inventoryService.getLowStockAlerts(UUID.fromString(hallId)).map { it.toResponse() }
        return ResponseEntity.ok(list)
    }
}
