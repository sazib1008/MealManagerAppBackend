package com.example.holl_sazib.database.model

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "poll_options")
class PollOption(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", nullable = false)
    var poll: Poll,

    @Column(name = "option_text", nullable = false)
    var optionText: String = "",

    @Column(name = "vote_count", nullable = false)
    var voteCount: Int = 0
)
