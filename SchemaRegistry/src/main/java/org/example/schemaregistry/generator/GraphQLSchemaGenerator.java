package org.example.schemaregistry.generator;

import org.example.schemaregistry.model.DatabaseMetadata;

public interface GraphQLSchemaGenerator {
    String generate(DatabaseMetadata metadata);
}

