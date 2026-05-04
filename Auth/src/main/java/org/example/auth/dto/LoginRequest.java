package org.example.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class LoginRequest {

    @NotBlank(message = "username обязателен")
    private String username;
    @NotBlank(message = "password обязателен")
    private String password;
}
