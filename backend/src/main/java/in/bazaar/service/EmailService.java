package in.bazaar.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendSimpleEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception e) {
            System.out.println("Email to " + to + ": " + subject + " - " + text);
        }
    }

    public void sendVerificationEmail(String to, String verificationUrl) {
        sendSimpleEmail(to, "Verify your Bazaar account",
            "Click here to verify your email: " + verificationUrl);
    }

    public void sendWelcomeEmail(String to, String name) {
        sendSimpleEmail(to, "Welcome to Bazaar",
            "Hi " + name + ", welcome to Bazaar - your local marketplace!");
    }

    public void sendListingApprovedEmail(String to, String title) {
        sendSimpleEmail(to, "Listing Approved",
            "Your listing \"" + title + "\" has been approved and is now live!");
    }

    public void sendListingRejectedEmail(String to, String title, String reason) {
        sendSimpleEmail(to, "Listing Rejected",
            "Your listing \"" + title + "\" was rejected. Reason: " + reason);
    }
}