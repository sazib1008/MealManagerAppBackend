package com.example.holl_sazib.database.model

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(
    name = "votes",
    uniqueConstraints = [UniqueConstraint(columnNames = ["poll_id", "voter_id"])]
)
class Vote(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", nullable = false)
    var poll: Poll,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voter_id", nullable = false)
    var voter: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_id", nullable = false)
    var selectedOption: PollOption,

    @CreationTimestamp
    @Column(name = "voted_at", nullable = false, updatable = false)
    var votedAt: LocalDateTime = LocalDateTime.now()
)
