package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.Notice
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.NoticeRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class NoticeService(
    private val noticeRepository: NoticeRepository,
    private val hallRepository: HallRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun create(hallId: UUID, authorId: UUID, title: String, body: String?, isPinned: Boolean = false): Notice {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val author = userRepository.findById(authorId).orElseThrow { ResourceNotFoundException("User", authorId) }
        val notice = Notice(
            hall = hall,
            title = title,
            body = body,
            author = author,
            isPinned = isPinned
        )
        return noticeRepository.save(notice)
    }

    @Transactional(readOnly = true)
    fun findById(id: UUID): Notice =
        noticeRepository.findById(id).orElseThrow { ResourceNotFoundException("Notice", id) }

    @Transactional(readOnly = true)
    fun findByHall(hallId: UUID): List<Notice> {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return noticeRepository.findByHallOrderByIsPinnedDescCreatedAtDesc(hall)
    }

    @Transactional
    fun update(id: UUID, title: String?, body: String?, isPinned: Boolean?): Notice {
        val notice = findById(id)
        title?.let { notice.title = it }
        body?.let { notice.body = it }
        isPinned?.let { notice.isPinned = it }
        return noticeRepository.save(notice)
    }

    @Transactional
    fun delete(id: UUID) {
        if (!noticeRepository.existsById(id)) throw ResourceNotFoundException("Notice", id)
        noticeRepository.deleteById(id)
    }
}
