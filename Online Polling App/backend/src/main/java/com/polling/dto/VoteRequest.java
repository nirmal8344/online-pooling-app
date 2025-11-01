package com.polling.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class VoteRequest {
    
    @NotNull(message = "Option ID is required")
    private Long optionId;
    
    @NotBlank(message = "Voter is required")
    private String voter;

    // Constructors
    public VoteRequest() {}

    public VoteRequest(Long optionId, String voter) {
        this.optionId = optionId;
        this.voter = voter;
    }

    // Getters and Setters
    public Long getOptionId() {
        return optionId;
    }

    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

    public String getVoter() {
        return voter;
    }

    public void setVoter(String voter) {
        this.voter = voter;
    }
}
