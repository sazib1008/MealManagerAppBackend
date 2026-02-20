package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Poll
import com.example.holl_sazib.database.model.PollOption
import com.example.holl_sazib.database.model.Vote
import java.time.LocalDateTime
import java.util.UUID

data class PollOptionResponse(
    val id: UUID,
    val optionText: String,
    val voteCount: Int
)

fun PollOption.toResponse() = PollOptionResponse(
    id = this.id!!,
    optionText = this.optionText,
    voteCount = this.voteCount
)

data class PollResponse(
    val id: UUID,
    val hallId: UUID,
    val title: String,
    val description: String?,
    val createdById: UUID,
    val deadline: LocalDateTime,
    val isActive: Boolean,
    val createdAt: LocalDateTime,
    val options: List<PollOptionResponse>? = null
)

fun Poll.toResponse(options: List<PollOptionResponse>? = null) = PollResponse(
    id = this.id!!,
    hallId = this.hall.id!!,
    title = this.title,
    description = this.description,
    createdById = this.createdBy.id!!,
    deadline = this.deadline,
    isActive = this.isActive,
    createdAt = this.createdAt,
    options = options
)

data class VoteResponse(
    val id: UUID,
    val pollId: UUID,
    val voterId: UUID,
    val optionId: UUID,
    val votedAt: LocalDateTime
)

fun Vote.toResponse() = VoteResponse(
    id = this.id!!,
    pollId = this.poll.id!!,
    voterId = this.voter.id!!,
    optionId = this.selectedOption.id!!,
    votedAt = this.votedAt
)
