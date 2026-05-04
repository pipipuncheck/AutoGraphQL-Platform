package org.example.metadataanalyzer.service;

import lombok.RequiredArgsConstructor;
import org.example.metadataanalyzer.dto.DataSourceConfig;
import org.example.metadataanalyzer.dto.MetadataEvent;
import org.example.metadataanalyzer.dto.enums.Status;
import org.example.metadataanalyzer.extractor.MetadataExtractor;
import org.example.metadataanalyzer.kafka.producer.KafkaProducer;
import org.example.metadataanalyzer.model.DatabaseMetadata;
import org.example.metadataanalyzer.repository.MetadataRepository;
import org.springframework.stereotype.Service;

import java.sql.SQLException;

@Service
@RequiredArgsConstructor
public class MetadataAnalyzerService {

    private final MetadataExtractor extractor;
    private final MetadataRepository metadataRepository;
    private final KafkaProducer kafkaProducer;

    public DatabaseMetadata analyze(DataSourceConfig config) throws SQLException {

        try {
            DatabaseMetadata metadata = extractor.extract(config);
            metadataRepository.save(metadata);

            kafkaProducer.sendMetadataEvent(new MetadataEvent(config.getSourceId(), Status.SUCCESS));
            return metadata;
        }catch (SQLException e) {
            kafkaProducer.sendMetadataEvent(new MetadataEvent(config.getSourceId(), Status.FAILED));
            throw e;
        }
    }

    public void delete(String sourceId) {
        metadataRepository.deleteById(sourceId);
    }
}

