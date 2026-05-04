package org.example.metadataanalyzer.repository;

import org.example.metadataanalyzer.model.DatabaseMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MetadataRepository extends MongoRepository<DatabaseMetadata, String> {
}

