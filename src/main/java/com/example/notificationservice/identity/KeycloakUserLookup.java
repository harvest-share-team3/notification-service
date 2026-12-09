
package com.example.notificationservice.identity;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class KeycloakUserLookup {

    private final RestClient restClient;
    private final KeycloakTokenService tokenService;
    private final String realm;

    public KeycloakUserLookup(
            @Value("${app.keycloak.base-url}") String baseUrl,
            @Value("${app.keycloak.realm}") String realm,
            KeycloakTokenService tokenService) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.realm = realm;
        this.tokenService = tokenService;
    }

    public String findEmail(String userId) {
        String accessToken = tokenService.getAccessToken();

        Map<?, ?> user = restClient.get()
                .uri("/admin/realms/{realm}/users/{id}", realm, userId)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(Map.class);

        if (user == null || user.get("email") == null) {
            throw new IllegalStateException(
                    "Email not found for user: " + userId);
        }

        return user.get("email").toString();
    }
}
