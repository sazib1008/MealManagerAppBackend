package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Poll
import com.example.holl_sazib.database.model.PollOption
import com.example.holl_sazib.database.model.Vote
import java.time.LocalDateTime
import java.util.UUID

data class PollOptionResponse(
    val id: String,
    val optionText: String,
    val voteCount: Int
)

fun PollOption.toResponse() = PollOptionResponse(
    id = this.id!!.toString(),
    optionText = this.optionText,
    voteCount = this.voteCount
)

data class PollResponse(
    val id: String,
    val hallId: String,
    val title: String,
    val description: String?,
    val createdById: String,
    val deadline: LocalDateTime,
    val isActive: Boolean,
    val createdAt: LocalDateTime,
    val options: List<PollOptionResponse>? = null
)

fun Poll.toResponse(options: List<PollOptionResponse>? = null) = PollResponse(
    id = this.id!!.toString(),
    hallId = this.hall.id!!.toString(),
    title = this.title,
    description = this.description,
    createdById = this.createdBy.id!!.toString(),
    deadline = this.deadline,
    isActive = this.isActive,
    createdAt = this.createdAt,
    options = options
)

data class VoteResponse(
    val id: String,
    val pollId: String,
    val voterId: String,
    val optionId: String,
    val votedAt: LocalDateTime
)

fun Vote.toResponse() = VoteResponse(
    id = this.id!!.toString(),
    pollId = this.poll.id!!.toString(),
    voterId = this.voter.id!!.toString(),
    optionId = this.selectedOption.id!!.toString(),
    votedAt = this.votedAt
)
