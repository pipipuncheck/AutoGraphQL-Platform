package org.example.loggingservice.kafka.consumer;


import lombok.RequiredArgsConstructor;
import org.example.loggingservice.dto.UserLoginEvent;
import org.example.loggingservice.model.UserLoginLog;
import org.example.loggingservice.repository.UserLoginLogRepository;
import org.example.loggingservice.util.Mapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Component
public class UserLoginConsumer {

    private final UserLoginLogRepository userLoginLogRepository;

    @KafkaListener(topics = "login-event", groupId = "logging-service-group")
    public void handleLoginEvent(String json) {

        UserLoginEvent event = Mapper.map(json, UserLoginEvent.class);

        UserLoginLog log = new UserLoginLog();
        log.setUsername(event.getUsername());
        log.setStatus(event.getStatus());
        log.setTime(LocalDateTime.now());
        userLoginLogRepository.save(log);

    }
}
