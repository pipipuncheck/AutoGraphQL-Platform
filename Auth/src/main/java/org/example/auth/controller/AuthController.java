package org.example.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.auth.dto.LoginRequest;
import org.example.auth.dto.RegistrationRequest;
import org.example.auth.dto.TokenBox;
import org.example.auth.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid RegistrationRequest request) {
        authService.registration(request);
        return ResponseEntity.ok("User registered");
    }

    @PostMapping("/login")
    public ResponseEntity<TokenBox> login(@RequestBody @Valid LoginRequest request) {
        TokenBox tokenBox = authService.login(request);
        return ResponseEntity.ok()
                .body(tokenBox);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenBox> refresh(@RequestBody TokenBox tokenBoxRequest) {
        var tokenBox = authService.refresh(tokenBoxRequest.getRefreshToken());
        return ResponseEntity.ok()
                .body(tokenBox);
    }

}