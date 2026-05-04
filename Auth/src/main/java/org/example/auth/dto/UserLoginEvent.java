package org.example.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.auth.dto.enums.Status;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginEvent {

    private String username;
    private Status status;
}
