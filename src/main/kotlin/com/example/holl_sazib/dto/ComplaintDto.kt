package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.ComplaintCategory
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CreateComplaintRequest(
    @field:NotNull
    val category: ComplaintCategory?,

    @field:NotBlank(message = "Subject is required")
    val subject: String?,

    @field:NotBlank(message = "Description is required")
    val description: String?
)

data class UpdateComplaintStatusRequest(
    val response: String? = null
)
