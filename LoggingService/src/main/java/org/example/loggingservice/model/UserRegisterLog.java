package org.example.loggingservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.loggingservice.dto.enums.Status;

import java.time.LocalDateTime;

@Entity
@Table(name = "register_logs")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegisterLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    @Enumerated(EnumType.STRING)
    private Status status;
    private LocalDateTime time;
}
