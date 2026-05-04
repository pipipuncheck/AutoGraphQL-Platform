package org.example.loggingservice.kafka.consumer;

import lombok.RequiredArgsConstructor;
import org.example.loggingservice.dto.MetadataEvent;
import org.example.loggingservice.model.MetadataLog;
import org.example.loggingservice.repository.MetadataLogRepository;
import org.example.loggingservice.util.Mapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class MetadataConsumer {

    private final MetadataLogRepository metadataLogRepository;

    @KafkaListener(topics = "metadata-event", groupId = "logging-service-group")
    public void handleMetadataEvent(String json) {

        MetadataEvent event = Mapper.map(json, MetadataEvent.class);

        MetadataLog log = new MetadataLog();
        log.setSourceId(event.getSourceId());
        log.setStatus(event.getStatus());
        log.setTime(LocalDateTime.now());
        metadataLogRepository.save(log);

    }
}
