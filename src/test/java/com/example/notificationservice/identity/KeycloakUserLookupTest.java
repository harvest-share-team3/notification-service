
package com.example.notificationservice.identity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;

@SpringBootTest
@Tag("local-integration")
class KeycloakUserLookupTest {

    @Autowired
    private KeycloakUserLookup userLookup;

    @Test
    void shouldFindVeraEmail() {
        String email = userLookup.findEmail("vera");

        assertEquals("vera@example.org", email);
    }
}
