
package com.example.notificationservice.email;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.junit.jupiter.api.Tag;

@SpringBootTest
@Tag("local-integration")
class EmailSenderTest {

    @Autowired
    private EmailSender emailSender;

    @Test
    void sendTestEmail() {
        emailSender.send(
                "vera@example.org",
                "HarvestShare Test Notification",
                "This is a test email from Notification Service!"
        );
    }
}
