package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.ServiceRequestType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CreateServiceRequestDto(
    @field:NotNull
    val type: ServiceRequestType?,

    @field:NotBlank(message = "Description is required")
    val description: String?,

    val roomNumber: String? = null
)

data class UpdateServiceRequestStatusRequest(
    val resolutionNote: String? = null
)
