package org.example.schemaregistry.repository;

import org.example.schemaregistry.model.GeneratedSchema;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SchemaRepository extends MongoRepository<GeneratedSchema, String> {
}