package org.example.metadataanalyzer.kafka.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.metadataanalyzer.dto.MetadataEvent;
import org.example.metadataanalyzer.util.Mapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void send(String topic, Object message) {
        try {
            String serializedMessage = Mapper.serialize(message);
            kafkaTemplate.send(topic, serializedMessage);
            log.debug("Сообщение отправлено в топик {}: {}", topic, serializedMessage);
        } catch (Exception e) {
            log.error("Ошибка отправки сообщения в топик {}", topic, e);
        }
    }

    public void sendMetadataEvent(MetadataEvent event) {
        send("metadata-event", event);
    }

}