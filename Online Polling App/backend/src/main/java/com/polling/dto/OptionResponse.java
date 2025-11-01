package com.polling.dto;

import com.polling.entity.Option;
import java.util.List;

public class OptionResponse {
    private Long id;
    private String text;
    private Long voteCount;
    private Double percentage;

    // Constructors
    public OptionResponse() {}

    public OptionResponse(Option option) {
        this.id = option.getId();
        this.text = option.getText();
        this.voteCount = (long) option.getPoll().getVotes().stream()
                .filter(vote -> vote.getOption().getId().equals(option.getId()))
                .count();
    }

    public OptionResponse(Option option, Long totalVotes) {
        this.id = option.getId();
        this.text = option.getText();
        this.voteCount = (long) option.getPoll().getVotes().stream()
                .filter(vote -> vote.getOption().getId().equals(option.getId()))
                .count();
        this.percentage = totalVotes > 0 ? (this.voteCount.doubleValue() / totalVotes.doubleValue()) * 100 : 0.0;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Long getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(Long voteCount) {
        this.voteCount = voteCount;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }
}
