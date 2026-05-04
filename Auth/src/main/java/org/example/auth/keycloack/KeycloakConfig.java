package org.example.auth.keycloack;

import org.example.auth.util.PathManager;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeycloakConfig {

    @Value("${keycloak.secret}")
    private String clientSecret;

    @Bean
    public Keycloak keycloak(PathManager pathManager) {
        return KeycloakBuilder.builder()
                .serverUrl(pathManager.getKeyCloakAddress(""))
                .realm("master")
                .clientId("admin-cli")
                .clientSecret(clientSecret)
                .username("admin")
                .password("admin")
                .build();
    }
}