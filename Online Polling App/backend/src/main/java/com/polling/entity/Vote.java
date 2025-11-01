package com.polling.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "votes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"poll_id", "voter"})
})
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", nullable = false)
    @NotNull(message = "Poll is required")
    private Poll poll;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_id", nullable = false)
    @NotNull(message = "Option is required")
    private Option option;

    @NotBlank(message = "Voter is required")
    @Column(nullable = false)
    private String voter;

    @Column(nullable = false)
    private java.time.LocalDateTime votedAt = java.time.LocalDateTime.now();

    // Constructors
    public Vote() {}

    public Vote(Poll poll, Option option, String voter) {
        this.poll = poll;
        this.option = option;
        this.voter = voter;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Poll getPoll() {
        return poll;
    }

    public void setPoll(Poll poll) {
        this.poll = poll;
    }

    public Option getOption() {
        return option;
    }

    public void setOption(Option option) {
        this.option = option;
    }

    public String getVoter() {
        return voter;
    }

    public void setVoter(String voter) {
        this.voter = voter;
    }

    public java.time.LocalDateTime getVotedAt() {
        return votedAt;
    }

    public void setVotedAt(java.time.LocalDateTime votedAt) {
        this.votedAt = votedAt;
    }
}
