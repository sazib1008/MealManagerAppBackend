package com.example.holl_sazib.dto

data class HallCreationStatusResponse(
    val hasCreatedHall: Boolean,
    val hall: HallResponse?,
    val message: String
)