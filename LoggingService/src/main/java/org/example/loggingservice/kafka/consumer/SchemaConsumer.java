package org.example.loggingservice.kafka.consumer;

import lombok.RequiredArgsConstructor;
import org.example.loggingservice.dto.MetadataEvent;
import org.example.loggingservice.dto.SchemaEvent;
import org.example.loggingservice.model.MetadataLog;
import org.example.loggingservice.model.SchemaLog;
import org.example.loggingservice.repository.SchemaLogRepository;
import org.example.loggingservice.util.Mapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class SchemaConsumer {

    private final SchemaLogRepository schemaLogRepository;

    @KafkaListener(topics = "schema-event", groupId = "logging-service-group")
    public void handleMetadataEvent(String json) {

        SchemaEvent event = Mapper.map(json, SchemaEvent.class);

        SchemaLog log = new SchemaLog();
        log.setSourceId(event.getSourceId());
        log.setStatus(event.getStatus());
        log.setTime(LocalDateTime.now());
        schemaLogRepository.save(log);

    }
}
