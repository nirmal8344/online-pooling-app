package com.polling.service;

import com.polling.dto.CreatePollRequest;
import com.polling.dto.PollResponse;
import com.polling.entity.Option;
import com.polling.entity.Poll;
import com.polling.entity.Vote;
import com.polling.repository.OptionRepository;
import com.polling.repository.PollRepository;
import com.polling.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class PollService {

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private OptionRepository optionRepository;

    @Autowired
    private VoteRepository voteRepository;

    public PollResponse createPoll(CreatePollRequest request) {
        // Create poll
        Poll poll = new Poll(request.getOwner(), request.getQuestion(), request.getClosesAt());
        poll = pollRepository.save(poll);

        // Create options
        for (String optionText : request.getOptions()) {
            Option option = new Option(poll, optionText);
            optionRepository.save(option);
        }

        // Reload poll with options
        poll = pollRepository.findById(poll.getId()).orElseThrow();
        return new PollResponse(poll);
    }

    public List<PollResponse> getAllPolls() {
        return pollRepository.findByIsActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(PollResponse::new)
                .collect(Collectors.toList());
    }

    public Optional<PollResponse> getPollById(Long id) {
        return pollRepository.findById(id)
                .map(PollResponse::new);
    }

    public List<PollResponse> getPollsByOwner(String owner) {
        return pollRepository.findByOwnerOrderByCreatedAtDesc(owner)
                .stream()
                .map(PollResponse::new)
                .collect(Collectors.toList());
    }

    public PollResponse vote(Long pollId, Long optionId, String voter) {
        // Check if poll exists and is active
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        if (!poll.canVote()) {
            throw new RuntimeException("Poll is not active or has closed");
        }

        // Check if voter has already voted
        if (voteRepository.findByPollIdAndVoter(pollId, voter).isPresent()) {
            throw new RuntimeException("Voter has already voted on this poll");
        }

        // Check if option exists and belongs to poll
        Option option = optionRepository.findById(optionId)
                .orElseThrow(() -> new RuntimeException("Option not found"));

        if (!option.getPoll().getId().equals(pollId)) {
            throw new RuntimeException("Option does not belong to this poll");
        }

        // Create vote
        Vote vote = new Vote(poll, option, voter);
        voteRepository.save(vote);

        // Return updated poll
        poll = pollRepository.findById(pollId).orElseThrow();
        return new PollResponse(poll);
    }

    public PollResponse getPollResults(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        return new PollResponse(poll);
    }

    public void deletePoll(Long id) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poll not found"));
        
        poll.setIsActive(false);
        pollRepository.save(poll);
    }

    public boolean hasUserVoted(Long pollId, String voter) {
        return voteRepository.findByPollIdAndVoter(pollId, voter).isPresent();
    }
}
