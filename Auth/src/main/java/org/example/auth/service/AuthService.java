package org.example.auth.service;

import lombok.RequiredArgsConstructor;
import org.example.auth.dto.*;
import org.example.auth.dto.enums.Status;
import org.example.auth.exception.LogInException;
import org.example.auth.exception.UsernameAlreadyExistsException;
import org.example.auth.kafka.producer.KafkaProducer;
import org.example.auth.model.User;
import org.example.auth.repository.UserRepository;
import org.example.auth.util.PathManager;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Value("${keycloak.secret}")
    private String clientSecret;

    private final Keycloak keycloakAdmin;
    private final RestTemplate restTemplate;
    private final PathManager pathManager;
    private final String keycloakTokenUrl = "/realms/master/protocol/openid-connect/token";
    private final KafkaProducer kafkaProducer;
    private final UserRepository userRepository;

    public void registration(RegistrationRequest registrationRequest) {

        List<UserRepresentation> existingUsers = keycloakAdmin
                .realm("master")
                .users()
                .search(registrationRequest.getUsername(), true);

        if (!existingUsers.isEmpty()) {
            throw new UsernameAlreadyExistsException();
        }

        CredentialRepresentation password = new CredentialRepresentation();
        password.setType(CredentialRepresentation.PASSWORD);
        password.setValue(registrationRequest.getPassword());
        password.setTemporary(false);

        UserRepresentation user = new UserRepresentation();
        user.setUsername(registrationRequest.getUsername());
        user.setEmail(registrationRequest.getEmail());
        user.setEnabled(true);
        user.setFirstName(registrationRequest.getFirstName());
        user.setLastName(registrationRequest.getLastName());

        user.setEmailVerified(true);

        user.setCredentials(List.of(password));

        user.setRequiredActions(List.of());

        var response = keycloakAdmin
                .realm("master")
                .users()
                .create(user);

        kafkaProducer.sendUserRegisterEvent(new UserRegisterEvent(registrationRequest.getUsername(), Status.SUCCESS));

        if (response.getStatus() != 201) {
            kafkaProducer.sendUserRegisterEvent(new UserRegisterEvent(registrationRequest.getUsername(), Status.FAILED));
            throw new RuntimeException("Failed to create user in Keycloak");
        }

        String userId = CreatedResponseUtil.getCreatedId(response);

        userRepository.save(new User(UUID.fromString(userId), registrationRequest.getUsername())
        );

        kafkaProducer.sendUserRegisterEvent(new UserRegisterEvent(registrationRequest.getUsername(), Status.SUCCESS));
    }



    public TokenBox login(LoginRequest loginRequest) {

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", "admin-cli");
        body.add("client_secret", clientSecret);
        body.add("username", loginRequest.getUsername());
        body.add("password", loginRequest.getPassword());

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<TokenBox> response = restTemplate.postForEntity(
                    pathManager.getKeyCloakAddress(keycloakTokenUrl),
                    request,
                    TokenBox.class);
            kafkaProducer.sendUserLoginEvent(new UserLoginEvent(loginRequest.getUsername(), Status.SUCCESS));
            return response.getBody();
        } catch (HttpClientErrorException e) {
            kafkaProducer.sendUserLoginEvent(new UserLoginEvent(loginRequest.getUsername(), Status.FAILED));
            throw new LogInException();
        }
    }

    public TokenBox refresh(String refreshToken) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "refresh_token");
        body.add("client_id", "admin-cli");
        body.add("client_secret", clientSecret);
        body.add("refresh_token", refreshToken);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<TokenBox> response = restTemplate.postForEntity(
                    pathManager.getKeyCloakAddress(keycloakTokenUrl),
                    request,
                    TokenBox.class);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            throw new RuntimeException(e);
        }
    }

}
