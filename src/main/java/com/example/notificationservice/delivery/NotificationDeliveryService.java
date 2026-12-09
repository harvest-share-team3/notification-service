
package com.example.notificationservice.delivery;

import java.util.UUID;

import com.example.notificationservice.email.EmailSender;
import com.example.notificationservice.identity.KeycloakUserLookup;
import com.example.notificationservice.repository.NotificationRepository;

import org.springframework.stereotype.Service;

@Service
public class NotificationDeliveryService {

    private final KeycloakUserLookup userLookup;
    private final EmailSender emailSender;
    private final NotificationRepository repository;

    public NotificationDeliveryService(
            KeycloakUserLookup userLookup,
            EmailSender emailSender,
            NotificationRepository repository) {

        this.userLookup = userLookup;
        this.emailSender = emailSender;
        this.repository = repository;
    }

    public void deliver(
            String recipientUserId,
            String subject,
            String message) {

        String email = userLookup.findEmail(recipientUserId);
        emailSender.send(email, subject, message);
    }

    public boolean deliverPending(UUID eventId) {
        var notification = repository.findByEventId(eventId);

        if (notification == null) {
            return false;
        }

        String email = userLookup.findEmail(notification.recipient());

        emailSender.send(
                email,
                "HarvestShare: " + notification.type(),
                notification.message()
        );

        return repository.markAsSent(notification.id());
    }
}
