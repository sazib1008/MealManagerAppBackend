package com.example.holl_sazib.database.repository

import com.example.holl_sazib.database.model.Poll
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.model.Vote
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface VoteRepository : JpaRepository<Vote, UUID> {
    fun findByPollAndVoter(poll: Poll, voter: User): Vote?
    fun existsByPollAndVoter(poll: Poll, voter: User): Boolean
    fun findByPoll(poll: Poll): List<Vote>
}
