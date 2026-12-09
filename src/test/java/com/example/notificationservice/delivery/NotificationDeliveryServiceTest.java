
package com.example.notificationservice.delivery;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import com.example.notificationservice.repository.NotificationRepository;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Tag;

@SpringBootTest
@Tag("local-integration")
class NotificationDeliveryServiceTest {

    @Autowired
    private NotificationDeliveryService deliveryService;

    @Autowired
    private NotificationRepository repository;

    @Test
    void shouldDeliverEmailToVera() {
        String veraUserId = "dd1aeb27-76b1-4d14-a3a2-a3442b337e3a";

        deliveryService.deliver(
                veraUserId,
                "HarvestShare Delivery Test",
                "This email was sent using Vera's Keycloak user ID!"
        );
    }

    @Test
    void shouldDeliverPendingNotification() {
        UUID eventId = UUID.randomUUID();

        String veraUserId = "dd1aeb27-76b1-4d14-a3a2-a3442b337e3a";

        var event = new com.example.notificationservice.event.NotificationRequested(
                eventId,
                veraUserId,
                "DRIVER_ASSIGNED",
                "A driver has been assigned to your donation.",
                java.time.Instant.now()
        );

        repository.saveIfNew(event);

        boolean delivered = deliveryService.deliverPending(eventId);

        assertTrue(delivered);

        var pending = repository.findByEventId(eventId);
        assertNull(pending);
    }

}
