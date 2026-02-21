package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.CreateNoticeDto
import com.example.holl_sazib.dto.NoticeResponse
import com.example.holl_sazib.dto.UpdateNoticeDto
import com.example.holl_sazib.dto.toResponse
import com.example.holl_sazib.service.NoticeService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.util.UUID

@RestController
@RequestMapping("/api/halls/{hallId}")
class NoticeController(
    private val noticeService: NoticeService
) {

    @PostMapping("/notices")
    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER')")
    fun create(
        @PathVariable hallId: String,
        @Valid @RequestBody request: CreateNoticeDto,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<NoticeResponse> {
        val notice = noticeService.create(
            hallId = UUID.fromString(hallId),
            authorId = user.id!!,
            title = request.title!!,
            body = request.body,
            isPinned = request.isPinned
        )
        return ResponseEntity.status(201).body(notice.toResponse())
    }

    @GetMapping("/notices")
    fun list(@PathVariable hallId: String): ResponseEntity<List<NoticeResponse>> {
        val list = noticeService.findByHall(UUID.fromString(hallId)).map { it.toResponse() }
        return ResponseEntity.ok(list)
    }

    @GetMapping("/notices/{noticeId}")
    fun getById(@PathVariable hallId: String, @PathVariable noticeId: String): ResponseEntity<NoticeResponse> {
        val notice = noticeService.findById(UUID.fromString(noticeId))
        return ResponseEntity.ok(notice.toResponse())
    }

    @PatchMapping("/notices/{noticeId}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER')")
    fun update(
        @PathVariable hallId: String,
        @PathVariable noticeId: String,
        @RequestBody request: UpdateNoticeDto
    ): ResponseEntity<NoticeResponse> {
        val notice = noticeService.update(UUID.fromString(noticeId), request.title, request.body, request.isPinned)
        return ResponseEntity.ok(notice.toResponse())
    }

    @DeleteMapping("/notices/{noticeId}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER')")
    fun delete(@PathVariable hallId: String, @PathVariable noticeId: String): ResponseEntity<Void> {
        noticeService.delete(UUID.fromString(noticeId))
        return ResponseEntity.noContent().build()
    }
}
