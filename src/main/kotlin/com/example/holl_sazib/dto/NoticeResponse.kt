package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Notice
import java.time.LocalDateTime
import java.util.UUID

data class NoticeResponse(
    val id: UUID,
    val hallId: UUID,
    val title: String,
    val body: String?,
    val authorId: UUID,
    val isPinned: Boolean,
    val createdAt: LocalDateTime
)

fun Notice.toResponse() = NoticeResponse(
    id = this.id!!,
    hallId = this.hall.id!!,
    title = this.title,
    body = this.body,
    authorId = this.author.id!!,
    isPinned = this.isPinned,
    createdAt = this.createdAt
)
