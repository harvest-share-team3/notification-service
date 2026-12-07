
package com.example.notificationservice.repository;

import com.example.notificationservice.event.NotificationRequested;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepository {

    private final JdbcClient jdbc;

    public NotificationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public boolean saveIfNew(NotificationRequested event) {
        int rows = jdbc.sql("""
                INSERT INTO notification
                    (event_id, recipient, type, message, created_at, status)
                VALUES
                    (:eventId, :recipient, :type, :message, :createdAt, 'PENDING')
                ON CONFLICT (event_id) DO NOTHING
                """)
                .param("eventId", event.eventId())
                .param("recipient", event.recipient())
                .param("type", event.type())
                .param("message", event.message())
                .param("createdAt", java.sql.Timestamp.from(event.createdAt()))
                .update();

        return rows == 1;
    }
}
