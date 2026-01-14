package com.wisdom.ashtavakra.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendConfirmationEmail(String toEmail) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("🧘 You're subscribed to Ashtavakra's Wisdom");
            helper.setText("<h2>🕉️ Thank you for subscribing</h2>" +
                    "<p>You'll receive weekly reflections from the timeless wisdom of Ashtavakra Gita.</p>", true);

            mailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
            // Handle exception (log it)
        }
    }
}
