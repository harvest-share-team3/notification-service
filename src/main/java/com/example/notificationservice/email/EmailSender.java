
package com.example.notificationservice.email;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailSender {

    private final JavaMailSender mailSender;

    public EmailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void send(String recipientEmail, String subject, String body) {
        SimpleMailMessage email = new SimpleMailMessage();

        email.setFrom("notifications@harvestshare.local");
        email.setTo(recipientEmail);
        email.setSubject(subject);
        email.setText(body);

        mailSender.send(email);
    }
}
