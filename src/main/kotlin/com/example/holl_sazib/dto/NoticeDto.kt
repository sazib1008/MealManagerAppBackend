package com.example.holl_sazib.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class CreateNoticeDto(
    @field:NotBlank(message = "Title is required")
    val title: String?,

    val body: String? = null,

    val isPinned: Boolean = false
)

data class UpdateNoticeDto(
    val title: String? = null,
    val body: String? = null,
    val isPinned: Boolean? = null
)
