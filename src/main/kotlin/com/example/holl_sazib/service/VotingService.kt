package com.example.holl_sazib.service

import com.example.holl_sazib.database.model.Poll
import com.example.holl_sazib.database.model.PollOption
import com.example.holl_sazib.database.model.Role
import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.database.model.Vote
import com.example.holl_sazib.database.repository.HallRepository
import com.example.holl_sazib.database.repository.PollOptionRepository
import com.example.holl_sazib.database.repository.PollRepository
import com.example.holl_sazib.database.repository.UserRepository
import com.example.holl_sazib.database.repository.VoteRepository
import com.example.holl_sazib.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
class VotingService(
    private val pollRepository: PollRepository,
    private val pollOptionRepository: PollOptionRepository,
    private val voteRepository: VoteRepository,
    private val hallRepository: HallRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun createPoll(hallId: UUID, createdByUserId: UUID, title: String, description: String?, deadline: LocalDateTime, optionTexts: List<String>): Poll {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        val createdBy = userRepository.findById(createdByUserId).orElseThrow { ResourceNotFoundException("User", createdByUserId) }
        val poll = Poll(
            hall = hall,
            title = title,
            description = description,
            createdBy = createdBy,
            deadline = deadline
        )
        val saved = pollRepository.save(poll)
        optionTexts.forEach { text ->
            pollOptionRepository.save(PollOption(poll = saved, optionText = text))
        }
        return saved
    }

    @Transactional
    fun vote(pollId: UUID, optionId: UUID, voterId: UUID): Vote {
        val poll = pollRepository.findById(pollId).orElseThrow { ResourceNotFoundException("Poll", pollId) }
        val option = pollOptionRepository.findById(optionId).orElseThrow { ResourceNotFoundException("PollOption", optionId) }
        require(option.poll.id == poll.id) { "Option does not belong to this poll" }
        val voter = userRepository.findById(voterId).orElseThrow { ResourceNotFoundException("User", voterId) }
        require(poll.isActive && LocalDateTime.now().isBefore(poll.deadline)) { "Poll is closed or deadline passed" }
        require(!voteRepository.existsByPollAndVoter(poll, voter)) { "Already voted in this poll" }
        val vote = Vote(poll = poll, voter = voter, selectedOption = option)
        val saved = voteRepository.save(vote)
        option.voteCount++
        pollOptionRepository.save(option)
        return saved
    }

    @Transactional(readOnly = true)
    fun getPoll(pollId: UUID): Poll =
        pollRepository.findById(pollId).orElseThrow { ResourceNotFoundException("Poll", pollId) }

    @Transactional(readOnly = true)
    fun getPollsByHall(hallId: UUID): List<Poll> {
        val hall = hallRepository.findById(hallId).orElseThrow { ResourceNotFoundException("Hall", hallId) }
        return pollRepository.findByHall(hall)
    }

    @Transactional(readOnly = true)
    fun getOptionsWithVotes(pollId: UUID): List<PollOption> {
        val poll = getPoll(pollId)
        return pollOptionRepository.findByPoll(poll)
    }

    @Transactional
    fun addPollOption(pollId: UUID, createdByUserId: UUID, optionText: String): PollOption {
        val poll = pollRepository.findById(pollId).orElseThrow { ResourceNotFoundException("Poll", pollId) }
        val createdBy = userRepository.findById(createdByUserId).orElseThrow { ResourceNotFoundException("User", createdByUserId) }
        
        // Check if user is authorized (poll creator or admin)
        require(poll.createdBy.id == createdBy.id || createdBy.hasRole(Role.PROVOST)) { 
            "Only poll creator or provost can modify poll options" 
        }
        
        // Check if poll is still active and not past deadline
        require(poll.isActive && LocalDateTime.now().isBefore(poll.deadline)) { 
            "Cannot modify options for closed or expired poll" 
        }
        
        val option = PollOption(poll = poll, optionText = optionText)
        return pollOptionRepository.save(option)
    }

    @Transactional
    fun updatePollOption(optionId: UUID, updatedByUserId: UUID, newOptionText: String): PollOption {
        val option = pollOptionRepository.findById(optionId).orElseThrow { ResourceNotFoundException("PollOption", optionId) }
        val updatedBy = userRepository.findById(updatedByUserId).orElseThrow { ResourceNotFoundException("User", updatedByUserId) }
        
        // Check if user is authorized
        require(option.poll.createdBy.id == updatedBy.id || updatedBy.hasRole(Role.PROVOST)) { 
            "Only poll creator or provost can modify poll options" 
        }
        
        // Check if poll is still active and not past deadline
        require(option.poll.isActive && LocalDateTime.now().isBefore(option.poll.deadline)) { 
            "Cannot modify options for closed or expired poll" 
        }
        
        // Check if there are already votes for this option
        require(option.voteCount == 0) { 
            "Cannot modify option that already has votes" 
        }
        
        option.optionText = newOptionText
        return pollOptionRepository.save(option)
    }

    @Transactional
    fun removePollOption(optionId: UUID, removedByUserId: UUID): Unit {
        val option = pollOptionRepository.findById(optionId).orElseThrow { ResourceNotFoundException("PollOption", optionId) }
        val removedBy = userRepository.findById(removedByUserId).orElseThrow { ResourceNotFoundException("User", removedByUserId) }
        
        // Check if user is authorized
        require(option.poll.createdBy.id == removedBy.id || removedBy.hasRole(Role.PROVOST)) { 
            "Only poll creator or provost can modify poll options" 
        }
        
        // Check if poll is still active and not past deadline
        require(option.poll.isActive && LocalDateTime.now().isBefore(option.poll.deadline)) { 
            "Cannot modify options for closed or expired poll" 
        }
        
        // Check if there are already votes for this option
        require(option.voteCount == 0) { 
            "Cannot remove option that already has votes" 
        }
        
        // Check if this is the last option (need at least 2 options)
        val optionsCount = pollOptionRepository.findByPoll(option.poll).size
        require(optionsCount > 2) { 
            "Cannot remove option - poll must have at least 2 options" 
        }
        
        pollOptionRepository.delete(option)
    }

    @Transactional
    fun changeVote(pollId: UUID, voterId: UUID, newOptionId: UUID): Vote {
        val poll = pollRepository.findById(pollId).orElseThrow { ResourceNotFoundException("Poll", pollId) }
        val newOption = pollOptionRepository.findById(newOptionId).orElseThrow { ResourceNotFoundException("PollOption", newOptionId) }
        val voter = userRepository.findById(voterId).orElseThrow { ResourceNotFoundException("User", voterId) }
        
        // Validate that the new option belongs to this poll
        require(newOption.poll.id == poll.id) { "Option does not belong to this poll" }
        
        // Check if poll is still active and not past deadline
        require(poll.isActive && LocalDateTime.now().isBefore(poll.deadline)) { "Poll is closed or deadline passed" }
        
        // Check if user has already voted
        val existingVote = voteRepository.findByPollAndVoter(poll, voter)
            ?: throw IllegalArgumentException("User has not voted in this poll yet")
        
        // Get the old option to decrement its vote count
        val oldOption = existingVote.selectedOption
        
        // Update the vote
        existingVote.selectedOption = newOption
        existingVote.votedAt = LocalDateTime.now() // Update timestamp
        
        // Update vote counts
        oldOption.voteCount--
        newOption.voteCount++
        
        // Save all changes
        val updatedVote = voteRepository.save(existingVote)
        pollOptionRepository.save(oldOption)
        pollOptionRepository.save(newOption)
        
        return updatedVote
    }

    @Transactional(readOnly = true)
    fun hasUserVoted(pollId: UUID, userId: UUID): Boolean {
        val poll: Poll = pollRepository.findById(pollId).orElseThrow { ResourceNotFoundException("Poll", pollId) }
        val user: User = userRepository.findById(userId).orElseThrow { ResourceNotFoundException("User", userId) }
        return voteRepository.existsByPollAndVoter(poll, user)
    }

    @Transactional(readOnly = true)
    fun getUserVote(pollId: UUID, userId: UUID): Vote? {
        val poll: Poll = pollRepository.findById(pollId).orElseThrow { ResourceNotFoundException("Poll", pollId) }
        val user: User = userRepository.findById(userId).orElseThrow { ResourceNotFoundException("User", userId) }
        return voteRepository.findByPollAndVoter(poll, user)
    }
}
