package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Poll
import com.example.holl_sazib.database.model.PollOption
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface PollOptionRepository : JpaRepository<PollOption, UUID> {
    fun findByPoll(poll: Poll): List<PollOption>
}
