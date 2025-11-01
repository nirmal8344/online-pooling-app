package com.polling.dto;

import com.polling.entity.Poll;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class PollResponse {
    private Long id;
    private String owner;
    private String question;
    private LocalDateTime closesAt;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private boolean canVote;
    private List<OptionResponse> options;
    private Long totalVotes;

    // Constructors
    public PollResponse() {}

    public PollResponse(Poll poll) {
        this.id = poll.getId();
        this.owner = poll.getOwner();
        this.question = poll.getQuestion();
        this.closesAt = poll.getClosesAt();
        this.isActive = poll.getIsActive();
        this.createdAt = poll.getCreatedAt();
        this.canVote = poll.canVote();
        this.options = poll.getOptions().stream()
                .map(OptionResponse::new)
                .collect(Collectors.toList());
        this.totalVotes = Long.valueOf(poll.getVotes().size());
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public LocalDateTime getClosesAt() {
        return closesAt;
    }

    public void setClosesAt(LocalDateTime closesAt) {
        this.closesAt = closesAt;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isCanVote() {
        return canVote;
    }

    public void setCanVote(boolean canVote) {
        this.canVote = canVote;
    }

    public List<OptionResponse> getOptions() {
        return options;
    }

    public void setOptions(List<OptionResponse> options) {
        this.options = options;
    }

    public Long getTotalVotes() {
        return totalVotes;
    }

    public void setTotalVotes(Long totalVotes) {
        this.totalVotes = totalVotes;
    }
}
