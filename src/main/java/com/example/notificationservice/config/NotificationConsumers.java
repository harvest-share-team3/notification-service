
package com.example.notificationservice.config;

import java.util.function.Consumer;

import com.example.notificationservice.event.NotificationRequested;
import com.example.notificationservice.repository.NotificationRepository;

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
            NotificationRepository repository) {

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
        };
    }
}
