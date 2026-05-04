package org.example.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class RegistrationRequest {

    @NotBlank(message = "username обязателен")
    private String username;
    @NotBlank(message = "password обязателен")
    private String password;
    @NotBlank(message = "email обязателен")
    private String email;
    private String FirstName;
    private String LastName;
}
