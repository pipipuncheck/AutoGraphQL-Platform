package org.example.schemaregistry.service;

import graphql.GraphQL;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.schemaregistry.dto.DataSourceConfig;
import org.example.schemaregistry.dto.SchemaEvent;
import org.example.schemaregistry.dto.enums.Status;
import org.example.schemaregistry.generator.GraphQLSchemaGenerator;
import org.example.schemaregistry.graphql.GraphQLBuilder;
import org.example.schemaregistry.graphql.GraphQLRegistry;
import org.example.schemaregistry.kafka.producer.KafkaProducer;
import org.example.schemaregistry.model.DatabaseMetadata;
import org.example.schemaregistry.model.GeneratedSchema;
import org.example.schemaregistry.model.UserSchema;
import org.example.schemaregistry.model.UserSchemaId;
import org.example.schemaregistry.repository.SchemaRepository;
import org.example.schemaregistry.repository.UserSchemaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchemaService {

    private final GraphQLSchemaGenerator schemaGenerator;
    private final RestTemplate restTemplate;
    private final SchemaRepository schemaRepository;
    private final KafkaProducer kafkaProducer;
    private final UserSchemaRepository userSchemaRepository;
    private final JdbcTemplate jdbcTemplate;
    private final GraphQLRegistry graphqlRegistry;

    public GeneratedSchema generateSchema(DataSourceConfig config) {

        String sourceKey = config.getUrl() + "|" + config.getUsername();
        String sourceId = UUID.nameUUIDFromBytes(sourceKey.getBytes(StandardCharsets.UTF_8)).toString();
        config.setSourceId(sourceId);

        try {
            // Получаем метаданные из metadata сервиса
            ResponseEntity<DatabaseMetadata> response =
                    restTemplate.postForEntity(
                            "http://metadata:8090/api/metadata",
                            config,
                            DatabaseMetadata.class
                    );

            DatabaseMetadata metadata = response.getBody();

            // Создаём и сохраняем схему в базе
            GeneratedSchema schema = new GeneratedSchema();
            schema.setSourceId(config.getSourceId());
            schema.setSchemaContent(schemaGenerator.generate(metadata));
            schema.setUrl(config.getUrl());
            schema.setUsername(config.getUsername());
            schema.setPassword(config.getPassword());
            schema.setSchemaName(config.getSchemaName());
            schemaRepository.save(schema);

            // Связываем схему с пользователем
            String userId = getCurrentUserId();
            UserSchema userSchema = new UserSchema();
            UserSchemaId id = new UserSchemaId(UUID.fromString(userId), schema.getSourceId());
            userSchema.setId(id);
            userSchemaRepository.save(userSchema);

            // Отправляем событие Kafka
            kafkaProducer.sendSchemaEvent(new SchemaEvent(sourceId, Status.SUCCESS));

            // **Не создаём GraphQL здесь**
            return schema;

        } catch (Exception e) {
            kafkaProducer.sendSchemaEvent(new SchemaEvent(sourceId, Status.FAILED));
            throw new RuntimeException("Failed to generate schema for source: " + config.getSourceId(), e);
        }
    }

    public List<GeneratedSchema> getAllSchemas() {
        try {
            String userId = getCurrentUserId();
            log.info("Fetching all schemas for user: {}", userId);

            List<String> schemaIds = userSchemaRepository.getAllSchemaIds(UUID.fromString(userId));
            log.debug("Found {} schema IDs for user", schemaIds.size());

            List<GeneratedSchema> schemas = new ArrayList<>();

            for (String schemaId : schemaIds) {
                schemas.add(schemaRepository.findById(schemaId).get());
            }
            log.info("Successfully retrieved {} schemas for user {}", schemas.size(), userId);
            return schemas;

        } catch (Exception e) {
            log.error("Error while fetching schemas for user", e);
            throw new RuntimeException("Failed to fetch user schemas", e);
        }
    }

    public void deleteSchema(String sourceId) {
        userSchemaRepository.deleteBySchemaId(sourceId);
        schemaRepository.deleteById(sourceId);
        restTemplate.delete(
                "http://metadata:8090/api/metadata/{sourceId}",
                sourceId);
    }

    public void regenerateGraphQL(String sourceId) {
        GeneratedSchema schema = schemaRepository.findById(sourceId)
                .orElseThrow(() -> new RuntimeException("Schema not found"));

        DataSourceConfig config = new DataSourceConfig();
        config.setUrl(schema.getUrl());
        config.setUsername(schema.getUsername());
        config.setPassword(schema.getPassword());
        config.setSourceId(schema.getSourceId());

        // Получаем свежие метаданные из metadata сервиса
        ResponseEntity<DatabaseMetadata> response =
                restTemplate.postForEntity(
                        "http://metadata:8090/api/metadata",
                        config,
                        DatabaseMetadata.class
                );

        DatabaseMetadata metadata = response.getBody();

        // Пересоздаем GraphQL схему с новыми метаданными
        GraphQL graphQL = GraphQLBuilder.build(schema.getSchemaContent(), metadata, jdbcTemplate);
        graphqlRegistry.register(sourceId, graphQL);
    }

    public void updateSchemaContent(String sourceId, String newContent) {
        GeneratedSchema schema = schemaRepository.findById(sourceId)
                .orElseThrow(() -> new RuntimeException("Schema not found"));
        schema.setSchemaContent(newContent);
        schemaRepository.save(schema);
    }

    private String getCurrentUserId(){
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        Jwt jwt = (Jwt) authentication.getPrincipal();

        return jwt.getSubject();
    }

}
