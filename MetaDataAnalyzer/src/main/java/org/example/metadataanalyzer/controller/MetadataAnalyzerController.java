package org.example.metadataanalyzer.controller;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.example.metadataanalyzer.dto.DataSourceConfig;
import org.example.metadataanalyzer.model.DatabaseMetadata;
import org.example.metadataanalyzer.service.MetadataAnalyzerService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/metadata")
public class MetadataAnalyzerController {

    private final MetadataAnalyzerService metadataAnalyzerService;

    @SneakyThrows
    @PostMapping()
    public DatabaseMetadata analyze(@RequestBody DataSourceConfig config) {
        return metadataAnalyzerService.analyze(config);
    }

    @DeleteMapping("/{sourceId}")
    public void deleteMetadata(@PathVariable String sourceId) {
        metadataAnalyzerService.delete(sourceId);
    }

}
