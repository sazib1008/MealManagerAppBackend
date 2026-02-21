package com.example.holl_sazib.mapper

import com.example.holl_sazib.database.model.BazarExpense
import com.example.holl_sazib.database.model.Hall
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.BazarExpenseRequest
import com.example.holl_sazib.dto.BazarExpenseResponse
import org.springframework.stereotype.Component
import java.util.*

@Component
class BazarExpenseMapper {
    
    fun toEntity(dto: BazarExpenseRequest, hall: Hall, addedBy: User): BazarExpense {
        return BazarExpense(
            date = dto.date!!,
            itemName = dto.itemName!!,
            cost = dto.cost!!,
            details = dto.details,
            quantity = dto.quantity,
            unit = dto.unit,
            hall = hall,
            addedBy = addedBy
        )
    }
    
    fun toResponse(entity: BazarExpense): BazarExpenseResponse {
        return BazarExpenseResponse(
            id = entity.id!!.toString(),
            hallId = entity.hall.id!!.toString(),
            date = entity.date,
            itemName = entity.itemName,
            cost = entity.cost,
            details = entity.details,
            quantity = entity.quantity,
            unit = entity.unit,
            addedById = entity.addedBy.id!!.toString()
        )
    }
    
    fun toEntityWithIds(dto: BazarExpenseRequest, hall: Hall, addedBy: User): BazarExpense {
        return BazarExpense(
            date = dto.date!!, 
            itemName = dto.itemName!!, 
            cost = dto.cost!!, 
            details = dto.details, 
            quantity = dto.quantity, 
            unit = dto.unit, 
            hall = hall, 
            addedBy = addedBy
        )
    }
}