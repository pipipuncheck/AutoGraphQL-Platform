package org.example.schemaregistry.controller;

import graphql.ExecutionInput;
import graphql.ExecutionResult;
import graphql.GraphQL;
import lombok.RequiredArgsConstructor;
import org.example.schemaregistry.dto.DataSourceConfig;
import org.example.schemaregistry.graphql.GraphQLRegistry;
import org.example.schemaregistry.service.DynamicDataSourceService;
import org.example.schemaregistry.util.DynamicDataSourceContextHolder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/schema/graphql/{sourceId}")
@RequiredArgsConstructor
public class GraphQLController {

    private final GraphQLRegistry registry;
    private final DynamicDataSourceService dataSourceService;


    @PostMapping
    public Map<String, Object> execute(
            @PathVariable String sourceId,
            @RequestParam String url,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String schemaName,
            @RequestBody Map<String, Object> body
    ) {

        DataSourceConfig dataSourceConfig = new DataSourceConfig(sourceId, url, username, password, schemaName);

        JdbcTemplate jdbcTemplate = dataSourceService.getOrCreateJdbcTemplate(dataSourceConfig);

        GraphQL graphQL = registry.get(sourceId);

        String query = (String) body.get("query");

        Map<String, Object> variables = (Map<String, Object>) body.get("variables");
        String operationName = (String) body.get("operationName");

        try {
            DynamicDataSourceContextHolder.setCurrentJdbcTemplate(jdbcTemplate);

            ExecutionInput executionInput = ExecutionInput.newExecutionInput()
                    .query(query)
                    .variables(variables != null ? variables : Collections.emptyMap())
                    .operationName(operationName)
                    .build();

            ExecutionResult result = graphQL.execute(executionInput);
            return result.toSpecification();
        } finally {
            DynamicDataSourceContextHolder.clear();
        }
    }
}