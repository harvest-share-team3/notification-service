
package com.example.notificationservice.repository;

import com.example.notificationservice.event.NotificationRequested;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.UUID;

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
    public record PendingNotification(
            long id,
            String recipient,
            String type,
            String message
    ) {}

    public PendingNotification findByEventId(UUID eventId) {
        return jdbc.sql("""
            SELECT id, recipient, type, message
            FROM notification
            WHERE event_id = :eventId
              AND status = 'PENDING'
            """)
                .param("eventId", eventId)
                .query((rs, rowNum) -> new PendingNotification(
                        rs.getLong("id"),
                        rs.getString("recipient"),
                        rs.getString("type"),
                        rs.getString("message")
                ))
                .optional()
                .orElse(null);
    }

    public boolean markAsSent(long id) {
        int rows = jdbc.sql("""
            UPDATE notification
            SET status = 'SENT'
            WHERE id = :id
              AND status = 'PENDING'
            """)
                .param("id", id)
                .update();

        return rows == 1;
    }
}
