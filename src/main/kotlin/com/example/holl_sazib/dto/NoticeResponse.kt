package com.example.holl_sazib.dto

import com.example.holl_sazib.database.model.Notice
import java.time.LocalDateTime
import java.util.UUID

data class NoticeResponse(
    val id: String,
    val hallId: String,
    val title: String,
    val body: String?,
    val authorId: String,
    val isPinned: Boolean,
    val createdAt: LocalDateTime
)

fun Notice.toResponse() = NoticeResponse(
    id = this.id!!.toString(),
    hallId = this.hall.id!!.toString(),
    title = this.title,
    body = this.body,
    authorId = this.author.id!!.toString(),
    isPinned = this.isPinned,
    createdAt = this.createdAt
)
