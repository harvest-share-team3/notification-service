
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
        String veraUserId = "dd1aeb27-76b1-4d14-a3a2-a3442b337e3a";

        String email = userLookup.findEmail(veraUserId);

        assertEquals("vera@example.org", email);
    }
}
