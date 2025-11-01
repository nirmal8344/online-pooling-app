package com.polling.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public class CreatePollRequest {
    
    @NotBlank(message = "Owner is required")
    private String owner;
    
    @NotBlank(message = "Question is required")
    private String question;
    
    @NotNull(message = "Close date is required")
    private LocalDateTime closesAt;
    
    @NotEmpty(message = "At least one option is required")
    private List<String> options;

    // Constructors
    public CreatePollRequest() {}

    public CreatePollRequest(String owner, String question, LocalDateTime closesAt, List<String> options) {
        this.owner = owner;
        this.question = question;
        this.closesAt = closesAt;
        this.options = options;
    }

    // Getters and Setters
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

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }
}
