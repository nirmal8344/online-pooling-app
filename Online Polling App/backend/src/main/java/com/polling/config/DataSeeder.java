package com.polling.config;

import com.polling.entity.Option;
import com.polling.entity.Poll;
import com.polling.repository.OptionRepository;
import com.polling.repository.PollRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private OptionRepository optionRepository;

    @Override
    public void run(String... args) throws Exception {
        // Check if data already exists
        if (pollRepository.count() > 0) {
            return;
        }

        // Create sample poll
        Poll poll = new Poll();
        poll.setOwner("John Doe");
        poll.setQuestion("What is your favorite programming language?");
        poll.setClosesAt(LocalDateTime.now().plusDays(7));
        poll.setIsActive(true);
        poll = pollRepository.save(poll);

        // Create options
        String[] options = {
            "Java",
            "Python", 
            "JavaScript",
            "C#",
            "Go"
        };

        for (String optionText : options) {
            Option option = new Option();
            option.setPoll(poll);
            option.setText(optionText);
            optionRepository.save(option);
        }

        System.out.println("Sample poll created with ID: " + poll.getId());
    }
}
