package com.example.holl_sazib.dto

import java.time.LocalDateTime
import java.util.UUID

data class VoteStatusResponse(
    val hasVoted: Boolean,
    val currentOptionId: UUID?,
    val votedAt: LocalDateTime?
)