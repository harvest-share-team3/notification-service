
package com.example.notificationservice.config;

import java.util.function.Consumer;

import com.example.notificationservice.event.NotificationRequested;
import com.example.notificationservice.repository.NotificationRepository;
import com.example.notificationservice.delivery.NotificationDeliveryService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationConsumers {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationConsumers.class);

    @Bean
    Consumer<NotificationRequested> notificationRequested(
            NotificationRepository repository,
            NotificationDeliveryService deliveryService) {

        return event -> {
            if (!repository.saveIfNew(event)) {
                log.info("Duplicate notification {}: ignored",
                        event.eventId());
                return;
            }

            log.info(
                    "Notification saved for {}: {} - {} (PENDING)",
                    event.recipient(),
                    event.type(),
                    event.message()
            );

            try {
                boolean delivered =
                        deliveryService.deliverPending(event.eventId());

                if (delivered) {
                    log.info("Notification {} sent successfully",
                            event.eventId());
                }
            } catch (Exception e) {
                log.error("Email delivery failed for notification {}",
                        event.eventId(), e);
            }
        };
    }
}
