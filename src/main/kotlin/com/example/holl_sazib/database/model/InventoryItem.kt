package com.example.holl_sazib.database.model

import jakarta.persistence.*
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "inventory_items")
class InventoryItem(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hall_id", nullable = false)
    var hall: Hall,

    @Column(name = "item_name", nullable = false)
    var itemName: String = "",

    @Column(nullable = false)
    var quantity: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false)
    var unit: String = "piece",

    @Column(name = "minimum_threshold", nullable = false)
    var minimumThreshold: BigDecimal = BigDecimal.ZERO,

    @UpdateTimestamp
    @Column(name = "last_updated", nullable = false)
    var lastUpdated: LocalDateTime = LocalDateTime.now()
) {
    val isLowStock: Boolean
        get() = quantity <= minimumThreshold
}
