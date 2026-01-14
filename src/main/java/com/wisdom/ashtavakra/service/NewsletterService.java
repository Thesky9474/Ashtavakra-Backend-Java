package com.wisdom.ashtavakra.service;

import com.wisdom.ashtavakra.model.Subscriber;
import com.wisdom.ashtavakra.repository.SubscriberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class NewsletterService {

    @Autowired
    private SubscriberRepository subscriberRepository;

    @Autowired
    private EmailService emailService;

    private final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$");

    public String subscribe(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        if (subscriberRepository.findByEmail(email).isPresent()) {
            throw new IllegalStateException("Already subscribed.");
        }

        Subscriber subscriber = new Subscriber();
        subscriber.setEmail(email);
        subscriberRepository.save(subscriber);

        emailService.sendConfirmationEmail(email);

        return "Subscribed successfully!";
    }
}
