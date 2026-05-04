package org.example.loggingservice.kafka.consumer;

import lombok.RequiredArgsConstructor;
import org.example.loggingservice.dto.UserRegisterEvent;
import org.example.loggingservice.model.UserRegisterLog;
import org.example.loggingservice.repository.UserRegisterLogRepository;
import org.example.loggingservice.util.Mapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Component
public class UserRegisterConsumer {

    private final UserRegisterLogRepository userRegisterLogRepository;

    @KafkaListener(topics = "register-event", groupId = "logging-service-group")
    public void handleRegisterEvent(String json) {

        UserRegisterEvent event = Mapper.map(json, UserRegisterEvent.class);

        UserRegisterLog log = new UserRegisterLog();
        log.setUsername(event.getUsername());
        log.setStatus(event.getStatus());
        log.setTime(LocalDateTime.now());
        userRegisterLogRepository.save(log);

    }
}
