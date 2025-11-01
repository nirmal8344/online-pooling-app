package com.polling.controller;

import com.polling.dto.CreatePollRequest;
import com.polling.dto.PollResponse;
import com.polling.dto.VoteRequest;
import com.polling.service.PollService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/polls")
@CrossOrigin(origins = "*")
public class PollController {

    @Autowired
    private PollService pollService;

    @PostMapping
    public ResponseEntity<PollResponse> createPoll(@Valid @RequestBody CreatePollRequest request) {
        try {
            PollResponse poll = pollService.createPoll(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(poll);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<PollResponse>> getAllPolls() {
        List<PollResponse> polls = pollService.getAllPolls();
        return ResponseEntity.ok(polls);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PollResponse> getPollById(@PathVariable Long id) {
        Optional<PollResponse> poll = pollService.getPollById(id);
        return poll.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/owner/{owner}")
    public ResponseEntity<List<PollResponse>> getPollsByOwner(@PathVariable String owner) {
        List<PollResponse> polls = pollService.getPollsByOwner(owner);
        return ResponseEntity.ok(polls);
    }

    @PostMapping("/{id}/vote")
    public ResponseEntity<PollResponse> vote(@PathVariable Long id, @Valid @RequestBody VoteRequest request) {
        try {
            PollResponse poll = pollService.vote(id, request.getOptionId(), request.getVoter());
            return ResponseEntity.ok(poll);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/{id}/results")
    public ResponseEntity<PollResponse> getPollResults(@PathVariable Long id) {
        try {
            PollResponse poll = pollService.getPollResults(id);
            return ResponseEntity.ok(poll);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePoll(@PathVariable Long id) {
        try {
            pollService.deletePoll(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/has-voted/{voter}")
    public ResponseEntity<Boolean> hasUserVoted(@PathVariable Long id, @PathVariable String voter) {
        boolean hasVoted = pollService.hasUserVoted(id, voter);
        return ResponseEntity.ok(hasVoted);
    }
}
