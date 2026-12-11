
package com.example.notificationservice.identity;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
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

    public String findEmail(String username) {
        String accessToken = tokenService.getAccessToken();

        List<Map<?, ?>> users = restClient.get()
                .uri("/admin/realms/{realm}/users?username={username}&exact=true", realm, username)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (users == null || users.isEmpty() || users.get(0).get("email") == null) {
            throw new IllegalStateException(
                    "Email not found for user: " + username);
        }

        return users.get(0).get("email").toString();
    }
}
