package org.example.schemaregistry.controller;

import graphql.GraphQL;
import lombok.RequiredArgsConstructor;
import org.example.schemaregistry.model.GeneratedSchema;
import org.example.schemaregistry.service.SchemaService;
import org.example.schemaregistry.dto.DataSourceConfig;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/schema")
public class SchemaController {

    private final SchemaService schemaService;

    @PostMapping()
    public GeneratedSchema getCred(@RequestBody DataSourceConfig config){

        return schemaService.generateSchema(config);

    }

    @GetMapping("/my")
    public List<GeneratedSchema> getSchemas(){
        return schemaService.getAllSchemas();
    }

    @DeleteMapping("/{sourceId}")
    public void deleteSchema(@PathVariable String sourceId) {
        schemaService.deleteSchema(sourceId);
    }

    @PutMapping("/{sourceId}")
    public void updateSchema(@PathVariable String sourceId, @RequestBody Map<String, String> body) {
        schemaService.updateSchemaContent(sourceId, body.get("schemaContent"));
    }

    @PostMapping("/regenerate/{sourceId}")
    public void regenerateSchema(@PathVariable String sourceId) {
        schemaService.regenerateGraphQL(sourceId);
    }
}
