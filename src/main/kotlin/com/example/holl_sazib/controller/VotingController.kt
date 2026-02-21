package com.example.holl_sazib.controller

import com.example.holl_sazib.database.model.User
import com.example.holl_sazib.dto.*
import com.example.holl_sazib.service.VotingService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.*
import jakarta.validation.Valid
import java.util.UUID

@RestController
@RequestMapping("/api")
class VotingController(
    private val votingService: VotingService
) {

    @PostMapping("/halls/{hallId}/polls")
//    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER')")
    fun createPoll(
        @PathVariable hallId: String,
        @Valid @RequestBody request: CreatePollRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PollResponse> {
        val poll = votingService.createPoll(UUID.fromString(hallId), user.id!!, request.title, request.description, request.deadline, request.optionTexts)
        return ResponseEntity.status(201).body(poll.toResponse())
    }

    @GetMapping("/halls/{hallId}/polls")
    fun getPolls(@PathVariable hallId: String): ResponseEntity<List<PollResponse>> {
        val list = votingService.getPollsByHall(UUID.fromString(hallId)).map { it.toResponse() }
        return ResponseEntity.ok(list)
    }

    @GetMapping("/polls/{pollId}")
    fun getPoll(@PathVariable pollId: String): ResponseEntity<PollResponse> {
        val poll = votingService.getPoll(UUID.fromString(pollId))
        return ResponseEntity.ok(poll.toResponse())
    }

    @GetMapping("/polls/{pollId}/results")
    fun getResults(@PathVariable pollId: String): ResponseEntity<List<PollOptionResponse>> {
        val options = votingService.getOptionsWithVotes(UUID.fromString(pollId)).map { it.toResponse() }
        return ResponseEntity.ok(options)
    }

    @PostMapping("/polls/{pollId}/vote")
    @PreAuthorize("isAuthenticated()")
    fun vote(
        @PathVariable pollId: String,
        @Valid @RequestBody request: VoteRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<VoteResponse> {
        try {
            val vote = votingService.vote(UUID.fromString(pollId), UUID.fromString(request.optionId), user.id!!)
            return ResponseEntity.ok(vote.toResponse())
        } catch (e: IllegalArgumentException) {
            if (e.message?.contains("Already voted") == true) {
                throw IllegalArgumentException("User has already voted. Use PUT /api/polls/{pollId}/vote to change your vote.")
            }
            throw e
        }
    }

    @PostMapping("/polls/{pollId}/options")
    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER')")
    fun addPollOption(
        @PathVariable pollId: String,
        @Valid @RequestBody request: AddPollOptionRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PollOptionResponse> {
        val option = votingService.addPollOption(UUID.fromString(pollId), user.id!!, request.optionText)
        return ResponseEntity.status(201).body(option.toResponse())
    }

    @PutMapping("/poll-options/{optionId}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER')")
    fun updatePollOption(
        @PathVariable optionId: String,
        @Valid @RequestBody request: UpdatePollOptionRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<PollOptionResponse> {
        val option = votingService.updatePollOption(UUID.fromString(optionId), user.id!!, request.optionText)
        return ResponseEntity.ok(option.toResponse())
    }

    @DeleteMapping("/poll-options/{optionId}")
    @PreAuthorize("hasRole('PROVOST') or hasRole('MEAL_MANAGER')")
    fun removePollOption(
        @PathVariable optionId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<Unit> {
        votingService.removePollOption(UUID.fromString(optionId), user.id!!)
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/polls/{pollId}/vote")
    @PreAuthorize("isAuthenticated()")
    fun changeVote(
        @PathVariable pollId: String,
        @Valid @RequestBody request: ChangeVoteRequest,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<VoteResponse> {
        val vote = votingService.changeVote(UUID.fromString(pollId), user.id!!, UUID.fromString(request.newOptionId))
        return ResponseEntity.ok(vote.toResponse())
    }

    @GetMapping("/polls/{pollId}/vote-status")
    @PreAuthorize("isAuthenticated()")
    fun getVoteStatus(
        @PathVariable pollId: String,
        @AuthenticationPrincipal user: User
    ): ResponseEntity<VoteStatusResponse> {
        val hasVoted = votingService.hasUserVoted(UUID.fromString(pollId), user.id!!)
        val userVote = votingService.getUserVote(UUID.fromString(pollId), user.id!!)
        
        val response = VoteStatusResponse(
            hasVoted = hasVoted,
            currentOptionId = userVote?.selectedOption?.id?.toString(),
            votedAt = userVote?.votedAt
        )
        
        return ResponseEntity.ok(response)
    }
}
